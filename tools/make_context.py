#!/usr/bin/env python3
# بيولّد AI_CONTEXT.md (خفيف) و AI_CODE.md (الكود المهم) من الريبو نفسه. بيتشغّل مع كل بناء. متعدّلش الملفين بإيدك.
import re,os,glob,hashlib
def rd(p):
    try: return open(p,encoding='utf8').read()
    except Exception: return ''
IDX=rd('app/src/main/assets/index.html'); AI=rd('app/src/main/assets/ai.js')
JAVA={os.path.basename(p):rd(p) for p in sorted(glob.glob('app/src/main/java/com/mzk/app/*.java'))}
MAN=rd('app/src/main/AndroidManifest.xml'); GRA=rd('app/build.gradle'); YML=rd('.github/workflows/build.yml')
H=hashlib.sha1((IDX+AI+''.join(JAVA.values())+MAN).encode('utf8')).hexdigest()[:8]
def g1(p,s,d='?'):
    m=re.search(p,s); return m.group(1) if m else d
def skip_str(s,i,q):
    i+=1
    while i<len(s):
        if s[i]=='\\': i+=2; continue
        if s[i]==q: return i+1
        if q=='`' and s[i]=='$' and s[i+1:i+2]=='{':
            d=1;i+=2
            while i<len(s) and d:
                c=s[i]
                if c in '\'"`': i=skip_str(s,i,c); continue
                if c=='{': d+=1
                elif c=='}': d-=1
                i+=1
            continue
        i+=1
    return i
def block(s,start):
    i=s.index('{',start);d=0;n=len(s)
    while i<n:
        c=s[i]
        if c in '\'"`': i=skip_str(s,i,c); continue
        if c=='/' and s[i+1:i+2]=='/' : i=s.find('\n',i); i=n if i<0 else i; continue
        if c=='/' and s[i+1:i+2]=='*': i=s.find('*/',i)+2; continue
        if c=='{': d+=1
        elif c=='}':
            d-=1
            if d==0: return s[start:i+1]
        i+=1
    return s[start:start+1800]
def js_fn(src,name):
    m=re.search(r'(?:^|\n)[ \t]*(?:async\s+)?function\s+'+re.escape(name)+r'\s*\(',src)
    if m:
        st=m.start()+(1 if src[m.start()]=='\n' else 0)
        try: return block(src,st),st
        except Exception: return src[st:st+1800],st
    m=re.search(r'(?:^|\n)[ \t]*(?:const|let|var)\s+'+re.escape(name)+r'\s*=\s*(?:async\s*)?(?:\([^)]*\)|\w+)\s*=>',src)
    if m:
        st=m.start()+(1 if src[m.start()]=='\n' else 0)
        e=src.find('\n',st); seg=src[st:e if e>0 else st+600]
        if '{' in seg:
            try: return block(src,st),st
            except Exception: pass
        return seg[:900],st
    return None
def java_m(src,name):
    m=re.search(r'\n\s*(?:public |private |protected |static |final |synchronized )*[\w<>\[\], ]+\s+'+re.escape(name)+r'\s*\([^)]*\)\s*(?:throws [\w, ]+)?\s*\{',src)
    if not m: return None
    return block(src,m.start()+1)
def squeeze(t,cap):
    t=re.sub(r'[ \t]+\n','\n',t); t=re.sub(r'\n{2,}','\n',t); t=re.sub(r'\n[ \t]{2,}','\n ',t)
    return t if len(t)<=cap else t[:cap]+'\n…(مقطوع، اقرا الباقي من الملف)'
def lineno(src,pos): return src.count('\n',0,pos)+1
def fn_index(src):
    return [(m.group(1),lineno(src,m.start())) for m in re.finditer(r'(?:^|\n)\s*(?:async\s+)?function\s+(\w+)\s*\(',src)]
