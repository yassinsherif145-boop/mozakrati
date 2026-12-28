# AI_CONTEXT — مذاكرتي (اتولّد تلقائي مع كل بناء، متعدّلوش بإيدك)
نسخة الواجهة 155 · نسخة المساعد 10 · APK 1.2 (code 100) · بصمة الكود 23bd47f9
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
| app/src/main/assets/index.html | 283KB | 2042 |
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
| .github/workflows/build.yml | 151KB | 1686 |

## أجزاء الواجهة (دوال في index.html، الرقم = رقم السطر، التفاصيل في AI_CODE.md)
- **المؤقت والجلسات** (80): trPurge@440 trPush@441 trPushDy@442 trRestore@443 sesDur@1448 sesRow@1449 sesSet@1453 sesOff@1457 sesNeedWhat@1458 sesNext@1459 sesBox@1460 sesWhat@1461 sesCheck@1463 sesEnd@1464 tmStopChoice@1469 sesAsk@1471 sesAuto@1472 sesDist@1473 sesSettings@1479 sesPath@1481 sesWk@1482 sesLDel@1486 tmAvg@1587 tmGet@1645 tmElapsed@1650 tmPartMs@1652 tmPartEst@1653 tmTaskMs@1654 tmTogP@1656 tmEst@1657 …
- **المنبه والإشعارات** (26): alChk@484 ring@655 allAvg@752 alarmMinD@906 ringW@928 alState@936 alBanner@938 alStart@945 alLater@947 setAl@963 alarmTasks@1059 alTap@1062 alInfo@1136 alReg@1147 alNone@1148 notifPayload@1155 alDraw@1270 alCheck@1282 alNew@1285 alGo@1286 scheduleList@1291 spread@1304 nativeSync@1305 allShow@1525 allBack@1530 ringOn@1684
- **المهام والتنقية** (27): delItem@493 addSub@494 addKid@501 delKid@503 delSub@510 addSubj@511 delSubj@516 restDates@520 adderHtml@541 vis@859 preSchool@861 sweep@862 restoreMiss0@873 prevLessons@889 todayTasks@909 editDlg@1160 editSub@1163 editKid@1164 editItem@1166 adderBlur@1220 hardConfirm@1236 restoreMiss@1258 addItem@1380 missPartDel@1532 missDel@1533 delTl@1893 delBrl@1894
- **السجلات والأسبوعي** (29): daysLeft@523 wkTopOn@614 logToday@622 weekData@632 weeksAll@642 dayItems@683 daysPage@699 wkZq@705 wkDetail@709 wkRender@730 yrList@746 yrCal@747 yrPick@748 yrRender@755 wkAft@904 wkStartMin@905 wkMig@1563 wkNeed@1565 weeklyScreen@1566 wkAutoSoon@1573 wkAllOk@1574 wkIsDone@1580 wkAuto@1581 wkFin@1584 wkLater@1585 wkCheck@1586 wkTime@1896 wkEst@1908 wkAdd@1913
- **الإعدادات** (31): setSub@495 setType@512 setCode@773 featShow@939 setClose@959 setOpen@960 stTabSet@968 stDraw@969 updApply@1210 updInstall@1213 updFile@1214 updCheck@1215 updBack@1216 updReset@1217 setLead@1266 stPat@1609 stRsn@1621 stopAsk@1693 stWatch@1934 stSync@1960 stRange@1961 stLabel@1967 stAgg@1970 stOpts@1982 stHtml@1986 stRender@2007 stMode@2008 stNav@2009 stN@2010 stPick@2011 …
- **الحاجات اليومية** (16): dyHtml@556 dyD@1491 dyOn@1492 dyN@1493 dyImp@1494 dyRow@1495 dyOpen@1496 dyClose@1497 dyDraw@1498 dySet@1500 dyDel@1502 dyChk@1503 dyBack@1505 dyHDel@1506 dySettings@1507 dyAlarm@1515
- باقي الدوال: 325 (الفهرس الكامل في AI_CODE.md)

