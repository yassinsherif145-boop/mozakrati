#!/usr/bin/env python3
# فحص تلقائي لتطبيق مذاكرتي — بيتشغّل في GitHub Actions مع كل رفعة.
#   python3 tools/check.py --pages    : فحص صياغة JS + تشغيل الصفحة في متصفح تجريبي وفتح الشاشات
#   python3 tools/check.py --finish   : تجميع نتيجة الصفحات + لوج بناء الجافا في report.json
# مفيش أي تأليف: كل مشكلة معاها ملف وسطر ومقتطف كود حقيقي.
import json, os, re, subprocess, sys, tempfile, time, datetime

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
A = os.path.join(ROOT, 'app', 'src', 'main', 'assets')
OUT = os.environ.get('CHECK_OUT') or os.path.join(ROOT, 'check_out')
os.makedirs(OUT, exist_ok=True)
SKIP = set('const let var try catch for while switch width event this arguments document window Math JSON Object Array String Number Date console location setTimeout setInterval history navigator if return function else typeof new void'.split())


def read(p):
    with open(p, encoding='utf-8', errors='replace') as f:
        return f.read()


def excerpt(path, line, n=12):
    try:
        L = read(path).split('\n')
        a = max(0, line - 1 - n)
        b = min(len(L), line + n)
        return {'from': a + 1, 'to': b, 'text': '\n'.join('%d| %s' % (i + 1, L[i][:260]) for i in range(a, b))}
    except Exception:
        return None


def rel(p):
    try:
        return os.path.relpath(p, ROOT).replace(os.sep, '/')
    except Exception:
        return p


def node_check(path, line_off=0, shown=None):
    r = subprocess.run(['node', '--check', path], capture_output=True, text=True)
    if r.returncode == 0:
        return None
    err = (r.stderr or '').strip()
    m = re.search(r':(\d+)\n', err)
    ln = int(m.group(1)) if m else 1
    msg = err.split('\n')[-1] if err else 'SyntaxError'
    for l in err.split('\n'):
        if 'Error' in l:
            msg = l.strip()
    return {'line': ln + line_off, 'msg': msg[:300]}


def js_syntax(problems, passed):
    html_path = os.path.join(A, 'index.html')
    html = read(html_path)
    n = 0
    for m in re.finditer(r'<script(?![^>]*\bsrc=)[^>]*>(.*?)</script>', html, re.S):
        code = m.group(1)
        if not code.strip():
            continue
        n += 1
        start = html[:m.start(1)].count('\n') + 1
        with tempfile.NamedTemporaryFile('w', suffix='.js', delete=False, encoding='utf-8') as t:
            t.write(code)
        e = node_check(t.name, start - 1)
        os.unlink(t.name)
        if e:
            problems.append({'kind': 'js-syntax', 'title': 'خطأ كتابة في index.html', 'file': 'app/src/main/assets/index.html', 'line': e['line'], 'detail': e['msg'], 'excerpt': excerpt(html_path, e['line'])})
        else:
            passed.append('صياغة index.html (سكريبت %d)' % n)
    for fn in ('ai.js', 'habits.js'):
        p = os.path.join(A, fn)
        if not os.path.exists(p):
            continue
        e = node_check(p)
        if e:
            problems.append({'kind': 'js-syntax', 'title': 'خطأ كتابة في ' + fn, 'file': 'app/src/main/assets/' + fn, 'line': e['line'], 'detail': e['msg'], 'excerpt': excerpt(p, e['line'])})
        else:
            passed.append('صياغة ' + fn)


STUB = "<script>window.Android=new Proxy({},{get:function(t,k){return function(){return ''}}});</script>"
CANNED = json.dumps({'candidates': [{'content': {'parts': [{'text': 'رد تجريبي من الفحص'}]}}]})


def handler_names(texts):
    names = set()
    for t in texts:
        for m in re.finditer(r'''on[a-z]+=\\?["']\s*(?:[A-Za-z_$][\w$]*\.stopPropagation\(\);?\s*)?([A-Za-z_$][\w$]*)\(''', t):
            n = m.group(1)
            if n not in SKIP and '$' not in n:
                names.add(n)
    return sorted(names)


