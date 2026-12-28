package id.tokoadrian.kasir;

import android.content.Context;
import android.content.SharedPreferences;

final class AppPrefs {
    private static final String PREFS = "toko_adrian_kasir";
    private static final String VOICE = "voice_enabled";
    private static final String SETUP = "setup_seen";
    private static final String LAST = "last_announcement";

    private AppPrefs() {}

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static boolean isVoiceEnabled(Context context) {
        return prefs(context).getBoolean(VOICE, true);
    }

    static void setVoiceEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(VOICE, enabled).apply();
    }

    static boolean isSetupSeen(Context context) {
        return prefs(context).getBoolean(SETUP, false);
    }

    static void setSetupSeen(Context context) {
        prefs(context).edit().putBoolean(SETUP, true).apply();
    }

    static String lastAnnouncement(Context context) {
        return prefs(context).getString(LAST, "");
    }

    static void setLastAnnouncement(Context context, String text) {
        prefs(context).edit().putString(LAST, text == null ? "" : text).apply();
    }
}
