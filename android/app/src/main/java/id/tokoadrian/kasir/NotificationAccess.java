package id.tokoadrian.kasir;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.text.TextUtils;

final class NotificationAccess {
    private NotificationAccess() {}

    static boolean isEnabled(Context context) {
        String flat = Settings.Secure.getString(
                context.getContentResolver(),
                "enabled_notification_listeners"
        );
        if (TextUtils.isEmpty(flat)) {
            return false;
        }
        String me = new ComponentName(context, PaymentNotificationListener.class).flattenToString();
        String[] parts = flat.split(":");
        for (String part : parts) {
            if (me.equalsIgnoreCase(part)) {
                return true;
            }
            ComponentName cn = ComponentName.unflattenFromString(part);
            if (cn != null && context.getPackageName().equals(cn.getPackageName())) {
                return true;
            }
        }
        return false;
    }

    static void openSettings(Context context) {
        Intent intent = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }
}
