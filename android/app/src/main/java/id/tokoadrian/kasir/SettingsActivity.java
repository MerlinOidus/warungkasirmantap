package id.tokoadrian.kasir;

import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {
    private TextView accessStatus;
    private TextView lastAnnouncement;
    private Switch voiceSwitch;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        accessStatus = findViewById(R.id.accessStatus);
        lastAnnouncement = findViewById(R.id.lastAnnouncement);
        voiceSwitch = findViewById(R.id.voiceSwitch);
        Button grantAccess = findViewById(R.id.grantAccess);
        Button testVoice = findViewById(R.id.testVoice);
        Button openTts = findViewById(R.id.openTts);

        voiceSwitch.setChecked(AppPrefs.isVoiceEnabled(this));
        voiceSwitch.setOnCheckedChangeListener((button, checked) -> AppPrefs.setVoiceEnabled(this, checked));
        grantAccess.setOnClickListener(v -> NotificationAccess.openSettings(this));
        testVoice.setOnClickListener(v -> {
            String phrase = IndonesianSpeech.paymentPhrase(50000L);
            AppPrefs.setLastAnnouncement(this, phrase);
            VoiceAnnouncer.get(this).speak(phrase);
            lastAnnouncement.setText(phrase);
            if (!VoiceAnnouncer.get(this).isIndonesianReady()) {
                Toast.makeText(this, R.string.tts_missing, Toast.LENGTH_LONG).show();
            }
        });
        openTts.setOnClickListener(v -> {
            try {
                startActivity(new Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA));
            } catch (Exception e) {
                startActivity(new Intent("com.android.settings.TTS_SETTINGS"));
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean access = NotificationAccess.isEnabled(this);
        accessStatus.setText(access ? R.string.access_ok : R.string.access_needed);
        voiceSwitch.setChecked(AppPrefs.isVoiceEnabled(this));
        String last = AppPrefs.lastAnnouncement(this);
        lastAnnouncement.setText(last == null || last.isEmpty()
                ? getString(R.string.no_announcement)
                : last);
    }
}
