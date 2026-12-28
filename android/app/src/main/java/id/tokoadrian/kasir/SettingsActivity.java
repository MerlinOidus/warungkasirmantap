package id.tokoadrian.kasir;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {
    private TextView accessStatus;
    private TextView lastAnnouncement;
    private Switch voiceSwitch;
    private Switch animSwitch;
    private LinearLayout skinRow;
    private Button cols2;
    private Button cols4;
    private Button cols8;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        accessStatus = findViewById(R.id.accessStatus);
        lastAnnouncement = findViewById(R.id.lastAnnouncement);
        voiceSwitch = findViewById(R.id.voiceSwitch);
        animSwitch = findViewById(R.id.animSwitch);
        skinRow = findViewById(R.id.skinRow);
        cols2 = findViewById(R.id.cols2);
        cols4 = findViewById(R.id.cols4);
        cols8 = findViewById(R.id.cols8);
        Button grantAccess = findViewById(R.id.grantAccess);
        Button testVoice = findViewById(R.id.testVoice);
        Button openTts = findViewById(R.id.openTts);

        voiceSwitch.setChecked(AppPrefs.isVoiceEnabled(this));
        voiceSwitch.setOnCheckedChangeListener((button, checked) -> AppPrefs.setVoiceEnabled(this, checked));
        animSwitch.setChecked(AppPrefs.isUiAnimationEnabled(this));
        animSwitch.setOnCheckedChangeListener((button, checked) -> AppPrefs.setUiAnimationEnabled(this, checked));
        cols2.setOnClickListener(v -> setColumns(2));
        cols4.setOnClickListener(v -> setColumns(4));
        cols8.setOnClickListener(v -> setColumns(8));
        buildSkinButtons();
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
        refreshAppearanceButtons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean access = NotificationAccess.isEnabled(this);
        accessStatus.setText(access ? R.string.access_ok : R.string.access_needed);
        voiceSwitch.setChecked(AppPrefs.isVoiceEnabled(this));
        animSwitch.setChecked(AppPrefs.isUiAnimationEnabled(this));
        refreshAppearanceButtons();
        String last = AppPrefs.lastAnnouncement(this);
        lastAnnouncement.setText(last == null || last.isEmpty()
                ? getString(R.string.no_announcement)
                : last);
    }

    private void setColumns(int columns) {
        AppPrefs.setUiColumns(this, columns);
        refreshAppearanceButtons();
    }

    private void buildSkinButtons() {
        skinRow.removeAllViews();
        for (int i = 0; i < UiLook.SKINS.length; i++) {
            final String skin = UiLook.SKINS[i];
            Button button = new Button(this);
            button.setAllCaps(false);
            button.setText(UiLook.SKIN_LABELS[i]);
            button.setTag(skin);
            button.setOnClickListener(v -> {
                AppPrefs.setUiSkin(this, skin);
                refreshAppearanceButtons();
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.topMargin = 6;
            skinRow.addView(button, params);
        }
    }

    private void refreshAppearanceButtons() {
        String skin = AppPrefs.uiSkin(this);
        int columns = AppPrefs.uiColumns(this);
        for (int i = 0; i < skinRow.getChildCount(); i++) {
            Button button = (Button) skinRow.getChildAt(i);
            boolean on = skin.equals(button.getTag());
            button.setBackgroundColor(Color.parseColor(on ? UiLook.chromeColor(skin) : "#E5F1E9"));
            button.setTextColor(Color.parseColor(on ? UiLook.chromeForeground(skin) : "#1D261F"));
        }
        paintColumnButton(cols2, columns == 2);
        paintColumnButton(cols4, columns == 4);
        paintColumnButton(cols8, columns == 8);
    }

    private void paintColumnButton(Button button, boolean on) {
        button.setBackgroundColor(Color.parseColor(on ? "#187A4A" : "#E5F1E9"));
        button.setTextColor(Color.parseColor(on ? "#FFFFFF" : "#1D261F"));
    }
}
