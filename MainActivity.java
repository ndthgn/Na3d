package com.na3d.pvemod.demo;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import org.json.JSONException;
import org.json.JSONObject;

public final class MainActivity extends Activity {
    private static final String PREFS = "pve_demo";
    private static final String CONFIG = "config_json";
    private WebView webView;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        webView = new WebView(this);
        webView.setBackgroundColor(0xFF0B1020);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(false);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new ConfigBridge(), "NativeConfig");
        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    private final class ConfigBridge {
        @JavascriptInterface public String load() {
            return getSharedPreferences(PREFS, MODE_PRIVATE)
                    .getString(CONFIG, "{\"godMode\":false,\"defense\":50,\"speed\":1.0}");
        }

        @JavascriptInterface public boolean save(String raw) {
            if (raw == null || raw.length() > 2048) return false;
            try {
                JSONObject input = new JSONObject(raw);
                boolean god = input.optBoolean("godMode", false);
                int defense = input.optInt("defense", -1);
                double speed = input.optDouble("speed", -1);
                if (defense < 0 || defense > 100 || !Double.isFinite(speed) || speed < 0.5 || speed > 3.0) return false;
                JSONObject clean = new JSONObject();
                clean.put("godMode", god);
                clean.put("defense", defense);
                clean.put("speed", speed);
                return getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                        .putString(CONFIG, clean.toString()).commit();
            } catch (JSONException ex) {
                return false;
            }
        }

        @JavascriptInterface public void notifySaved(boolean ok) {
            runOnUiThread(() -> Toast.makeText(MainActivity.this,
                    ok ? "Đã lưu cấu hình demo" : "Không thể lưu cấu hình",
                    Toast.LENGTH_SHORT).show());
        }
    }
}
