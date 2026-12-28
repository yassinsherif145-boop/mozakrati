# AI_CONTEXT — مذاكرتي (اتولّد تلقائي مع كل بناء، متعدّلوش بإيدك)
نسخة الواجهة 159 · نسخة المساعد 10 · APK 1.2 (code 100) · بصمة الكود fd5a7d58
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
| app/src/main/assets/index.html | 286KB | 2053 |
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
| .github/workflows/build.yml | 161KB | 1799 |

## أجزاء الواجهة (دوال في index.html، الرقم = رقم السطر، التفاصيل في AI_CODE.md)
- **المؤقت والجلسات** (80): trPurge@440 trPush@441 trPushDy@442 trRestore@443 sesDur@1457 sesRow@1458 sesSet@1462 sesOff@1466 sesNeedWhat@1467 sesNext@1468 sesBox@1469 sesWhat@1470 sesCheck@1472 sesEnd@1473 tmStopChoice@1478 sesAsk@1480 sesAuto@1481 sesDist@1482 sesSettings@1488 sesPath@1490 sesWk@1491 sesLDel@1495 tmAvg@1598 tmGet@1656 tmElapsed@1661 tmPartMs@1663 tmPartEst@1664 tmTaskMs@1665 tmTogP@1667 tmEst@1668 …
- **المنبه والإشعارات** (26): alChk@484 ring@656 allAvg@755 alarmMinD@909 ringW@931 alState@939 alBanner@941 alStart@948 alLater@950 setAl@966 alarmTasks@1065 alTap@1068 alInfo@1142 alReg@1153 alNone@1154 notifPayload@1161 alDraw@1276 alCheck@1288 alNew@1291 alGo@1292 scheduleList@1297 spread@1310 nativeSync@1311 allShow@1536 allBack@1541 ringOn@1695
- **المهام والتنقية** (27): delItem@493 addSub@494 addKid@501 delKid@503 delSub@510 addSubj@511 delSubj@516 restDates@520 adderHtml@542 vis@862 preSchool@864 sweep@865 restoreMiss0@876 prevLessons@892 todayTasks@912 editDlg@1166 editSub@1169 editKid@1170 editItem@1172 adderBlur@1226 hardConfirm@1242 restoreMiss@1264 addItem@1386 missPartDel@1543 missDel@1544 delTl@1904 delBrl@1905
- **السجلات والأسبوعي** (29): daysLeft@523 wkTopOn@615 logToday@623 weekData@633 weeksAll@643 dayItems@684 daysPage@700 wkZq@706 wkDetail@710 wkRender@733 yrList@749 yrCal@750 yrPick@751 yrRender@758 wkAft@907 wkStartMin@908 wkMig@1574 wkNeed@1576 weeklyScreen@1577 wkAutoSoon@1584 wkAllOk@1585 wkIsDone@1591 wkAuto@1592 wkFin@1595 wkLater@1596 wkCheck@1597 wkTime@1907 wkEst@1919 wkAdd@1924
- **الإعدادات** (31): setSub@495 setType@512 setCode@776 featShow@942 setClose@962 setOpen@963 stTabSet@971 stDraw@972 updApply@1216 updInstall@1219 updFile@1220 updCheck@1221 updBack@1222 updReset@1223 setLead@1272 stPat@1620 stRsn@1632 stopAsk@1704 stWatch@1945 stSync@1971 stRange@1972 stLabel@1978 stAgg@1981 stOpts@1993 stHtml@1997 stRender@2018 stMode@2019 stNav@2020 stN@2021 stPick@2022 …
- **الحاجات اليومية** (16): dyHtml@557 dyD@1500 dyOn@1501 dyN@1502 dyImp@1503 dyRow@1504 dyOpen@1505 dyClose@1506 dyDraw@1507 dySet@1509 dyDel@1511 dyChk@1512 dyBack@1514 dyHDel@1515 dySettings@1516 dyAlarm@1526
- باقي الدوال: 331 (الفهرس الكامل في AI_CODE.md)

