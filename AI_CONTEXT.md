# AI_CONTEXT — مذاكرتي (اتولّد تلقائي مع كل بناء، متعدّلوش بإيدك)
نسخة الواجهة 177 · نسخة المساعد 10 · APK 1.2 (code 100) · بصمة الكود 8800c569
اقرا الملف ده الأول بس. لو محتاج كود، افتح `AI_CODE.md` على القسم اللي يخصّك. وماتطلبش من صاحب التطبيق حاجة غير ZIP جديد من الريبو.

## التطبيق في سطرين
- تطبيق أندرويد (Java + WebView). الواجهة كلها `app/src/main/assets/index.html` (HTML+JS في ملف واحد، عربي RTL). المساعد الذكي `assets/ai.js` بيتحقن من MainActivity بـevaluateJavascript، فأخطاءه بتظهر "Script error." من غير تفاصيل.
- البيانات في الكائن `S` ومتخزنة في localStorage (المفتاح `K`) + `Android.saveState`. المنبهات والإشعارات والعدّاد في الجافا (Bridge/Sched/Notifs/AlarmService/AppWatch). Gemini API بمفتاح صاحب التطبيق.
- صاحب التطبيق طالب، عنده ADD، على خطة مجانية: ردود قصيرة بالمصري، تنظيم وألوان واضحة، خطوات صغيرة، ومن غير ما يبوّظ حاجة.

## قواعد ما تتكسرش
- اطلب Download ZIP جديد قبل أي تعديل. ماتعتمدش على نسخة قديمة (تعديلات اتعملت من أكتر من مساعد).
- التسليم: ملف `build.yml` واحد بيترفع على `.github/workflows/` (بيحتوي كل الخطوات الحالية + خطوتك). أو ملفات معدّلة تترفع على مكانها. ماتمسحش خطوات موجودة.
- كل خطوة "runs once" = سكريبت python ذرّي: بيتحقق من علامة (marker)، يعدّل بـ anchors مضبوطة، ما يكتبش الملف لو anchor ناقص، وبعدها `node --check` لـai.js مع رجوع تلقائي لو باظ، وبعدين commit/push. continue-on-error عشان البناء يكمل.
- ماتفترضش إن حاجة على `window`: `save` و`S` و`K` معرّفين بـconst/let في سكريبت الصفحة (ai.js يشوفهم بالاسم بس، مايقدرش يعيد تعريفهم).
- قبل التسليم: `node --check` للـJS، واختبار بـplaywright على نسخة من الريبو، وجرّب الخطوة مرتين (لازم تتخطى لوحدها في المرة التانية).
- الصفحة بتتفحص في البناء بـ`tools/check.py` (سينتاكس + تشغيل في متصفح). `EvLog.java` بيتضاف تلقائي وبيتشال لو ما اتجمّعش. ماتلمسهم من غير فهم.
- أي ملف زيادة في الفولدر الرئيسي (ai.js, build (6).yml…) لازم يتمسح. روابط الرفع: `…/upload/main/.github/workflows` و`…/upload/main/app/src/main/assets`.
- ماتغيّرش شكل بيانات S بما يكسر القديم: ضيف حقول، وما تمسحش. النسبة المئوية والأرقام لازم تتحسب من بيانات حقيقية، مفيش أرقام وهمية.
- ماتبعتش مفاتيح أو بيانات خاصة. ماتحطش localStorage في الأرتيفاكت. اللغة: مصري مختصر.

## الملفات
| ملف | حجم | سطور |
|---|---|---|
| app/src/main/assets/index.html | 317KB | 2266 |
| app/src/main/assets/ai.js | 105KB | 1312 |
| java/ActionActivity.java | 1KB | 40 |
| java/AlarmActivity.java | 4KB | 164 |
| java/AlarmReceiver.java | 1KB | 45 |
| java/AlarmService.java | 7KB | 227 |
| java/AppWatch.java | 17KB | 466 |
| java/BootReceiver.java | 0KB | 20 |
| java/Bridge.java | 22KB | 662 |
| java/CheckActivity.java | 7KB | 232 |
| java/EvLog.java | 4KB | 116 |
| java/MainActivity.java | 10KB | 283 |
| java/Notifs.java | 21KB | 465 |
| java/OverlayUi.java | 54KB | 1266 |
| java/Sched.java | 3KB | 112 |
| java/Speak.java | 1KB | 40 |
| java/TimerReceiver.java | 0KB | 23 |
| java/Updater.java | 7KB | 198 |
| java/UsageCalc.java | 9KB | 231 |
| java/Util.java | 4KB | 143 |
| AndroidManifest.xml | 3KB | 96 |
| .github/workflows/build.yml | 214KB | 2276 |