def browser(problems, passed):
    try:
        from playwright.sync_api import sync_playwright
    except Exception as e:
        problems.append({'kind': 'check-tool', 'title': 'أداة المتصفح التجريبي مش متاحة', 'detail': str(e)[:200]})
        return
    html_path = os.path.join(A, 'index.html')
    html = read(html_path)
    page_html = html.replace('<script>', STUB + '<script>', 1)
    ai = read(os.path.join(A, 'ai.js')) if os.path.exists(os.path.join(A, 'ai.js')) else ''
    hb = read(os.path.join(A, 'habits.js')) if os.path.exists(os.path.join(A, 'habits.js')) else ''
    errs = []
    cur = {'name': ''}

    def on_err(e):
        st = str(getattr(e, 'stack', '') or '')
        errs.append({'where': cur['name'], 'msg': str(e)[:300], 'stack': st[:600]})

    def on_console(m):
        if m.type == 'error':
            t = m.text or ''
            if 'Failed to load resource' in t or 'net::ERR' in t or 'favicon' in t:
                return
            errs.append({'where': cur['name'], 'msg': 'console.error: ' + t[:300], 'stack': ''})

    def line_of(e):
        m = re.search(r'test\.local/?:(\d+):(\d+)', e.get('stack') or '')
        return int(m.group(1)) if m else None

    def add(e, kind='js-runtime'):
        ln = line_of(e)
        prob = {'kind': kind, 'title': 'خطأ وقت التشغيل: ' + (e['where'] or ''), 'file': 'app/src/main/assets/index.html' if ln else '', 'line': ln or 0, 'detail': e['msg']}
        if ln:
            prob['excerpt'] = excerpt(html_path, ln)
        elif e.get('stack'):
            prob['detail'] += ' | ' + e['stack'][:240].replace('\n', ' ← ')
        problems.append(prob)

    with sync_playwright() as p:
        b = p.chromium.launch()

        def fresh(test=True):
            pg = b.new_page(viewport={'width': 360, 'height': 740})
            pg.on('pageerror', on_err)
            pg.on('console', on_console)
            pg.route('http://test.local/**', lambda r: r.fulfill(body=page_html, content_type='text/html'))
            pg.route('https://generativelanguage.googleapis.com/**', lambda r: r.fulfill(status=200, body=CANNED, content_type='application/json'))
            pg.route('https://raw.githubusercontent.com/**', lambda r: r.fulfill(status=404, body=''))
            cur['name'] = 'تحميل الصفحة'
            pg.goto('http://test.local/')
            pg.wait_for_timeout(700)
            if ai:
                cur['name'] = 'تحميل ai.js'
                try:
                    pg.evaluate(ai)
                except Exception as e:
                    errs.append({'where': cur['name'], 'msg': str(e)[:300], 'stack': ''})
            if hb:
                cur['name'] = 'تحميل habits.js'
                try:
                    pg.evaluate(hb)
                except Exception as e:
                    errs.append({'where': cur['name'], 'msg': str(e)[:300], 'stack': ''})
            if test:
                try:
                    pg.evaluate("localStorage.setItem('mzk_gkey','TESTKEY')")
                    pg.evaluate("typeof enterTest==='function'&&enterTest()")
                except Exception as e:
                    errs.append({'where': 'enterTest', 'msg': str(e)[:300], 'stack': ''})
            pg.wait_for_timeout(250)
            return pg

        # تحميل الصفحة نفسها
        pg = fresh(False)
        base_n = len(errs)
        if base_n:
            for e in errs:
                add(e)
        else:
            passed.append('تحميل الصفحة + ai.js + habits.js من غير أخطاء')
        # دوال الـ onclick الناقصة
        names = handler_names([html, ai, hb])
        miss = pg.evaluate("(function(ns){return ns.filter(function(n){try{return (new Function('return typeof '+n))()==='undefined'}catch(e){return true}})})(" + json.dumps(names) + ")")
        for n in miss:
            problems.append({'kind': 'missing-fn', 'title': 'زرار بينده دالة مش موجودة: ' + n, 'detail': 'الاسم ' + n + ' مكتوب في onclick/onchange بس مفيش دالة بالاسم ده'})
        if not miss:
            passed.append('كل دوال الأزرار موجودة (%d اسم)' % len(names))
        pg.close()

        tabs = re.findall(r"\['([a-z])','[^']*'\]", (re.search(r"const tabs=\[(.*?)\];", html, re.S) or [None, ''])[1] if re.search(r"const tabs=\[(.*?)\];", html, re.S) else '')
        steps = [('الإعدادات', 'setOpen()')]
        for t in tabs:
            steps.append(('تبويب الإعدادات ' + t, "setOpen();stTab='%s';stDraw()" % t))
        steps += [
            ('الحاجات اليومية', 'dyOpen()'), ('كل المهام', 'allShow()'), ('الغابة', 'forOpen()'), ('مادة اليوم', 'sdOpen()'),
            ('الشجرة', 'trOpen()'), ('نافذة المنبه #alarm', "MZK.show('#alarm')"), ('شاشة #reason', "MZK.show('#reason')"),
            ('شاشة #warn', "MZK.show('#warn')"), ('شاشة #pend', "MZK.show('#pend')"), ('السجل الأسبوعي #wk', "MZK.show('#wk')"),
            ('الحاجات اليومية #daily', "MZK.show('#daily')"), ('نهاية الوقت #tend', "MZK.show('#tend')"), ('شاشة #pz', "MZK.show('#pz')"),
            ('شاشة عاداتي #hab', "MZK.show('#hab')"), ('عادات سيئة', 'HB.bad()'), ('إدارة العادات', 'HB.mg()'), ('سجل عاداتي', 'HB.log()'), ('تقرير العادات', 'HB.rep()'),
            ('المساعد', 'window.__mzkAIopen()'), ('سجل التطبيق', 'window.__mzkLog()'), ('ملخص من السجل', 'window.__mzkSum&&window.__mzkSum()'),
            ('تقرير المشكلة', 'window.__mzkReport&&window.__mzkReport("فحص")'),
        ]
        for name, code in steps:
            pg = fresh(True)
            start = len(errs)
            cur['name'] = name
            try:
                pg.evaluate("(function(){try{%s}catch(e){window.__thrown=(e&&e.stack)||String(e)}})()" % code)
                pg.wait_for_timeout(350)
                th = pg.evaluate('window.__thrown||""')
                if th:
                    errs.append({'where': name, 'msg': th[:300], 'stack': th[:600]})
            except Exception as e:
                errs.append({'where': name, 'msg': str(e)[:300], 'stack': ''})
            new = errs[start:]
            if new:
                for e in new:
                    add(e)
            else:
                passed.append('فتح: ' + name)
            pg.close()

        # محادثة المساعد بـ Gemini وهمي
        pg = fresh(True)
        start = len(errs)
        cur['name'] = 'محادثة المساعد'
        try:
            pg.evaluate('window.__mzkAIopen()')
            pg.wait_for_selector('#gTx', timeout=4000)
            pg.fill('#gTx', 'عندي ايه بكرة؟')
            pg.click('#gAct')
            pg.wait_for_timeout(1500)
            body = pg.evaluate("(document.getElementById('gBody')||{}).textContent||''")
            if 'رد تجريبي' not in body:
                problems.append({'kind': 'ai-chat', 'title': 'المساعد: الرد مظهرش في المحادثة', 'detail': 'بعت سؤال لـ Gemini وهمي ومفيش رد ظهر في #gBody'})
            else:
                passed.append('محادثة المساعد (سؤال ورد)')
        except Exception as e:
            problems.append({'kind': 'ai-chat', 'title': 'المساعد: فشل تشغيل المحادثة', 'detail': str(e)[:260]})
        for e in errs[start:]:
            add(e)
        pg.close()

        # عاداتي: حفظ + عادة سيئة
        pg = fresh(True)
        start = len(errs)
        cur['name'] = 'تدفق العادات'
        try:
            pg.evaluate("HB.tg('on')")
            pg.evaluate("MZK.show('#hab')")
            pg.wait_for_selector('#hbTx', timeout=3000)
            pg.fill('#hbTx', 'اختبار')
            pg.click('#hbOk')
            n = pg.evaluate('S.hb.log.length')
            ok1 = n == 1
            pg.evaluate("S.hb.bad.habits.push({id:'h1',name:'اختبار',quit:0,ts:Date.now()});HB.bad()")
            pg.click('#bhOpen')
            pg.click('.bhC[data-k=feel]')
            pg.click('.bhC[data-k=who]')
            pg.click('.bhC[data-k=bef]')
            pg.click('#bhSave')
            ok2 = pg.evaluate('S.hb.bad.log.length') == 1
            sl = pg.evaluate("(function(){var o=scheduleList();return (o.hb||[]).length})()")
            if ok1 and ok2:
                passed.append('تدفق العادات: تسجيل عاداتي + عادة سيئة (جدول منبهات: %d)' % sl)
            else:
                problems.append({'kind': 'habits', 'title': 'تدفق العادات مش مكتمل', 'detail': 'تسجيل عاداتي=%s، العادة السيئة=%s' % (ok1, ok2)})
        except Exception as e:
            problems.append({'kind': 'habits', 'title': 'تدفق العادات فشل', 'detail': str(e)[:260]})
        for e in errs[start:]:
            add(e)
        pg.close()
        b.close()


