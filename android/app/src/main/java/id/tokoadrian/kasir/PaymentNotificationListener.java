package id.tokoadrian.kasir;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;

import androidx.core.app.NotificationCompat;

public class PaymentNotificationListener extends NotificationListenerService {
    private static final String TAG = "PaymentListener";
    private static final String CHANNEL = "pembayaran_qris";
    private static final int STATUS_ID = 42;
    private static final long DEDUPE_MS = 8000;

    private String lastKey = "";
    private long lastAt = 0;

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        showStatusNotification();
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null || sbn.getNotification() == null) {
            return;
        }
        if (getPackageName().equals(sbn.getPackageName())) {
            return;
        }
        Notification notification = sbn.getNotification();
        if ((notification.flags & Notification.FLAG_GROUP_SUMMARY) != 0) {
            return;
        }
        Bundle extras = notification.extras;
        if (extras == null) {
            return;
        }
        String title = charSeq(extras, Notification.EXTRA_TITLE);
        String text = firstNonEmpty(
                charSeq(extras, Notification.EXTRA_BIG_TEXT),
                charSeq(extras, Notification.EXTRA_TEXT),
                charSeq(extras, Notification.EXTRA_SUB_TEXT),
                notification.tickerText == null ? "" : notification.tickerText.toString()
        );
        PaymentParser.Result result = PaymentParser.evaluate(sbn.getPackageName(), title, text);
        if (!result.announce) {
            return;
        }
        String key = sbn.getPackageName() + "|" + title + "|" + text + "|" + result.amount;
        long now = System.currentTimeMillis();
        if (key.equals(lastKey) && now - lastAt < DEDUPE_MS) {
            return;
        }
        lastKey = key;
        lastAt = now;
        AppPrefs.setLastAnnouncement(this, result.phrase);
        if (!AppPrefs.isVoiceEnabled(this)) {
            Log.i(TAG, "Voice off, skip speaking: " + result.phrase);
            return;
        }
        VoiceAnnouncer.get(this).speak(result.phrase);
    }

    private void showStatusNotification() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL,
                    getString(R.string.listener_channel),
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription(getString(R.string.listener_status));
            nm.createNotificationChannel(channel);
        }
        Intent open = new Intent(this, SettingsActivity.class);
        PendingIntent pi = PendingIntent.getActivity(
                this,
                0,
                open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        Notification notification = new NotificationCompat.Builder(this, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat_notify)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(getString(R.string.listener_status))
                .setOngoing(true)
                .setContentIntent(pi)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
        try {
            nm.notify(STATUS_ID, notification);
        } catch (SecurityException e) {
            Log.w(TAG, "Cannot show status notification", e);
        }
    }

    private static String charSeq(Bundle extras, String key) {
        CharSequence value = extras.getCharSequence(key);
        return value == null ? "" : value.toString();
    }

    private static String firstNonEmpty(String... values) {
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value;
            }
        }
        return "";
    }
}
