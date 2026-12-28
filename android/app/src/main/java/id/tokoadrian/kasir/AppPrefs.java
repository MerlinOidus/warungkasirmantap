package id.tokoadrian.kasir;

import android.content.Context;
import android.content.SharedPreferences;

final class AppPrefs {
    private static final String PREFS = "toko_adrian_kasir";
    private static final String VOICE = "voice_enabled";
    private static final String SETUP = "setup_seen";
    private static final String LAST = "last_announcement";
    private static final String UI_ANIM = "ui_animasi";
    private static final String UI_SKIN = "ui_kulit";
    private static final String UI_COLS = "ui_kolom";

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

    static boolean isUiAnimationEnabled(Context context) {
        return prefs(context).getBoolean(UI_ANIM, true);
    }

    static void setUiAnimationEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(UI_ANIM, enabled).apply();
    }

    static String uiSkin(Context context) {
        return UiLook.skin(prefs(context).getString(UI_SKIN, UiLook.DEFAULT_SKIN));
    }

    static void setUiSkin(Context context, String skin) {
        prefs(context).edit().putString(UI_SKIN, UiLook.skin(skin)).apply();
    }

    static int uiColumns(Context context) {
        return UiLook.columns(prefs(context).getInt(UI_COLS, UiLook.DEFAULT_COLUMNS));
    }

    static void setUiColumns(Context context, int columns) {
        prefs(context).edit().putInt(UI_COLS, UiLook.columns(columns)).apply();
    }

    static String uiPrefsJson(Context context) {
        return "{\"animasi\":" + isUiAnimationEnabled(context)
                + ",\"kulit\":\"" + uiSkin(context)
                + "\",\"kolom\":" + uiColumns(context) + "}";
    }

    static void saveUiPrefsJson(Context context, String json) {
        if (json == null || json.trim().isEmpty()) {
            return;
        }
        boolean anim = isUiAnimationEnabled(context);
        String skin = uiSkin(context);
        int cols = uiColumns(context);
        String raw = json.trim();
        if (raw.contains("\"animasi\":false") || raw.contains("\"animasi\": false")) {
            anim = false;
        } else if (raw.contains("\"animasi\":true") || raw.contains("\"animasi\": true")) {
            anim = true;
        }
        for (String candidate : UiLook.SKINS) {
            if (raw.contains("\"kulit\":\"" + candidate + "\"") || raw.contains("\"kulit\": \"" + candidate + "\"")) {
                skin = candidate;
                break;
            }
        }
        if (raw.contains("\"kolom\":2") || raw.contains("\"kolom\": 2")) {
            cols = 2;
        } else if (raw.contains("\"kolom\":8") || raw.contains("\"kolom\": 8")) {
            cols = 8;
        } else if (raw.contains("\"kolom\":4") || raw.contains("\"kolom\": 4")) {
            cols = 4;
        }
        setUiAnimationEnabled(context, anim);
        setUiSkin(context, skin);
        setUiColumns(context, cols);
    }
}
