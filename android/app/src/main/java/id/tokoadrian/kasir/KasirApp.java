package id.tokoadrian.kasir;

import android.app.Application;

public class KasirApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        VoiceAnnouncer.get(this);
    }
}
