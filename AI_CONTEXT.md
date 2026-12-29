# AI_CONTEXT — مذاكرتي (اتولّد تلقائي مع كل بناء، متعدّلوش بإيدك)
نسخة الواجهة 171 · نسخة المساعد 10 · APK 1.2 (code 100) · بصمة الكود 08ce6dba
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
| app/src/main/assets/index.html | 306KB | 2210 |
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
| .github/workflows/build.yml | 196KB | 2117 |

## أجزاء الواجهة (دوال في index.html، الرقم = رقم السطر، التفاصيل في AI_CODE.md)
- **المؤقت والجلسات** (82): trPurge@444 trPush@445 trPushDy@446 trRestore@447 sesDur@1466 sesRow@1467 sesSet@1471 sesOff@1475 sesNeedWhat@1476 sesNext@1477 sesBox@1478 sesWhat@1479 sesCheck@1481 sesEnd@1482 tmStopChoice@1487 sesAsk@1489 sesAuto@1490 sesDist@1491 sesSettings@1497 sesPath@1499 sesWk@1500 sesLDel@1504 tmAvg@1603 tmGet@1661 tmElapsed@1666 tmPartMs@1668 tmPartEst@1669 tmTaskMs@1670 tmTogP@1672 tmEst@1673 …
- **المنبه والإشعارات** (26): alChk@488 ring@659 allAvg@758 alarmMinD@912 ringW@934 alState@942 alBanner@944 alStart@951 alLater@953 setAl@969 alarmTasks@1076 alTap@1079 alInfo@1153 alReg@1164 alNone@1165 notifPayload@1172 alDraw@1287 alCheck@1299 alNew@1302 alGo@1303 scheduleList@1308 spread@1321 nativeSync@1322 allShow@1541 allBack@1546 ringOn@1700
- **المهام والتنقية** (28): delItem@497 addSub@498 addKid@505 delKid@507 delSub@514 addSubj@515 delSubj@520 restDates@524 adderHtml@546 vis@865 preSchool@867 sweep@868 restoreMiss0@879 prevLessons@895 todayTasks@915 editDlg@1177 editSub@1180 editKid@1181 editItem@1183 adderBlur@1237 hardConfirm@1253 restoreMiss@1275 addItem@1397 missPartDel@1548 missDel@1549 delTl@1909 delBrl@1910 addTree@2200
- **السجلات والأسبوعي** (29): daysLeft@527 wkTopOn@618 logToday@626 weekData@636 weeksAll@646 dayItems@687 daysPage@703 wkZq@709 wkDetail@713 wkRender@736 yrList@752 yrCal@753 yrPick@754 yrRender@761 wkAft@910 wkStartMin@911 wkMig@1579 wkNeed@1581 weeklyScreen@1582 wkAutoSoon@1589 wkAllOk@1590 wkIsDone@1596 wkAuto@1597 wkFin@1600 wkLater@1601 wkCheck@1602 wkTime@1912 wkEst@1924 wkAdd@1929
- **الإعدادات** (31): setSub@499 setType@516 setCode@779 featShow@945 setClose@965 setOpen@966 stTabSet@981 stDraw@982 updApply@1227 updInstall@1230 updFile@1231 updCheck@1232 updBack@1233 updReset@1234 setLead@1283 stPat@1625 stRsn@1637 stopAsk@1709 stWatch@1950 stSync@1976 stRange@1977 stLabel@1983 stAgg@1986 stOpts@1998 stHtml@2002 stRender@2023 stMode@2024 stNav@2025 stN@2026 stPick@2027 …
- **الحاجات اليومية** (16): dyHtml@561 dyD@1509 dyOn@1510 dyN@1511 dyImp@1512 dyRow@1513 dyOpen@1514 dyClose@1515 dyDraw@1516 dySet@1518 dyDel@1520 dyChk@1521 dyBack@1523 dyHDel@1524 dySettings@1525 dyAlarm@1533
- باقي الدوال: 373 (الفهرس الكامل في AI_CODE.md)