def pages():
    problems, passed = [], []
    js_syntax(problems, passed)
    try:
        browser(problems, passed)
    except Exception as e:
        problems.append({'kind': 'check-tool', 'title': 'فحص المتصفح وقع', 'detail': str(e)[:300]})
    # شيل المكرر
    seen, out = set(), []
    for pr in problems:
        k = (pr.get('kind'), pr.get('title'), pr.get('detail'), pr.get('line'))
        if k in seen:
            continue
        seen.add(k)
        out.append(pr)
    with open(os.path.join(OUT, 'pages.json'), 'w', encoding='utf-8') as f:
        json.dump({'problems': out, 'passed': passed}, f, ensure_ascii=False)
    print('pages: %d problems, %d passed' % (len(out), len(passed)))


def java_errors(log):
    out = []
    seen = set()
    for m in re.finditer(r'(/[^\s:]*?/app/src/main/[^\s:]+\.(?:java|xml)):(\d+)(?::\d+)?: (?:error|Error)[: ]+(.*)', log):
        path, line, msg = m.group(1), int(m.group(2)), m.group(3).strip()
        i = path.find('app/src/main/')
        local = os.path.join(ROOT, path[i:])
        k = (local, line, msg)
        if k in seen:
            continue
        seen.add(k)
        out.append({'kind': 'java', 'title': 'خطأ بناء الجافا/الموارد', 'file': path[i:], 'line': line, 'detail': msg[:300], 'excerpt': excerpt(local, line, 10)})
    if not out:
        m = re.search(r'\* What went wrong:\n(.*?)\n\n', log, re.S)
        if m:
            out.append({'kind': 'build', 'title': 'فشل البناء', 'detail': m.group(1).strip()[:600]})
        else:
            for l in log.split('\n'):
                if re.search(r'\berror:|FAILURE:|BUILD FAILED', l):
                    out.append({'kind': 'build', 'title': 'فشل البناء', 'detail': l.strip()[:300]})
                    break
    return out[:15]


