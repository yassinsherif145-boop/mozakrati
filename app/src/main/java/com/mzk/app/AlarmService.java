package com.mzk.app;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import org.json.JSONObject;

public class AlarmService extends Service {
    static volatile boolean running = false;
    MediaPlayer mp;
    long quietUntil = 0;
    long grace = 0;
    long nextTry = 0;
    long endAt = 0;
    long hiddenSince = 0;
    String route = "#alarm";
    boolean silent = false;
    boolean hab = false;
    final Runnable habQuiet = new Runnable() {
        @Override
        public void run() {
            if (hab && running) {
                silent = true;
                stopSound();
            }
        }
    };

    boolean rsnSoundOn() {
        try {
            JSONObject o = new JSONObject(getSharedPreferences("mzk", Context.MODE_PRIVATE).getString("sched", "{}"));
            return o.optBoolean("rsnSnd", false);
        } catch (Exception e) {
            return false;
        }
    }
    final Handler h = new Handler(Looper.getMainLooper());

    // كل ثانيتين: لو الشاشة اتقفلت ترجّعها ويرن الصوت، ولو فترة الهدوء خلصت يرن تاني
    final Runnable loop = new Runnable() {
        @Override
        public void run() {
            if (!running) return;
            if (endAt > 0 && System.currentTimeMillis() > endAt) {
                Util.closeAlarmUi(AlarmService.this);
                Util.stopAlarm(AlarmService.this);
                return;
            }
            if (!AlarmActivity.visible) {
                long nw = System.currentTimeMillis();
                if (hiddenSince == 0) hiddenSince = nw;
                Util.openAlarm(AlarmService.this, route);
                if (nw - hiddenSince > 5000) OverlayUi.showReopen(AlarmService.this, route);
                if (!silent && mp == null && System.currentTimeMillis() > grace) startSound();
            } else if (hiddenSince != 0 && resetHidden()) {
                // الشاشة رجعت
            } else if (quietUntil > 0 && quietUntil != Long.MAX_VALUE
                    && System.currentTimeMillis() >= quietUntil && mp == null && !silent) {
                quietUntil = 0;
                startSound();
            }
            h.postDelayed(this, 2000);
        }
    };

    boolean resetHidden() {
        hiddenSince = 0;
        OverlayUi.hideReopen(this);
        return false;
    }

    // كل 800 ملي: يرفع الصوت لأقصى درجة لو حد نزّله
    final Runnable vol = new Runnable() {
        @Override
        public void run() {
            if (!running) return;
            if (mp != null) forceVolume();
            h.postDelayed(this, 800);
        }
    };

    @Override
    public IBinder onBind(Intent i) {
        return null;
    }