## أجزاء الواجهة (دوال في index.html، الرقم = رقم السطر، التفاصيل في AI_CODE.md)
- **المؤقت والجلسات** (82): trPurge@449 trPush@450 trPushDy@451 trRestore@452 sesDur@1501 sesRow@1502 sesSet@1506 sesOff@1510 sesNeedWhat@1511 sesNext@1512 sesBox@1513 sesWhat@1514 sesCheck@1516 sesEnd@1517 tmStopChoice@1522 sesAsk@1524 sesAuto@1525 sesDist@1526 sesSettings@1532 sesPath@1534 sesWk@1535 sesLDel@1539 tmAvg@1634 tmGet@1692 tmElapsed@1697 tmPartMs@1699 tmPartEst@1700 tmTaskMs@1701 tmTogP@1703 tmEst@1704 …
- **المنبه والإشعارات** (26): alChk@493 ring@692 allAvg@791 alarmMinD@945 ringW@967 alState@975 alBanner@977 alStart@984 alLater@986 setAl@1002 alarmTasks@1110 alTap@1113 alInfo@1187 alReg@1198 alNone@1199 notifPayload@1206 alDraw@1322 alCheck@1334 alNew@1337 alGo@1338 scheduleList@1343 spread@1356 nativeSync@1357 allShow@1572 allBack@1577 ringOn@1731
- **المهام والتنقية** (28): delItem@502 addSub@503 addKid@510 delKid@512 delSub@519 addSubj@520 delSubj@525 restDates@529 adderHtml@551 vis@898 preSchool@900 sweep@901 restoreMiss0@912 prevLessons@928 todayTasks@948 editDlg@1211 editSub@1214 editKid@1215 editItem@1217 adderBlur@1272 hardConfirm@1288 restoreMiss@1310 addItem@1432 missPartDel@1579 missDel@1580 delTl@1940 delBrl@1941 addTree@2256
- **السجلات والأسبوعي** (29): daysLeft@532 wkTopOn@624 logToday@632 weekData@669 weeksAll@679 dayItems@720 daysPage@736 wkZq@742 wkDetail@746 wkRender@769 yrList@785 yrCal@786 yrPick@787 yrRender@794 wkAft@943 wkStartMin@944 wkMig@1610 wkNeed@1612 weeklyScreen@1613 wkAutoSoon@1620 wkAllOk@1621 wkIsDone@1627 wkAuto@1628 wkFin@1631 wkLater@1632 wkCheck@1633 wkTime@1943 wkEst@1955 wkAdd@1960
- **الإعدادات** (31): setSub@504 setType@521 setCode@812 featShow@978 setClose@998 setOpen@999 stTabSet@1014 stDraw@1015 updApply@1262 updInstall@1265 updFile@1266 updCheck@1267 updBack@1268 updReset@1269 setLead@1318 stPat@1656 stRsn@1668 stopAsk@1740 stWatch@1981 stSync@2007 stRange@2008 stLabel@2014 stAgg@2017 stOpts@2029 stHtml@2033 stRender@2054 stMode@2055 stNav@2056 stN@2057 stPick@2058 …
- **الحاجات اليومية** (16): dyHtml@566 dyD@1544 dyOn@1545 dyN@1546 dyImp@1547 dyRow@1548 dyOpen@1549 dyClose@1550 dyDraw@1551 dySet@1553 dyDel@1555 dyChk@1556 dyBack@1558 dyHDel@1559 dySettings@1560 dyAlarm@1564
- باقي الدوال: 393 (الفهرس الكامل في AI_CODE.md)

## بيانات S (حقول فعلية مستخرجة من الكود)
- حقول S: al items run brk subjects miss tt pp pz trees accu watch log notes ll pat tms trash kw rmEx apx brl tlog sd sesLog rsd wkd dy cups wrs start exLead dlog fst patQ updUrl wkT avgSeen qpool ltLog rsWaitT fun seen urg rsFrom acc yend ch dlAll wkAF last tdX cup lt ts as stopPend rvh ls dr
- إعدادات `S.al.*`: accPct accRm after bed brkLen bubRp bubSz chOn cut dayAc dyCh dyName dyOn dyRing dyT exd freeMode gap hol hwd learn max nq ntMode ntOff on patThr pick pzUp pzWhy qo rest restSet ringStop rsW rsnE rsnI rsnOn rsnS rule rvd scope sdOn sdPause sents skip stopGate types updAuto v167 v173 warn wkAfter wkZq wkf
- الشكل: items `{id,type:exam|hw,title,due,show,start,created,done:"YYYY-MM-DD"|null,m:missed,keep,subs:[{t,d,on,ad}],ses:{n,len,rest},est,ac,ts,sd,sb,sw}` · log[يوم] `{tot,dn,sc,st,ac,u,d,dl}` · sesLog `{id,t0,d,task,sj,par,part,k,n,what,ok}` · tlog `{id,d,title,sub,est,act,parts}` · brl `{id,t0,d,what,ms,task,part}` · miss `{id,t,ty,due,subs}` · pp `{d,t,r}` · trees/fst الشجر والغابة · tt الجدول `{n,times,c,names}`.
- حالة جارية: `S.run` (عدّاد شغال) `S.brk` (استراحة/توقيف) `S.pz` (توقيف). ملاحظة: `S.accu` = المتراكم (راكمت) مش اللي اتعمل.

