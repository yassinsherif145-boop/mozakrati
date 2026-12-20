package com.mzk.app;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.webkit.JavascriptInterface;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.util.Base64;
import java.io.ByteArrayOutputStream;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.provider.Settings;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.io.File;
import java.io.FileOutputStream;

public class Bridge {
    final Context c;

    // ===== مايك: تعرف على الكلام على الجهاز نفسه (لحظي، من غير Gemini) =====
    android.speech.SpeechRecognizer sr;
    boolean sttOn = false;
    String sttLang = "";
    final android.os.Handler mh = new android.os.Handler(android.os.Looper.getMainLooper());
    final Runnable sttGo = new Runnable() {
        @Override
        public void run() {
            sttBegin();
        }
    };

    void sttJs(final String js) {
        if (c instanceof MainActivity) {
            final android.webkit.WebView w = ((MainActivity) c).wv;
            if (w != null) {
                w.post(new Runnable() {
                    @Override
                    public void run() {
                        w.evaluateJavascript(js, null);
                    }
                });
            }
        }
    }

    @JavascriptInterface
    public boolean sttStart(String lang) {
        String perm = android.Manifest.permission.RECORD_AUDIO;
        if (c.checkSelfPermission(perm) != PackageManager.PERMISSION_GRANTED) {
            if (c instanceof android.app.Activity) ((android.app.Activity) c).requestPermissions(new String[]{perm}, 33);
            return false;
        }
        sttLang = lang == null ? "" : lang;
        sttOn = true;
        mh.post(sttGo);
        return true;
    }

