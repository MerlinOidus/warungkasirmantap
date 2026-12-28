package id.tokoadrian.kasir;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.webkit.WebViewAssetLoader;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends AppCompatActivity {
    private static final int REQ_FILE = 21;
    private static final int REQ_NOTIFY = 22;
    private static final String APP_HOST = "appassets.androidplatform.net";

    private WebView webView;
    private TextView accessBanner;
    private Button voiceChip;
    private Button settingsBtn;
    private Button tampilanBtn;
    private LinearLayout toolbar;
    private TextView toolbarTitle;
    private ValueCallback<Uri[]> fileCallback;
    private boolean pageReady;

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        webView = findViewById(R.id.webview);
        accessBanner = findViewById(R.id.accessBanner);
        voiceChip = findViewById(R.id.voiceChip);
        settingsBtn = findViewById(R.id.settingsBtn);
        tampilanBtn = findViewById(R.id.tampilanBtn);
        toolbar = findViewById(R.id.toolbar);
        toolbarTitle = findViewById(R.id.toolbarTitle);

        voiceChip.setOnClickListener(v -> {
            AppPrefs.setVoiceEnabled(this, !AppPrefs.isVoiceEnabled(this));
            refreshChrome();
        });
        settingsBtn.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        tampilanBtn.setOnClickListener(v -> openAppearancePanel());
        accessBanner.setOnClickListener(v -> NotificationAccess.openSettings(this));
        applyNativeChrome(AppPrefs.uiSkin(this));

        WebViewAssetLoader assetLoader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setSupportMultipleWindows(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);

        webView.addJavascriptInterface(new KasirBridge(), "AndroidKasir");
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                pageReady = true;
                applyUiPrefsToPage();
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return assetLoader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleExternalUrl(request.getUrl());
            }

            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleExternalUrl(Uri.parse(url));
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(
                    WebView webView,
                    ValueCallback<Uri[]> filePathCallback,
                    FileChooserParams fileChooserParams
            ) {
                if (fileCallback != null) {
                    fileCallback.onReceiveValue(null);
                }
                fileCallback = filePathCallback;
                Intent intent = fileChooserParams.createIntent();
                try {
                    startActivityForResult(intent, REQ_FILE);
                } catch (Exception e) {
                    fileCallback = null;
                    Toast.makeText(MainActivity.this, "Tidak bisa membuka file", Toast.LENGTH_SHORT).show();
                    return false;
                }
                return true;
            }
        });
        webView.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength) -> {
            if (url != null && url.startsWith("blob:")) {
                Toast.makeText(this, "Pakai tombol backup di tab Rekap", Toast.LENGTH_SHORT).show();
            }
        });

        webView.loadUrl("https://" + APP_HOST + "/assets/www/index.html");
        maybeAskNotificationPermission();
        maybeShowSetup();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshChrome();
        applyNativeChrome(AppPrefs.uiSkin(this));
        applyUiPrefsToPage();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_FILE && fileCallback != null) {
            Uri[] result = WebChromeClient.FileChooserParams.parseResult(resultCode, data);
            fileCallback.onReceiveValue(result);
            fileCallback = null;
        }
    }

    private void refreshChrome() {
        boolean voice = AppPrefs.isVoiceEnabled(this);
        voiceChip.setText(voice ? R.string.voice_on : R.string.voice_off);
        boolean access = NotificationAccess.isEnabled(this);
        accessBanner.setVisibility(access ? View.GONE : View.VISIBLE);
    }

    private void openAppearancePanel() {
        if (webView == null) {
            return;
        }
        webView.evaluateJavascript("window.bukaTampilan&&window.bukaTampilan()", null);
    }

    private void applyUiPrefsToPage() {
        if (webView == null || !pageReady) {
            return;
        }
        String json = AppPrefs.uiPrefsJson(this);
        webView.evaluateJavascript(
                "window.terapTampilanDariNative&&window.terapTampilanDariNative(" + json + ")",
                null
        );
    }

    private void applyNativeChrome(String skin) {
        String safeSkin = UiLook.skin(skin);
        int accent = Color.parseColor(UiLook.chromeColor(safeSkin));
        int accentFg = Color.parseColor(UiLook.chromeForeground(safeSkin));
        if (toolbar != null) {
            toolbar.setBackgroundColor(accent);
        }
        if (toolbarTitle != null) {
            toolbarTitle.setTextColor(accentFg);
        }
        if (voiceChip != null) {
            voiceChip.setTextColor(accent);
        }
        if (settingsBtn != null) {
            settingsBtn.setTextColor(accent);
        }
        if (tampilanBtn != null) {
            tampilanBtn.setTextColor(accent);
        }
        Window window = getWindow();
        if (window != null) {
            window.setStatusBarColor(accent);
        }
    }

    private void maybeAskNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    REQ_NOTIFY
            );
        }
    }

    private void maybeShowSetup() {
        if (AppPrefs.isSetupSeen(this) || NotificationAccess.isEnabled(this)) {
            AppPrefs.setSetupSeen(this);
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.setup_title)
                .setMessage(R.string.setup_body)
                .setPositiveButton(R.string.grant_access, (d, w) -> {
                    AppPrefs.setSetupSeen(this);
                    NotificationAccess.openSettings(this);
                })
                .setNegativeButton(R.string.setup_later, (d, w) -> AppPrefs.setSetupSeen(this))
                .setCancelable(true)
                .show();
    }

    private boolean handleExternalUrl(Uri uri) {
        if (uri == null) {
            return false;
        }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme();
        if ("https".equals(scheme) && APP_HOST.equals(uri.getHost())) {
            return false;
        }
        if ("http".equals(scheme) || "https".equals(scheme) || "intent".equals(scheme) || "rawbt".equals(scheme)) {
            try {
                Intent intent;
                if ("intent".equals(scheme)) {
                    intent = Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME);
                } else {
                    intent = new Intent(Intent.ACTION_VIEW, uri);
                }
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Tidak bisa membuka tautan", Toast.LENGTH_SHORT).show();
            }
            return true;
        }
        return false;
    }

    private void printPage() {
        PrintManager printManager = (PrintManager) getSystemService(PRINT_SERVICE);
        if (printManager == null || webView == null) {
            return;
        }
        PrintDocumentAdapter adapter = webView.createPrintDocumentAdapter("struk-toko-adrian");
        printManager.print("Struk Toko Adrian", adapter, new PrintAttributes.Builder().build());
    }

    private final class KasirBridge {
        @JavascriptInterface
        public boolean isNativeApp() {
            return true;
        }

        @JavascriptInterface
        public void saveBackup(String json, String filename) {
            runOnUiThread(() -> {
                try {
                    String safeName = filename == null || filename.trim().isEmpty()
                            ? "backup-toko.json"
                            : filename.replaceAll("[^A-Za-z0-9._-]", "_");
                    byte[] bytes = (json == null ? "{}" : json).getBytes(StandardCharsets.UTF_8);
                    if (Build.VERSION.SDK_INT >= 29) {
                        android.content.ContentValues values = new android.content.ContentValues();
                        values.put(android.provider.MediaStore.Downloads.DISPLAY_NAME, safeName);
                        values.put(android.provider.MediaStore.Downloads.MIME_TYPE, "application/json");
                        Uri uri = getContentResolver().insert(
                                android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                                values
                        );
                        if (uri == null) {
                            throw new IllegalStateException("MediaStore insert failed");
                        }
                        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                            if (out == null) {
                                throw new IllegalStateException("No output stream");
                            }
                            out.write(bytes);
                        }
                    } else {
                        File dir = getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS);
                        if (dir == null) {
                            dir = getFilesDir();
                        }
                        if (!dir.exists() && !dir.mkdirs()) {
                            throw new IllegalStateException("Cannot create download dir");
                        }
                        File file = new File(dir, safeName);
                        try (FileOutputStream out = new FileOutputStream(file)) {
                            out.write(bytes);
                        }
                    }
                    Toast.makeText(MainActivity.this, R.string.backup_saved, Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, R.string.backup_failed, Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void printReceipt() {
            runOnUiThread(MainActivity.this::printPage);
        }

        @JavascriptInterface
        public String getUiPrefs() {
            return AppPrefs.uiPrefsJson(MainActivity.this);
        }

        @JavascriptInterface
        public void saveUiPrefs(String json) {
            AppPrefs.saveUiPrefsJson(MainActivity.this, json);
            runOnUiThread(() -> applyNativeChrome(AppPrefs.uiSkin(MainActivity.this)));
        }

        @JavascriptInterface
        public void setChrome(String color, boolean darkSkin) {
            runOnUiThread(() -> applyNativeChrome(AppPrefs.uiSkin(MainActivity.this)));
        }
    }
}