def head_sha():
    try:
        r = subprocess.run(['git', 'rev-parse', '--short=7', 'HEAD'], capture_output=True, text=True, cwd=ROOT)
        if r.returncode == 0 and r.stdout.strip():
            return r.stdout.strip()
    except Exception:
        pass
    return (os.environ.get('GITHUB_SHA', '') or '')[:7]


def finish():
    pj = {}
    try:
        pj = json.load(open(os.path.join(OUT, 'pages.json'), encoding='utf-8'))
    except Exception:
        pj = {'problems': [{'kind': 'check-tool', 'title': 'فحص الصفحات ما اشتغلش (مفيش pages.json)', 'detail': ''}], 'passed': []}
    problems = list(pj.get('problems', []))
    passed = list(pj.get('passed', []))
    outcome = os.environ.get('BUILD_OUTCOME', 'unknown')
    log = ''
    for cand in (os.path.join(ROOT, 'build.log'), os.path.join(OUT, 'build.log')):
        if os.path.exists(cand):
            log = read(cand)
            break
    if outcome == 'success':
        passed.append('بناء الـ APK (الجافا اتجمّعت)')
    elif outcome == 'failure':
        je = java_errors(log)
        problems = je + problems if je else [{'kind': 'build', 'title': 'فشل بناء الـ APK', 'detail': 'مفيش سطر خطأ واضح في اللوج'}] + problems
    rep = {
        'v': 1,
        'time': datetime.datetime.now(datetime.timezone.utc).strftime('%Y-%m-%d %H:%M UTC'),
        'run': os.environ.get('GITHUB_RUN_NUMBER', ''),
        'sha': head_sha(),
        'build': outcome,
        'ok': (outcome in ('success', 'unknown')) and not problems,
        'problems': problems,
        'passed': passed,
    }
    with open(os.path.join(OUT, 'report.json'), 'w', encoding='utf-8') as f:
        json.dump(rep, f, ensure_ascii=False, indent=1)
    print('report: ok=%s problems=%d' % (rep['ok'], len(problems)))


if __name__ == '__main__':
    mode = sys.argv[1] if len(sys.argv) > 1 else '--pages'
    if mode == '--finish':
        finish()
    else:
        pages()
