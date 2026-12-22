package com.mzk.app;

import android.app.AppOpsManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.service.notification.StatusBarNotification;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

// بيراقب التطبيق اللي شغال دلوقتي وبيفتح نافذة السؤال لما تدخل تطبيق مختار. حساب الوقت نفسه في UsageCalc
public class AppWatch extends Service {
    static volatile boolean running = false;
    // بيتحدّث فوراً لما تدوس «افتح» عشان السؤال ما يرجعش قبل ما الخدمة تسجّل التخصيص
    static final java.util.concurrent.ConcurrentHashMap<String, Long> NU = new java.util.concurrent.ConcurrentHashMap<String, Long>();
    static volatile long guardUntil = 0;
    final Handler h = new Handler(Looper.getMainLooper());
    UsageStatsManager usm;
    long lastEv = 0;
    long lastPrompt = 0;
    long lastRefresh = 0;
    String cur = "";
    int wait = 30;
    int away = 0;
    Set<String> tracked = new HashSet<String>();
    Map<String, Long> until = new HashMap<String, Long>();
    Set<String> fresh = new HashSet<String>();
    // الوقت المسموح المتبقي (بالملي) لكل تطبيق: بينقص بس وانت جوه التطبيق والشاشة شغالة
    static final java.util.concurrent.ConcurrentHashMap<String, Long> left = new java.util.concurrent.ConcurrentHashMap<String, Long>();
    long lastStep = 0;
    String lastCur = "";
    long lastSaveLeft = 0;

