/* مذاكرتي — العادات: (1) متتبع عادات عام: منبه كل N دقيقة + شاشة إجبارية. (2) متتبع عادات سيئة (تبويب مقفول + 3 أسئلة + وقت تلقائي). (3) إحصائيات دقيقة + تقرير. ES5 عمداً. بيتحقن من MainActivity و AlarmActivity بعد تحميل الصفحة. */
(function () {
  if (window.__mzkHB) return;
  window.__mzkHB = 1;
  var HV = 1;
  var DN = ['الأحد', 'الاثنين', 'الثلاثاء', 'الأربعاء', 'الخميس', 'الجمعة', 'السبت'];
  function $(i) { return document.getElementById(i); }
  function E(s) { return String(s == null ? '' : s).replace(/[&<>"]/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]; }); }
  function pad(n) { return n < 10 ? '0' + n : '' + n; }
  function nowTs() { try { var n = NOW(); return n instanceof Date ? n.getTime() : +n; } catch (e) { return Date.now(); } }
  function T0() { try { return mid(NOW()); } catch (e) { var d = new Date(); d.setHours(0, 0, 0, 0); return d; } }
  function ymdS(d) { try { return ymd(d); } catch (e) { return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate()); } }
  function minOf(ts) { var d = new Date(ts); return d.getHours() * 60 + d.getMinutes(); }
  function f12(m) { try { return fmt12(m); } catch (e) { return pad(Math.floor(m / 60)) + ':' + pad(m % 60); } }
  function tsTxt(ts) { return f12(minOf(ts)); }
  function dayTxt(ts) { var d = new Date(ts); return DN[d.getDay()] + ' ' + d.getDate() + '/' + (d.getMonth() + 1); }
  function toastS(t) { try { toast(t); } catch (e) { } }
  function sv() { try { save(); } catch (e) { } }
  function sync() { try { nativeSync(); } catch (e) { } }
  function nt(e, v) { try { nat(e, v); } catch (x) { } }
  function clock(s, d) { if (!s) return d; try { var m = parseClock(s); return (m == null || isNaN(m)) ? d : m; } catch (e) { return d; } }

  /* ================= البيانات ================= */
  var DEF_CH = {
    feel: ['ملل', 'توتر', 'زهق', 'حزن', 'وحدة', 'تعب', 'غضب', 'فرحان', 'مش عارف'],
    who: ['لوحدي', 'أهلي', 'صحابي', 'زمايلي', 'مش عارف'],
    bef: ['بذاكر', 'سكرولينج', 'بتفرج', 'لسه صاحي', 'بعد أكل', 'مفيش حاجة', 'مش عارف']
  };
  function H() {
    var h = S.hb;
    if (!h || typeof h !== 'object') h = S.hb = {};
    if (h.on == null) h.on = false;
    if (!h.int) h.int = 120;
    if (h.trav == null) h.trav = 30;
    if (!h.wake) h.wake = '09:00';
    if (!h.log) h.log = [];
    if (!h.last) h.last = 0;
    if (!h.pend) h.pend = 0;
    if (h.rsnSnd == null) h.rsnSnd = false;
    if (!h.rep) h.rep = {};
    var b = h.bad; if (!b || typeof b !== 'object') b = h.bad = {};
    if (!b.habits) b.habits = [];
    if (!b.log) b.log = [];
    if (b.quick == null) b.quick = false;
    if (!b.ch) b.ch = { feel: DEF_CH.feel.slice(), who: DEF_CH.who.slice(), bef: DEF_CH.bef.slice() };
    return h;
  }
  function uid(p) { return p + Date.now().toString(36) + Math.floor(Math.random() * 1296).toString(36); }

  /* ================= الجدول والمنبهات ================= */
  /* نافذة اليوم: من وصولك البيت (آخر حصة + مدة الطريق) أو ساعة الأجازة، لحد وقت النوم */
  function hbWin(day) {
    var h = H(), le = null;
    try { le = lastEnd(day.getDay()); } catch (e) { le = null; }
    var s = (le != null && !isNaN(le)) ? le + (+h.trav || 0) : clock(h.wake, 540);
    var e = clock(S.al && S.al.bed, 1320);
    if (e <= s) return null;
    return { s: s, e: e };
  }
  function hbGrid(now) {
    var h = H(), out = [], T = T0(), d, step = Math.max(30, +h.int || 120) * 60000;
    for (d = 0; d < 3; d++) {
      var day = new Date(T.getTime()); day.setDate(day.getDate() + d);
      var w = hbWin(day); if (!w) continue;
      var st = day.getTime() + w.s * 60000, en = day.getTime() + w.e * 60000, base = st;
      if (d === 0) {
        if (h.last >= st && h.last < en && h.last > base) base = h.last;
        if (h.pend >= st && h.pend < en && h.pend > base) base = h.pend;
      }
      for (var t = base + step; t < en; t += step) if (t > now + 1000) out.push(t);
    }
    return out;
  }
  function addHb(out) {
    var h = H(); out.rsnSnd = !!h.rsnSnd;
    if (!h.on) { out.hb = []; return; }
    var g = hbGrid(Date.now()), oth = [], ks = ['rings', 'cuts', 'rsn', 'wk', 'dy', 'te'], i, j, res = [];
    for (i = 0; i < ks.length; i++) { var a = out[ks[i]] || []; for (j = 0; j < a.length; j++) oth.push(a[j]); }
    for (i = 0; i < g.length; i++) {
      var t = g[i], tries = 0;
      while (tries < 6) {
        var hit = false;
        for (j = 0; j < oth.length; j++) if (Math.abs(oth[j] - t) < 12 * 60000) { t = oth[j] + 12 * 60000; hit = true; break; }
        if (!hit) break; tries++;
      }
      res.push(t);
    }
    out.hb = res;
  }

  /* ================= شاشة التسجيل الإجبارية ================= */
  var busyTry = 0;
  function busy() { try { return !!(window.__ringing || $('dcOv') || $('rsOv') || $('tsOv')); } catch (e) { return false; } }
  function topFreq(n) {
    var h = H(), m = {}, a = [], i, k;
    for (i = Math.max(0, h.log.length - 60); i < h.log.length; i++) { k = String(h.log[i].x || '').replace(/\s+/g, ' ').trim(); if (k && k.length <= 40) m[k] = (m[k] || 0) + 1; }
    for (k in m) if (m[k] >= 2) a.push([k, m[k]]);
    a.sort(function (x, y) { return y[1] - x[1]; });
    return a.slice(0, n).map(function (z) { return z[0]; });
  }
  function fromTs() {
    var h = H(), T = T0(), w = hbWin(T), now = nowTs(), st = w ? T.getTime() + w.s * 60000 : now - h.int * 60000;
    var f = (h.last && h.last >= st) ? h.last : st;
    if (f >= now || now - f > 14 * 3600000) f = now - h.int * 60000;
    return f;
  }
  function habAlarm(viaAlarm) {
    var h = H();
    if (!h.on) { if (viaAlarm !== false) nt('reasoned'); return; }
    if ($('hbOv')) return;
    if (busy() && busyTry < 300) { busyTry++; setTimeout(function () { habAlarm(viaAlarm); }, 4000); return; }
    busyTry = 0;
    if (!h.pend) { h.pend = nowTs(); sv(); }
    if (viaAlarm !== false) nt('reason');
    var from = fromTs(), now = nowTs(), mins = Math.max(1, Math.round((now - from) / 60000));
    var o = document.createElement('div'); o.id = 'hbOv';
    o.style.cssText = 'position:fixed;top:0;right:0;bottom:0;left:0;z-index:99;background:#1e1b4b;color:#fff;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:12px;padding:20px;overflow:auto;text-align:center';
    var fr = topFreq(5), ch = '';
    for (var i = 0; i < fr.length; i++) ch += '<button class="ch hbCh" data-t="' + E(fr[i]) + '" style="margin:3px">' + E(fr[i]) + '</button>';
    o.innerHTML = '<div style="font-size:22px;font-weight:800">🧠 عملت إيه آخر ' + (mins >= 90 ? Math.round(mins / 60 * 10) / 10 + ' ساعة' : mins + ' دقيقة') + '؟</div>' +
      '<div style="opacity:.8;font-size:14px">من ' + tsTxt(from) + ' لـ ' + tsTxt(now) + '</div>' +
      '<textarea id="hbTx" rows="4" style="width:100%;max-width:420px;font-size:18px;color:#111;background:#fff;border-radius:12px;padding:10px"></textarea>' +
      (ch ? '<div style="max-width:420px">' + ch + '</div>' : '') +
      '<button class="go" id="hbOk" style="font-size:18px;opacity:.5" disabled>تم</button>' +
      '<div style="font-size:12px;opacity:.7">لازم تكتب حاجة عشان الشاشة تتقفل</div>';
    document.body.appendChild(o);
    var tx = $('hbTx'), ok = $('hbOk');
    function chk() { var v = tx.value.replace(/\s+/g, ' ').trim(); ok.disabled = v.length < 2; ok.style.opacity = ok.disabled ? '.5' : '1'; }
    tx.oninput = chk;
    o.onclick = function (e) { var t = e.target; if (t && t.className && String(t.className).indexOf('hbCh') >= 0) { tx.value = t.getAttribute('data-t'); chk(); } };
    ok.onclick = function () {
      var v = tx.value.replace(/\s+/g, ' ').trim(); if (v.length < 2) return;
      var n = nowTs(), hh = H();
      hh.log.push({ id: uid('c'), ts: n, f: from, x: v, d: ymdS(new Date(n)) });
      hh.last = n; hh.pend = 0; sv();
      o.remove(); if (viaAlarm !== false) nt('reasoned');
      sync(); toastS('اتسجل ✓');
    };
    try { tx.focus(); } catch (e) { }
  }
  function hbCheck() {
    try {
      var h = H(); if (!h.on || !h.pend || $('hbOv')) return;
      var T = T0(), w = hbWin(T), now = nowTs();
      if (!w || h.pend < T.getTime() || now >= T.getTime() + w.e * 60000) { h.pend = 0; sv(); return; }
      habAlarm(false);
    } catch (e) { }
  }

  /* ================= الإحصائيات (حسابات بس، من غير AI) ================= */
  function bucket(hr) { return hr < 5 ? 'فجر' : hr < 11 ? 'صبح' : hr < 15 ? 'ظهر' : hr < 19 ? 'عصر' : 'مساء'; }
  function cnt(m, k) { if (!k) return; m[k] = (m[k] || 0) + 1; }
  function top(m, n) {
    var a = [], k; for (k in m) a.push([k, m[k]]);
    a.sort(function (x, y) { return y[1] - x[1]; });
    return a.slice(0, n).map(function (z) { return z[0] + '×' + z[1]; }).join('، ');
  }
  function habName(id) { var a = H().bad.habits, i; for (i = 0; i < a.length; i++) if (a[i].id === id) return a[i].name; return '(اتمسحت)'; }
  function badStats(a, b) {
    var h = H(), L = h.bad.log, by = {}, i;
    for (i = 0; i < L.length; i++) {
      var x = L[i]; if (x.ts < a || x.ts >= b) continue;
      var k = x.hid, d = new Date(x.ts);
      var s = by[k] || (by[k] = { n: 0, wd: {}, bk: {}, feel: {}, who: {}, bef: {}, combo: {} });
      s.n++; cnt(s.wd, DN[d.getDay()]); cnt(s.bk, bucket(d.getHours())); cnt(s.feel, x.feel); cnt(s.who, x.who); cnt(s.bef, x.bef);
      if (x.feel && x.bef) cnt(s.combo, x.feel + ' + ' + x.bef);
    }
    var o = [], k2;
    for (k2 in by) {
      var s2 = by[k2], cm = {}, c;
      for (c in s2.combo) if (s2.combo[c] >= 2) cm[c] = s2.combo[c];
      o.push('- ' + habName(k2) + ': ' + s2.n + ' مرة | الأيام: ' + top(s2.wd, 7) + ' | الوقت: ' + top(s2.bk, 5) + ' | حاسس: ' + top(s2.feel, 6) + ' | مع مين: ' + top(s2.who, 5) + ' | قبلها: ' + top(s2.bef, 6) + (top(cm, 3) ? ' | تكرار مع بعض: ' + top(cm, 3) : ''));
    }
    return o.length ? o.join('\n') : '(مفيش تسجيل في الفترة دي)';
  }
  function weeksTxt(id) {
    var L = H().bad.log, T = T0(), out = [], w, i;
    for (w = 7; w >= 0; w--) {
      var b = T.getTime() - w * 7 * 864e5 + 864e5, a = b - 7 * 864e5, n = 0;
      for (i = 0; i < L.length; i++) if (L[i].hid === id && L[i].ts >= a && L[i].ts < b) n++;
      out.push(n);
    }
    return out.join(' ← ');
  }
  function checkTxt(a, b, maxN) {
    var h = H(), L = h.log, rows = [], i, days = {}, n = 0, m = {};
    for (i = 0; i < L.length; i++) {
      var x = L[i]; if (x.ts < a || x.ts >= b) continue;
      n++; days[x.d] = (days[x.d] || 0) + 1;
      var k = String(x.x || '').replace(/\s+/g, ' ').trim().toLowerCase(); if (k) m[k] = (m[k] || 0) + 1;
      rows.push(x);
    }
    var dk = Object.keys(days).length, rep = [], k2;
    for (k2 in m) if (m[k2] >= 2) rep.push([k2, m[k2]]);
    rep.sort(function (p, q) { return q[1] - p[1]; });
    var o = ['عدد التسجيلات: ' + n + ' في ' + dk + ' يوم', 'اللي اتكرر بنفس الكلام: ' + (rep.slice(0, 8).map(function (z) { return z[0] + '×' + z[1]; }).join('، ') || 'مفيش')];
    rows = rows.slice(-maxN);
    for (i = 0; i < rows.length; i++) o.push(dayTxt(rows[i].ts) + ' ' + tsTxt(rows[i].f) + '–' + tsTxt(rows[i].ts) + ': ' + rows[i].x);
    return o.join('\n');
  }
  function periodTxt(days, maxN) {
    var T = T0(), b = T.getTime() + 864e5, a = b - days * 864e5, pb = a, pa = a - days * 864e5, h = H(), o = [];
    o.push('== الفترة الحالية (آخر ' + days + ' يوم، من ' + ymdS(new Date(a)) + ') ==');
    o.push('[عادات سيئة]\n' + badStats(a, b));
    o.push('[تسجيلات عاداتي]\n' + checkTxt(a, b, maxN));
    o.push('== الفترة اللي قبلها (' + days + ' يوم) ==');
    o.push('[عادات سيئة]\n' + badStats(pa, pb));
    o.push('[تسجيلات عاداتي]\n' + checkTxt(pa, pb, 0).split('\n').slice(0, 2).join('\n'));
    return o.join('\n');
  }
  function coverTxt() {
    var h = H(), f = 0, i, o = [];
    for (i = 0; i < h.log.length; i++) if (!f || h.log[i].ts < f) f = h.log[i].ts;
    var f2 = 0; for (i = 0; i < h.bad.log.length; i++) if (!f2 || h.bad.log[i].ts < f2) f2 = h.bad.log[i].ts;
    o.push('أول تسجيل لعاداتي: ' + (f ? ymdS(new Date(f)) : 'مفيش') + ' | إجمالي: ' + h.log.length);
    o.push('أول تسجيل عادة سيئة: ' + (f2 ? ymdS(new Date(f2)) : 'مفيش') + ' | إجمالي: ' + h.bad.log.length);
    var hs = h.bad.habits;
    for (i = 0; i < hs.length; i++) o.push('عادة سيئة "' + hs[i].name + '": ' + (hs[i].quit ? 'بطّلها في ' + ymdS(new Date(hs[i].quit)) : 'لسه شغالة في التتبع') + ' | عدد كل أسبوع (أقدم ← أحدث، 8 أسابيع): ' + weeksTxt(hs[i].id));
    o.push('إعدادات: ' + (h.on ? 'تتبع عاداتي شغال كل ' + h.int + ' دقيقة' : 'تتبع عاداتي مقفول'));
    return o.join('\n');
  }
  window.__mzkHabitCtx = function () {
    var s = coverTxt() + '\n\n' + periodTxt(7, 40) + '\n\n== آخر 30 يوم (ملخص عادات سيئة) ==\n' + badStats(T0().getTime() + 864e5 - 30 * 864e5, T0().getTime() + 864e5);
    return s.length > 14000 ? s.slice(0, 14000) : s;
  };

  /* ================= تقرير (أرقام فورية + صياغة Gemini اختيارية) ================= */
  function reportSys(data) {
    return 'You write a habits report for ONE student who has ADHD, in simple Egyptian Arabic, using ONLY the DATA below (counts and entries recorded by the app).\n' +
      'RULES: never invent facts, numbers, causes, entries or times. Every claim must be backed by numbers or entries in DATA, and you must quote the number (example: "ملل ٤ من ٧"). A pattern/trigger needs at least 3 supporting entries, otherwise write "لسه بدري أحكم". No diagnosis, no medical advice, no moralizing, no warning signs. If the data is thin, say so and say exactly what to log to learn more. Compare with the previous period only if DATA contains it.\n' +
      'FORMAT: plain text, short lines, no tables, no markdown symbols. Sections in this order: الخلاصة (max 3 lines) / الأرقام / اللي بيتكرر في يومك / محفزات العادات السيئة / مقارنة بالفترة اللي قبلها / حاجة صغيرة تجربها (only if data supports it). The most important point goes LAST.\n' +
      'Today is ' + ymdS(T0()) + '.\n--- DATA ---\n' + data;
  }
  function repOpen() {
    var old = $('hbRp'); if (old) old.remove();
    var o = document.createElement('div'); o.id = 'hbRp';
    o.style.cssText = 'position:fixed;top:0;right:0;bottom:0;left:0;z-index:97;background:var(--bg);color:var(--tx);overflow:auto;padding:14px';
    o.innerHTML = '<div style="display:flex;justify-content:space-between;align-items:center"><b style="font-size:20px">🧠 تقرير العادات</b><button class="go" id="rpX">تم</button></div>' +
      '<div class="row" style="gap:6px;margin:10px 0;flex-wrap:wrap"><button class="go" id="rpW">آخر أسبوع</button><button class="ch" id="rpM">آخر شهر</button><button class="ch" id="rpY">آخر سنة</button></div>' +
      '<div class="tg" style="font-size:12px">الأرقام بتتحسب من التسجيلات مباشرة. زرار Gemini بيصيغها بس ومبيألفش.</div>' +
      '<pre id="rpN" style="white-space:pre-wrap;font-family:inherit;font-size:14px;line-height:1.8;margin:10px 0"></pre>' +
      '<button class="ch" id="rpG" style="display:none">✨ صيغها بـ Gemini</button>' +
      '<div id="rpO" style="white-space:pre-wrap;font-size:14.5px;line-height:1.9;margin-top:10px"></div>';
    document.body.appendChild(o);
    var cur = 7, data = '';
    function show(d) {
      cur = d; data = coverTxt() + '\n\n' + periodTxt(d, d === 7 ? 40 : 25);
      $('rpN').textContent = data; $('rpG').style.display = 'inline-block'; $('rpO').textContent = '';
      var rk = 'p' + d + '_' + ymdS(T0()), r = H().rep[rk];
      if (r && r.x) $('rpO').textContent = r.x;
    }
    $('rpX').onclick = function () { o.remove(); };
    $('rpW').onclick = function () { show(7); }; $('rpM').onclick = function () { show(30); }; $('rpY').onclick = function () { show(365); };
    $('rpG').onclick = function () {
      var g = window.__mzkGem, out = $('rpO');
      if (!g) { out.textContent = 'المساعد مش جاهز. افتح ✨ مرة وجرّب تاني.'; return; }
      out.textContent = '⏳ بكتب التقرير…';
      g([{ text: 'اكتبلي تقرير العادات للفترة دي.' }], function (e, t) {
        if (e) { out.textContent = (window.__mzkErr ? window.__mzkErr(e) : 'حصلت مشكلة'); return; }
        var x = String(t || '').trim() || 'الرد فاضي. جرّب تاني.';
        out.textContent = x;
        try { var hh = H(); hh.rep['p' + cur + '_' + ymdS(T0())] = { ts: nowTs(), x: x }; var ks = Object.keys(hh.rep).sort(); while (ks.length > 30) delete hh.rep[ks.shift()]; sv(); } catch (er) { }
      }, { sys: reportSys(data), json: false, temp: 0.1 });
    };
    show(7);
  }

  /* ================= العادات السيئة: تبويب مقفول + 3 أسئلة ================= */
  var BF = null;
  function chips(key, val) {
    var a = H().bad.ch[key] || [], s = '', i;
    for (i = 0; i < a.length; i++) s += '<button class="ch bhC" data-k="' + key + '" data-v="' + E(a[i]) + '" style="margin:3px;' + (a[i] === val ? 'background:#0e7490;color:#fff' : '') + '">' + E(a[i]) + '</button>';
    return s;
  }
  function badOpen() {
    var old = $('bhOv'); if (old) old.remove();
    var o = document.createElement('div'); o.id = 'bhOv';
    o.style.cssText = 'position:fixed;top:0;right:0;bottom:0;left:0;z-index:97;background:var(--bg);color:var(--tx);overflow:auto;padding:14px';
    document.body.appendChild(o); BF = null; badDraw();
  }
  function badDraw() {
    var o = $('bhOv'); if (!o) return;
    var b = H().bad, hs = b.habits.filter(function (x) { return !x.quit; }), h = '';
    h += '<div style="display:flex;justify-content:space-between;align-items:center"><b style="font-size:20px">🚫 العادات السيئة</b><button class="go" id="bhX">قفل</button></div>';
    if (!hs.length) {
      h += '<div class="tg" style="margin:14px 0">مفيش عادة متضافة. ضيف من ⚙ ← 🧠 العادات ← إدارة العادات السيئة.</div>';
    } else if (!BF) {
      h += '<div style="text-align:center;margin:40px 0"><div style="font-size:48px">🔒</div><div style="font-size:16px;margin:10px 0">التبويب مقفول. افتحه بس لما هتعمل العادة.</div><button class="go" id="bhOpen" style="font-size:17px">🔓 هعمل العادة دلوقتي</button></div>';
    } else {
      h += '<div class="tg" style="margin:8px 0">بدأت ' + tsTxt(BF.t0) + ' (اتسجل تلقائي)</div>';
      if (hs.length > 1 || !BF.hid) { h += '<div style="font-weight:700;margin-top:8px">أنهي عادة؟</div>'; hs.forEach(function (x) { h += '<button class="ch bhH" data-id="' + E(x.id) + '" style="margin:3px;' + (BF.hid === x.id ? 'background:#0e7490;color:#fff' : '') + '">' + E(x.name) + '</button>'; }); }
      h += '<div style="font-weight:700;margin-top:12px">حاسس بإيه؟</div>' + chips('feel', BF.feel) + '<input type="text" class="bhT" data-k="feel" value="' + E(BF.feel) + '" placeholder="أو اكتب" style="width:100%;margin-top:4px">';
      h += '<div style="font-weight:700;margin-top:12px">مين معاك؟</div>' + chips('who', BF.who) + '<input type="text" class="bhT" data-k="who" value="' + E(BF.who) + '" placeholder="أو اكتب" style="width:100%;margin-top:4px">';
      h += '<div style="font-weight:700;margin-top:12px">كنت بتعمل إيه قبلها؟</div>' + chips('bef', BF.bef) + '<input type="text" class="bhT" data-k="bef" value="' + E(BF.bef) + '" placeholder="أو اكتب" style="width:100%;margin-top:4px">';
      h += '<div class="row" style="gap:8px;margin-top:16px"><button class="go" id="bhSave">حفظ</button><button class="ch" id="bhCancel">إلغاء</button></div><div id="bhMsg" style="color:#b3261e;min-height:20px;margin-top:6px"></div>';
    }
    o.innerHTML = h;
    var x = $('bhX'); if (x) x.onclick = function () { BF = null; o.remove(); };
    var op = $('bhOpen'); if (op) op.onclick = function () { BF = { t0: nowTs(), hid: hs.length === 1 ? hs[0].id : '', feel: '', who: '', bef: '', edit: '' }; badDraw(); };
    var cn = $('bhCancel'); if (cn) cn.onclick = function () { BF = null; badDraw(); };
    var sb = $('bhSave'); if (sb) sb.onclick = badSave;
    o.onclick = function (e) {
      var t = e.target; if (!t || !t.className || !BF) return;
      var c = String(t.className);
      if (c.indexOf('bhC') >= 0) { BF[t.getAttribute('data-k')] = t.getAttribute('data-v'); badDraw(); }
      else if (c.indexOf('bhH') >= 0) { BF.hid = t.getAttribute('data-id'); badDraw(); }
    };
    var ins = o.querySelectorAll('.bhT'), i;
    for (i = 0; i < ins.length; i++) ins[i].oninput = function () { BF[this.getAttribute('data-k')] = this.value; };
  }
  function badSave() {
    var m = $('bhMsg'), f = BF; if (!f) return;
    ['feel', 'who', 'bef'].forEach(function (k) { f[k] = String(f[k] || '').replace(/\s+/g, ' ').trim(); });
    if (!f.hid) { m.textContent = 'اختار العادة'; return; }
    if (!f.feel || !f.who || !f.bef) { m.textContent = 'جاوب الأسئلة التلاتة (ممكن «مش عارف»)'; return; }
    var b = H().bad;
    if (f.edit) { var i; for (i = 0; i < b.log.length; i++) if (b.log[i].id === f.edit) { b.log[i].hid = f.hid; b.log[i].feel = f.feel; b.log[i].who = f.who; b.log[i].bef = f.bef; } }
    else b.log.push({ id: uid('b'), hid: f.hid, ts: f.t0, d: ymdS(new Date(f.t0)), feel: f.feel, who: f.who, bef: f.bef });
    sv(); BF = null; toastS('اتسجل ✓');
    if ($('hbMg')) { badDraw(); mgDraw(); var ov = $('bhOv'); if (ov) ov.remove(); } else badDraw();
  }

  /* ================= إدارة العادات السيئة + سجلاتها ================= */
  var armDel = '';
  function mgOpen() {
    var old = $('hbMg'); if (old) old.remove();
    var o = document.createElement('div'); o.id = 'hbMg';
    o.style.cssText = 'position:fixed;top:0;right:0;bottom:0;left:0;z-index:97;background:var(--bg);color:var(--tx);overflow:auto;padding:14px';
    document.body.appendChild(o); mgDraw();
  }
  function mgDraw() {
    var o = $('hbMg'); if (!o) return;
    var b = H().bad, h = '', i;
    h += '<div style="display:flex;justify-content:space-between;align-items:center"><b style="font-size:20px">🚫 إدارة العادات السيئة</b><button class="go" id="mgX">تم</button></div>';
    h += '<div style="font-weight:700;margin:12px 0 4px">العادات</div>';
    if (!b.habits.length) h += '<div class="tg">لسه مفيش. ضيف أول عادة تحت.</div>';
    for (i = 0; i < b.habits.length; i++) {
      var x = b.habits[i];
      h += '<div style="border:1px solid rgba(128,128,128,.35);border-radius:10px;padding:8px;margin:6px 0"><input type="text" class="mgN" data-id="' + E(x.id) + '" value="' + E(x.name) + '" style="width:100%">' +
        '<div class="row" style="gap:6px;margin-top:6px;flex-wrap:wrap">' + (x.quit ? '<span class="tg">بطّلتها في ' + ymdS(new Date(x.quit)) + '</span><button class="ch mgQ" data-id="' + E(x.id) + '" data-q="0">رجّعها للتتبع</button>' : '<button class="ch mgQ" data-id="' + E(x.id) + '" data-q="1">بطلتها ✅</button>') +
        '<button class="ch mgD" data-id="' + E(x.id) + '" style="color:#b3261e">' + (armDel === x.id ? 'تأكيد المسح؟' : 'مسح') + '</button></div></div>';
    }
    h += '<div class="row" style="gap:6px;margin:8px 0"><input type="text" id="mgNew" placeholder="اسم عادة جديدة" style="flex:1"><button class="go" id="mgAdd">إضافة</button></div>';
    h += '<div style="font-weight:700;margin:14px 0 4px">اختيارات الأسئلة (افصل بفاصلة)</div>';
    [['feel', 'حاسس بإيه؟'], ['who', 'مين معاك؟'], ['bef', 'كنت بتعمل إيه قبلها؟']].forEach(function (q) {
      h += '<div class="tg" style="margin-top:6px">' + q[1] + '</div><input type="text" class="mgC" data-k="' + q[0] + '" value="' + E((b.ch[q[0]] || []).join('، ')) + '" style="width:100%">';
    });
    h += '<div style="font-weight:700;margin:14px 0 4px">آخر التسجيلات</div>';
    var L = b.log.slice(-40).reverse();
    if (!L.length) h += '<div class="tg">مفيش تسجيلات.</div>';
    for (i = 0; i < L.length; i++) {
      var e = L[i];
      h += '<div style="border-bottom:1px solid rgba(128,128,128,.25);padding:6px 0;font-size:13.5px"><b>' + E(habName(e.hid)) + '</b> · ' + dayTxt(e.ts) + ' ' + tsTxt(e.ts) + '<br>' + E(e.feel) + ' · ' + E(e.who) + ' · ' + E(e.bef) +
        '<div class="row" style="gap:6px;margin-top:4px"><button class="ch mgE" data-id="' + E(e.id) + '">✎ تعديل</button><button class="ch mgL" data-id="' + E(e.id) + '" style="color:#b3261e">' + (armDel === e.id ? 'تأكيد؟' : '🗑') + '</button></div></div>';
    }
    o.innerHTML = h;
    $('mgX').onclick = function () { armDel = ''; o.remove(); };
    $('mgAdd').onclick = function () { var v = $('mgNew').value.replace(/\s+/g, ' ').trim(); if (!v) return; b.habits.push({ id: uid('h'), name: v, quit: 0, ts: nowTs() }); sv(); mgDraw(); fab(); };
    var ns = o.querySelectorAll('.mgN'), cs = o.querySelectorAll('.mgC'), j;
    for (j = 0; j < ns.length; j++) ns[j].onchange = function () { var id = this.getAttribute('data-id'), v = this.value.replace(/\s+/g, ' ').trim(); if (!v) { mgDraw(); return; } b.habits.forEach(function (z) { if (z.id === id) z.name = v; }); sv(); };
    for (j = 0; j < cs.length; j++) cs[j].onchange = function () { var k = this.getAttribute('data-k'), a = this.value.split(/[,،]/).map(function (z) { return z.trim(); }).filter(Boolean); if (a.length) b.ch[k] = a; sv(); mgDraw(); };
    o.onclick = function (ev) {
      var t = ev.target; if (!t || !t.className) return; var c = String(t.className), id = t.getAttribute('data-id');
      if (c.indexOf('mgQ') >= 0) { b.habits.forEach(function (z) { if (z.id === id) z.quit = t.getAttribute('data-q') === '1' ? nowTs() : 0; }); sv(); mgDraw(); fab(); }
      else if (c.indexOf('mgD') >= 0) { if (armDel === id) { b.habits = b.habits.filter(function (z) { return z.id !== id; }); armDel = ''; sv(); fab(); } else { armDel = id; setTimeout(function () { if (armDel === id) { armDel = ''; mgDraw(); } }, 3500); } mgDraw(); }
      else if (c.indexOf('mgL') >= 0) { if (armDel === id) { b.log = b.log.filter(function (z) { return z.id !== id; }); armDel = ''; sv(); } else { armDel = id; setTimeout(function () { if (armDel === id) { armDel = ''; mgDraw(); } }, 3500); } mgDraw(); }
      else if (c.indexOf('mgE') >= 0) {
        var en = null; b.log.forEach(function (z) { if (z.id === id) en = z; });
        if (en) { badOpen(); BF = { t0: en.ts, hid: en.hid, feel: en.feel, who: en.who, bef: en.bef, edit: en.id }; badDraw(); }
      }
    };
  }

  /* ================= سجل عاداتي (تعديل/مسح) ================= */
  function logOpen() {
    var old = $('hbLg'); if (old) old.remove();
    var o = document.createElement('div'); o.id = 'hbLg';
    o.style.cssText = 'position:fixed;top:0;right:0;bottom:0;left:0;z-index:97;background:var(--bg);color:var(--tx);overflow:auto;padding:14px';
    document.body.appendChild(o); logDraw();
  }
  function logDraw() {
    var o = $('hbLg'); if (!o) return;
    var L = H().log.slice(-120).reverse(), h = '<div style="display:flex;justify-content:space-between;align-items:center"><b style="font-size:20px">📖 سجل عاداتي</b><button class="go" id="lgX">تم</button></div>', last = '', i;
    if (!L.length) h += '<div class="tg" style="margin:12px 0">لسه مفيش تسجيلات.</div>';
    for (i = 0; i < L.length; i++) {
      var x = L[i], dk = dayTxt(x.ts);
      if (dk !== last) { h += '<div style="font-weight:700;margin:12px 0 4px">' + dk + '</div>'; last = dk; }
      h += '<div style="border-bottom:1px solid rgba(128,128,128,.25);padding:6px 0"><div class="tg" style="font-size:12px">' + tsTxt(x.f) + ' – ' + tsTxt(x.ts) + '</div><textarea class="lgT" data-id="' + E(x.id) + '" rows="2" style="width:100%">' + E(x.x) + '</textarea><button class="ch lgD" data-id="' + E(x.id) + '" style="color:#b3261e;margin-top:4px">' + (armDel === x.id ? 'تأكيد المسح؟' : '🗑 مسح') + '</button></div>';
    }
    o.innerHTML = h;
    $('lgX').onclick = function () { armDel = ''; o.remove(); };
    var ts = o.querySelectorAll('.lgT'), j;
    for (j = 0; j < ts.length; j++) ts[j].onchange = function () { var id = this.getAttribute('data-id'), v = this.value.replace(/\s+/g, ' ').trim(); if (!v) { logDraw(); return; } H().log.forEach(function (z) { if (z.id === id) z.x = v; }); sv(); toastS('اتحفظ'); };
    o.onclick = function (ev) {
      var t = ev.target; if (!t || !t.className || String(t.className).indexOf('lgD') < 0) return; var id = t.getAttribute('data-id');
      if (armDel === id) { var hh = H(); hh.log = hh.log.filter(function (z) { return z.id !== id; }); armDel = ''; sv(); } else { armDel = id; setTimeout(function () { if (armDel === id) { armDel = ''; logDraw(); } }, 3500); }
      logDraw();
    };
  }

  /* ================= الإعدادات (قسم 🧠 العادات) + زرار سريع ================= */
  function fab() {
    var f = $('hbFab'), b = H().bad, any = b.habits.some(function (x) { return !x.quit; });
    if (!(b.quick && any)) { if (f) f.remove(); return; }
    if (f) return;
    f = document.createElement('button'); f.id = 'hbFab'; f.textContent = '🚫';
    f.style.cssText = 'position:fixed;left:14px;bottom:74px;z-index:70;width:42px;height:42px;border-radius:50%;border:0;background:#475569;color:#fff;font-size:19px;box-shadow:0 3px 12px rgba(0,0,0,.3)';
    f.onclick = badOpen; document.body.appendChild(f);
  }
  function tgl(on) { return on ? 'مشغّل ✓' : 'مقفول'; }
  function setBlock() {
    var h = H(), d = document.createElement('div'); d.id = 'hbSet';
    d.style.cssText = 'margin-top:14px;border-top:1px solid rgba(128,128,128,.3);padding-top:10px';
    d.innerHTML = '<b>🧠 العادات</b><div class="sd" style="font-size:12px;opacity:.75;margin:4px 0 8px">عاداتي: منبه كل فترة من وقت وصولك البيت لوقت النوم (' + f12(clock(S.al && S.al.bed, 1320)) + ' من إعدادات التوقيت) بيسألك عملت إيه، ومينفعش تقفله من غير ما تكتب. التسجيلات بتتجمّع ويحلّلها المساعد.</div>' +
      '<div class="row" style="gap:6px;flex-wrap:wrap"><button class="ch" onclick="HB.tg(\'on\')">متتبع عاداتي: ' + tgl(h.on) + '</button></div>' +
      '<div class="row" style="gap:6px;margin-top:6px;align-items:center"><span>كل</span><input type="number" min="30" max="480" step="15" value="' + h.int + '" style="width:80px" onchange="HB.num(\'int\',this.value,30,480)"><span>دقيقة</span></div>' +
      '<div class="row" style="gap:6px;margin-top:6px;align-items:center"><span>بعد آخر حصة بـ</span><input type="number" min="0" max="240" step="5" value="' + h.trav + '" style="width:80px" onchange="HB.num(\'trav\',this.value,0,240)"><span>دقيقة (الطريق)</span></div>' +
      '<div class="row" style="gap:6px;margin-top:6px;align-items:center"><span>أيام الأجازة بيبدأ من</span><input type="time" value="' + E(h.wake) + '" onchange="HB.wake(this.value)"></div>' +
      '<div class="row" style="gap:6px;margin-top:8px;flex-wrap:wrap"><button class="ch" onclick="HB.log()">📖 سجل عاداتي وتعديله</button><button class="ch" onclick="HB.rep()">🧠 تقرير العادات</button></div>' +
      '<div style="font-weight:700;margin-top:12px">🚫 العادات السيئة</div>' +
      '<div class="row" style="gap:6px;margin-top:6px;flex-wrap:wrap"><button class="ch" onclick="HB.mg()">إدارة العادات السيئة وسجلها</button><button class="ch" onclick="HB.bad()">🔒 فتح التبويب</button><button class="ch" onclick="HB.tg(\'quick\')">زرار سريع: ' + tgl(h.bad.quick) + '</button></div>' +
      '<div style="font-weight:700;margin-top:12px">⏰ منبه الأسباب</div>' +
      '<div class="row" style="gap:6px;margin-top:6px"><button class="ch" onclick="HB.tg(\'rsnSnd\')">يرن بصوت: ' + tgl(h.rsnSnd) + '</button></div><div class="sd" style="font-size:12px;opacity:.75;margin-top:4px">وقته بتعدّله من تبويب التوقيت. بعد ما الوقت يعدي مبيفكرش، بيتراكم على اليوم اللي بعده.</div>';
    return d;
  }
  function redraw() { try { if (typeof window.stDraw === 'function') window.stDraw(); } catch (e) { } }
  window.HB = {
    tg: function (k) {
      var h = H();
      if (k === 'on') h.on = !h.on; else if (k === 'quick') h.bad.quick = !h.bad.quick; else if (k === 'rsnSnd') h.rsnSnd = !h.rsnSnd;
      sv(); sync(); fab(); redraw();
    },
    num: function (k, v, a, b) { var n = Math.round(+v); if (isNaN(n)) return; H()[k] = Math.max(a, Math.min(b, n)); sv(); sync(); redraw(); },
    wake: function (v) { if (!/^\d{1,2}:\d{2}$/.test(v || '')) return; H().wake = v; sv(); sync(); },
    log: logOpen, rep: repOpen, mg: mgOpen, bad: badOpen, alarm: habAlarm, grid: function () { return hbGrid(Date.now()); }, win: function () { return hbWin(T0()); }
  };

  /* ================= الربط بالتطبيق ================= */
  function hook() {
    try {
      if (typeof window.scheduleList === 'function' && !window.scheduleList.__hb) {
        var os = window.scheduleList, w = function () { var out = os.apply(this, arguments); try { addHb(out); } catch (e) { } return out; };
        w.__hb = 1; window.scheduleList = w;
      }
    } catch (e) { }
    try {
      if (window.MZK && !window.MZK.__hb) {
        var om = window.MZK.show;
        window.MZK.show = function (r) { if (r === '#hab') { habAlarm(true); return; } return om.apply(this, arguments); };
        window.MZK.__hb = 1;
      }
    } catch (e) { }
    try {
      if (typeof window.stDraw === 'function' && !window.stDraw.__hb) {
        var od = window.stDraw, wd = function () {
          var r = od.apply(this, arguments);
          try { if (stTab === 'u') { var p = $('stPanel'); if (p && !$('hbSet')) p.appendChild(setBlock()); } } catch (e) { }
          return r;
        };
        wd.__hb = 1; window.stDraw = wd;
      }
    } catch (e) { }
  }
  try { hook(); fab(); } catch (e) { }
  try { window.addEventListener('hashchange', function () { if (location.hash === '#hab') habAlarm(true); }); } catch (e) { }
  try { document.addEventListener('visibilitychange', function () { if (!document.hidden) setTimeout(hbCheck, 800); }); } catch (e) { }
  try { if (location.hash === '#hab') setTimeout(function () { habAlarm(true); }, 300); else setTimeout(hbCheck, 3000); } catch (e) { }
  try { sync(); } catch (e) { }
})();