## بيانات S (حقول فعلية مستخرجة من الكود)
- حقول S: al items run brk subjects miss tt pz trees pp watch log pat accu trash tms notes kw brl apx rmEx tlog sesLog sd rsd wkd dy wrs start exLead fst avgSeen qpool wkT updUrl patQ seen rsWaitT acc ch yend rvh stopPend as act dr ts rsWait trId qfAt lsRead rsFrom ttv wd accC wkm rdT apkSkip wkl ttw
- إعدادات `S.al.*`: after bed brkLen bubRp bubSz chOn cut dyCh dyName dyOn dyRing dyT exd freeMode gap hol hwd learn max nq ntMode ntOff on patThr pick qo rest restSet ringStop rsW rsnE rsnI rsnOn rsnS rule rvd scope sdOn sdPause sents skip stopGate types updAuto warn wkAfter wkf
- الشكل: items `{id,type:exam|hw,title,due,show,start,created,done:"YYYY-MM-DD"|null,m:missed,keep,subs:[{t,d,on,ad}],ses:{n,len,rest},est,ac,ts,sd,sb,sw}` · log[يوم] `{tot,dn,sc,st,ac,u,d,dl}` · sesLog `{id,t0,d,task,sj,par,part,k,n,what,ok}` · tlog `{id,d,title,sub,est,act,parts}` · brl `{id,t0,d,what,ms,task,part}` · miss `{id,t,ty,due,subs}` · pp `{d,t,r}` · trees/fst الشجر والغابة · tt الجدول `{n,times,c,names}`.
- حالة جارية: `S.run` (عدّاد شغال) `S.brk` (استراحة/توقيف) `S.pz` (توقيف). ملاحظة: `S.accu` = المتراكم (راكمت) مش اللي اتعمل.

## تبويبات الإعدادات
t=⏰ التوقيت · c=🔒 التحدي · n=🔔 الصوت والإشعارات · w=📱 التطبيقات · y=📝 الحاجات اليومية · j=⏱ سجل الجلسات · u=🔄 التحديثات · k=📚 راكمت كم مرة · q=⏳ وقت المهام · p=🔁 نمط المهام · x=🗑 المحذوف · d=💾 البيانات

## واجهة الجافا (Bridge) المتاحة للـJS
sttStart(String lang) · sttStop() · onAlarm(String ev, int v) · setTasks(String json) · setSchedule(String json) · testRing(int min) · saveUpdate(String html, int ver) · rollbackUpdate() · resetUpdate() · pageOk() · reloadPage() · saveState(String json) · loadState() · pickTone() · toneName() · saveText(String name, String text) · speak(String t) · setTimer(String json) · watchStatus() · testPrompt() · openUsageSettings() · openOverlaySettings() · apkCheck() · apkStatus() · apkInstall() · openDndSettings() · dndOk() · appsList() · setTracked(String json) · apkVer() · watchLog() · ring(boolean on) · appIcons(String json) · takePz() · usageData()

## المانيفست
- صلاحيات: ACCESS_NOTIFICATION_POLICY FOREGROUND_SERVICE INTERNET PACKAGE_USAGE_STATS POST_NOTIFICATIONS RECEIVE_BOOT_COMPLETED RECORD_AUDIO REQUEST_IGNORE_BATTERY_OPTIMIZATIONS REQUEST_INSTALL_PACKAGES SCHEDULE_EXACT_ALARM SYSTEM_ALERT_WINDOW USE_EXACT_ALARM USE_FULL_SCREEN_INTENT WAKE_LOCK
- مكوّنات: MainActivity AlarmActivity ActionActivity TimerReceiver AlarmService AppWatch AlarmReceiver BootReceiver

## خطوات البناء (build.yml)
actions/checkout@v4 › Apply update payload (runs once) › Remove stray uploaded files (runs once) › Apply assistant update (runs once) › Apply timer and daily list update (runs once) › Apply single chat, edits and mic (runs once) › Apply greeting, report and session button (runs  › Apply full code check (runs once) › Apply page update - pause label and daily star ( › Apply page update - weekly done button and sessi › Apply page update - short session question (runs › Apply page update - tree per session (runs once) › Apply page update - weekly summary tab, session  › Apply assistant update - any-language mic, histo › Apply mic uses the selected model (runs once) › Apply strongest free model picker (runs once) › Add device event log (runs once, reverted automa › Apply step 1 - weekly percent, last-session brea › Apply v155 - old WebView settings fix (runs once › Write light AI context files (every build) › Check pages (syntax + browser run) › actions/setup-java@v4 › gradle/actions/setup-gradle@v3 › Build debug APK › Save event log in repo › actions/upload-artifact@v4 › Publish release (for in-app update) › Publish check report

## المطلوب بعد كده
اقرا `NEXT_STEPS.md` (أولويات صاحب التطبيق وإيه اتعمل وإيه لسه). حدّثه بعد كل تسليم، وكل رد ينتهي بقايمة الناقص.