## بيانات S (حقول فعلية مستخرجة من الكود)
- حقول S: al items run brk subjects miss tt pp pz trees accu watch log pat trash notes tms kw rmEx brl apx tlog sd sesLog rsd dy wkd wrs exLead start fst qpool updUrl wkT patQ avgSeen seen rsWaitT acc yend rsFrom ch rvh as dr stopPend ts rsWait act lsRead qfAt trId wkm wkl apkSkip ttv ttw wd rdT accC
- إعدادات `S.al.*`: accPct accRm after bed brkLen bubRp bubSz chOn cut dyCh dyName dyOn dyRing dyT exd freeMode gap hol hwd learn max nq ntMode ntOff on patThr pick qo rest restSet ringStop rsW rsnE rsnI rsnOn rsnS rule rvd scope sdOn sdPause sents skip stopGate types updAuto warn wkAfter wkZq wkf
- الشكل: items `{id,type:exam|hw,title,due,show,start,created,done:"YYYY-MM-DD"|null,m:missed,keep,subs:[{t,d,on,ad}],ses:{n,len,rest},est,ac,ts,sd,sb,sw}` · log[يوم] `{tot,dn,sc,st,ac,u,d,dl}` · sesLog `{id,t0,d,task,sj,par,part,k,n,what,ok}` · tlog `{id,d,title,sub,est,act,parts}` · brl `{id,t0,d,what,ms,task,part}` · miss `{id,t,ty,due,subs}` · pp `{d,t,r}` · trees/fst الشجر والغابة · tt الجدول `{n,times,c,names}`.
- حالة جارية: `S.run` (عدّاد شغال) `S.brk` (استراحة/توقيف) `S.pz` (توقيف). ملاحظة: `S.accu` = المتراكم (راكمت) مش اللي اتعمل.

## تبويبات الإعدادات
t=⏰ التوقيت · c=🧩 التحدي · n=🔔 الصوت والإشعارات · w=📱 التطبيقات · y=📝 الحاجات اليومية · j=⏱ سجل الجلسات · u=🔄 التحديثات · k=🧱 راكمت كم مرة · q=⏳ وقت المهام · p=🔁 نمط المهام · x=🗑 المحذوف · d=💾 البيانات

## واجهة الجافا (Bridge) المتاحة للـJS
sttStart(String lang) · sttStop() · onAlarm(String ev, int v) · setTasks(String json) · setSchedule(String json) · testRing(int min) · saveUpdate(String html, int ver) · rollbackUpdate() · resetUpdate() · pageOk() · reloadPage() · saveState(String json) · loadState() · pickTone() · toneName() · saveText(String name, String text) · speak(String t) · setTimer(String json) · watchStatus() · testPrompt() · openUsageSettings() · openOverlaySettings() · apkCheck() · apkStatus() · apkInstall() · openDndSettings() · dndOk() · appsList() · setTracked(String json) · apkVer() · watchLog() · ring(boolean on) · appIcons(String json) · takePz() · usageData()

## المانيفست
- صلاحيات: ACCESS_NOTIFICATION_POLICY FOREGROUND_SERVICE INTERNET PACKAGE_USAGE_STATS POST_NOTIFICATIONS RECEIVE_BOOT_COMPLETED RECORD_AUDIO REQUEST_IGNORE_BATTERY_OPTIMIZATIONS REQUEST_INSTALL_PACKAGES SCHEDULE_EXACT_ALARM SYSTEM_ALERT_WINDOW USE_EXACT_ALARM USE_FULL_SCREEN_INTENT WAKE_LOCK
- مكوّنات: MainActivity AlarmActivity ActionActivity TimerReceiver AlarmService AppWatch AlarmReceiver BootReceiver

## خطوات البناء (build.yml)
actions/checkout@v4 › Apply update payload (runs once) › Remove stray uploaded files (runs once) › Apply assistant update (runs once) › Apply timer and daily list update (runs once) › Apply single chat, edits and mic (runs once) › Apply greeting, report and session button (runs  › Apply full code check (runs once) › Apply page update - pause label and daily star ( › Apply page update - weekly done button and sessi › Apply page update - short session question (runs › Apply page update - tree per session (runs once) › Apply page update - weekly summary tab, session  › Apply assistant update - any-language mic, histo › Apply mic uses the selected model (runs once) › Apply strongest free model picker (runs once) › Add device event log (runs once, reverted automa › Apply step 1 - weekly percent, last-session brea › Apply v155 - old WebView settings fix (runs once › Apply v156 - homework grouping and daily list (r › Apply v157 - reminder rules (runs once) › Apply v158 - accumulated log options (runs once) › Apply v159 - restore original shapes (runs once) › Write light AI context files (every build) › Check pages (syntax + browser run) › actions/setup-java@v4 › gradle/actions/setup-gradle@v3 › Build debug APK › Save event log in repo › actions/upload-artifact@v4 › Publish release (for in-app update) › Publish check report

## المطلوب بعد كده
اقرا `NEXT_STEPS.md` (أولويات صاحب التطبيق وإيه اتعمل وإيه لسه). حدّثه بعد كل تسليم، وكل رد ينتهي بقايمة الناقص.