L=[]
A=L.append
av=g1(r'APP_VER=(\d+)',IDX); aiv=g1(r'AI_VER = (\d+)',AI)
A('# AI_CONTEXT — مذاكرتي (اتولّد تلقائي مع كل بناء، متعدّلوش بإيدك)')
A(f'نسخة الواجهة {av} · نسخة المساعد {aiv} · APK {g1(r"versionName ['\"]([^'\"]+)",GRA)} (code {g1(r"versionCode (\d+)",GRA)}) · بصمة الكود {H}')
A('اقرا الملف ده الأول بس. لو محتاج كود، افتح `AI_CODE.md` على القسم اللي يخصّك. وماتطلبش من صاحب التطبيق حاجة غير ZIP جديد من الريبو.\n')
A('## التطبيق في سطرين')
A('- تطبيق أندرويد (Java + WebView). الواجهة كلها `app/src/main/assets/index.html` (HTML+JS في ملف واحد، عربي RTL). المساعد الذكي `assets/ai.js` بيتحقن من MainActivity بـevaluateJavascript، فأخطاءه بتظهر "Script error." من غير تفاصيل.')
A('- البيانات في الكائن `S` ومتخزنة في localStorage (المفتاح `K`) + `Android.saveState`. المنبهات والإشعارات والعدّاد في الجافا (Bridge/Sched/Notifs/AlarmService/AppWatch). Gemini API بمفتاح صاحب التطبيق.')
A('- صاحب التطبيق طالب، عنده ADD، على خطة مجانية: ردود قصيرة بالمصري، تنظيم وألوان واضحة، خطوات صغيرة، ومن غير ما يبوّظ حاجة.\n')
A('## قواعد ما تتكسرش')
for r in ['اطلب Download ZIP جديد قبل أي تعديل. ماتعتمدش على نسخة قديمة (تعديلات اتعملت من أكتر من مساعد).',
 'التسليم: ملف `build.yml` واحد بيترفع على `.github/workflows/` (بيحتوي كل الخطوات الحالية + خطوتك). أو ملفات معدّلة تترفع على مكانها. ماتمسحش خطوات موجودة.',
 'كل خطوة "runs once" = سكريبت python ذرّي: بيتحقق من علامة (marker)، يعدّل بـ anchors مضبوطة، ما يكتبش الملف لو anchor ناقص، وبعدها `node --check` لـai.js مع رجوع تلقائي لو باظ، وبعدين commit/push. continue-on-error عشان البناء يكمل.',
 'ماتفترضش إن حاجة على `window`: `save` و`S` و`K` معرّفين بـconst/let في سكريبت الصفحة (ai.js يشوفهم بالاسم بس، مايقدرش يعيد تعريفهم).',
 'قبل التسليم: `node --check` للـJS، واختبار بـplaywright على نسخة من الريبو، وجرّب الخطوة مرتين (لازم تتخطى لوحدها في المرة التانية).',
 'الصفحة بتتفحص في البناء بـ`tools/check.py` (سينتاكس + تشغيل في متصفح). `EvLog.java` بيتضاف تلقائي وبيتشال لو ما اتجمّعش. ماتلمسهم من غير فهم.',
 'أي ملف زيادة في الفولدر الرئيسي (ai.js, build (6).yml…) لازم يتمسح. روابط الرفع: `…/upload/main/.github/workflows` و`…/upload/main/app/src/main/assets`.',
 'ماتغيّرش شكل بيانات S بما يكسر القديم: ضيف حقول، وما تمسحش. النسبة المئوية والأرقام لازم تتحسب من بيانات حقيقية، مفيش أرقام وهمية.',
 'ماتبعتش مفاتيح أو بيانات خاصة. ماتحطش localStorage في الأرتيفاكت. اللغة: مصري مختصر.']: A('- '+r)
A('\n## الملفات')
A('| ملف | حجم | سطور |\n|---|---|---|')
for p,s in [('app/src/main/assets/index.html',IDX),('app/src/main/assets/ai.js',AI)]+[('java/'+k,v) for k,v in JAVA.items()]+[('AndroidManifest.xml',MAN),('.github/workflows/build.yml',YML)]:
    A(f'| {p} | {len(s)//1024}KB | {s.count(chr(10))+1} |')
A('')
A('## أجزاء الواجهة (دوال في index.html، الرقم = رقم السطر، التفاصيل في AI_CODE.md)')
fi=fn_index(IDX); groups={'المؤقت والجلسات':r'^(tm|ses|tr|pz|brk|run)','المنبه والإشعارات':r'^(al|notif|sched|native|ring|nat|spread|setAl)','المهام والتنقية':r'^(sweep|pre|today|vis|add|edit|del|rest|miss|keep|hard)','السجلات والأسبوعي':r'^(wk|week|day|log|ai(Lg|Log)|yr|stat)','الإعدادات':r'^(st|set|tgl|sRow|upd|feat)','الحاجات اليومية':r'^dy'}
used=set()
for g,pat in groups.items():
    ns=[f'{n}@{l}' for n,l in fi if re.match(pat,n) and n not in used]; used.update(n for n,_ in fi if re.match(pat,n))
    if ns: A(f'- **{g}** ({len(ns)}): '+' '.join(ns[:30])+(' …' if len(ns)>30 else ''))
