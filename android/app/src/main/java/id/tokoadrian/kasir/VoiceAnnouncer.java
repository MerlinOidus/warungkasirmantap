package id.tokoadrian.kasir;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;

import java.util.Locale;
import java.util.concurrent.ConcurrentLinkedQueue;

final class VoiceAnnouncer implements TextToSpeech.OnInitListener {
    private static final String TAG = "VoiceAnnouncer";
    private static VoiceAnnouncer instance;

    private final Context app;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ConcurrentLinkedQueue<String> queue = new ConcurrentLinkedQueue<>();
    private TextToSpeech tts;
    private boolean ready;
    private boolean speaking;
    private AudioFocusRequest focusRequest;

    static synchronized VoiceAnnouncer get(Context context) {
        if (instance == null) {
            instance = new VoiceAnnouncer(context.getApplicationContext());
        }
        return instance;
    }

    private VoiceAnnouncer(Context app) {
        this.app = app;
        this.tts = new TextToSpeech(app, this);
    }

    @Override
    public void onInit(int status) {
        if (status != TextToSpeech.SUCCESS || tts == null) {
            Log.w(TAG, "TTS init failed: " + status);
            return;
        }
        Locale indonesia = new Locale("id", "ID");
        int lang = tts.setLanguage(indonesia);
        if (lang == TextToSpeech.LANG_MISSING_DATA || lang == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.setLanguage(Locale.getDefault());
        }
        tts.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build());
        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override
            public void onStart(String utteranceId) {}

            @Override
            public void onDone(String utteranceId) {
                main.post(() -> {
                    speaking = false;
                    abandonFocus();
                    speakNext();
                });
            }

            @Override
            public void onError(String utteranceId) {
                main.post(() -> {
                    speaking = false;
                    abandonFocus();
                    speakNext();
                });
            }
        });
        ready = true;
        speakNext();
    }

    void speak(String text) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        queue.add(text.trim());
        main.post(this::speakNext);
    }

    boolean isIndonesianReady() {
        if (tts == null) {
            return false;
        }
        Locale indonesia = new Locale("id", "ID");
        int lang = tts.isLanguageAvailable(indonesia);
        return lang >= TextToSpeech.LANG_AVAILABLE;
    }

    private void speakNext() {
        if (!ready || speaking || tts == null) {
            return;
        }
        String next = queue.poll();
        if (next == null) {
            return;
        }
        speaking = true;
        requestFocus();
        int result = tts.speak(next, TextToSpeech.QUEUE_FLUSH, null, "kasir-" + System.currentTimeMillis());
        if (result != TextToSpeech.SUCCESS) {
            speaking = false;
            abandonFocus();
        }
    }

    private void requestFocus() {
        AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
        if (am == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 26) {
            focusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANT)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build())
                    .build();
            am.requestAudioFocus(focusRequest);
        } else {
            am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK);
        }
    }

    private void abandonFocus() {
        AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
        if (am == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 26 && focusRequest != null) {
            am.abandonAudioFocusRequest(focusRequest);
        } else {
            am.abandonAudioFocus(null);
        }
    }
}