    // سجل تشخيص بسيط (آخر ~60 سطر) عشان نعرف ليه السؤال رجع
    static synchronized void log(Context c, String m) {
        try {
            SharedPreferences s = c.getSharedPreferences("watch", Context.MODE_PRIVATE);
            String old = s.getString("wlog", "");
            String line = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date()) + " " + m + "\n";
            String all = old + line;
            if (all.length() > 7000) all = all.substring(all.length() - 6000);
            s.edit().putString("wlog", all).apply();
        } catch (Exception e) {
        }
    }

    void saveLeft() {
        try {
            JSONObject o = new JSONObject();
            for (Map.Entry<String, Long> e : left.entrySet()) {
                if (e.getValue().longValue() > 0) o.put(e.getKey(), e.getValue().longValue());
            }
            sp().edit().putString("left", o.toString()).putString("leftDay", dayKey(System.currentTimeMillis())).apply();
        } catch (Exception e) {
        }
    }
    Map<String, Long> lastCommit = new HashMap<String, Long>();

    SharedPreferences sp() {
        return getSharedPreferences("watch", Context.MODE_PRIVATE);
    }

    static boolean hasUsage(Context c) {
        try {
            AppOpsManager ao = (AppOpsManager) c.getSystemService(Context.APP_OPS_SERVICE);
            int m = ao.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), c.getPackageName());
            return m == AppOpsManager.MODE_ALLOWED;
        } catch (Exception e) {
            return false;
        }
    }

    static long todayUsedMs(Context c) {
        long sum = 0L;
        try {
            UsageCalc.refresh(c);
            JSONObject u = new JSONObject(c.getSharedPreferences("watch", Context.MODE_PRIVATE).getString("usage", "{}"));
            JSONObject o = u.optJSONObject(dayKey(System.currentTimeMillis()));
            if (o != null) {
                java.util.Iterator<String> it = o.keys();
                while (it.hasNext()) sum += o.optLong(it.next());
            }
        } catch (Exception e) {
        }
        return sum;
    }

    static String dayKey(long t) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(t));
    }

    // يشغّل الخدمة لو فيه تطبيقات مختارة والإذن موجود، وغير كده يوقفها
    static void ensure(Context c) {
        try {
            SharedPreferences s = c.getSharedPreferences("watch", Context.MODE_PRIVATE);
            boolean any = !s.getString("tracked", "").isEmpty();
            if (any && hasUsage(c)) {
                Intent i = new Intent(c, AppWatch.class);
                i.setAction("CFG");
                if (Build.VERSION.SDK_INT >= 26) {
                    c.startForegroundService(i);
                } else {
                    c.startService(i);
                }
            } else {
                c.stopService(new Intent(c, AppWatch.class));
            }
        } catch (Exception e) {
        }
    }

    @Override
    public IBinder onBind(Intent i) {
        return null;
    }

    // الخدمة محتاجة إشعار (قاعدة أندرويد). بنستخدم نفس إشعار المهام (رقم 1000) بدل إشعار «المراقبة» المنفصل
    void startFg() {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            Notifs.ensure(this);
            Notification n = null;
            boolean hadActive = false;
            try {
                for (StatusBarNotification sbn : nm.getActiveNotifications()) {
                    if (sbn.getId() == 1000) {
                        n = sbn.getNotification();
                        hadActive = true;
                    }
                    else if (sbn.getId() == 1001 && n == null) n = sbn.getNotification();
                }
            } catch (Exception e) {
            }
            if (n == null) n = Notifs.idleNote(this, "مفيش مهام دلوقتي");
            startForeground(1000, n);
            if (!hadActive) {
                try {
                    String lt = getSharedPreferences("mzk", Context.MODE_PRIVATE).getString("lastTasks", "");
                    if (!lt.isEmpty()) Notifs.show(this, lt);
                } catch (Exception e) {
                }
            }
            if (getSharedPreferences("mzk", Context.MODE_PRIVATE).getBoolean("tmrOn", false)) nm.cancel(1001);
            try {
                nm.cancel(56);
            } catch (Exception e) {
            }
        } catch (Exception e) {
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            android.app.ActivityManager.MemoryInfo mi = new android.app.ActivityManager.MemoryInfo();
            ((android.app.ActivityManager) getSystemService(Context.ACTIVITY_SERVICE)).getMemoryInfo(mi);
            boolean clean = getSharedPreferences("watch", Context.MODE_PRIVATE).getBoolean("cleanStop", true);
            log(this, "service onCreate pid=" + android.os.Process.myPid() + " freeMB=" + (mi.availMem / 1048576L) + " low=" + mi.lowMemory + (clean ? "" : " PREV PROCESS WAS KILLED (no onDestroy)"));
            getSharedPreferences("watch", Context.MODE_PRIVATE).edit().putBoolean("cleanStop", false).apply();
        } catch (Exception e) {
        }
        try {
            final Thread.UncaughtExceptionHandler old = Thread.getDefaultUncaughtExceptionHandler();
            final Context cx = getApplicationContext();
            Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
                @Override
                public void uncaughtException(Thread t, Throwable e) {
                    try {
                        StackTraceElement[] st = e.getStackTrace();
                        log(cx, "CRASH " + e + " at " + (st.length > 0 ? st[0] : "?") + (st.length > 1 ? " / " + st[1] : ""));
                    } catch (Throwable x) {
                    }
                    if (old != null) old.uncaughtException(t, e);
                }
            });
        } catch (Exception e) {
        }
    }

    @Override
    public void onTrimMemory(int level) {
        log(this, "trimMemory " + level);
        super.onTrimMemory(level);
    }

    @Override
    public int onStartCommand(Intent i, int flags, int startId) {
        log(this, "service cmd=" + (i == null ? "null" : i.getAction()) + " running=" + running);
        startFg();
        if (!running) {
            running = true;
            load();
            lastEv = System.currentTimeMillis() - 600000L;
            h.post(tick);
        }
        String a = (i == null) ? null : i.getAction();
        if ("CFG".equals(a)) {
            readCfg();
        } else if ("COMMIT".equals(a)) {
            addCommit(i.getStringExtra("p"), i.getStringExtra("n"), i.getStringExtra("w"), i.getLongExtra("u", 0L));
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        running = false;
        log(this, "service onDestroy");
        try {
            getSharedPreferences("watch", Context.MODE_PRIVATE).edit().putBoolean("cleanStop", true).apply();
        } catch (Exception e) {
        }
        h.removeCallbacks(tick);
        try {
            stopForeground(Service.STOP_FOREGROUND_DETACH);
        } catch (Exception e) {
        }
        super.onDestroy();
    }

    void readCfg() {
        tracked.clear();
        String a = sp().getString("tracked", "");
        for (String s : a.split(",")) {
            if (!s.isEmpty()) tracked.add(s);
        }
        wait = sp().getInt("wait", 30);
    }

    void load() {
        until.clear();
        lastCommit.clear();
        try {
            JSONArray commits = new JSONArray(sp().getString("commits", "[]"));
            for (int k = 0; k < commits.length(); k++) {
                JSONObject c = commits.optJSONObject(k);
                if (c == null) continue;
                String p = c.optString("p");
                until.put(p, Long.valueOf(c.optLong("u")));
                left.put(p, Long.valueOf(Math.max(0L, c.optLong("u") - System.currentTimeMillis())));
                lastCommit.put(p, Long.valueOf(c.optLong("id")));
            }
        } catch (Exception e) {
        }
        try {
            JSONObject lo = new JSONObject(dayKey(System.currentTimeMillis()).equals(sp().getString("leftDay", "")) ? sp().getString("left", "{}") : "{}");
            java.util.Iterator<String> it = lo.keys();
            while (it.hasNext()) {
                String k = it.next();
                left.put(k, Long.valueOf(lo.optLong(k)));
            }
        } catch (Exception e) {
        }
        readCfg();
    }

    final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!running) return;
            try {
                step();
            } catch (Exception e) {
            }
            h.postDelayed(this, OverlayUi.checkShown ? 500 : 2000);
        }
    };

    void step() throws Exception {
        long now = System.currentTimeMillis();
        if (tracked.isEmpty() || !hasUsage(this)) return;
        if (usm == null) usm = (UsageStatsManager) getSystemService(Context.USAGE_STATS_SERVICE);
        UsageEvents ue = usm.queryEvents(lastEv, now);
        UsageEvents.Event e = new UsageEvents.Event();
        while (ue.hasNextEvent()) {
            ue.getNextEvent(e);
            int t = e.getEventType();
            String p = e.getPackageName();
            if (t == 1) {
                cur = p;
            } else if (t == 2) {
                if (p.equals(cur)) cur = "";
            } else if (t == 16) {
                cur = "";
            }
        }
        lastEv = now - 3000L;
        if (now - lastRefresh > 1800000L) {
            lastRefresh = now;
            new Thread(new Runnable() {
                @Override
                public void run() {
                    UsageCalc.refresh(AppWatch.this);
                }
            }).start();
        }
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        boolean on = pm.isInteractive();
        // لو خرجت من التطبيق (أو قفلت الشاشة) وشاشة السؤال لسه ظاهرة: تتقفل لوحدها
        String cp = OverlayUi.checkPkg;
        if (OverlayUi.checkShown && cp != null && !"__test".equals(cp)) {
            // بنعتبره «خرج» بس لو الشاشة اتقفلت أو دخل تطبيق تاني فعلاً لمدة ~3 ثواني (مش مجرد حدث وقتي من الكيبورد/النافذة)
            boolean imeNow = on && cur.length() > 0 && isIme(cur); /*away-fix*/
            boolean awayNow = !on || cur.length() == 0 || (!cp.equals(cur) && !imeNow);
            int needAway = !on ? 1 : (cur.length() == 0 ? 10 : (cur.equals(homePkg()) ? 1 : 3));
            if (imeNow) {
            } else if (awayNow) {
                away++;
                if (away >= needAway) {
                    away = 0;
                    fresh.add(cp);
                    log(this, "DISMISS away pkg=" + cp + " cur=" + cur + " screenOn=" + on);
                    OverlayUi.dismissCheck(this);
                }
            } else {
                away = 0;
            }
        } else {
            away = 0;
        }
        String dk = dayKey(now);
        if (!dk.equals(sp().getString("rollDay", ""))) {
            left.clear();
            sp().edit().putString("rollDay", dk).apply();
            saveLeft();
            log(this, "NEW DAY reset left");
        }
        long dt = lastStep == 0 ? 0 : Math.min(now - lastStep, 5000L);
        lastStep = now;
        if (!cur.equals(lastCur)) {
            lastCur = cur;
            log(this, "app=" + (cur.isEmpty() ? "-" : cur) + " tracked=" + tracked.contains(cur));
        }
        if (!on || !tracked.contains(cur)) return;
        Long lf = left.get(cur);
        long rem = lf == null ? 0L : lf.longValue();
        if (rem > 0 && !OverlayUi.checkShown) {
            rem = Math.max(0L, rem - dt);
            left.put(cur, Long.valueOf(rem));
            if (now - lastSaveLeft > 5000L) {
                lastSaveLeft = now;
                saveLeft();
            }
        }
        if (rem <= 0 && !OverlayUi.checkShown && now - lastPrompt > 4000L && now > guardUntil) {
            lastPrompt = now;
            prompt(cur, now);
        }
    }

    String homePkg() {
        try {
            Intent hi = new Intent(Intent.ACTION_MAIN);
            hi.addCategory(Intent.CATEGORY_HOME);
            android.content.pm.ResolveInfo ri = getPackageManager().resolveActivity(hi, PackageManager.MATCH_DEFAULT_ONLY);
            return (ri != null && ri.activityInfo != null) ? ri.activityInfo.packageName : "x";
        } catch (Exception e) {
            return "x";
        }
    }

    boolean isIme(String p) {
        try {
            android.view.inputmethod.InputMethodManager m = (android.view.inputmethod.InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            for (android.view.inputmethod.InputMethodInfo i : m.getEnabledInputMethodList()) {
                if (i.getPackageName().equals(p)) return true;
            }
        } catch (Exception e) {
        }
        return false;
    }

    String nameOf(String p) {
        try {
            PackageManager pm = getPackageManager();
            return pm.getApplicationLabel(pm.getApplicationInfo(p, 0)).toString();
        } catch (Exception e) {
            return p;
        }
    }

    void prompt(String p, long now) {
        try {
            try {
                SharedPreferences sp0 = getSharedPreferences("watch", MODE_PRIVATE);
                long n0 = System.currentTimeMillis();
                String dw = sp0.getString("dr_w", "");
                int dm = sp0.getInt("dr_m", 0);
                if (p.equals(sp0.getString("dr_p", "")) && n0 - sp0.getLong("dr_t", 0L) < 300000L
                        && n0 - sp0.getLong("cd_" + p, 0L) < 120000L && dw.trim().length() >= 2 && dm > 0) {
                    NU.put(p, Long.valueOf(n0 + dm * 60000L));
                    left.put(p, Long.valueOf(dm * 60000L));
                    log(this, "AUTO OK after restart " + p + " dur=" + dm + "min");
                    guardUntil = n0 + 8000L;
                    Intent s0 = new Intent(this, AppWatch.class);
                    s0.setAction("COMMIT");
                    s0.putExtra("p", p);
                    s0.putExtra("n", nameOf(p));
                    s0.putExtra("w", dw);
                    s0.putExtra("u", n0 + dm * 60000L);
                    startService(s0);
                    OverlayUi.drClear(this);
                    return;
                }
            } catch (Exception e0) {
            }
            Long lf0 = left.get(p);
            log(this, "PROMPT " + p + " left=" + (lf0 == null ? -1 : lf0.longValue() / 1000) + "s");
            Long lc = lastCommit.get(p);
            boolean again = !fresh.contains(p) && lc != null && dayKey(lc.longValue()).equals(dayKey(now));
            OverlayUi.showCheck(getApplicationContext(), p, nameOf(p), again ? wait : 0);
        } catch (Exception e) {
        }
    }

    void addCommit(String p, String n, String w, long u) {
        if (p == null) return;
        synchronized (UsageCalc.LOCK) {
            try {
                JSONArray commits = new JSONArray(sp().getString("commits", "[]"));
                JSONObject c = new JSONObject();
                long now = System.currentTimeMillis();
                c.put("id", now);
                c.put("p", p);
                c.put("n", n == null ? p : n);
                c.put("w", w == null ? "" : w);
                c.put("u", u);
                c.put("use", 0L);
                c.put("over", 0L);
                commits.put(c);
                while (commits.length() > 300) commits.remove(0);
                sp().edit().putString("commits", commits.toString()).apply();
                until.put(p, Long.valueOf(u));
                left.put(p, Long.valueOf(Math.max(0L, u - now)));
                saveLeft();
                lastCommit.put(p, Long.valueOf(now));
                lastPrompt = now;
                log(this, "COMMIT " + p + " for " + Math.max(0L, u - now) / 60000 + "min");
                fresh.remove(p);
            } catch (Exception e) {
            }
        }
    }
}