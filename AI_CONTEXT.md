# AI_CONTEXT — مذاكرتي (اتولّد تلقائي مع كل بناء، متعدّلوش بإيدك)
نسخة الواجهة 183 · نسخة المساعد 10 · APK 1.2 (code 100) · بصمة الكود 40a3c815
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
| app/src/main/assets/index.html | 330KB | 2348 |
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
- **المؤقت والجلسات** (82): trPurge@449 trPush@450 trPushDy@451 trRestore@452 sesDur@1516 sesRow@1517 sesSet@1521 sesOff@1525 sesNeedWhat@1526 sesNext@1527 sesBox@1528 sesWhat@1529 sesCheck@1531 sesEnd@1532 tmStopChoice@1537 sesAsk@1539 sesAuto@1540 sesDist@1541 sesSettings@1547 sesPath@1549 sesWk@1550 sesLDel@1554 tmAvg@1649 tmGet@1707 tmElapsed@1712 tmPartMs@1714 tmPartEst@1715 tmTaskMs@1716 tmTogP@1718 tmEst@1719 …
- **المنبه والإشعارات** (26): alChk@493 ring@707 allAvg@806 alarmMinD@960 ringW@982 alState@990 alBanner@992 alStart@999 alLater@1001 setAl@1017 alarmTasks@1125 alTap@1128 alInfo@1202 alReg@1213 alNone@1214 notifPayload@1221 alDraw@1337 alCheck@1349 alNew@1352 alGo@1353 scheduleList@1358 spread@1371 nativeSync@1372 allShow@1587 allBack@1592 ringOn@1746
- **المهام والتنقية** (28): delItem@502 addSub@503 addKid@510 delKid@512 delSub@519 addSubj@520 delSubj@525 restDates@529 adderHtml@552 vis@913 preSchool@915 sweep@916 restoreMiss0@927 prevLessons@943 todayTasks@963 editDlg@1226 editSub@1229 editKid@1230 editItem@1232 adderBlur@1287 hardConfirm@1303 restoreMiss@1325 addItem@1447 missPartDel@1594 missDel@1595 delTl@1955 delBrl@1956 addTree@2298
- **السجلات والأسبوعي** (29): daysLeft@532 wkTopOn@625 logToday@633 weekData@684 weeksAll@694 dayItems@735 daysPage@751 wkZq@757 wkDetail@761 wkRender@784 yrList@800 yrCal@801 yrPick@802 yrRender@809 wkAft@958 wkStartMin@959 wkMig@1625 wkNeed@1627 weeklyScreen@1628 wkAutoSoon@1635 wkAllOk@1636 wkIsDone@1642 wkAuto@1643 wkFin@1646 wkLater@1647 wkCheck@1648 wkTime@1958 wkEst@1970 wkAdd@1975
- **الإعدادات** (31): setSub@504 setType@521 setCode@827 featShow@993 setClose@1013 setOpen@1014 stTabSet@1029 stDraw@1030 updApply@1277 updInstall@1280 updFile@1281 updCheck@1282 updBack@1283 updReset@1284 setLead@1333 stPat@1671 stRsn@1683 stopAsk@1755 stWatch@1996 stSync@2022 stRange@2023 stLabel@2029 stAgg@2032 stOpts@2044 stHtml@2048 stRender@2069 stMode@2070 stNav@2071 stN@2072 stPick@2073 …
- **الحاجات اليومية** (16): dyHtml@567 dyD@1559 dyOn@1560 dyN@1561 dyImp@1562 dyRow@1563 dyOpen@1564 dyClose@1565 dyDraw@1566 dySet@1568 dyDel@1570 dyChk@1571 dyBack@1573 dyHDel@1574 dySettings@1575 dyAlarm@1579
- باقي الدوال: 412 (الفهرس الكامل في AI_CODE.md)

## بيانات S (حقول فعلية مستخرجة من الكود)
- حقول S: al items run brk subjects miss tt pp pz ll accu trees watch log pat notes trash tms kw rmEx brl apx tlog sd sesLog wkd rsd dy wrs cups exLead dlog start fst updUrl ls avgSeen wkT patQ qpool rsWaitT fun ltLog urg seen ch dlAll acc cup tdX wkAF noFun rsFrom yend lt act dr rsWait stopPend as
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
