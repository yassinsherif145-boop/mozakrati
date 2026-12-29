# AI_CONTEXT — مذاكرتي (اتولّد تلقائي مع كل بناء، متعدّلوش بإيدك)
نسخة الواجهة 176 · نسخة المساعد 10 · APK 1.2 (code 100) · بصمة الكود cd3736ed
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
| app/src/main/assets/index.html | 316KB | 2257 |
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
- **المؤقت والجلسات** (82): trPurge@444 trPush@445 trPushDy@446 trRestore@447 sesDur@1493 sesRow@1494 sesSet@1498 sesOff@1502 sesNeedWhat@1503 sesNext@1504 sesBox@1505 sesWhat@1506 sesCheck@1508 sesEnd@1509 tmStopChoice@1514 sesAsk@1516 sesAuto@1517 sesDist@1518 sesSettings@1524 sesPath@1526 sesWk@1527 sesLDel@1531 tmAvg@1626 tmGet@1684 tmElapsed@1689 tmPartMs@1691 tmPartEst@1692 tmTaskMs@1693 tmTogP@1695 tmEst@1696 …
- **المنبه والإشعارات** (26): alChk@488 ring@684 allAvg@783 alarmMinD@937 ringW@959 alState@967 alBanner@969 alStart@976 alLater@978 setAl@994 alarmTasks@1102 alTap@1105 alInfo@1179 alReg@1190 alNone@1191 notifPayload@1198 alDraw@1314 alCheck@1326 alNew@1329 alGo@1330 scheduleList@1335 spread@1348 nativeSync@1349 allShow@1564 allBack@1569 ringOn@1723
- **المهام والتنقية** (28): delItem@497 addSub@498 addKid@505 delKid@507 delSub@514 addSubj@515 delSubj@520 restDates@524 adderHtml@546 vis@890 preSchool@892 sweep@893 restoreMiss0@904 prevLessons@920 todayTasks@940 editDlg@1203 editSub@1206 editKid@1207 editItem@1209 adderBlur@1264 hardConfirm@1280 restoreMiss@1302 addItem@1424 missPartDel@1571 missDel@1572 delTl@1932 delBrl@1933 addTree@2247
- **السجلات والأسبوعي** (29): daysLeft@527 wkTopOn@619 logToday@627 weekData@661 weeksAll@671 dayItems@712 daysPage@728 wkZq@734 wkDetail@738 wkRender@761 yrList@777 yrCal@778 yrPick@779 yrRender@786 wkAft@935 wkStartMin@936 wkMig@1602 wkNeed@1604 weeklyScreen@1605 wkAutoSoon@1612 wkAllOk@1613 wkIsDone@1619 wkAuto@1620 wkFin@1623 wkLater@1624 wkCheck@1625 wkTime@1935 wkEst@1947 wkAdd@1952
- **الإعدادات** (31): setSub@499 setType@516 setCode@804 featShow@970 setClose@990 setOpen@991 stTabSet@1006 stDraw@1007 updApply@1254 updInstall@1257 updFile@1258 updCheck@1259 updBack@1260 updReset@1261 setLead@1310 stPat@1648 stRsn@1660 stopAsk@1732 stWatch@1973 stSync@1999 stRange@2000 stLabel@2006 stAgg@2009 stOpts@2021 stHtml@2025 stRender@2046 stMode@2047 stNav@2048 stN@2049 stPick@2050 …
- **الحاجات اليومية** (16): dyHtml@561 dyD@1536 dyOn@1537 dyN@1538 dyImp@1539 dyRow@1540 dyOpen@1541 dyClose@1542 dyDraw@1543 dySet@1545 dyDel@1547 dyChk@1548 dyBack@1550 dyHDel@1551 dySettings@1552 dyAlarm@1556
- باقي الدوال: 392 (الفهرس الكامل في AI_CODE.md)

## بيانات S (حقول فعلية مستخرجة من الكود)
- حقول S: al items run brk subjects miss tt pp pz accu trees watch log pat notes ll trash tms kw rmEx apx tlog brl sesLog sd rsd dy wkd wrs cups exLead start fst dlog avgSeen qpool updUrl wkT patQ ltLog seen urg fun rsWaitT last lt yend wkAF rsFrom ch tdX acc cup rvh dlAll as act ts ls rsWait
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
