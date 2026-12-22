package com.mzk.app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.Calendar;

// نوافذ بتظهر فوق أي تطبيق (محتاجة إذن الظهور فوق التطبيقات)
public class OverlayUi {
    static volatile boolean checkShown = false;
    // آخر مرة اتحلّ فيها التحدي لتطبيق معين: لو السؤال رجع بعدها بدقيقتين ما نطلبش التحدي من الأول
    static final java.util.Map<String, Long> chalDone = new java.util.concurrent.ConcurrentHashMap<String, Long>();
    static volatile boolean pauseShown = false;
    static volatile String checkPkg = null;
    static View checkView = null;
    static View pauseView = null;
    static View reopenView = null;
    static final Handler H = new Handler(Looper.getMainLooper());

    // آخر مرة اتحل فيها التحدي (محفوظ على القرص عشان لو العملية اتقفلت ما يتكررش)
    static Long chalGet(Context c, String pkg) {
        Long a = chalDone.get(pkg);
        long b = 0L;
        try {
            b = c.getSharedPreferences("watch", Context.MODE_PRIVATE).getLong("cd_" + pkg, 0L);
        } catch (Exception e) {
        }
        long m = Math.max(a == null ? 0L : a.longValue(), b);
        return m == 0L ? null : Long.valueOf(m);
    }

    // مسودة السبب والمدة: لو العملية اتقفلت والشاشة رجعت تظهر تاني، ما يكتبش من الأول
    static void drSave(Context c, String pkg, String w, int m) {
        try {
            c.getSharedPreferences("watch", Context.MODE_PRIVATE).edit().putString("dr_p", pkg).putString("dr_w", w).putInt("dr_m", m).putLong("dr_t", System.currentTimeMillis()).apply();
        } catch (Exception e) {
        }
    }

    static void drClear(Context c) {
        try {
            c.getSharedPreferences("watch", Context.MODE_PRIVATE).edit().remove("dr_t").apply();
        } catch (Exception e) {
        }
    }

    static boolean can(Context c) {
        return Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(c);
    }

    static int dp(Context c, int v) {
        return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    static WindowManager.LayoutParams params() {
        int type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                type,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
                PixelFormat.TRANSLUCENT);
        lp.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;
        return lp;
    }

    static TextView label(Context c, String t, int sp, boolean bold) {
        TextView v = new TextView(c);
        v.setText(t);
        v.setTextSize(sp);
        v.setTextColor(Color.parseColor("#111111"));
        v.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        if (bold) v.setTypeface(null, Typeface.BOLD);
        return v;
    }

    static Button btn(Context c, String t) {
        Button b = new Button(c);
        b.setText(t);
        b.setTextColor(Color.WHITE);
        b.setBackgroundColor(Color.parseColor("#37474F"));
        b.setAllCaps(false);
        return b;
    }

