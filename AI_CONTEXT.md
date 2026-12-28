# AI_CONTEXT — مذاكرتي (اتولّد تلقائي مع كل بناء، متعدّلوش بإيدك)
نسخة الواجهة 157 · نسخة المساعد 10 · APK 1.2 (code 100) · بصمة الكود c8c33614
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
| app/src/main/assets/index.html | 285KB | 2049 |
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
| .github/workflows/build.yml | 157KB | 1742 |

## أجزاء الواجهة (دوال في index.html، الرقم = رقم السطر، التفاصيل في AI_CODE.md)
- **المؤقت والجلسات** (80): trPurge@440 trPush@441 trPushDy@442 trRestore@443 sesDur@1453 sesRow@1454 sesSet@1458 sesOff@1462 sesNeedWhat@1463 sesNext@1464 sesBox@1465 sesWhat@1466 sesCheck@1468 sesEnd@1469 tmStopChoice@1474 sesAsk@1476 sesAuto@1477 sesDist@1478 sesSettings@1484 sesPath@1486 sesWk@1487 sesLDel@1491 tmAvg@1594 tmGet@1652 tmElapsed@1657 tmPartMs@1659 tmPartEst@1660 tmTaskMs@1661 tmTogP@1663 tmEst@1664 …
- **المنبه والإشعارات** (26): alChk@484 ring@656 allAvg@753 alarmMinD@907 ringW@929 alState@937 alBanner@939 alStart@946 alLater@948 setAl@964 alarmTasks@1061 alTap@1064 alInfo@1138 alReg@1149 alNone@1150 notifPayload@1157 alDraw@1272 alCheck@1284 alNew@1287 alGo@1288 scheduleList@1293 spread@1306 nativeSync@1307 allShow@1532 allBack@1537 ringOn@1691
- **المهام والتنقية** (27): delItem@493 addSub@494 addKid@501 delKid@503 delSub@510 addSubj@511 delSubj@516 restDates@520 adderHtml@542 vis@860 preSchool@862 sweep@863 restoreMiss0@874 prevLessons@890 todayTasks@910 editDlg@1162 editSub@1165 editKid@1166 editItem@1168 adderBlur@1222 hardConfirm@1238 restoreMiss@1260 addItem@1382 missPartDel@1539 missDel@1540 delTl@1900 delBrl@1901
- **السجلات والأسبوعي** (29): daysLeft@523 wkTopOn@615 logToday@623 weekData@633 weeksAll@643 dayItems@684 daysPage@700 wkZq@706 wkDetail@710 wkRender@731 yrList@747 yrCal@748 yrPick@749 yrRender@756 wkAft@905 wkStartMin@906 wkMig@1570 wkNeed@1572 weeklyScreen@1573 wkAutoSoon@1580 wkAllOk@1581 wkIsDone@1587 wkAuto@1588 wkFin@1591 wkLater@1592 wkCheck@1593 wkTime@1903 wkEst@1915 wkAdd@1920
- **الإعدادات** (31): setSub@495 setType@512 setCode@774 featShow@940 setClose@960 setOpen@961 stTabSet@969 stDraw@970 updApply@1212 updInstall@1215 updFile@1216 updCheck@1217 updBack@1218 updReset@1219 setLead@1268 stPat@1616 stRsn@1628 stopAsk@1700 stWatch@1941 stSync@1967 stRange@1968 stLabel@1974 stAgg@1977 stOpts@1989 stHtml@1993 stRender@2014 stMode@2015 stNav@2016 stN@2017 stPick@2018 …
- **الحاجات اليومية** (16): dyHtml@557 dyD@1496 dyOn@1497 dyN@1498 dyImp@1499 dyRow@1500 dyOpen@1501 dyClose@1502 dyDraw@1503 dySet@1505 dyDel@1507 dyChk@1508 dyBack@1510 dyHDel@1511 dySettings@1512 dyAlarm@1522
- باقي الدوال: 329 (الفهرس الكامل في AI_CODE.md)

## بيانات S (حقول فعلية مستخرجة من الكود)
- حقول S: al run items brk subjects miss tt pp pz trees accu watch log pat tms trash notes kw apx brl rmEx sd sesLog tlog wkd rsd dy wrs exLead start fst patQ wkT avgSeen updUrl qpool rsWaitT seen rsFrom ch acc yend as stopPend act rsWait rvh dr ts qfAt trId lsRead apkSkip rdT ttw wkm accC wkl wd ttv
- إعدادات `S.al.*`: accRm after bed brkLen bubRp bubSz chOn cut dyCh dyName dyOn dyRing dyT exd freeMode gap hol hwd learn max nq ntMode ntOff on patThr pick qo rest restSet ringStop rsW rsnE rsnI rsnOn rsnS rule rvd scope sdOn sdPause sents skip stopGate types updAuto warn wkAfter wkf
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
actions/checkout@v4 › Apply update payload (runs once) › Remove stray uploaded files (runs once) › Apply assistant update (runs once) › Apply timer and daily list update (runs once) › Apply single chat, edits and mic (runs once) › Apply greeting, report and session button (runs  › Apply full code check (runs once) › Apply page update - pause label and daily star ( › Apply page update - weekly done button and sessi › Apply page update - short session question (runs › Apply page update - tree per session (runs once) › Apply page update - weekly summary tab, session  › Apply assistant update - any-language mic, histo › Apply mic uses the selected model (runs once) › Apply strongest free model picker (runs once) › Add device event log (runs once, reverted automa › Apply step 1 - weekly percent, last-session brea › Apply v155 - old WebView settings fix (runs once › Apply v156 - homework grouping and daily list (r › Apply v157 - reminder rules (runs once) › Write light AI context files (every build) › Check pages (syntax + browser run) › actions/setup-java@v4 › gradle/actions/setup-gradle@v3 › Build debug APK › Save event log in repo › actions/upload-artifact@v4 › Publish release (for in-app update) › Publish check report

## المطلوب بعد كده
اقرا `NEXT_STEPS.md` (أولويات صاحب التطبيق وإيه اتعمل وإيه لسه). حدّثه بعد كل تسليم، وكل رد ينتهي بقايمة الناقص.
