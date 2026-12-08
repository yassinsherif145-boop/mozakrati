/* مذاكرتي — إضافات: سجل التطبيق + المساعد الذكي (Gemini) + ملخصات من السجل. ملف منفصل بيتحقن من MainActivity بعد تحميل الصفحة. ES5 عمداً (WebView قديم). */
(function () {
  if (window.__mzkAI) return;
  window.__mzkAI = 1;
  var AI_VER = 2, LK = 'mzk_ailog', KK = 'mzk_gkey', MK = 'mzk_gmodel', OK = 'mzk_logoff', DK = 'mzk_aidays';
  function $(i) { return document.getElementById(i); }
  function pad(n) { return n < 10 ? '0' + n : '' + n; }
  function stamp(t) { var d = new Date(t || Date.now()); return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate()) + ' ' + pad(d.getHours()) + ':' + pad(d.getMinutes()) + ':' + pad(d.getSeconds()); }
  function E(s) { return String(s == null ? '' : s).replace(/[&<>"]/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]; }); }
  function digits(s) { return String(s).replace(/[\u0660-\u0669]/g, function (c) { return c.charCodeAt(0) - 1632; }).replace(/[\u06F0-\u06F9]/g, function (c) { return c.charCodeAt(0) - 1776; }); }

  /* ================= السجل (سلبي: بيسجّل بس، مش بيغيّر سلوك) ================= */
  var LG = [];
  try { LG = JSON.parse(localStorage.getItem(LK) || '[]') || []; } catch (e) { LG = []; }
  var ft = null;
  function flush() {
    ft = null;
    try {
      var s = JSON.stringify(LG);
      while (s.length > 300000 && LG.length > 100) { LG.splice(0, Math.ceil(LG.length / 5)); s = JSON.stringify(LG); }
      localStorage.setItem(LK, s);
    } catch (e) { }
  }

  /* أرشيف يومي مضغوط (بيعيش سنة) — بيتبني من نفس السجل، للملخصات الأسبوعية/الشهرية/السنوية */
  var DY = {}, dt = null;
  try { DY = JSON.parse(localStorage.getItem(DK) || '{}') || {}; } catch (e) { DY = {}; }
  var FL = { toggle: 'علّم مهمة', delItem: 'مسح مهمة', addSub: 'أضاف جزء', togSub: 'علّم جزء', addKid: 'أضاف مهمة صغيرة', togKid: 'علّم مهمة صغيرة', addItem: 'أضاف مهمة', eiSave: 'عدّل مهمة', eiDel: 'مسح مهمة من التعديل', tmStart: 'بدأ عدّاد', tmPause: 'وقف عدّاد مؤقت', tmResume: 'كمّل عدّاد', tmStop: 'ضغط إيقاف العدّاد', tmFin: 'خلّص جزء بالعدّاد', brkTog: 'استراحة', trPlant: 'زرع شجرة', sweep: 'راجع المتأخر', showAlarm: 'المنبه رن', alStart: 'قال ابتديت شغل', alLater: 'أجّل المنبه', rsSave: 'كتب سبب', pendSave: 'كتب سبب متأخر', weeklyScreen: 'فتح السجل الأسبوعي', wkFin: 'خلّص السجل الأسبوعي', restoreMiss: 'استرجع متأخر', redoDone: 'رجّع مهمة' };
  var IMP = { tmFin: 1, tmStop: 1, rsSave: 1, pendSave: 1, wkFin: 1, addItem: 1, eiSave: 1, eiDel: 1, delItem: 1, restoreMiss: 1, redoDone: 1, trPlant: 1, alStart: 1 };
  function dayFlush() {
    dt = null;
    try {
      var ks = Object.keys(DY).sort();
      while (ks.length > 400) delete DY[ks.shift()];
      var s = JSON.stringify(DY);
      while (s.length > 900000 && ks.length > 30) { delete DY[ks.shift()]; s = JSON.stringify(DY); }
      localStorage.setItem(DK, s);
    } catch (e) { }
  }
  function dayRec(ty, msg, n) {
    try {
      var k = iso(new Date(n)), d = DY[k];
      if (!d) d = DY[k] = { f: {}, e: [], x: 0, a: n, z: n };
      d.z = n;
      var hm = pad(new Date(n).getHours()) + ':' + pad(new Date(n).getMinutes());
      if (ty === 'fn') {
        var nm = msg.split('(')[0];
        if (FL[nm]) d.f[nm] = (d.f[nm] || 0) + 1;
        if (IMP[nm] && d.e.length < 25) d.e.push(hm + ' ' + msg.slice(0, 90));
      } else if (ty === 'ai' && (msg.indexOf('added') === 0 || msg.indexOf('summary') === 0)) {
        if (d.e.length < 25) d.e.push(hm + ' مساعد: ' + msg.slice(0, 90));
      } else if (ty === 'ERR') {
        d.x++; if (d.e.length < 25) d.e.push(hm + ' خطأ: ' + msg.slice(0, 90));
      }
      if (!dt) dt = setTimeout(dayFlush, 3000);
    } catch (e) { }
  }

  function lg(ty, msg) {
    try {
      if (localStorage.getItem(OK) === '1') return;
      msg = String(msg); if (msg.length > 300) msg = msg.slice(0, 300) + '…';
      var n = Date.now(), l = LG[LG.length - 1];
      dayRec(ty, msg, n);
      if (l && l[1] === ty && l[2] === msg && n - l[4] < 60000) { l[3]++; l[4] = n; }
      else LG.push([n, ty, msg, 1, n]);
      if (LG.length > 1500) LG.splice(0, 200);
      if (!ft) ft = setTimeout(flush, 1500);
    } catch (e) { }
  }
  window.addEventListener('pagehide', function () { flush(); dayFlush(); });
  document.addEventListener('visibilitychange', function () { lg('app', document.hidden ? 'hidden' : 'visible'); if (document.hidden) { flush(); dayFlush(); } });
  function dig() {
    var o = [];
    try { o.push('ver' + APP_VER); } catch (e) { }
    try { o.push('items:' + S.items.length); } catch (e) { }
    try { if (S.run) o.push('run:' + S.run.id + '/' + S.run.i + '/' + S.run.j); } catch (e) { }
    try { if (S.brk) o.push('brk'); } catch (e) { }
    try { if (S.pz) o.push('pz'); } catch (e) { }
    try { o.push('hash:' + location.hash); } catch (e) { }
    return o.join(' ');
  }
  function ar(a) {
    var o = [];
    for (var i = 0; i < a.length && i < 4; i++) {
      var v = a[i], s;
      try {
        if (v == null) s = String(v);
        else if (typeof v === 'string') s = v.length > 40 ? v.slice(0, 40) + '…' : v;
        else if (typeof v === 'number' || typeof v === 'boolean') s = String(v);
        else if (typeof v === 'function') s = 'fn';
        else if (v.nodeType) s = '<el>';
        else { s = JSON.stringify(v); if (s.length > 60) s = s.slice(0, 60) + '…'; }
      } catch (e) { s = '?'; }
      o.push(s);
    }
    return o.join(',');
  }
  window.addEventListener('error', function (e) { lg('ERR', (e.message || '') + ' @' + String(e.filename || '').split('/').pop() + ':' + e.lineno + ':' + e.colno + ' | ' + dig()); });
  window.addEventListener('unhandledrejection', function (e) { var r = e && e.reason; lg('ERR', 'promise: ' + (r && r.message ? r.message : String(r)) + ' | ' + dig()); });
  window.addEventListener('online', function () { lg('app', 'online'); });
  window.addEventListener('offline', function () { lg('app', 'offline'); });
  window.addEventListener('hashchange', function () { lg('nav', location.hash); });
  ['error', 'warn'].forEach(function (k) {
    try { var o = console[k]; console[k] = function () { lg(k === 'error' ? 'ERR' : 'WARN', 'console: ' + ar(arguments)); return o.apply(console, arguments); }; } catch (e) { }
  });
  document.addEventListener('click', function (e) {
    try {
      var t = e.target, n = 0;
      while (t && t !== document.body && n < 5 && !(t.tagName === 'BUTTON' || t.tagName === 'A' || t.tagName === 'LABEL' || (t.getAttribute && t.getAttribute('onclick')))) { t = t.parentNode; n++; }
      if (!t || t === document.body) return;
      var tx = (t.textContent || '').replace(/\s+/g, ' ').trim().slice(0, 24);
      lg('tap', (t.id ? '#' + t.id + ' ' : '') + tx);
    } catch (x) { }
  }, true);

  var FN = ['toggle', 'delItem', 'addSub', 'setSub', 'togSub', 'addKid', 'togKid', 'delKid', 'delSub', 'setType', 'addItem', 'editItem', 'eiSave', 'eiDel', 'exAddDay', 'exDelDay', 'exSetDue', 'tmStart', 'tmPause', 'tmPauseSilent', 'brkTog', 'tmEndBreak', 'tmStop', 'tmStopDo', 'tmResume', 'tmFin', 'trPlant', 'sweep', 'showAlarm', 'alStart', 'alLater', 'closeAlarm', 'reasonScreen', 'rsSave', 'pendScreen', 'pendSave', 'pendGo', 'pendLater', 'weeklyScreen', 'wkFin', 'wkLater', 'expo', 'impo', 'updApply', 'restoreMiss', 'redoDone', 'rmTog', 'wSet', 'nativeSync', 'patEval', 'ntToggle', 'wrSet', 'ppDel', 'wrDel', 'delTl', 'delBrl', 'apxEdit', 'forOpen', 'notifPayload', 'route', 'enterTest', 'exitTest'];
  function wrap(n) {
    var f = window[n];
    if (typeof f !== 'function' || f.__w) return;
    var w = function () {
      lg('fn', n + '(' + ar(arguments) + ')');
      try {
        var r = f.apply(this, arguments);
        if (n === 'notifPayload') { try { lg('notif', 'tasks:' + (r && r.tasks ? r.tasks.length : '?') + (r && r.hush ? ' hush' : '') + (r && r.rest ? ' rest' : '')); } catch (e) { } }
        return r;
      } catch (e) { lg('ERR', n + ': ' + (e && e.message) + ' | ' + dig()); throw e; }
    };
    w.__w = 1;
    try { window[n] = w; } catch (e) { }
  }
  FN.forEach(wrap);

  /* تسجيل نداءات الجافا (Android.*) عن طريق Proxy — لو فشل بنسيبها زي ما هي */
  try {
    if (window.Android && typeof Proxy === 'function') {
      var A = window.Android, SK = { saveState: 1, loadState: 1, pageOk: 1, watchLog: 1, usageData: 1, appsList: 1, apkStatus: 1, watchStatus: 1, dndOk: 1, toneName: 1, apkVer: 1 };
      var P = new Proxy(A, {
        get: function (t, k) {
          var v = t[k];
          if (typeof v === 'function' && typeof k === 'string' && !SK[k]) {
            return function () {
              try { lg('java', k + '(' + ar(arguments) + ')'); } catch (e) { }
              return v.apply(t, arguments);
            };
          }
          if (typeof v === 'function') return function () { return v.apply(t, arguments); };
          return v;
        }
      });
      window.Android = P;
      if (window.Android !== P) lg('app', 'proxy-not-installed');
    }
  } catch (e) { lg('ERR', 'proxy: ' + (e && e.message)); }
  lg('app', 'start v' + (function () { try { return APP_VER; } catch (e) { return '?'; } })() + ' ai' + AI_VER);

  /* ================= واجهة السجل ================= */
  function logText(n) {
    var a = n ? LG.slice(-n) : LG, o = [];
    for (var i = 0; i < a.length; i++) { var l = a[i]; o.push(stamp(l[0]) + ' ' + l[1] + ' ' + l[2] + (l[3] > 1 ? ' ×' + l[3] : '')); }
    var h = 'مذاكرتي — سجل التطبيق | ' + stamp() + ' | ' + dig();
    try { if (window.Android && Android.apkVer) h += ' | APK ' + Android.apkVer(); } catch (e) { }
    return h + '\n' + o.join('\n');
  }
  function closeOv(id) { var o = $(id); if (o) o.remove(); }
  function logOpen() {
    flush(); closeOv('aiLg');
    var o = document.createElement('div'); o.id = 'aiLg';
    o.style.cssText = 'position:fixed;inset:0;z-index:99;background:rgba(0,0,0,.6);display:flex;align-items:center;justify-content:center;padding:14px';
    o.innerHTML = '<div style="background:var(--sf);color:var(--tx);border-radius:14px;padding:12px;width:100%;max-width:520px"><div style="font-weight:800;margin-bottom:6px">سجل التطبيق (' + LG.length + ' سطر)</div><textarea id="aiLgT" readonly rows="15" style="width:100%;font-size:11px;direction:ltr"></textarea><div class="row" style="margin-top:8px;gap:6px;flex-wrap:wrap"><button class="go" id="aiLgC1">نسخ آخر 150</button><button class="ch" id="aiLgC2">نسخ الكل</button><button class="ch" id="aiLgX" style="color:var(--rd)">مسح</button><button class="ch" id="aiLgQ">قفل</button></div></div>';
    document.body.appendChild(o);
    var ta = $('aiLgT'); ta.value = logText(150);
    function cp(n) { ta.value = logText(n); ta.select(); try { document.execCommand('copy'); } catch (e) { } try { toast('اتنسخ'); } catch (e) { } }
    $('aiLgC1').onclick = function () { cp(150); };
    $('aiLgC2').onclick = function () { cp(0); };
    $('aiLgX').onclick = function () { LG = []; flush(); ta.value = ''; try { toast('اتمسح'); } catch (e) { } };
    $('aiLgQ').onclick = function () { closeOv('aiLg'); };
  }

  /* ================= Gemini ================= */
  var DAYS = ['الأحد', 'الاثنين', 'الثلاثاء', 'الأربعاء', 'الخميس', 'الجمعة', 'السبت'];
  function today() { try { return mid(NOW()); } catch (e) { var d = new Date(); d.setHours(0, 0, 0, 0); return d; } }
  function iso(d) { return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate()); }
  function validIso(s) {
    var m = /^(\d{4})-(\d{2})-(\d{2})$/.exec(s || ''); if (!m) return false;
    var d = new Date(+m[1], +m[2] - 1, +m[3]); return d.getFullYear() === +m[1] && d.getMonth() === +m[2] - 1 && d.getDate() === +m[3];
  }
  function parseDMY(s) {
    s = digits(s).trim(); if (!s) return '';
    if (validIso(s)) return s;
    var m = /^(\d{1,2})\s*[\/\-.]\s*(\d{1,2})(?:\s*[\/\-.]\s*(\d{2,4}))?$/.exec(s); if (!m) return '';
    var dd = +m[1], mm = +m[2], t = today(), y = m[3] ? +m[3] : t.getFullYear();
    if (y < 100) y += 2000;
    var r = y + '-' + pad(mm) + '-' + pad(dd); if (!validIso(r)) return '';
    if (!m[3] && r < iso(t)) { r = (y + 1) + '-' + pad(mm) + '-' + pad(dd); if (!validIso(r)) return ''; }
    return r;
  }
  function fmtDMY(s) { if (!validIso(s)) return ''; var p = s.split('-'); return +p[2] + '/' + +p[1] + '/' + p[0]; }
  function subjNames() { try { return S.subjects.map(function (x) { return { id: x.id, name: x.name }; }); } catch (e) { return []; } }
  function sysPrompt() {
    var t = today(), sj = subjNames().map(function (x) { return x.name; });
    return 'You are the planning assistant inside a student\'s study app. Convert the student\'s messy message (Egyptian Arabic / Italian / English mixed; it may also be a photo of a timetable, notebook page or teacher\'s message) into structured tasks.\n' +
      'Today is ' + iso(t) + ' (' + DAYS[t.getDay()] + '). Dates are written DAY/MONTH or DAY/MONTH/YEAR (day first; Arabic-Indic digits possible). If the year is missing use the nearest upcoming date. A weekday name (e.g. "يوم الخميس") means the next such day after today.\n' +
      'Types: "exam" = verifica / interrogazione / test / امتحان / اختبار. "hw" = homework / compito / واجب.\n' +
      'The student\'s subjects: ' + JSON.stringify(sj) + '. Put the EXACT matching name in "subject", or "" if none matches.\n' +
      'Rules: NEVER invent tasks, dates or topics that are not in the input. If a date is missing, leave "date" empty and explain in "unclear". "topics" = the chapters/lessons/exercises mentioned for that task, in the original wording, one per element. "title" is short (kind + subject, e.g. "Verifica Italiano"). "note" = anything else useful from the input, or "".\n' +
      'Reply ONLY with JSON: {"items":[{"type":"exam|hw","title":"","subject":"","date":"YYYY-MM-DD","topics":[],"note":""}],"unclear":""}. If the input has no tasks return {"items":[],"unclear":"reason in Arabic"}. Write "unclear" and "note" in Egyptian Arabic.';
  }
  /* o = {sys: نص تعليمات بديل, json: false لو الرد نص عادي} */
  function gem(parts, cb, o) {
    var key = ''; try { key = localStorage.getItem(KK) || ''; } catch (e) { }
    if (!key) return cb({ nokey: 1 });
    var models = [(localStorage.getItem(MK) || 'gemini-2.5-flash'), 'gemini-2.5-flash-lite'], i = 0;
    var sp = (o && o.sys) ? o.sys : sysPrompt(), gc = { temperature: 0.2 };
    if (!o || o.json !== false) gc.responseMimeType = 'application/json';
    (function go() {
      var m = models[i], url = 'https://generativelanguage.googleapis.com/v1beta/models/' + m + ':generateContent?key=' + encodeURIComponent(key);
      var body = JSON.stringify({ systemInstruction: { parts: [{ text: sp }] }, contents: [{ role: 'user', parts: parts }], generationConfig: gc });
      var ctl = null, to = null; try { ctl = new AbortController(); to = setTimeout(function () { ctl.abort(); }, 50000); } catch (e) { }
      lg('ai', 'gemini ' + m + ' req ' + body.length + ' chars');
      var opt = { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: body }; if (ctl) opt.signal = ctl.signal;
      fetch(url, opt).then(function (r) { clearTimeout(to); return r.text().then(function (t) { return { s: r.status, t: t }; }); }).then(function (r) {
        lg('ai', 'gemini ' + m + ' status ' + r.s);
        if ((r.s === 429 || r.s === 503 || r.s === 404) && i < models.length - 1) { i++; return go(); }
        if (r.s !== 200) { var em = ''; try { em = JSON.parse(r.t).error.message; } catch (e) { } lg('ERR', 'gemini ' + r.s + ' ' + String(em).slice(0, 140)); return cb({ status: r.s, msg: em }); }
        var tx = ''; try { tx = JSON.parse(r.t).candidates[0].content.parts.map(function (p) { return p.text || ''; }).join(''); } catch (e) { }
        cb(null, tx);
      }).catch(function (e) { clearTimeout(to); lg('ERR', 'gemini net: ' + (e && e.message)); cb({ net: 1, msg: String(e && e.message) }); });
    })();
  }
  function errMsg(e) {
    if (e.nokey) return 'حط مفتاح Gemini الأول.';
    if (e.net) return 'مفيش اتصال بالنت (أو الطلب اتأخر). جرّب تاني.';
    if (e.status === 400 || e.status === 403) return 'المفتاح مش مقبول. تأكد إنه منسوخ صح.';
    if (e.status === 429) return 'خلصت الكوتة المجانية دلوقتي. استنى شوية وجرّب تاني.';
    return 'حصلت مشكلة (' + (e.status || '؟') + '). السجل اتسجّل فيه التفاصيل.';
  }
  function parseJson(tx) {
    tx = String(tx || '').replace(/^\s*```(?:json)?/i, '').replace(/```\s*$/, '').trim();
    try { return JSON.parse(tx); } catch (e) { }
    var a = tx.indexOf('{'), b = tx.lastIndexOf('}');
    if (a >= 0 && b > a) { try { return JSON.parse(tx.slice(a, b + 1)); } catch (e) { } }
    return null;
  }
  function nz(s) { return String(s || '').toLowerCase().replace(/[\s\u064B-\u065F]/g, ''); }
  function matchSubj(name, title) {
    var L = subjNames(), a = nz(name), b = nz(title), i;
    for (i = 0; i < L.length; i++) { if (a && nz(L[i].name) === a) return L[i].id; }
    for (i = 0; i < L.length; i++) { var n = nz(L[i].name); if (n && a && (n.indexOf(a) >= 0 || a.indexOf(n) >= 0)) return L[i].id; }
    for (i = 0; i < L.length; i++) { var n2 = nz(L[i].name); if (n2 && b && b.indexOf(n2) >= 0) return L[i].id; }
    return '';
  }
  function dupOf(ty, d, sid, title) {
    try { return S.items.some(function (x) { return !x.m && !x.done && x.type === ty && x.due === d && nz(x.title) === nz(title); }); } catch (e) { return false; }
  }

  /* ================= المعاينة والإضافة ================= */
  var ROWS = [];
  function openPreview(js) {
    closeOv('aiPv'); ROWS = [];
    var it = (js && js.items && js.items.length) ? js.items : [], t0 = iso(today());
    var o = document.createElement('div'); o.id = 'aiPv';
    o.style.cssText = 'position:fixed;inset:0;z-index:99;background:rgba(0,0,0,.6);display:flex;align-items:flex-start;justify-content:center;padding:12px;overflow:auto';
    var h = '<div style="background:var(--sf);color:var(--tx);border-radius:14px;padding:12px;width:100%;max-width:560px"><div style="font-weight:800;font-size:17px;margin-bottom:4px">راجع قبل الإضافة</div>';
    if (js && js.unclear) h += '<div style="font-size:13px;background:rgba(245,158,11,.15);border-radius:8px;padding:6px 8px;margin:4px 0">⚠ ' + E(js.unclear) + '</div>';
    if (!it.length) h += '<div style="margin:8px 0">مفيش مهام اتفهمت من الكلام ده. اكتبها بشكل أوضح (النوع + التاريخ).</div>';
    var subs = subjNames();
    for (var i = 0; i < it.length; i++) {
      var x = it[i], ty = x.type === 'hw' ? 'hw' : 'exam', d = validIso(x.date) ? x.date : '', title = String(x.title || ''), sid = matchSubj(x.subject, title);
      var tp = (x.topics || []).filter(function (z) { return z && String(z).trim(); }).map(String);
      var warn = [];
      if (!d) warn.push('التاريخ ناقص'); else if (d < t0) warn.push('التاريخ فات');
      if (d && dupOf(ty, d, sid, title)) warn.push('فيه مهمة شبهها موجودة');
      ROWS.push({ ok: !warn.length });
      h += '<div style="border:1px solid rgba(128,128,128,.35);border-radius:10px;padding:8px;margin:8px 0"><label style="display:flex;gap:6px;align-items:center;font-weight:700"><input type="checkbox" id="aiC' + i + '"' + (warn.length ? '' : ' checked') + '> مهمة ' + (i + 1) + '</label>' +
        (warn.length ? '<div style="color:#dc2626;font-size:12px;margin:2px 0">⚠ ' + warn.join(' · ') + '</div>' : '') +
        '<div class="row" style="gap:6px;margin-top:6px"><select id="aiT' + i + '"><option value="exam"' + (ty === 'exam' ? ' selected' : '') + '>امتحان</option><option value="hw"' + (ty === 'hw' ? ' selected' : '') + '>واجب</option></select>' +
        '<select id="aiS' + i + '"><option value="">— المادة —</option>' + subs.map(function (s) { return '<option value="' + E(s.id) + '"' + (s.id === sid ? ' selected' : '') + '>' + E(s.name) + '</option>'; }).join('') + '</select></div>' +
        '<input type="text" id="aiN' + i + '" value="' + E(title) + '" style="width:100%;margin-top:6px" placeholder="اسم المهمة">' +
        '<input type="text" id="aiD' + i + '" value="' + E(fmtDMY(d)) + '" style="width:100%;margin-top:6px;direction:ltr" placeholder="التاريخ: يوم/شهر/سنة  مثال 9/12/2026">' +
        '<textarea id="aiP' + i + '" rows="3" style="width:100%;margin-top:6px" placeholder="الأجزاء / الدروس (سطر لكل جزء)">' + E(tp.join('\n')) + '</textarea>' +
        (x.note ? '<div style="font-size:12px;opacity:.75;margin-top:4px">📝 ' + E(x.note) + '</div>' : '') + '</div>';
    }
    h += '<div class="row" style="gap:8px;margin-top:8px"><button class="go" id="aiOk"' + (it.length ? '' : ' disabled') + '>إضافة المحدد</button><button class="ch" id="aiNo">إلغاء</button></div><div style="font-size:12px;opacity:.7;margin-top:6px">مش هيتضاف أي حاجة غير اللي تعلّم عليه وتوافق.</div></div>';
    o.innerHTML = h; document.body.appendChild(o);
    $('aiNo').onclick = function () { closeOv('aiPv'); };
    $('aiOk').onclick = applyRows;
  }
  function dist(tp, k) { var out = [], n = tp.length, m = Math.min(k, n), q; for (q = 0; q < m; q++) out.push(tp.slice(Math.floor(q * n / m), Math.floor((q + 1) * n / m)).join('، ')); while (out.length < k) out.push(''); return out; }
  function addOne(r) {
    var tEl = $('title'); if (!tEl) return 'مفيش نموذج إضافة';
    var before = S.items.length, big = r.ty === 'hw' && r.tp.length >= 2;
    try {
      type = r.ty; subj = r.sid || null; exDate = r.d || ''; size = big ? 'b' : 's'; exPT = [];
      tEl.value = r.title;
    } catch (e) { lg('ERR', 'ai set form: ' + e.message); return 'فشل تجهيز النموذج'; }
    try { addItem(); } catch (e) { lg('ERR', 'ai addItem: ' + e.message); return 'فشلت الإضافة'; }
    if (S.items.length <= before) return 'التطبيق رفض الإضافة (راجع المادة والتاريخ)';
    var n = S.items[S.items.length - 1];
    if (r.tp.length) {
      if (n.subs && n.subs.length) { var ch = dist(r.tp, n.subs.length); for (var q = 0; q < n.subs.length; q++) n.subs[q].t = ch[q]; }
      else if (r.ty === 'exam') { var sfx = ' — ' + r.tp.join('، '); n.title = (n.title + sfx).slice(0, 90); }
    }
    try { save(); draw(); } catch (e) { }
    lg('ai', 'added ' + r.ty + ' "' + r.title + '" ' + r.d + ' parts:' + (n.subs ? n.subs.length : 0));
    return '';
  }
  function applyRows() {
    var ok = 0, bad = [], i;
    for (i = 0; i < ROWS.length; i++) {
      var c = $('aiC' + i); if (!c || !c.checked) continue;
      var r = { ty: $('aiT' + i).value, sid: $('aiS' + i).value, title: $('aiN' + i).value.trim(), d: parseDMY($('aiD' + i).value), tp: $('aiP' + i).value.split('\n').map(function (z) { return z.trim(); }).filter(Boolean) };
      if (!r.title) { bad.push('مهمة ' + (i + 1) + ': الاسم فاضي'); continue; }
      if (!r.d) { bad.push('مهمة ' + (i + 1) + ': التاريخ غلط'); continue; }
      if (r.ty === 'hw' && !r.sid) { bad.push('مهمة ' + (i + 1) + ': اختار المادة'); continue; }
      var er = addOne(r); if (er) bad.push('مهمة ' + (i + 1) + ': ' + er); else { ok++; c.checked = false; }
    }
    if (bad.length) { try { toast(bad[0] + (bad.length > 1 ? ' (+' + (bad.length - 1) + ')' : '')); } catch (e) { } if (ok === 0) return; }
    closeOv('aiPv'); closeOv('aiMain');
    try { toast('اتضاف ' + ok + (ok === 1 ? ' مهمة ✓' : ' مهام ✓')); } catch (e) { }
  }

  /* ================= ملخصات من السجل ================= */
  /* بيجمّع الأرشيف اليومي لفترة. أكتر من 62 يوم = تجميع شهري (عشان الحجم). */
  function digest(days, full) {
    var ks = Object.keys(DY).sort(), t = today(), f = new Date(t.getTime()); f.setDate(f.getDate() - (days - 1));
    var from = iso(f), to = iso(t), first = ks[0] || '', use = [], i, k, d, nm, o = [];
    for (i = 0; i < ks.length; i++) if (ks[i] >= from && ks[i] <= to) use.push(ks[i]);
    o.push('تغطية السجل: أول يوم مسجّل ' + (first || 'مفيش') + ' | الفترة المطلوبة ' + from + ' لحد ' + to + ' | أيام فيها سجل: ' + use.length + ' من ' + days);
    if (days > 62) {
      var M = {}, mk;
      for (i = 0; i < use.length; i++) {
        k = use[i]; d = DY[k]; mk = k.slice(0, 7); if (!M[mk]) M[mk] = { n: 0, x: 0, f: {} };
        M[mk].n++; M[mk].x += d.x || 0;
        for (nm in d.f) M[mk].f[nm] = (M[mk].f[nm] || 0) + d.f[nm];
      }
      Object.keys(M).sort().forEach(function (m) {
        var p = [], q; for (q in M[m].f) p.push((FL[q] || q) + '×' + M[m].f[q]);
        o.push(m + ' (فتح التطبيق ' + M[m].n + ' يوم): ' + (p.join('، ') || 'مفيش أحداث') + (M[m].x ? ' | أخطاء:' + M[m].x : ''));
      });
      return o.join('\n');
    }
    for (i = 0; i < use.length; i++) {
      k = use[i]; d = DY[k];
      var p = [], q; for (q in d.f) p.push((FL[q] || q) + '×' + d.f[q]);
      var dn = ''; try { dn = DAYS[new Date(k + 'T12:00:00').getDay()]; } catch (e) { }
      o.push(k + ' (' + dn + '): ' + (p.join('، ') || 'مفيش أحداث مهمة') + (d.x ? ' | أخطاء:' + d.x : ''));
      if (full) for (var j = 0; j < d.e.length; j++) o.push('   ' + d.e[j]);
    }
    return o.join('\n');
  }
  function sumSys(dg) {
    return 'You answer questions about ONE student\'s activity in his study app, using ONLY the activity-log digest below. Never guess, never invent numbers, tasks, dates or reasons.\n' +
      'The log records only: button taps, adding/ticking/deleting tasks and parts, timer start/pause/stop/finish, breaks, trees planted, alarms (rang / later / started), written reasons, the weekly review, assistant additions, and errors. It does NOT record study minutes, subject names, text of notes, or phone-app usage minutes.\n' +
      'If the digest does not contain the answer: start with "معنديش فكرة", then say in one short line WHY (e.g. no log for that period, the log began on a later date, or that kind of event is not recorded) and what must be added to the app\'s logging to know it.\n' +
      'Reply in short, organised Egyptian Arabic plain text (short lines, no markdown tables, no ** marks). When asked for a summary: group by day or by week, state counts exactly as in the digest, and mention days with no log as "مفيش سجل".\n' +
      'Today is ' + iso(today()) + ' (' + DAYS[today().getDay()] + ').\n--- DIGEST ---\n' + dg;
  }
  function aiSum() {
    closeOv('aiSum');
    var o = document.createElement('div'); o.id = 'aiSum';
    o.style.cssText = 'position:fixed;inset:0;z-index:99;background:rgba(0,0,0,.6);display:flex;align-items:center;justify-content:center;padding:14px';
    o.innerHTML = '<div style="background:var(--sf);color:var(--tx);border-radius:16px;padding:14px;width:100%;max-width:520px;max-height:92vh;overflow:auto"><div style="display:flex;justify-content:space-between;align-items:center"><b style="font-size:18px">📊 ملخص من السجل</b><button class="ch" id="smQ">قفل</button></div>' +
      '<div style="font-size:12px;opacity:.75;margin:6px 0">بيتعمل من سجل التطبيق بس. اللي مش مسجّل بيقولك إنه معندوش فكرة.</div>' +
      '<input type="text" id="smQs" style="width:100%" placeholder="سؤال (اختياري) — فاضي = ملخص عام">' +
      '<div class="row" style="gap:6px;margin:8px 0;flex-wrap:wrap"><button class="go" id="smW">آخر أسبوع</button><button class="ch" id="smM">آخر شهر</button><button class="ch" id="smY">آخر سنة</button></div>' +
      '<div id="smOut" style="font-size:14px;margin-top:6px;white-space:pre-wrap;line-height:1.7"></div></div>';
    document.body.appendChild(o);
    $('smQ').onclick = function () { closeOv('aiSum'); };
    function run(days) {
      var q = $('smQs').value.trim(), out = $('smOut'), dg = digest(days, true);
      if (dg.length > 70000) dg = digest(days, false);
      out.textContent = '⏳ بجمع السجل…';
      lg('ai', 'summary ' + days + 'd' + (q ? ' q' : ''));
      gem([{ text: q || 'لخّصلي اللي حصل في الفترة دي بتنظيم.' }], function (e, t) {
        if (e) { out.textContent = errMsg(e); return; }
        out.textContent = String(t || '').trim() || 'الرد فاضي. جرّب تاني.';
      }, { sys: sumSys(dg), json: false });
    }
    $('smW').onclick = function () { run(7); };
    $('smM').onclick = function () { run(30); };
    $('smY').onclick = function () { run(365); };
  }

  /* ================= شاشة المساعد ================= */
  var IMG = null;
  function shrink(file, cb) {
    var r = new FileReader();
    r.onload = function () {
      var im = new Image();
      im.onload = function () {
        var s = Math.min(1, 1400 / Math.max(im.width, im.height)), c = document.createElement('canvas');
        c.width = Math.round(im.width * s); c.height = Math.round(im.height * s);
        c.getContext('2d').drawImage(im, 0, 0, c.width, c.height);
        cb(null, c.toDataURL('image/jpeg', 0.82).split(',')[1]);
      };
      im.onerror = function () { cb('bad'); };
      im.src = r.result;
    };
    r.onerror = function () { cb('bad'); };
    r.readAsDataURL(file);
  }
  function hasKey() { try { return !!localStorage.getItem(KK); } catch (e) { return false; } }
  function aiOpen() {
    closeOv('aiMain'); IMG = null;
    var o = document.createElement('div'); o.id = 'aiMain';
    o.style.cssText = 'position:fixed;inset:0;z-index:98;background:rgba(0,0,0,.55);display:flex;align-items:center;justify-content:center;padding:14px';
    o.innerHTML = '<div style="background:var(--sf);color:var(--tx);border-radius:16px;padding:14px;width:100%;max-width:520px"><div style="display:flex;justify-content:space-between;align-items:center"><b style="font-size:18px">✨ المساعد</b><span><button class="ch" id="aiSm">📊 ملخص</button> <button class="ch" id="aiQ">قفل</button></span></div>' +
      (hasKey() ? '' : '<div style="font-size:13px;margin:8px 0;background:rgba(245,158,11,.15);border-radius:8px;padding:8px">محتاج مفتاح Gemini (مجاني) من aistudio.google.com/apikey<br><input type="text" id="aiK" placeholder="الصق المفتاح هنا" style="width:100%;direction:ltr;margin-top:6px"><button class="go" id="aiKs" style="margin-top:6px">حفظ المفتاح</button></div>') +
      '<div style="font-size:13px;opacity:.8;margin:6px 0">اكتب أو اتكلم (ميكروفون الكيبورد) أو صوّر: امتحانات وواجبات بتواريخها وأجزائها، حتى لو ملخبطة.</div>' +
      '<textarea id="aiTx" rows="6" style="width:100%" placeholder="مثال: عندي verifica ايطالي يوم 9/12 فيها الدرس 3 و 4 و 5..."></textarea>' +
      '<div class="row" style="gap:8px;margin-top:8px;align-items:center;flex-wrap:wrap"><label class="ch" style="cursor:pointer">📷 صورة<input type="file" id="aiImg" accept="image/*" hidden></label><span id="aiImS" style="font-size:12px;opacity:.8"></span><button class="go" id="aiGo" style="margin-right:auto">ابعت</button></div>' +
      '<div id="aiSt" style="font-size:13px;margin-top:8px;min-height:18px"></div></div>';
    document.body.appendChild(o);
    $('aiQ').onclick = function () { closeOv('aiMain'); };
    $('aiSm').onclick = aiSum;
    if ($('aiKs')) $('aiKs').onclick = function () { var v = $('aiK').value.trim(); if (!v) return; try { localStorage.setItem(KK, v); } catch (e) { } lg('ai', 'key saved'); aiOpen(); };
    $('aiImg').onchange = function () {
      var f = this.files && this.files[0]; if (!f) return;
      $('aiImS').textContent = 'بجهّز الصورة…';
      shrink(f, function (e, b64) { if (e) { IMG = null; $('aiImS').textContent = 'الصورة مش مقروءة'; return; } IMG = b64; $('aiImS').textContent = '✓ صورة جاهزة'; });
    };
    $('aiGo').onclick = function () {
      var tx = $('aiTx').value.trim();
      if (!tx && !IMG) { $('aiSt').textContent = 'اكتب حاجة أو صوّر.'; return; }
      var parts = [{ text: tx || '(اقرأ الصورة المرفقة)' }]; if (IMG) parts.push({ inlineData: { mimeType: 'image/jpeg', data: IMG } });
      var b = $('aiGo'); b.disabled = true; $('aiSt').textContent = '⏳ بفهم كلامك…';
      gem(parts, function (e, t) {
        b.disabled = false;
        if (e) { $('aiSt').textContent = errMsg(e); return; }
        var js = parseJson(t);
        if (!js) { lg('ERR', 'ai parse failed'); $('aiSt').textContent = 'الرد مش مفهوم. جرّب تاني.'; return; }
        $('aiSt').textContent = ''; openPreview(js);
      });
    };
  }

  /* ================= زرار المساعد + قسم الإعدادات ================= */
  function fab() {
    if ($('aiFab')) return;
    var b = document.createElement('button'); b.id = 'aiFab'; b.textContent = '✨';
    b.style.cssText = 'position:fixed;left:14px;bottom:18px;z-index:70;width:46px;height:46px;border-radius:50%;border:0;background:#7c3aed;color:#fff;font-size:22px;box-shadow:0 3px 12px rgba(0,0,0,.35)';
    b.onclick = aiOpen; document.body.appendChild(b);
  }
  function setBlock() {
    var d = document.createElement('div'); d.id = 'aiSet'; d.style.cssText = 'margin-top:14px;border-top:1px solid rgba(128,128,128,.3);padding-top:10px';
    var off = localStorage.getItem(OK) === '1';
    d.innerHTML = '<b>✨ المساعد (Gemini)</b><div class="sd" style="font-size:12px;opacity:.75;margin:4px 0">المفتاح بيتخزن على جهازك بس. اللي بتكتبه للمساعد بيتبعت لجوجل.</div>' +
      '<div class="row" style="gap:6px"><input type="text" id="aiK2" placeholder="' + (hasKey() ? 'المفتاح محفوظ ✓ (الصق جديد للتغيير)' : 'الصق مفتاح Gemini') + '" style="flex:1;direction:ltr"><button class="ch" id="aiK2s">حفظ</button></div>' +
      '<div class="row" style="gap:6px;margin-top:6px"><input type="text" id="aiM2" value="' + E(localStorage.getItem(MK) || 'gemini-2.5-flash') + '" style="flex:1;direction:ltr"><button class="ch" id="aiM2s">الموديل</button></div>' +
      '<div class="row" style="gap:6px;margin-top:8px;flex-wrap:wrap"><button class="ch" id="aiL1">📋 سجل التطبيق</button><button class="ch" id="aiL3">📊 ملخص من السجل</button><button class="ch" id="aiL2">' + (off ? 'تشغيل السجل' : 'إيقاف السجل') + '</button></div>';
    return d;
  }
  function hookSettings() {
    if (typeof window.stDraw !== 'function' || window.stDraw.__ai) return;
    var o = window.stDraw;
    var w = function () {
      var r = o.apply(this, arguments);
      try {
        if (stTab === 'u') {
          var p = $('stPanel');
          if (p && !$('aiSet')) {
            p.appendChild(setBlock());
            $('aiK2s').onclick = function () { var v = $('aiK2').value.trim(); if (!v) return; localStorage.setItem(KK, v); lg('ai', 'key saved'); try { toast('اتحفظ'); } catch (e) { } $('aiK2').value = ''; $('aiK2').placeholder = 'المفتاح محفوظ ✓'; };
            $('aiM2s').onclick = function () { var v = $('aiM2').value.trim(); localStorage.setItem(MK, v || 'gemini-2.5-flash'); try { toast('اتحفظ'); } catch (e) { } };
            $('aiL1').onclick = logOpen;
            $('aiL3').onclick = aiSum;
            $('aiL2').onclick = function () { var off = localStorage.getItem(OK) === '1'; localStorage.setItem(OK, off ? '0' : '1'); this.textContent = off ? 'إيقاف السجل' : 'تشغيل السجل'; };
          }
        }
      } catch (e) { lg('ERR', 'aiSet: ' + (e && e.message)); }
      return r;
    };
    w.__ai = 1; window.stDraw = w;
  }
  try { fab(); hookSettings(); } catch (e) { lg('ERR', 'ai init: ' + (e && e.message)); }
  window.__mzkAIopen = aiOpen; window.__mzkLog = logOpen; window.__mzkSum = aiSum;
})();