    @Override
    public int onStartCommand(Intent i, int flags, int startId) {
        String a = (i == null) ? null : i.getAction();
        if ("SILENCE".equals(a)) {
            if (!running) {
                stopSelf();
                return START_NOT_STICKY;
            }
            int sec = i.getIntExtra("sec", 0);
            quietUntil = sec > 0 ? System.currentTimeMillis() + sec * 1000L : Long.MAX_VALUE;
            stopSound();
            return START_NOT_STICKY;
        }
        Notifs.ensure(this);
        String mode = (i == null) ? null : i.getStringExtra("mode");
        boolean weekly = "weekly".equals(mode);
        boolean reason = "reason".equals(mode) || weekly;
        boolean daily = "daily".equals(mode);
        boolean tend = "tend".equals(mode);
        h.removeCallbacks(habQuiet);
        hab = "hab".equals(mode);
        boolean rsnSnd = "reason".equals(mode) && rsnSoundOn();
        route = hab ? "#hab" : tend ? "#tend" : (daily ? "#daily" : (weekly ? "#wk" : (reason ? "#pend" : "#alarm")));
        silent = "reason".equals(mode) && !rsnSnd;
        Intent ai = new Intent(this, AlarmActivity.class);
        ai.putExtra("route", route);
        ai.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pi = PendingIntent.getActivity(this, 77, ai,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification n = new Notification.Builder(this, Notifs.ALARM)
                .setSmallIcon(R.drawable.ic_stat)
                .setContentTitle(hab ? "عاداتي" : tend ? "الوقت خلص" : daily ? "الحاجات اليومية" : (weekly ? "السجل الأسبوعي" : (reason ? "اكتب الأسباب" : "وقت المذاكرة")))
                .setContentText(hab ? "عملت إيه آخر فترة؟ افتح واكتب" : tend ? "الوقت التقديري خلص" : daily ? "افتح وشوف حاجات النهاردة" : (weekly ? "افتح واكتب السجل الأسبوعي" : (reason ? "افتح واكتب الأسباب" : "افتح وابدأ")))
                .setCategory(Notification.CATEGORY_ALARM)
                .setOngoing(true)
                .setFullScreenIntent(pi, true)
                .setContentIntent(pi)
                .build();
        startForeground(55, n);
        running = true;
        quietUntil = 0;
        grace = 0;
        nextTry = 0;
        hiddenSince = 0;
        endAt = hab ? System.currentTimeMillis() + 20 * 60 * 1000L : reason ? System.currentTimeMillis() + 10 * 60 * 1000L : ((daily || tend) ? System.currentTimeMillis() + 30 * 60 * 1000L : 0);
        if (reason && !rsnSnd) {
            // هادي في الأول عشان لو مفيش حاجة تتكتب، وبيرن لو سبت الشاشة
            grace = System.currentTimeMillis() + 8000;
            quietUntil = System.currentTimeMillis() + 25000;
        } else {
            startSound();
            if (hab) h.postDelayed(habQuiet, 8000);
        }
        h.removeCallbacks(loop);
        h.removeCallbacks(vol);
        h.post(loop);
        h.post(vol);
        return START_NOT_STICKY;
    }

    void forceVolume() {
        try {
            AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            try {
                am.adjustStreamVolume(AudioManager.STREAM_ALARM, AudioManager.ADJUST_UNMUTE, 0);
            } catch (Exception e) {
            }
            int max = am.getStreamMaxVolume(AudioManager.STREAM_ALARM);
            if (am.getStreamVolume(AudioManager.STREAM_ALARM) < max) {
                am.setStreamVolume(AudioManager.STREAM_ALARM, max, 0);
            }
        } catch (Exception e) {
        }
    }

    boolean play(Uri uri) {
        if (uri == null) return false;
        try {
            mp = new MediaPlayer();
            mp.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                @Override
                public boolean onError(MediaPlayer m, int what, int extra) {
                    try {
                        m.release();
                    } catch (Exception e) {
                    }
                    if (mp == m) mp = null;
                    return true;
                }
            });
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build());
            mp.setDataSource(this, uri);
            mp.setLooping(true);
            mp.setVolume(1f, 1f);
            mp.prepare();
            mp.start();
            return true;
        } catch (Exception e) {
            try {
                if (mp != null) mp.release();
            } catch (Exception x) {
            }
            mp = null;
            return false;
        }
    }

    void startSound() {
        if (System.currentTimeMillis() < nextTry) return;
        stopSound();
        forceVolume();
        String saved = getSharedPreferences("mzk", Context.MODE_PRIVATE).getString("tone", "");
        Uri[] cands = new Uri[]{
                saved.isEmpty() ? null : Uri.parse(saved),
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE),
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        };
        for (Uri u : cands) {
            if (play(u)) return;
        }
        nextTry = System.currentTimeMillis() + 20000;
    }

    void stopSound() {
        if (mp != null) {
            try {
                mp.stop();
            } catch (Exception e) {
            }
            mp.release();
            mp = null;
        }
    }

    @Override
    public void onDestroy() {
        running = false;
        OverlayUi.hideReopen(this);
        h.removeCallbacks(loop);
        h.removeCallbacks(vol);
        stopSound();
        stopForeground(true);
        super.onDestroy();
    }
}