    static EditText edit(Context c, String hint) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setTextColor(Color.parseColor("#111111"));
        e.setHintTextColor(Color.parseColor("#888888"));
        e.setTextSize(18);
        e.setBackgroundColor(Color.parseColor("#EEEEEE"));
        e.setPadding(dp(c, 12), dp(c, 10), dp(c, 12), dp(c, 10));
        e.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        return e;
    }

    static LinearLayout column(Context c) {
        LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setBackgroundColor(Color.WHITE);
        col.setPadding(dp(c, 20), dp(c, 36), dp(c, 20), dp(c, 20));
        col.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return col;
    }

    static LinearLayout.LayoutParams lp(Context c, int top) {
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        l.topMargin = dp(c, top);
        return l;
    }

    static ScrollView wrap(Context c, LinearLayout col) {
        ScrollView sv = new ScrollView(c);
        sv.setBackgroundColor(Color.WHITE);
        sv.setFillViewport(true);
        sv.addView(col);
        return sv;
    }

    static String clock(int mins) {
        int hh = mins / 60;
        int mi = mins % 60;
        return ((hh % 12 == 0) ? 12 : hh % 12) + ":" + (mi < 10 ? "0" : "") + mi + (hh < 12 ? " ص" : " م");
    }

    static long targetOf(int mins) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, mins / 60);
        c.set(Calendar.MINUTE, mins % 60);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        long t = c.getTimeInMillis();
        if (t <= System.currentTimeMillis() + 30000L) t += 24L * 3600000L;
        return t;
    }

    static String afterTxt(long t) {
        long mins = (t - System.currentTimeMillis()) / 60000L;
        return mins >= 60 ? (mins / 60) + " س و " + (mins % 60) + " د" : mins + " دقيقة";
    }

    static void render(TextView big, TextView info, int mins) {
        big.setText(clock(mins));
        info.setText("بعد " + afterTxt(targetOf(mins)));
    }

    static Button adj(final Context ctx, String t, final int delta, final int[] m, final TextView big, final TextView info) {
        Button b = btn(ctx, t);
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                m[0] = ((m[0] + delta) % 1440 + 1440) % 1440;
                render(big, info, m[0]);
            }
        });
        return b;
    }

    static LinearLayout.LayoutParams weight() {
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        l.leftMargin = 4;
        l.rightMargin = 4;
        return l;
    }

    static EditText numEdit(Context c, String v) {
        EditText e = new EditText(c);
        e.setText(v);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(2)});
        e.setTextSize(34);
        e.setTypeface(null, Typeface.BOLD);
        e.setGravity(Gravity.CENTER);
        e.setTextColor(Color.parseColor("#111111"));
        e.setBackgroundColor(Color.parseColor("#EEEEEE"));
        e.setSelectAllOnFocus(true);
        return e;
    }

    static int parseInt2(EditText e) {
        try {
            String s = e.getText().toString().trim();
            if (s.isEmpty()) return -1;
            return Integer.parseInt(s);
        } catch (Exception ex) {
            return -1;
        }
    }

    // الساعة (1-12) والدقيقة + ص/م -> دقايق من نص الليل، أو -1 لو غلط
    static int minsOf(EditText eh, EditText em, int ap) {
        int h = parseInt2(eh);
        int m = parseInt2(em);
        if (h < 1 || h > 12 || m < 0 || m > 59) return -1;
        return (h % 12 + (ap == 1 ? 12 : 0)) * 60 + m;
    }

    static void refreshInfo(TextView info, EditText eh, EditText em, int ap) {
        int mins = minsOf(eh, em, ap);
        if (mins < 0) {
            info.setText("اكتب الساعة والدقايق");
        } else {
            info.setText("بعد " + afterTxt(targetOf(mins)));
        }
    }

    // المدة بالدقايق من خانتين: ساعات ودقايق (الخانة الفاضية = صفر). 0 أو أكتر من 24 ساعة = غلط
    static int durMins(EditText eh, EditText em) {
        int h = parseInt2(eh);
        int m = parseInt2(em);
        if (h < 0) h = 0;
        if (m < 0) m = 0;
        int d = h * 60 + m;
        return d > 1440 ? -1 : d;
    }

    static void refreshDur(TextView info, EditText eh, EditText em) {
        int d = durMins(eh, em);
        if (d <= 0) {
            info.setText("اكتب المدة");
        } else {
            Calendar c = Calendar.getInstance();
            c.add(Calendar.MINUTE, d);
            info.setText("هتوقف الساعة " + clock(c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)));
        }
    }

    static void paintAp(Button am, Button pm, int ap) {
        am.setBackgroundColor(Color.parseColor(ap == 0 ? "#7C5CE0" : "#9E9E9E"));
        pm.setBackgroundColor(Color.parseColor(ap == 1 ? "#7C5CE0" : "#9E9E9E"));
    }

    // سؤال: بتعمل إيه في التطبيق ده + هتقعد قد إيه (ساعات ودقايق)
    static void showCheck(final Context ctx, final String pkg, final String name, final int wait) {
        try {
            if (checkShown || !can(ctx)) return;
            final WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
            LinearLayout col = column(ctx);
            col.addView(label(ctx, "ليه دخلت " + name + "؟", 22, true));
            final EditText ed = edit(ctx, "اكتب السبب");
            col.addView(ed, lp(ctx, 14));
            col.addView(label(ctx, "هتقعد قد إيه؟", 18, false), lp(ctx, 22));

            final int[] sel = new int[]{15};
            final Runnable[] ev = new Runnable[1];
            final EditText em = numEdit(ctx, "30");
            em.setFilters(new InputFilter[]{new InputFilter.LengthFilter(3)});
            em.setVisibility(View.GONE);
            final int[] opts = new int[]{1, 5, 15, -1};
            final String[] names = new String[]{"1 د", "5 د", "15 د", "مخصص"};
            final Button[] chips = new Button[4];
            final Button ok = btn(ctx, "افتح لمدة 15 د");
            LinearLayout r1 = new LinearLayout(ctx);
            r1.setOrientation(LinearLayout.HORIZONTAL);
            r1.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            r1.setGravity(Gravity.CENTER);
            for (int i = 0; i < 4; i++) {
                final int idx = i;
                Button c = btn(ctx, names[i]);
                chips[i] = c;
                c.setAlpha(opts[i] == sel[0] ? 1f : 0.45f);
                c.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        sel[0] = opts[idx];
                        for (int k = 0; k < 4; k++) chips[k].setAlpha(k == idx ? 1f : 0.45f);
                        em.setVisibility(opts[idx] < 0 ? View.VISIBLE : View.GONE);
                        int m = opts[idx] > 0 ? opts[idx] : parseInt2(em);
                        ok.setText(m > 0 ? "افتح لمدة " + m + " د" : "اكتب المدة بالدقايق");
                        drSave(ctx, pkg, ed.getText().toString(), m);
                        if (ev[0] != null) ev[0].run();
                    }
                });
                r1.addView(c, weight());
            }
            col.addView(r1, lp(ctx, 10));
            col.addView(em, lp(ctx, 8));
            em.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int a1, int b1, int c1) {
                }

                @Override
                public void onTextChanged(CharSequence s, int a1, int b1, int c1) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    if (sel[0] < 0) {
                        int m = parseInt2(em);
                        ok.setText(m > 0 ? "افتح لمدة " + m + " د" : "اكتب المدة بالدقايق");
                    }
                    if (ev[0] != null) ev[0].run();
                }
            });

            final SharedPreferences wp = ctx.getSharedPreferences("watch", Context.MODE_PRIVATE);
            final Long cdn = chalGet(ctx, pkg);
            final boolean needGate = wp.getBoolean("ch", true) && !(cdn != null && System.currentTimeMillis() - cdn.longValue() < 120000L);
            final int chn = Math.max(1, Math.min(4, wp.getInt("chn", 1)));
            final boolean[] gate = new boolean[]{true};
            final boolean[] timeUp = new boolean[]{true};
            final Runnable upd = new Runnable() {
                @Override
                public void run() {
                    boolean v = gate[0] && timeUp[0];
                    ok.setEnabled(v);
                    ok.setAlpha(v ? 1f : 0.5f);
                }
            };
            if (needGate) {
                final java.util.List<String> pool = new java.util.ArrayList<String>();
                final java.util.Map<String, String> authOf = new java.util.HashMap<String, String>();
                try {
                    org.json.JSONArray ja = new org.json.JSONArray(wp.getString("sn", "[]"));
                    for (int q = 0; q < ja.length(); q++) {
                        String x = ja.optString(q).trim();
                        String au = "";
                        int ci = x.indexOf((char) 1);
                        if (ci >= 0) {
                            au = x.substring(ci + 1).trim();
                            x = x.substring(0, ci).trim();
                        }
                        if (x.length() > 8) {
                            pool.add(x);
                            authOf.put(x, au);
                        }
                    }
                } catch (Exception ex) {
                }
                if (pool.isEmpty()) {
                    pool.add("Efficiency is doing things right; effectiveness is doing the right things.");
                    authOf.put("Efficiency is doing things right; effectiveness is doing the right things.", "Peter Drucker");
                    pool.add("Well done is better than well said.");
                    authOf.put("Well done is better than well said.", "Benjamin Franklin");
                    pool.add("We are what we repeatedly do. Excellence, then, is not an act, but a habit.");
                    authOf.put("We are what we repeatedly do. Excellence, then, is not an act, but a habit.", "Will Durant");
                    pool.add("Nothing is particularly hard if you divide it into small jobs.");
                    authOf.put("Nothing is particularly hard if you divide it into small jobs.", "Henry Ford");
                    pool.add("Chance favors only the prepared mind.");
                    authOf.put("Chance favors only the prepared mind.", "Louis Pasteur");
                    pool.add("The main thing is to keep the main thing the main thing.");
                    authOf.put("The main thing is to keep the main thing the main thing.", "Stephen Covey");
                }
                java.util.Collections.shuffle(pool);
                String ctS = wp.getString("ct", "t");
                final int lvl = Math.max(1, Math.min(3, wp.getInt("cl", 1)));
                java.util.List<String> tl = new java.util.ArrayList<String>();
                for (String x : ctS.split(",")) {
                    x = x.trim();
                    if ("copy".equals(x)) x = "t";
                    if ("calc".equals(x)) x = "m";
                    if (x.length() == 1 && "mtnsr".indexOf(x) >= 0) tl.add(x);
                }
                if (tl.isEmpty()) tl.add("t");
                final String[][] chs = new String[chn][];
                java.util.List<String> ord = new java.util.ArrayList<String>(tl);
                java.util.Collections.shuffle(ord);
                while (ord.size() > chn) ord.remove(ord.size() - 1);
                while (ord.size() < chn) ord.add(tl.get((int) (Math.random() * tl.size())));
                java.util.Collections.shuffle(ord);
                for (int q = 0; q < chn; q++) {
                    chs[q] = chal(pool.get(q % pool.size()), ord.get(q), lvl);
                }
                final int[] ix = new int[]{0};
                final LinearLayout box = new LinearLayout(ctx);
                box.setOrientation(LinearLayout.VERTICAL);
                box.setVisibility(View.GONE);
                col.addView(box, lp(ctx, 4));
                final TextView st = label(ctx, "", 16, true);
                box.addView(st, lp(ctx, 18));
                final TextView sl = label(ctx, "", 18, false);
                sl.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                sl.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                box.addView(sl, lp(ctx, 8));
                final EditText es = edit(ctx, "اكتب هنا");
                es.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                es.setLongClickable(false);
                es.setTextIsSelectable(false);
                box.addView(es, lp(ctx, 8));
                final LinearLayout grid = new LinearLayout(ctx);
                grid.setOrientation(LinearLayout.VERTICAL);
                grid.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                grid.setVisibility(View.GONE);
                box.addView(grid, lp(ctx, 8));
                final Button nb = btn(ctx, "رقم جديد");
                nb.setVisibility(View.GONE);
                box.addView(nb, lp(ctx, 8));
                final Runnable[] render = new Runnable[1];
                final Runnable advance = new Runnable() {
                    @Override
                    public void run() {
                        ix[0]++;
                        if (ix[0] >= chn) {
                            gate[0] = true;
                            chalDone.put(pkg, Long.valueOf(System.currentTimeMillis()));
                            try {
                                ctx.getSharedPreferences("watch", Context.MODE_PRIVATE).edit().putLong("cd_" + pkg, System.currentTimeMillis()).apply();
                            } catch (Exception e0) {
                            }
                            AppWatch.log(ctx, "CHALLENGE passed " + pkg);
                            stopRing();
                            upd.run();
                        } else {
                            render[0].run();
                        }
                    }
                };
                final int[] tick = new int[]{0};
                render[0] = new Runnable() {
                    @Override
                    public void run() {
                        final String[] cur = chs[ix[0]];
                        tick[0]++;
                        final int my = tick[0];
                        st.setText((ix[0] == 0 ? "وقت أكتر من 15 دقيقة. " : "") + "تحدي " + (ix[0] + 1) + "/" + chn + ": " + cur[0]);
                        grid.removeAllViews();
                        nb.setVisibility(View.GONE);
                        es.setText("");
                        if ("n".equals(cur[3])) {
                            es.setVisibility(View.GONE);
                            sl.setVisibility(View.GONE);
                            grid.setVisibility(View.VISIBLE);
                            final int total = Integer.parseInt(cur[1]);
                            final int[] nxt = new int[]{1};
                            String[] ordr = cur[4].split(",");
                            LinearLayout rowL = null;
                            for (int k = 0; k < ordr.length; k++) {
                                if (k % 4 == 0) {
                                    rowL = new LinearLayout(ctx);
                                    rowL.setOrientation(LinearLayout.HORIZONTAL);
                                    grid.addView(rowL);
                                }
                                final int v = Integer.parseInt(ordr[k]);
                                final Button nbn = btn(ctx, ordr[k]);
                                nbn.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View vv) {
                                        hushRing(ctx, 20000);
                                        if (v == nxt[0]) {
                                            nbn.setAlpha(0.25f);
                                            nxt[0]++;
                                            if (nxt[0] > total) advance.run();
                                        } else {
                                            nxt[0] = 1;
                                            for (int g = 0; g < grid.getChildCount(); g++) {
                                                LinearLayout rr = (LinearLayout) grid.getChildAt(g);
                                                for (int h2 = 0; h2 < rr.getChildCount(); h2++) rr.getChildAt(h2).setAlpha(1f);
                                            }
                                        }
                                    }
                                });
                                rowL.addView(nbn, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                            }
                        } else {
                            es.setVisibility(View.VISIBLE);
                            sl.setVisibility(View.VISIBLE);
                            grid.setVisibility(View.GONE);
                            sl.setText(cur[2] + ("t".equals(cur[3]) ? auOf(authOf, cur[2]) : ""));
                            if ("s".equals(cur[3])) {
                                H.postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (my == tick[0] && checkShown) {
                                            sl.setText("• • • •");
                                            nb.setVisibility(View.VISIBLE);
                                        }
                                    }
                                }, 3500);
                                nb.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View vv) {
                                        String d = digits(lvl);
                                        cur[1] = d;
                                        cur[2] = d;
                                        render[0].run();
                                    }
                                });
                            }
                        }
                    }
                };
                es.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int a1, int b1, int c1) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int a1, int b1, int c1) {
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        hushRing(ctx, 20000);
                        String[] cur = chs[ix[0]];
                        if (!same(cur[3], s.toString(), cur[1])) return;
                        advance.run();
                    }
                });
                ev[0] = new Runnable() {
                    @Override
                    public void run() {
                        int m = sel[0] > 0 ? sel[0] : parseInt2(em);
                        Long cd2 = chalGet(ctx, pkg);
                        boolean need = m > 15 && !(cd2 != null && System.currentTimeMillis() - cd2.longValue() < 120000L);
                        boolean shown = box.getVisibility() == View.VISIBLE;
                        if (need && !shown) {
                            ix[0] = 0;
                            gate[0] = false;
                            render[0].run();
                            box.setVisibility(View.VISIBLE);
                            startRing(ctx);
                        } else if (!need && shown) {
                            box.setVisibility(View.GONE);
                            gate[0] = true;
                            stopRing();
                        }
                        upd.run();
                    }
                };
            }
            col.addView(ok, lp(ctx, 22));
            try {
                SharedPreferences dp0 = ctx.getSharedPreferences("watch", Context.MODE_PRIVATE);
                if (pkg.equals(dp0.getString("dr_p", "")) && System.currentTimeMillis() - dp0.getLong("dr_t", 0L) < 300000L) {
                    String w0 = dp0.getString("dr_w", "");
                    int m0 = dp0.getInt("dr_m", 15);
                    if (w0.length() > 0) ed.setText(w0);
                    if (m0 == 1 || m0 == 5 || m0 == 15) {
                        sel[0] = m0;
                        int x0 = m0 == 1 ? 0 : (m0 == 5 ? 1 : 2);
                        for (int k = 0; k < 4; k++) chips[k].setAlpha(k == x0 ? 1f : 0.45f);
                        ok.setText("افتح لمدة " + m0 + " د");
                    } else if (m0 > 0) {
                        sel[0] = -1;
                        for (int k = 0; k < 4; k++) chips[k].setAlpha(k == 3 ? 1f : 0.45f);
                        em.setVisibility(View.VISIBLE);
                        em.setText(String.valueOf(m0));
                        ok.setText("افتح لمدة " + m0 + " د");
                    }
                    if (ev[0] != null) ev[0].run();
                }
            } catch (Exception e) {
            }
            TextWatcher drw = new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int a1, int b1, int c1) {
                }

                @Override
                public void onTextChanged(CharSequence s, int a1, int b1, int c1) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    drSave(ctx, pkg, ed.getText().toString(), sel[0] > 0 ? sel[0] : parseInt2(em));
                }
            };
            ed.addTextChangedListener(drw);
            em.addTextChangedListener(drw);
            if (false) {
                ok.setEnabled(false);
                ok.setAlpha(0.5f);
                final CharSequence okTxt = ok.getText();
                final int[] left = new int[]{wait};
                H.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (!checkShown) return;
                        left[0]--;
                        if (left[0] <= 0) {
                            timeUp[0] = true;
                            upd.run();
                        } else {
                            H.postDelayed(this, 1000);
                        }
                    }
                }, 1000);
            }
            ok.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String w = ed.getText().toString().trim();
                    if (w.length() < 2) {
                        Toast.makeText(ctx, "اكتب السبب", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int dur = sel[0] > 0 ? sel[0] : parseInt2(em);
                    if (dur <= 0) {
                        Toast.makeText(ctx, "اكتب المدة بالدقايق", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        int goalMin = ctx.getSharedPreferences("watch", Context.MODE_PRIVATE).getInt("goal_min", 0);
                        if (goalMin > 0 && !"w".equals(ok.getTag()) && !"__test".equals(pkg)) {
                            long usedMin = AppWatch.todayUsedMs(ctx) / 60000L;
                            if (usedMin + dur > goalMin) {
                                ok.setTag("w");
                                Toast.makeText(ctx, "هتعدّي هدفك اليومي (" + goalMin + " د): استخدمت " + usedMin + " د وهتزوّد " + dur + " د", Toast.LENGTH_LONG).show();
                                ok.setText("أكمّل رغم كده");
                                return;
                            }
                        }
                    } catch (Exception eg) {
                    }
                    try {
                        if (!"__test".equals(pkg)) {
                        AppWatch.NU.put(pkg, Long.valueOf(System.currentTimeMillis() + dur * 60000L));
                        AppWatch.left.put(pkg, Long.valueOf(dur * 60000L));
                        AppWatch.log(ctx, "OK pressed " + pkg + " dur=" + dur + "min");
                        AppWatch.guardUntil = System.currentTimeMillis() + 8000L;
                        Intent s = new Intent(ctx, AppWatch.class);
                        s.setAction("COMMIT");
                        s.putExtra("p", pkg);
                        s.putExtra("n", name);
                        s.putExtra("w", w);
                        s.putExtra("u", System.currentTimeMillis() + dur * 60000L);
                        ctx.startService(s);
                        }
                    } catch (Exception e) {
                    }
                    drClear(ctx);
                    dismissCheck(ctx);
                }
            });
            ScrollView sv = wrap(ctx, col);
            wm.addView(sv, params());
            checkView = sv;
            checkPkg = pkg;
            checkShown = true;
        } catch (Exception e) {
        }
    }

    // لما شاشة المنبه ما ترجعش لوحدها (الموبايل بيمنع فتح الشاشات من الخلفية): نافذة فوق أي حاجة وزرار يفتحه
    static void showReopen(final Context ctx, final String route) {
        try {
            if (reopenView != null || !can(ctx)) return;
            WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
            LinearLayout col = column(ctx);
            col.setGravity(Gravity.CENTER);
            col.addView(label(ctx, "⏰ التنبيه لسه شغال", 24, true));
            Button b = btn(ctx, "افتح التنبيه");
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    hideReopen(ctx);
                    Util.openAlarm(ctx, route);
                }
            });
            col.addView(b, lp(ctx, 24));
            reopenView = col;
            wm.addView(col, params());
        } catch (Exception e) {
            reopenView = null;
        }
    }

    static void hideReopen(Context ctx) {
        try {
            if (reopenView != null) {
                WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
                wm.removeView(reopenView);
            }
        } catch (Exception e) {
        }
        reopenView = null;
    }

    static void dismissCheck(Context ctx) {
        stopRing();
        try {
            WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
            if (checkView != null) wm.removeView(checkView);
        } catch (Exception e) {
        }
        checkView = null;
        checkPkg = null;
        checkShown = false;
    }

    // شاشة "هتعمل إيه" بعد الإيقاف المؤقت. بتتسجل الإجابة وبيبدأ عداد الاستراحة
    static void showPause(final Context ctx, final long at) {
        try {
            if (pauseShown || !can(ctx)) return;
            final WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
            LinearLayout col = column(ctx);
            col.addView(label(ctx, "هتعمل إيه؟", 26, true));
            final EditText ed = edit(ctx, "اكتب هتعمل إيه");
            col.addView(ed, lp(ctx, 16));
            final Button ok = btn(ctx, "تم");
            ok.setEnabled(false);
            ok.setAlpha(0.5f);
            col.addView(ok, lp(ctx, 20));
            ed.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int a, int b, int c) {
                }

                @Override
                public void onTextChanged(CharSequence s, int a, int b, int c) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    boolean v = s.toString().trim().length() >= 2;
                    ok.setEnabled(v);
                    ok.setAlpha(v ? 1f : 0.5f);
                }
            });
            ok.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String w = ed.getText().toString().trim();
                    if (w.length() < 2) return;
                    try {
                        long now = System.currentTimeMillis();
                        JSONObject o = new JSONObject();
                        o.put("t", at);
                        o.put("w", w);
                        o.put("a", now);
                        SharedPreferences sp = ctx.getSharedPreferences("mzk", Context.MODE_PRIVATE);
                        sp.edit().putString("pzq", o.toString()).apply();
                        JSONObject n = new JSONObject();
                        n.put("k", "break");
                        n.put("l", w);
                        n.put("s", now);
                        Notifs.timer(ctx, n.toString());
                    } catch (Exception e) {
                    }
                    dismissPause(ctx);
                }
            });
            ScrollView sv = wrap(ctx, col);
            wm.addView(sv, params());
            pauseView = sv;
            pauseShown = true;
        } catch (Exception e) {
        }
    }

    static void dismissPause(Context ctx) {
        try {
            WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
            if (pauseView != null) wm.removeView(pauseView);
        } catch (Exception e) {
        }
        pauseView = null;
        pauseShown = false;
    }

    static String auOf(java.util.Map<String, String> m, String s) {
        String a = m.get(s);
        return (a == null || a.isEmpty()) ? "" : "\n\u2014 " + a;
    }

    static String digits(int lvl) {
        int n = lvl == 1 ? 4 : (lvl == 2 ? 6 : 8);
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < n; i++) b.append((int) (Math.random() * 9) + (i == 0 ? 1 : 0));
        return b.toString();
    }

    static int rnd(int a, int b) {
        return a + (int) (Math.random() * (b - a + 1));
    }

    // [instruction, expected answer, text to show, type, extra]  types: m t n s r
    static String[] chal(String sent, String type, int lvl) {
        if ("m".equals(type)) {
            int x, y, z;
            String q;
            int a;
            int t = rnd(0, lvl == 1 ? 2 : 3);
            if (lvl == 1) {
                x = rnd(12, 59);
                y = rnd(11, 39);
                if (t == 0) {
                    q = x + " + " + y;
                    a = x + y;
                } else if (t == 1) {
                    q = (x + y) + " - " + y;
                    a = x;
                } else {
                    z = rnd(5, Math.min(40, x + y - 1));
                    q = x + " + " + y + " - " + z;
                    a = x + y - z;
                }
            } else if (lvl == 2) {
                x = rnd(110, 899);
                y = rnd(110, 499);
                if (t == 0) {
                    q = x + " + " + y;
                    a = x + y;
                } else if (t == 1) {
                    q = (x + y) + " - " + y;
                    a = x;
                } else if (t == 2) {
                    x = rnd(12, 29);
                    y = rnd(3, 9);
                    q = x + " x " + y;
                    a = x * y;
                } else {
                    z = rnd(20, Math.min(300, x + y - 1));
                    q = x + " + " + y + " - " + z;
                    a = x + y - z;
                }
            } else {
                if (t == 0) {
                    x = rnd(12, 49);
                    y = rnd(6, 12);
                    q = x + " x " + y;
                    a = x * y;
                } else if (t == 1) {
                    x = rnd(3, 15);
                    y = rnd(3, 15);
                    z = rnd(3, 9);
                    q = "(" + x + " + " + y + ") x " + z;
                    a = (x + y) * z;
                } else if (t == 2) {
                    y = rnd(3, 12);
                    x = rnd(11, 49);
                    q = (x * y) + " / " + y;
                    a = x;
                } else {
                    x = rnd(12, 39);
                    y = rnd(4, 9);
                    z = rnd(5, 40);
                    q = x + " x " + y + " - " + z;
                    a = x * y - z;
                }
            }
            return new String[]{"احسب الناتج واكتبه:", String.valueOf(a), q + " = ؟", "m", ""};
        }
        if ("r".equals(type)) {
            String d = digits(lvl);
            return new String[]{"اكتب الرقم بالعكس:", new StringBuilder(d).reverse().toString(), d, "r", ""};
        }
        if ("s".equals(type)) {
            String d = digits(lvl);
            return new String[]{"احفظ الرقم (بيختفي بعد 3 ثواني) وبعدين اكتبه:", d, d, "s", ""};
        }
        if ("n".equals(type)) {
            int n = lvl == 1 ? rnd(5, 7) : (lvl == 2 ? rnd(8, 10) : rnd(11, 14));
            java.util.List<Integer> l = new java.util.ArrayList<Integer>();
            for (int i = 1; i <= n; i++) l.add(i);
            java.util.Collections.shuffle(l);
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < l.size(); i++) {
                if (i > 0) b.append(",");
                b.append(l.get(i));
            }
            return new String[]{"اضغط الأرقام بالترتيب من 1 لـ " + n, String.valueOf(n), "", "n", b.toString()};
        }
        return new String[]{"انسخ الجملة دي (الترقيم والحروف الكبيرة مش مهمين):", sent.trim(), sent.trim(), "t", ""};
    }

    static String normS(String x) {
        String o = x.toLowerCase(java.util.Locale.ROOT);
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < o.length(); i++) {
            char c = o.charAt(i);
            if (c >= '\u0660' && c <= '\u0669') c = (char) ('0' + (c - '\u0660'));
            if (Character.isLetterOrDigit(c)) b.append(c);
            else if (Character.isWhitespace(c) && b.length() > 0 && b.charAt(b.length() - 1) != ' ') b.append(' ');
        }
        return b.toString().trim();
    }

    static boolean same(String type, String typed, String ans) {
        if ("t".equals(type)) return normS(typed).equals(normS(ans));
        return normS(typed).replace(" ", "").equals(normS(ans).replace(" ", ""));
    }

    // ---------- alarm-like ringing (volume forced up while the challenge is open) ----------
    static Ringtone ring = null;
    static boolean ringing = false;

    static boolean ringWanted = false;
    static int ringTok = 0;

    static void hushRing(final Context c, long ms) {
        final int t = ++ringTok;
        stopRingNow();
        H.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (t == ringTok && ringWanted) startRing(c);
            }
        }, ms);
    }

    static void startRing(final Context c) {
        try {
            if (AlarmService.running) return; /*one-ring*/
            stopRingNow();
            ringWanted = true;
            Uri u = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (u == null) u = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            ring = RingtoneManager.getRingtone(c, u);
            if (ring == null) return;
            if (Build.VERSION.SDK_INT >= 21) {
                ring.setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
            }
            if (Build.VERSION.SDK_INT >= 28) ring.setLooping(true);
            ringing = true;
            final AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
            H.post(new Runnable() {
                @Override
                public void run() {
                    if (!ringing || ring == null) return;
                    try {
                        am.setStreamVolume(AudioManager.STREAM_ALARM, am.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0);
                        if (!ring.isPlaying()) ring.play();
                    } catch (Exception e) {
                    }
                    H.postDelayed(this, 3000);
                }
            });
        } catch (Exception e) {
        }
    }

    static void stopRing() {
        ringWanted = false;
        ringTok++;
        stopRingNow();
    }

    static void stopRingNow() {
        ringing = false;
        try {
            if (ring != null) ring.stop();
        } catch (Exception e) {
        }
        ring = null;
    }

    // ---------- floating shrinking-ring bubble for the running timer ----------
    static View bubbleView = null;

    static String clk(long ms) {
        long t = Math.max(0L, ms) / 1000L;
        if (t >= 3600L) return String.format(java.util.Locale.US, "%d:%02d:%02d", t / 3600, (t % 3600) / 60, t % 60);
        return String.format(java.util.Locale.US, "%d:%02d", t / 60, t % 60);
    }

    static class RingView extends View {
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        long s = 0, e = 0;
        boolean brk = false;
        long fz = -1;

        RingView(Context c) {
            super(c);
        }

        @Override
        protected void onDraw(Canvas cv) {
            int w = getWidth(), h = getHeight();
            float st = dp(getContext(), 4);
            RectF r = new RectF(st, st, w - st, h - st);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xE6212121);
            cv.drawCircle(w / 2f, h / 2f, w / 2f, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(st);
            p.setColor(0x55FFFFFF);
            cv.drawArc(r, 0, 360, false, p);
            long now = System.currentTimeMillis();
            float frac;
            String txt;
            if (fz >= 0) {
                frac = 1f;
                txt = clk(fz);
            } else if (e > now) {
                frac = Math.max(0f, Math.min(1f, (float) (e - now) / (float) Math.max(1L, e - s)));
                txt = clk(e - now);
            } else if (e > 0) {
                frac = 0f;
                txt = "+" + clk(now - e);
            } else {
                frac = 1f;
                txt = clk(now - s);
            }
            p.setColor(brk ? 0xFFFFB74D : 0xFF4FC3F7);
            p.setStrokeCap(Paint.Cap.ROUND);
            cv.drawArc(r, -90, 360f * frac, false, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.WHITE);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(txt.length() > 5 ? w * 0.15f : w * 0.2f);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            cv.drawText(txt, w / 2f, h / 2f + w * 0.075f, p);
        }
    }

    static View panelView = null;
    static int bubDp = 58, bubX = 12, bubY = 120;
    static boolean ringStopOn = true;
    static boolean bubbleHidden = false;
    static long hiddenS = 0L;

    static void hidePanel(Context ctx) {
        try {
            WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
            if (panelView != null) wm.removeView(panelView);
        } catch (Exception e) {
        }
        panelView = null;
    }

    static TextView panelRow(Context ctx, String icon, String name, int color) {
        TextView t = new TextView(ctx);
        t.setText(icon + "   " + name);
        t.setTextColor(color);
        t.setTextSize(15);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        t.setPadding(dp(ctx, 16), dp(ctx, 13), dp(ctx, 16), dp(ctx, 13));
        android.graphics.drawable.StateListDrawable sl = new android.graphics.drawable.StateListDrawable();
        sl.addState(new int[]{android.R.attr.state_pressed}, new android.graphics.drawable.ColorDrawable(0x33FFFFFF));
        sl.addState(new int[]{}, new android.graphics.drawable.ColorDrawable(0x00000000));
        t.setBackground(sl);
        t.setClickable(true);
        return t;
    }

    static void showBubblePanel(final Context ctx, final RingView bv) {
        try {
            if (panelView != null) {
                hidePanel(ctx);
                return;
            }
            final WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
            LinearLayout col = new LinearLayout(ctx);
            col.setOrientation(LinearLayout.VERTICAL);
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setColor(0xFA1B1F2A);
            bg.setCornerRadius(dp(ctx, 16));
            bg.setStroke(dp(ctx, 1), 0x33FFFFFF);
            col.setBackground(bg);
            col.setPadding(0, dp(ctx, 6), 0, dp(ctx, 6));
            String[] icons = new String[]{"☕", "📱", "🙈", "⏹"};
            String[] names = new String[]{"استراحة", "فتح التطبيق", "إخفاء العداد", "إنهاء العداد"};
            for (int q = 0; q < names.length; q++) {
                final int id = q;
                if (q == 3) {
                    View sep = new View(ctx);
                    sep.setBackgroundColor(0x22FFFFFF);
                    col.addView(sep, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, 1)));
                }
                TextView b = panelRow(ctx, icons[q], names[q], q == 3 ? 0xFFFF6B6B : Color.WHITE);
                col.addView(b, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
                b.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        hidePanel(ctx);
                        try {
                            if (id == 0) {
                                Intent i = new Intent(ctx, TimerReceiver.class);
                                i.setAction("PAUSE");
                                ctx.sendBroadcast(i);
                            } else if (id == 1) {
                                Intent in = new Intent(ctx, MainActivity.class);
                                in.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                                ctx.startActivity(in);
                            } else if (id == 2) {
                                bubbleHidden = true;
                                hiddenS = bv.s;
                                hideBubble(ctx);
                            } else {
                                // نفس إنهاء العداد من جوه التطبيق: المنبه بيرن فورًا وبعدين شاشة الجمل
                                if (ringStopOn) startRing(ctx);
                                Util.openAlarm(ctx, "#stop");
                            }
                        } catch (Exception e) {
                        }
                    }
                });
            }
            int type = Build.VERSION.SDK_INT >= 26
                    ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    : WindowManager.LayoutParams.TYPE_PHONE;
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                    dp(ctx, 190), WindowManager.LayoutParams.WRAP_CONTENT, type,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                            | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
                    PixelFormat.TRANSLUCENT);
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.x = bubX;
            lp.y = bubY + dp(ctx, bubDp) + dp(ctx, 8);
            col.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View view, android.view.MotionEvent ev) {
                    if (ev.getAction() == android.view.MotionEvent.ACTION_OUTSIDE) hidePanel(ctx);
                    return false;
                }
            });
            wm.addView(col, lp);
            panelView = col;
            H.postDelayed(new Runnable() {
                @Override
                public void run() {
                    hidePanel(ctx);
                }
            }, 10000);
        } catch (Exception e) {
        }
    }

    static void hideBubble(Context ctx) {
        hidePanel(ctx);
        try {
            WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
            if (bubbleView != null) wm.removeView(bubbleView);
        } catch (Exception e) {
        }
        bubbleView = null;
    }

    static void bubble(final Context ctx, final String json) {
        H.post(new Runnable() {
            @Override
            public void run() {
                try {
                    if (json == null || json.isEmpty()) {
                        hideBubble(ctx);
                        return;
                    }
                    JSONObject o = new JSONObject(json);
                    long sNew = o.optLong("s", 0L);
                    if (bubbleHidden && sNew == hiddenS) {
                        hideBubble(ctx);
                        return;
                    }
                    if (sNew != hiddenS) bubbleHidden = false;
                    if (!o.optBoolean("bub", true) || !can(ctx)) {
                        hideBubble(ctx);
                        return;
                    }
                    ringStopOn = o.optBoolean("rs", true);
                    String sz = o.optString("sz", "m");
                    int want = "s".equals(sz) ? 46 : ("l".equals(sz) ? 76 : 58);
                    SharedPreferences bp = ctx.getSharedPreferences("mzk", Context.MODE_PRIVATE);
                    int rp = o.optInt("rp", 0);
                    if (rp != bp.getInt("bubRp", 0)) {
                        bp.edit().remove("bubX").remove("bubY").putInt("bubRp", rp).apply();
                        hideBubble(ctx);
                    }
                    if (want != bubDp) {
                        bubDp = want;
                        hideBubble(ctx);
                    }
                    final WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
                    RingView v;
                    if (bubbleView == null) {
                        v = new RingView(ctx);
                        int type = Build.VERSION.SDK_INT >= 26
                                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                                : WindowManager.LayoutParams.TYPE_PHONE;
                        final WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                                dp(ctx, bubDp), dp(ctx, bubDp), type,
                                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                                PixelFormat.TRANSLUCENT);
                        lp.gravity = Gravity.TOP | Gravity.END;
                        final SharedPreferences bp2 = ctx.getSharedPreferences("mzk", Context.MODE_PRIVATE);
                        lp.x = bp2.getInt("bubX", dp(ctx, 12));
                        lp.y = bp2.getInt("bubY", dp(ctx, 120));
                        bubX = lp.x;
                        bubY = lp.y;
                        final float[] d = new float[4];
                        v.setOnTouchListener(new View.OnTouchListener() {
                            @Override
                            public boolean onTouch(View view, android.view.MotionEvent ev) {
                                switch (ev.getAction()) {
                                    case android.view.MotionEvent.ACTION_DOWN:
                                        d[0] = ev.getRawX();
                                        d[1] = ev.getRawY();
                                        d[2] = lp.x;
                                        d[3] = lp.y;
                                        return true;
                                    case android.view.MotionEvent.ACTION_MOVE:
                                        lp.x = (int) (d[2] - (ev.getRawX() - d[0]));
                                        lp.y = (int) (d[3] + (ev.getRawY() - d[1]));
                                        bubX = lp.x;
                                        bubY = lp.y;
                                        try {
                                            wm.updateViewLayout(view, lp);
                                        } catch (Exception e) {
                                        }
                                        return true;
                                    case android.view.MotionEvent.ACTION_UP:
                                        try {
                                            bp2.edit().putInt("bubX", lp.x).putInt("bubY", lp.y).apply();
                                        } catch (Exception e) {
                                        }
                                        if (Math.abs(ev.getRawX() - d[0]) < 12 && Math.abs(ev.getRawY() - d[1]) < 12) {
                                            showBubblePanel(ctx, (RingView) view);
                                        }
                                        return true;
                                }
                                return false;
                            }
                        });
                        wm.addView(v, lp);
                        bubbleView = v;
                        H.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                if (bubbleView == null) return;
                                bubbleView.invalidate();
                                H.postDelayed(this, 1000);
                            }
                        }, 1000);
                    } else {
                        v = (RingView) bubbleView;
                    }
                    v.s = o.optLong("s", System.currentTimeMillis());
                    v.e = o.optLong("e", 0);
                    v.brk = "break".equals(o.optString("k"));
                    v.fz = o.optLong("fz", -1L);
                    v.invalidate();
                } catch (Exception e) {
                }
            }
        });
    }
}