    @JavascriptInterface
    public void sttStop() {
        sttOn = false;
        mh.post(new Runnable() {
            @Override
            public void run() {
                try {
                    if (sr != null) sr.stopListening();
                } catch (Exception e) {
                }
            }
        });
        mh.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!sttOn) sttKill();
            }
        }, 2500);
    }

    void sttKill() {
        try {
            if (sr != null) {
                sr.cancel();
                sr.destroy();
            }
        } catch (Exception e) {
        }
        sr = null;
    }

    String sttFirst(Bundle b) {
        java.util.ArrayList<String> l = b == null ? null : b.getStringArrayList(android.speech.SpeechRecognizer.RESULTS_RECOGNITION);
        return (l != null && !l.isEmpty()) ? l.get(0) : null;
    }

    void sttBegin() {
        if (!sttOn) return;
        try {
            if (!android.speech.SpeechRecognizer.isRecognitionAvailable(c)) {
                sttOn = false;
                sttJs("window.__stt&&__stt('E','nosvc')");
                return;
            }
            if (sr == null) {
                sr = android.speech.SpeechRecognizer.createSpeechRecognizer(c);
                sr.setRecognitionListener(new android.speech.RecognitionListener() {
                    @Override
                    public void onReadyForSpeech(Bundle p) {
                    }

                    @Override
                    public void onBeginningOfSpeech() {
                    }

                    @Override
                    public void onRmsChanged(float v) {
                    }

                    @Override
                    public void onBufferReceived(byte[] b) {
                    }

                    @Override
                    public void onEndOfSpeech() {
                    }

                    @Override
                    public void onEvent(int t, Bundle b) {
                    }

                    @Override
                    public void onPartialResults(Bundle b) {
                        String t = sttFirst(b);
                        if (t != null && sttOn) sttJs("window.__stt&&__stt('P'," + JSONObject.quote(t) + ")");
                    }

                    @Override
                    public void onResults(Bundle b) {
                        String t = sttFirst(b);
                        if (t != null) sttJs("window.__stt&&__stt('F'," + JSONObject.quote(t) + ")");
                        if (sttOn) mh.postDelayed(sttGo, 120);
                        else sttKill();
                    }

                    @Override
                    public void onError(int e) {
                        if (!sttOn) {
                            sttKill();
                            return;
                        }
                        if (e == 7 || e == 6) {
                            mh.postDelayed(sttGo, 200);
                            return;
                        }
                        if (e == 8) {
                            sttKill();
                            mh.postDelayed(sttGo, 500);
                            return;
                        }
                        sttOn = false;
                        sttKill();
                        sttJs("window.__stt&&__stt('E'," + e + ")");
                    }
                });
            }
            Intent i = new Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(android.speech.RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
            i.putExtra(android.speech.RecognizerIntent.EXTRA_MAX_RESULTS, 1);
            i.putExtra(android.speech.RecognizerIntent.EXTRA_CALLING_PACKAGE, c.getPackageName());
            i.putExtra("android.speech.extra.SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS", 2500L);
            i.putExtra("android.speech.extra.SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS", 2000L);
            if (!sttLang.isEmpty()) {
                i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE, sttLang);
            } else if (Build.VERSION.SDK_INT >= 33) {
                java.util.ArrayList<String> al = new java.util.ArrayList<String>();
                al.add("ar-EG");
                al.add("it-IT");
                al.add("en-US");
                i.putExtra("android.speech.extra.ENABLE_LANGUAGE_DETECTION", true);
                i.putExtra("android.speech.extra.LANGUAGE_DETECTION_ALLOWED_LANGUAGES", al);
            }
            sr.startListening(i);
        } catch (Exception e) {
            sttOn = false;
            sttJs("window.__stt&&__stt('E','x')");
        }
    }

    android.media.MediaRecorder rec;

    @android.webkit.JavascriptInterface
    public boolean recStart() {
        try {
            String perm = android.Manifest.permission.RECORD_AUDIO;
            if (c.checkSelfPermission(perm) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                if (c instanceof android.app.Activity) ((android.app.Activity) c).requestPermissions(new String[]{perm}, 33);
                return false;
            }
            if (rec != null) rec.release();
            rec = new android.media.MediaRecorder();
            rec.setAudioSource(android.media.MediaRecorder.AudioSource.MIC);
            rec.setOutputFormat(android.media.MediaRecorder.OutputFormat.AAC_ADTS);
            rec.setAudioEncoder(android.media.MediaRecorder.AudioEncoder.AAC);
            rec.setAudioSamplingRate(16000);
            rec.setAudioEncodingBitRate(48000);
            rec.setMaxDuration(120000);
            rec.setOutputFile(new java.io.File(c.getCacheDir(), "mic.aac").getAbsolutePath());
            rec.prepare();
            rec.start();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @android.webkit.JavascriptInterface
    public String recStop() {
        try {
            try { rec.stop(); } catch (Exception ignored) { }
            rec.release();
            rec = null;
            java.io.File f = new java.io.File(c.getCacheDir(), "mic.aac");
            byte[] d = java.nio.file.Files.readAllBytes(f.toPath());
            f.delete();
            return android.util.Base64.encodeToString(d, android.util.Base64.NO_WRAP);
        } catch (Exception e) {
            return "";
        }
    }

    @android.webkit.JavascriptInterface
    public String nativeLog() {
        try {
            return EvLog.read(c, 120);
        } catch (Throwable e) {
            return "";
        }
    }

    @android.webkit.JavascriptInterface
    public void nativeLogClear() {
        try {
            EvLog.clear(c);
        } catch (Throwable e) {
        }
    }

    @android.webkit.JavascriptInterface
    public boolean battOk() {
        try {
            return ((android.os.PowerManager) c.getSystemService(Context.POWER_SERVICE)).isIgnoringBatteryOptimizations(c.getPackageName());
        } catch (Throwable e) {
            return true;
        }
    }

    @android.webkit.JavascriptInterface
    public void askBatt() {
        try {
            android.content.Intent i = new android.content.Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            i.setData(android.net.Uri.parse("package:" + c.getPackageName()));
            i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            c.startActivity(i);
        } catch (Throwable e) {
        }
    }

    @android.webkit.JavascriptInterface
    public void openProtected() {
        String[][] t = {
                {"com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity"},
                {"com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"}
        };
        for (int k = 0; k < t.length; k++) {
            try {
                android.content.Intent i = new android.content.Intent();
                i.setClassName(t[k][0], t[k][1]);
                i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
                c.startActivity(i);
                return;
            } catch (Throwable e) {
            }
        }
        try {
            android.content.Intent i = new android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            i.setData(android.net.Uri.parse("package:" + c.getPackageName()));
            i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            c.startActivity(i);
        } catch (Throwable e) {
        }
    }

    Bridge(Context c) {
        this.c = c;
    }

    @JavascriptInterface
    public void onAlarm(String ev, int v) {
        if ("started".equals(ev) || "reasoned".equals(ev)) {
            Util.stopAlarm(c);
            Util.closeAlarmUi(c);
        } else if ("snooze".equals(ev)) {
            Util.stopAlarm(c);
            Sched.snooze(c, v);
            Util.closeAlarmUi(c);
        } else if ("reason".equals(ev)) {
            Util.silence(c, 0);
        } else if ("silence".equals(ev)) {
            Util.silence(c, v);
        } else if ("closeui".equals(ev)) {
            Util.closeAlarmUi(c);
        } else if ("openmain".equals(ev)) {
            Util.openMain(c);
        } else if ("ready".equals(ev)) {
            AlarmActivity.ready = true;
        }
    }

    @JavascriptInterface
    public void setTasks(String json) {
        Notifs.show(c, json);
    }

    @JavascriptInterface
    public void setSchedule(String json) {
        Sched.save(c, json);
        Sched.arm(c);
    }

    @JavascriptInterface
    public void testRing(int min) {
        Sched.snooze(c, min);
    }

    @JavascriptInterface
    public boolean saveUpdate(String html, int ver) {
        return Util.saveOverride(c, html);
    }

    @JavascriptInterface
    public boolean rollbackUpdate() {
        return Util.rollbackOverride(c);
    }

    @JavascriptInterface
    public void resetUpdate() {
        Util.resetOverride(c);
    }

    @JavascriptInterface
    public void pageOk() {
        c.getSharedPreferences("mzk", Context.MODE_PRIVATE).edit().putBoolean("pending", false).apply();
    }

    @JavascriptInterface
    public void reloadPage() {
        if (c instanceof MainActivity) {
            ((MainActivity) c).reload();
        }
    }

    @JavascriptInterface
    public void saveState(String json) {
        try {
            c.getSharedPreferences("mzk", Context.MODE_PRIVATE).edit().putString("state", json).apply();
        } catch (Exception e) {
        }
    }

    @JavascriptInterface
    public String loadState() {
        try {
            return c.getSharedPreferences("mzk", Context.MODE_PRIVATE).getString("state", "");
        } catch (Exception e) {
            return "";
        }
    }

    @JavascriptInterface
    public void pickTone() {
        if (c instanceof MainActivity) {
            ((MainActivity) c).pickTone();
        }
    }

    @JavascriptInterface
    public String toneName() {
        try {
            String s = c.getSharedPreferences("mzk", Context.MODE_PRIVATE).getString("tone", "");
            if (s.isEmpty()) return "الافتراضية";
            Ringtone r = RingtoneManager.getRingtone(c, Uri.parse(s));
            if (r != null) return r.getTitle(c);
        } catch (Exception e) {
        }
        return "مخصصة";
    }

    @JavascriptInterface
    public String saveText(String name, String text) {
        try {
            if (c instanceof MainActivity) {
                ((MainActivity) c).askSave(name, text);
                return "ASK";
            }
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                android.content.ContentValues v = new android.content.ContentValues();
                v.put(android.provider.MediaStore.Downloads.DISPLAY_NAME, name);
                v.put(android.provider.MediaStore.Downloads.MIME_TYPE, "application/json");
                v.put(android.provider.MediaStore.Downloads.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS);
                Uri u = c.getContentResolver().insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                if (u != null) {
                    java.io.OutputStream o = c.getContentResolver().openOutputStream(u);
                    o.write(text.getBytes("UTF-8"));
                    o.close();
                    return "Downloads/" + name;
                }
            }
            File d = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS);
            if (d == null || (!d.exists() && !d.mkdirs()) || !d.canWrite()) d = c.getExternalFilesDir(null);
            File f = new File(d, name);
            FileOutputStream o = new FileOutputStream(f);
            o.write(text.getBytes("UTF-8"));
            o.close();
            return f.getAbsolutePath();
        } catch (Exception e) {
            return "فشل: " + e.getMessage();
        }
    }

    @JavascriptInterface
    public void speak(String t) {
        Speak.say(c, t);
    }

    @JavascriptInterface
    public void setTimer(String json) {
        Notifs.timer(c, json);
    }

    @JavascriptInterface
    public String watchStatus() {
        try {
            return "{\"usage\":" + AppWatch.hasUsage(c) + ",\"overlay\":" + Settings.canDrawOverlays(c) + "}";
        } catch (Exception e) {
            return "{}";
        }
    }

    @JavascriptInterface
    public void testPrompt() {
        try {
            if (!OverlayUi.can(c)) {
                openOverlaySettings();
                return;
            }
            final Context cc = c.getApplicationContext();
            OverlayUi.H.post(new Runnable() {
                @Override
                public void run() {
                    OverlayUi.showCheck(cc, "__test", "يوتيوب (تجربة)", 0);
                }
            });
        } catch (Exception e) {
        }
    }

    @JavascriptInterface
    public void openUsageSettings() {
        try {
            Intent i = new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            c.startActivity(i);
        } catch (Exception e) {
        }
    }

    @JavascriptInterface
    public void openOverlaySettings() {
        try {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + c.getPackageName()));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            c.startActivity(i);
        } catch (Exception e) {
        }
    }

    @JavascriptInterface
    public void apkCheck() {
        Updater.check(c);
    }

    @JavascriptInterface
    public String apkStatus() {
        return Updater.json();
    }

    @JavascriptInterface
    public void apkInstall() {
        Updater.install(c);
    }

    @JavascriptInterface
    public void openDndSettings() {
        try {
            Intent i = new Intent("android.settings.NOTIFICATION_POLICY_ACCESS_SETTINGS");
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            c.startActivity(i);
        } catch (Exception e) {
        }
    }

    @JavascriptInterface
    public boolean dndOk() {
        try {
            android.app.NotificationManager nm = (android.app.NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            return nm.isNotificationPolicyAccessGranted();
        } catch (Exception e) {
            return false;
        }
    }

    @JavascriptInterface
    public String appsList() {
        try {
            PackageManager pm = c.getPackageManager();
            Intent q = new Intent(Intent.ACTION_MAIN);
            q.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> l = pm.queryIntentActivities(q, 0);
            JSONArray a = new JSONArray();
            Set<String> seen = new HashSet<String>();
            for (ResolveInfo r : l) {
                String p = r.activityInfo.packageName;
                if (p.equals(c.getPackageName()) || seen.contains(p)) continue;
                seen.add(p);
                JSONObject o = new JSONObject();
                o.put("p", p);
                o.put("n", r.loadLabel(pm).toString());
                a.put(o);
            }
            return a.toString();
        } catch (Exception e) {
            return "[]";
        }
    }

    @JavascriptInterface
    public void setTracked(String json) {
        try {
            JSONObject o = new JSONObject(json);
            JSONArray a = o.optJSONArray("a");
            StringBuilder sb = new StringBuilder();
            if (a != null) {
                for (int k = 0; k < a.length(); k++) {
                    if (sb.length() > 0) sb.append(",");
                    sb.append(a.optString(k));
                }
            }
            int w = o.optInt("w", 30);
            SharedPreferences s = c.getSharedPreferences("watch", Context.MODE_PRIVATE);
            boolean changed = !sb.toString().equals(s.getString("tracked", "")) || w != s.getInt("wait", 30);
            s.edit().putInt("goal_min", o.optInt("g", 0)).putString("tracked", sb.toString()).putInt("wait", w).putBoolean("ch", o.optBoolean("ch", true)).putInt("chn", o.optInt("chn", 1)).putString("ct", o.optString("ct", "copy")).putString("sn", o.optString("sn", "")).apply();
            if (changed || (!AppWatch.running && sb.length() > 0)) {
                AppWatch.ensure(c);
            }
        } catch (Exception e) {
        }
    }

    @JavascriptInterface
    public String apkVer() {
        try {
            android.content.pm.PackageInfo pi = c.getPackageManager().getPackageInfo(c.getPackageName(), 0);
            return "v79-java/" + pi.versionName + "/" + (Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : pi.versionCode);
        } catch (Exception e) {
            return "v79-java";
        }
    }

    @JavascriptInterface
    public String watchLog() {
        try {
            return c.getSharedPreferences("watch", Context.MODE_PRIVATE).getString("wlog", "");
        } catch (Exception e) {
            return "";
        }
    }

    @JavascriptInterface
    public void ring(boolean on) {
        try {
            if (on) OverlayUi.startRing(c);
            else OverlayUi.stopRing();
        } catch (Exception e) {
        }
    }

    @JavascriptInterface
    public String appIcons(String json) {
        try {
            JSONArray a = new JSONArray(json);
            PackageManager pm = c.getPackageManager();
            JSONObject out = new JSONObject();
            for (int k = 0; k < a.length(); k++) {
                String p = a.optString(k);
                try {
                    Drawable d = pm.getApplicationIcon(p);
                    Bitmap bm = Bitmap.createBitmap(72, 72, Bitmap.Config.ARGB_8888);
                    Canvas cv = new Canvas(bm);
                    d.setBounds(0, 0, 72, 72);
                    d.draw(cv);
                    ByteArrayOutputStream bo = new ByteArrayOutputStream();
                    bm.compress(Bitmap.CompressFormat.PNG, 100, bo);
                    out.put(p, "data:image/png;base64," + Base64.encodeToString(bo.toByteArray(), Base64.NO_WRAP));
                } catch (Exception e) {
                }
            }
            return out.toString();
        } catch (Exception e) {
            return "{}";
        }
    }

    @JavascriptInterface
    public String takePz() {
        try {
            SharedPreferences s = c.getSharedPreferences("mzk", Context.MODE_PRIVATE);
            String v = s.getString("pzq", "");
            if (!v.isEmpty()) s.edit().remove("pzq").apply();
            return v;
        } catch (Exception e) {
            return "";
        }
    }

    @JavascriptInterface
    public String usageData() {
        try {
            UsageCalc.refresh(c);
            EvLog.add(c, "USAGE", "read usageChars=" + c.getSharedPreferences("watch", Context.MODE_PRIVATE).getString("usage", "{}").length());
            SharedPreferences s = c.getSharedPreferences("watch", Context.MODE_PRIVATE);
            return "{\"u\":" + s.getString("usage", "{}") + ",\"h\":" + s.getString("hours", "{}")
                    + ",\"n\":" + s.getString("names", "{}") + ",\"c\":" + s.getString("commits", "[]") + "}";
        } catch (Exception e) {
            return "{}";
        }
    }
}