## تبويبات الإعدادات
t=⏰ التوقيت · c=🧩 التحدي · n=🔔 الصوت والإشعارات · w=📱 التطبيقات · y=🗂 سجل Admin · u=🔄 التحديثات · k=🧱 راكمت كم مرة · q=⏳ وقت المهام · p=🔁 نمط المهام · x=🗑 المحذوف · l=🗒 باقي اللي الـ AI شايفه · d=💾 البيانات

## واجهة الجافا (Bridge) المتاحة للـJS
sttStart(String lang) · sttStop() · onAlarm(String ev, int v) · setTasks(String json) · setSchedule(String json) · testRing(int min) · saveUpdate(String html, int ver) · rollbackUpdate() · resetUpdate() · pageOk() · reloadPage() · saveState(String json) · loadState() · pickTone() · toneName() · saveText(String name, String text) · speak(String t) · setTimer(String json) · watchStatus() · testPrompt() · openUsageSettings() · openOverlaySettings() · apkCheck() · apkStatus() · apkInstall() · openDndSettings() · dndOk() · appsList() · setTracked(String json) · apkVer() · watchLog() · ring(boolean on) · appIcons(String json) · takePz() · usageData()

## المانيفست
- صلاحيات: ACCESS_NOTIFICATION_POLICY FOREGROUND_SERVICE INTERNET PACKAGE_USAGE_STATS POST_NOTIFICATIONS RECEIVE_BOOT_COMPLETED RECORD_AUDIO REQUEST_IGNORE_BATTERY_OPTIMIZATIONS REQUEST_INSTALL_PACKAGES SCHEDULE_EXACT_ALARM SYSTEM_ALERT_WINDOW USE_EXACT_ALARM USE_FULL_SCREEN_INTENT WAKE_LOCK
- مكوّنات: MainActivity AlarmActivity ActionActivity TimerReceiver AlarmService AppWatch AlarmReceiver BootReceiver

## خطوات البناء (build.yml)
actions/checkout@v4 › Apply update payload (runs once) › Remove stray uploaded files (runs once) › Apply assistant update (runs once) › Apply timer and daily list update (runs once) › Apply single chat, edits and mic (runs once) › Apply greeting, report and session button (runs  › Apply full code check (runs once) › Apply page update - pause label and daily star ( › Apply page update - weekly done button and sessi › Apply page update - short session question (runs › Apply page update - tree per session (runs once) › Apply page update - weekly summary tab, session  › Apply assistant update - any-language mic, histo › Apply mic uses the selected model (runs once) › Apply strongest free model picker (runs once) › Add device event log (runs once, reverted automa › Apply step 1 - weekly percent, last-session brea › Apply v155 - old WebView settings fix (runs once › Apply v156 - homework grouping and daily list (r › Apply v157 - reminder rules (runs once) › Apply v158 - accumulated log options (runs once) › Apply v159 - restore original shapes (runs once) › Apply v167 - lists page (runs once) › Apply v168 - lists on front page (runs once) › Apply v169 - speed, long press, time wheel (runs › Apply v170 - list time by sessions (runs once) › Apply v171 - pause, time split, planning (runs o › Apply v172 - today marks (runs once) › Apply v172 - today marks (runs once) › Apply v173 - weekly AI questions (runs once) › Write light AI context files (every build) › Check pages (syntax + browser run) › actions/setup-java@v4 › gradle/actions/setup-gradle@v3 › Build debug APK › Save event log in repo › actions/upload-artifact@v4 › Publish release (for in-app update) › Publish check report

## المطلوب بعد كده
اقرا `NEXT_STEPS.md` (أولويات صاحب التطبيق وإيه اتعمل وإيه لسه). حدّثه بعد كل تسليم، وكل رد ينتهي بقايمة الناقص.
