package com.mzk.app;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * سجل أحداث بتكتبه الجافا على الموبايل (جدولة المنبهات، اشتغالها، خدمة الرنين، إشعار العداد، قراءة الاستخدام).
 * التقرير بتاع المساعد بيقراه عشان يشوف اللي حصل فعلًا بدل التخمين.
 */
public class EvLog {
    private static String last = "";

    private static File file(Context c) {
        return new File(c.getApplicationContext().getFilesDir(), "native_events.log");
    }

    static synchronized void add(Context c, String tag, String msg) {
        try {
            String m = msg == null ? "" : msg.replace('\n', ' ').replace('\r', ' ');
            if (m.length() > 300) m = m.substring(0, 300);
            String key = tag + "|" + m;
            if (key.equals(last)) return;
            last = key;
            File f = file(c);
            if (f.length() > 100000) trim(f);
            String line = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US).format(new Date()) + " " + tag + " " + m + "\n";
            FileOutputStream o = new FileOutputStream(f, true);
            try {
                o.write(line.getBytes("UTF-8"));
            } finally {
                o.close();
            }
        } catch (Throwable ignored) {
        }
    }

    private static List<String> lines(File f) {
        List<String> out = new ArrayList<String>();
        try {
            if (!f.exists()) return out;
            FileInputStream in = new FileInputStream(f);
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) b.write(buf, 0, n);
            in.close();
            String[] a = b.toString("UTF-8").split("\n");
            for (String s : a) {
                if (s.length() > 0) out.add(s);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void trim(File f) {
        try {
            List<String> l = lines(f);
            int from = Math.max(0, l.size() - 300);
            StringBuilder sb = new StringBuilder();
            for (int i = from; i < l.size(); i++) sb.append(l.get(i)).append('\n');
            FileOutputStream o = new FileOutputStream(f, false);
            o.write(sb.toString().getBytes("UTF-8"));
            o.close();
        } catch (Throwable ignored) {
        }
    }

    static synchronized String read(Context c, int max) {
        List<String> l = lines(file(c));
        int from = Math.max(0, l.size() - max);
        StringBuilder sb = new StringBuilder();
        for (int i = from; i < l.size(); i++) sb.append(l.get(i)).append('\n');
        return sb.toString();
    }

    static synchronized void clear(Context c) {
        try {
            file(c).delete();
            last = "";
        } catch (Throwable ignored) {
        }
    }

    /** ملخص الجدولة: كل منبه جاي بعد كام دقيقة، وبيعلّم لو اتنين أقرب من ٥ دقايق من بعض */
    static void arm(Context c, long now, long ring, long cut, long rsn, long wk, long dy, long te) {
        try {
            long[] t = {ring, cut, rsn, wk, dy, te};
            String[] n = {"ring", "cut", "rsn", "wk", "dy", "te"};
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < t.length; i++) {
                sb.append(n[i]).append('=').append(t[i] > 0 ? ("+" + ((t[i] - now) / 60000L) + "m") : "-").append(' ');
            }
            for (int i = 0; i < t.length; i++) {
                for (int j = i + 1; j < t.length; j++) {
                    if (t[i] > 0 && t[j] > 0 && Math.abs(t[i] - t[j]) < 300000L) {
                        sb.append("OVERLAP(").append(n[i]).append('~').append(n[j]).append(") ");
                    }
                }
            }
            add(c, "ARM", sb.toString().trim());
        } catch (Throwable ignored) {
        }
    }
}

