# AI_CONTEXT — مذاكرتي (اتولّد تلقائي مع كل بناء، متعدّلوش بإيدك)
نسخة الواجهة 173 · نسخة المساعد 10 · APK 1.2 (code 100) · بصمة الكود f749ba4c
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
| app/src/main/assets/index.html | 311KB | 2228 |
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
- **المؤقت والجلسات** (82): trPurge@444 trPush@445 trPushDy@446 trRestore@447 sesDur@1467 sesRow@1468 sesSet@1472 sesOff@1476 sesNeedWhat@1477 sesNext@1478 sesBox@1479 sesWhat@1480 sesCheck@1482 sesEnd@1483 tmStopChoice@1488 sesAsk@1490 sesAuto@1491 sesDist@1492 sesSettings@1498 sesPath@1500 sesWk@1501 sesLDel@1505 tmAvg@1600 tmGet@1658 tmElapsed@1663 tmPartMs@1665 tmPartEst@1666 tmTaskMs@1667 tmTogP@1669 tmEst@1670 …
- **المنبه والإشعارات** (26): alChk@488 ring@659 allAvg@758 alarmMinD@912 ringW@934 alState@942 alBanner@944 alStart@951 alLater@953 setAl@969 alarmTasks@1077 alTap@1080 alInfo@1154 alReg@1165 alNone@1166 notifPayload@1173 alDraw@1288 alCheck@1300 alNew@1303 alGo@1304 scheduleList@1309 spread@1322 nativeSync@1323 allShow@1538 allBack@1543 ringOn@1697
- **المهام والتنقية** (28): delItem@497 addSub@498 addKid@505 delKid@507 delSub@514 addSubj@515 delSubj@520 restDates@524 adderHtml@546 vis@865 preSchool@867 sweep@868 restoreMiss0@879 prevLessons@895 todayTasks@915 editDlg@1178 editSub@1181 editKid@1182 editItem@1184 adderBlur@1238 hardConfirm@1254 restoreMiss@1276 addItem@1398 missPartDel@1545 missDel@1546 delTl@1906 delBrl@1907 addTree@2218
- **السجلات والأسبوعي** (29): daysLeft@527 wkTopOn@618 logToday@626 weekData@636 weeksAll@646 dayItems@687 daysPage@703 wkZq@709 wkDetail@713 wkRender@736 yrList@752 yrCal@753 yrPick@754 yrRender@761 wkAft@910 wkStartMin@911 wkMig@1576 wkNeed@1578 weeklyScreen@1579 wkAutoSoon@1586 wkAllOk@1587 wkIsDone@1593 wkAuto@1594 wkFin@1597 wkLater@1598 wkCheck@1599 wkTime@1909 wkEst@1921 wkAdd@1926
- **الإعدادات** (31): setSub@499 setType@516 setCode@779 featShow@945 setClose@965 setOpen@966 stTabSet@981 stDraw@982 updApply@1228 updInstall@1231 updFile@1232 updCheck@1233 updBack@1234 updReset@1235 setLead@1284 stPat@1622 stRsn@1634 stopAsk@1706 stWatch@1947 stSync@1973 stRange@1974 stLabel@1980 stAgg@1983 stOpts@1995 stHtml@1999 stRender@2020 stMode@2021 stNav@2022 stN@2023 stPick@2024 …
- **الحاجات اليومية** (16): dyHtml@561 dyD@1510 dyOn@1511 dyN@1512 dyImp@1513 dyRow@1514 dyOpen@1515 dyClose@1516 dyDraw@1517 dySet@1519 dyDel@1521 dyChk@1522 dyBack@1524 dyHDel@1525 dySettings@1526 dyAlarm@1530
- باقي الدوال: 381 (الفهرس الكامل في AI_CODE.md)

## بيانات S (حقول فعلية مستخرجة من الكود)
- حقول S: al items run brk subjects miss tt pp pz trees accu log watch ll notes pat trash tms kw apx rmEx tlog brl sd sesLog rsd dy wkd wrs exLead start fst wkT avgSeen patQ qpool updUrl seen ltLog rsWaitT acc rsFrom urg lt ch fun tdX yend ls rsWait ts rvh dr act stopPend as trId lsRead qfAt ttw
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