A(f'- باقي الدوال: {len(fi)-len(used)} (الفهرس الكامل في AI_CODE.md)')
A('')
A('## بيانات S (حقول فعلية مستخرجة من الكود)')
tops=sorted({k for k in re.findall(r'\bS\.(\w+)',IDX)},key=lambda k:-len(re.findall(r'\bS\.'+k+r'\b',IDX)))
A('- حقول S: '+' '.join(tops[:60]))
A('- إعدادات `S.al.*`: '+' '.join(sorted(set(re.findall(r'\bS\.al\.(\w+)',IDX)+re.findall(r"setAl\('(\w+)'",IDX)))))
A('- الشكل: items `{id,type:exam|hw,title,due,show,start,created,done:"YYYY-MM-DD"|null,m:missed,keep,subs:[{t,d,on,ad}],ses:{n,len,rest},est,ac,ts,sd,sb,sw}` · log[يوم] `{tot,dn,sc,st,ac,u,d,dl}` · sesLog `{id,t0,d,task,sj,par,part,k,n,what,ok}` · tlog `{id,d,title,sub,est,act,parts}` · brl `{id,t0,d,what,ms,task,part}` · miss `{id,t,ty,due,subs}` · pp `{d,t,r}` · trees/fst الشجر والغابة · tt الجدول `{n,times,c,names}`.')
A('- حالة جارية: `S.run` (عدّاد شغال) `S.brk` (استراحة/توقيف) `S.pz` (توقيف). ملاحظة: `S.accu` = المتراكم (راكمت) مش اللي اتعمل.\n')
A('## تبويبات الإعدادات')
m=re.search(r'const tabs=\[(.*?)\];',IDX,re.S)
if m: A(' · '.join(re.findall(r"\['(\w+)','([^']+)'\]",m.group(1)) and [f'{k}={v}' for k,v in re.findall(r"\['(\w+)','([^']+)'\]",m.group(1))]))
A('')
A('## واجهة الجافا (Bridge) المتاحة للـJS')
B=JAVA.get('Bridge.java','')
sig=re.findall(r'@JavascriptInterface\s+public\s+([\w<>\[\]]+)\s+(\w+)\(([^)]*)\)',B)
A(' · '.join(f'{n}({re.sub(r"\\s+"," ",a)})' for r,n,a in sig))
A('')
A('## المانيفست')
A('- صلاحيات: '+' '.join(sorted(set(re.findall(r'uses-permission android:name="android\.permission\.(\w+)"',MAN)))))
A('- مكوّنات: '+' '.join(re.findall(r'<(?:activity|service|receiver)[^>]*android:name="\.?(\w+)"',MAN)))
A('')
A('## خطوات البناء (build.yml)')
names=re.findall(r'\n      - (?:name|uses): ([^\n]+)',YML)
A(' › '.join(n.strip()[:48] for n in names))
A('\n## المطلوب بعد كده')
A('اقرا `NEXT_STEPS.md` (أولويات صاحب التطبيق وإيه اتعمل وإيه لسه). حدّثه بعد كل تسليم، وكل رد ينتهي بقايمة الناقص.')
open('AI_CONTEXT.md','w',encoding='utf8').write('\n'.join(L)+'\n')
# ---------------- AI_CODE.md ----------------
C=['# AI_CODE — الكود المهم (اتولّد تلقائي). افتح القسم اللي تحتاجه بس.',f'بصمة الكود {H}. الدوال مضغوطة (مسافات)، والكود الأصلي في الملفات.\n']
hot_js=[('index.html',IDX,['sweep','preSchool','todayTasks','tmStart','tmRem','tmTxt','tmElapsed','tmPause','tmStop','tmEndBreak','sesNext','sesCheck','sesEnd','trLoop','notifPayload','scheduleList','nativeSync','showAlarm','alBanner','alStart','route','weekData','restoreMiss0','dyDraw','stDraw','aiLogsTab','save']),
 ('ai.js',AI,['gem','gSend','chatSys','appCtx','review','twoPass','autoModels','gemMic','aiOpen','histTxt'])]
hot_java=[('Notifs.java',['timer','show']),('Bridge.java',['onAlarm','setSchedule','setTimer','setTasks','usageData','saveState']),('AlarmService.java',['onStartCommand']),('Sched.java',['arm','rearm']),('AppWatch.java',['onStartCommand','load','step'])]
tot=0;CAP=30000;PER=1500
for fname,src,names in hot_js:
    C.append(f'## {fname}')
    for n in names:
        r=js_fn(src,n)
        if not r: continue
        t,pos=r; t=squeeze(t,PER)
        if tot+len(t)>CAP: C.append(f'(وقفت هنا: الحجم الأقصى. باقي {n}… اقراها من الملف)'); break
        tot+=len(t); C.append(f'### {n} (سطر {lineno(src,pos)})\n```js\n{t}\n```')
for fname,names in hot_java:
    src=JAVA.get(fname,'')
    if not src: continue
    C.append(f'## {fname}')
    for n in names:
        t=java_m(src,n)
        if not t: continue
        t=squeeze(t,PER)
        if tot+len(t)>CAP+9000: break
        tot+=len(t); C.append(f'### {fname}:{n}\n```java\n{t}\n```')
C.append('## فهرس كل الدوال')
C.append('index.html: '+' '.join(f'{n}@{l}' for n,l in fi))
C.append('ai.js: '+' '.join(f'{n}@{l}' for n,l in fn_index(AI)))
C.append('java: '+' '.join(f'{k}[{len(v)//1024}KB]' for k,v in JAVA.items()))
open('AI_CODE.md','w',encoding='utf8').write('\n'.join(C)+'\n')
# مؤشر في START_HERE
sh=rd('START_HERE.md')
if sh and 'AI_CONTEXT.md' not in sh[:400]:
    open('START_HERE.md','w',encoding='utf8').write('> **للـAI: اقرا `AI_CONTEXT.md` الأول (خفيف ومتحدّث تلقائي مع كل بناء). مش محتاج تقرا باقي الملف ده.**\n\n'+sh)
print('context',len(rd('AI_CONTEXT.md')),'code',len(rd('AI_CODE.md')))
