package com.mzk.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    WebView wv;
    ValueCallback<Uri[]> chooser;
    java.io.File camFile;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Notifs.ensure(this);
        wv = new WebView(this);
        WebSettings s = wv.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        wv.addJavascriptInterface(new Bridge(this), "Android");
        // بيحقن ai.js (سجل التطبيق + المساعد) بعد ما الصفحة تخلص تحميل. لو الملف مش موجود أو فشل مفيش أي تأثير.
        wv.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView v, String u) {
                super.onPageFinished(v, u);
                String js = readAsset("ai.js");
                if (js != null) {
                    try {
                        v.evaluateJavascript(js, null);
                    } catch (Exception e) {
                    }
                }
                String js2 = readAsset("habits.js");
                if (js2 != null) {
                    try {
                        v.evaluateJavascript(js2, null);
                    } catch (Exception e) {
                    }
                }
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                String sc = u == null ? null : u.getScheme();
                if ("http".equals(sc) || "https".equals(sc) || "mailto".equals(sc)) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, u));
                    } catch (Exception e) {
                    }
                    return true;
                }
                return false;
            }
        });
        wv.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView w, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (chooser != null) chooser.onReceiveValue(null);
                chooser = cb;
                camFile = null;
                if (p.isCaptureEnabled()) {
                    try {
                        java.io.File d = new java.io.File(getCacheDir(), "apk");
                        d.mkdirs();
                        camFile = new java.io.File(d, "cam.jpg");
                        camFile.delete();
                        Uri u = androidx.core.content.FileProvider.getUriForFile(MainActivity.this, getPackageName() + ".fp", camFile);
                        Intent c = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
                        c.putExtra(android.provider.MediaStore.EXTRA_OUTPUT, u);
                        c.setClipData(android.content.ClipData.newRawUri("", u));
                        c.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        startActivityForResult(c, 8);
                        return true;
                    } catch (Exception e) {
                        camFile = null;
                    }
                }
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                startActivityForResult(i, 7);
                return true;
            }
        });
        setContentView(wv);
        load();
        askPermissions();
    }

    String readAsset(String name) {
        try {
            java.io.InputStream in = getAssets().open(name);
            java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) o.write(buf, 0, n);
            in.close();
            return o.toString("UTF-8");
        } catch (Exception e) {
            return null;
        }
    }

    // بيحمّل الصفحة. لو التحديث المحمّل بوظ ومفتحش في 8 ثواني، بيرجع للنسخة الأصلية لوحده
    void load() {
        final String url = Util.pageUrl(this);
        final SharedPreferences p = getSharedPreferences("mzk", MODE_PRIVATE);
        if (!url.equals(Util.ASSET)) {
            p.edit().putBoolean("pending", true).apply();
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (p.getBoolean("pending", false)) {
                        p.edit().putBoolean("pending", false).apply();
                        Util.resetOverride(MainActivity.this);
                        wv.loadUrl(Util.ASSET);
                    }
                }
            }, 8000);
        }
        wv.loadUrl(url);
    }

    void reload() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                load();
            }
        });
    }

    void askPermissions() {
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 5);
        }
        SharedPreferences p = getSharedPreferences("mzk", MODE_PRIVATE);
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        if (!p.getBoolean("askedBatt", false) && !pm.isIgnoringBatteryOptimizations(getPackageName())) {
            p.edit().putBoolean("askedBatt", true).apply();
            try {
                Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                i.setData(Uri.parse("package:" + getPackageName()));
                startActivity(i);
            } catch (Exception e) {
            }
        }
    }

    void pickTone() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    Intent i = new Intent(RingtoneManager.ACTION_RINGTONE_PICKER);
                    i.putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM);
                    i.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true);
                    i.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false);
                    i.putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "اختار نغمة المنبه");
                    String s = getSharedPreferences("mzk", MODE_PRIVATE).getString("tone", "");
                    if (!s.isEmpty()) {
                        i.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(s));
                    }
                    startActivityForResult(i, 8);
                } catch (Exception e) {
                }
            }
        });
    }

    static String pendName = null;
    static String pendText = null;

    // بيفتح شاشة «حفظ كـ» بتاعة أندرويد: بتشتغل على كل الإصدارات من غير أي إذن
    void askSave(final String name, final String text) {
        pendName = name;
        pendText = text;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType("application/octet-stream");
                    i.putExtra(Intent.EXTRA_TITLE, name);
                    startActivityForResult(i, 9);
                } catch (Exception e) {
                    toastJs("ما قدرتش أفتح شاشة الحفظ");
                }
            }
        });
    }

    void toastJs(final String t) {
        wv.post(new Runnable() {
            @Override
            public void run() {
                wv.evaluateJavascript("try{toast(" + org.json.JSONObject.quote(t) + ")}catch(e){}", null);
            }
        });
    }

    static boolean fg = false;

    @Override
    protected void onResume() {
        super.onResume();
        fg = true;
    }

    @Override
    protected void onPause() {
        fg = false;
        super.onPause();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 8) {
            if (chooser != null) {
                Uri[] r = null;
                if (res == RESULT_OK && camFile != null && camFile.length() > 0)
                    r = new Uri[]{androidx.core.content.FileProvider.getUriForFile(this, getPackageName() + ".fp", camFile)};
                chooser.onReceiveValue(r);
                chooser = null;
            }
            return;
        }
        if (req == 9) {
            if (res == RESULT_OK && data != null && data.getData() != null && pendText != null) {
                try {
                    java.io.OutputStream o = getContentResolver().openOutputStream(data.getData());
                    o.write(pendText.getBytes("UTF-8"));
                    o.close();
                    toastJs("اتحفظت النسخة الاحتياطية ✓");
                } catch (Exception e) {
                    toastJs("فشل الحفظ: " + e.getMessage());
                }
            }
            pendText = null;
        }
        if (req == 7 && chooser != null) {
            Uri[] r = null;
            if (res == RESULT_OK && data != null && data.getData() != null) {
                r = new Uri[]{data.getData()};
            }
            chooser.onReceiveValue(r);
            chooser = null;
        }
        if (req == 8 && res == RESULT_OK && data != null) {
            Uri u = data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
            getSharedPreferences("mzk", MODE_PRIVATE).edit()
                    .putString("tone", u == null ? "" : u.toString()).apply();
            wv.post(new Runnable() {
                @Override
                public void run() {
                    wv.evaluateJavascript("try{toneSet()}catch(e){}", null);
                }
            });
        }
    }

    @Override
    public void onBackPressed() {
        if (wv != null && wv.canGoBack()) {
            wv.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