## بيانات S (حقول فعلية مستخرجة من الكود)
- حقول S: al items run brk subjects miss tt pp pz accu trees watch log notes ll pat tms trash kw tlog brl apx rmEx sd sesLog wkd dy rsd wrs exLead start fst qpool avgSeen patQ updUrl wkT ltLog rsWaitT seen acc ch yend lt rsFrom stopPend rvh ls as act ts rsWait urg dr fun lsRead qfAt trId ltX rdT
- إعدادات `S.al.*`: accPct accRm after bed brkLen bubRp bubSz chOn cut dyCh dyName dyOn dyRing dyT exd freeMode gap hol hwd learn max nq ntMode ntOff on patThr pick pzUp pzWhy qo rest restSet ringStop rsW rsnE rsnI rsnOn rsnS rule rvd scope sdOn sdPause sents skip stopGate types updAuto v167 warn wkAfter wkZq wkf
- الشكل: items `{id,type:exam|hw,title,due,show,start,created,done:"YYYY-MM-DD"|null,m:missed,keep,subs:[{t,d,on,ad}],ses:{n,len,rest},est,ac,ts,sd,sb,sw}` · log[يوم] `{tot,dn,sc,st,ac,u,d,dl}` · sesLog `{id,t0,d,task,sj,par,part,k,n,what,ok}` · tlog `{id,d,title,sub,est,act,parts}` · brl `{id,t0,d,what,ms,task,part}` · miss `{id,t,ty,due,subs}` · pp `{d,t,r}` · trees/fst الشجر والغابة · tt الجدول `{n,times,c,names}`.
- حالة جارية: `S.run` (عدّاد شغال) `S.brk` (استراحة/توقيف) `S.pz` (توقيف). ملاحظة: `S.accu` = المتراكم (راكمت) مش اللي اتعمل.

## تبويبات الإعدادات
t=⏰ التوقيت · c=🧩 التحدي · n=🔔 الصوت والإشعارات · w=📱 التطبيقات · y=📝 الحاجات اليومية · u=🔄 التحديثات · k=🧱 راكمت كم مرة · q=⏳ وقت المهام · p=🔁 نمط المهام · x=🗑 المحذوف · l=🗒 باقي اللي الـ AI شايفه · d=💾 البيانات

## واجهة الجافا (Bridge) المتاحة للـJS
sttStart(String lang) · sttStop() · onAlarm(String ev, int v) · setTasks(String json) · setSchedule(String json) · testRing(int min) · saveUpdate(String html, int ver) · rollbackUpdate() · resetUpdate() · pageOk() · reloadPage() · saveState(String json) · loadState() · pickTone() · toneName() · saveText(String name, String text) · speak(String t) · setTimer(String json) · watchStatus() · testPrompt() · openUsageSettings() · openOverlaySettings() · apkCheck() · apkStatus() · apkInstall() · openDndSettings() · dndOk() · appsList() · setTracked(String json) · apkVer() · watchLog() · ring(boolean on) · appIcons(String json) · takePz() · usageData()

## المانيفست
- صلاحيات: ACCESS_NOTIFICATION_POLICY FOREGROUND_SERVICE INTERNET PACKAGE_USAGE_STATS POST_NOTIFICATIONS RECEIVE_BOOT_COMPLETED RECORD_AUDIO REQUEST_IGNORE_BATTERY_OPTIMIZATIONS REQUEST_INSTALL_PACKAGES SCHEDULE_EXACT_ALARM SYSTEM_ALERT_WINDOW USE_EXACT_ALARM USE_FULL_SCREEN_INTENT WAKE_LOCK
- مكوّنات: MainActivity AlarmActivity ActionActivity TimerReceiver AlarmService AppWatch AlarmReceiver BootReceiver

## خطوات البناء (build.yml)
actions/checkout@v4 › Apply update payload (runs once) › Remove stray uploaded files (runs once) › Apply assistant update (runs once) › Apply timer and daily list update (runs once) › Apply single chat, edits and mic (runs once) › Apply greeting, report and session button (runs  › Apply full code check (runs once) › Apply page update - pause label and daily star ( › Apply page update - weekly done button and sessi › Apply page update - short session question (runs › Apply page update - tree per session (runs once) › Apply page update - weekly summary tab, session  › Apply assistant update - any-language mic, histo › Apply mic uses the selected model (runs once) › Apply strongest free model picker (runs once) › Add device event log (runs once, reverted automa › Apply step 1 - weekly percent, last-session brea › Apply v155 - old WebView settings fix (runs once › Apply v156 - homework grouping and daily list (r › Apply v157 - reminder rules (runs once) › Apply v158 - accumulated log options (runs once) › Apply v159 - restore original shapes (runs once) › Apply v167 - lists page (runs once) › Apply v168 - lists on front page (runs once) › Apply v169 - speed, long press, time wheel (runs › Apply v170 - list time by sessions (runs once) › Apply v171 - pause, time split, planning (runs o › Write light AI context files (every build) › Check pages (syntax + browser run) › actions/setup-java@v4 › gradle/actions/setup-gradle@v3 › Build debug APK › Save event log in repo › actions/upload-artifact@v4 › Publish release (for in-app update) › Publish check report

## المطلوب بعد كده
اقرا `NEXT_STEPS.md` (أولويات صاحب التطبيق وإيه اتعمل وإيه لسه). حدّثه بعد كل تسليم، وكل رد ينتهي بقايمة الناقص.
