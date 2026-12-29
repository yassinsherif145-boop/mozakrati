> **للـAI: اقرا `AI_CONTEXT.md` الأول (خفيف ومتحدّث تلقائي مع كل بناء). مش محتاج تقرا باقي الملف ده.**

# START_HERE — "مذاكرتي" (My Studying Session)
**Read ONLY this file (it is short). Do NOT open the whole `index.html` (~250KB) or `docs/NOTES_FULL.md` (old history, ~48KB). Find code with `grep -n "function NAME" app/src/main/assets/index.html` and read ~40 lines around it.**

## User
Student, ADHD, FREE Claude plan (tiny limits). Reply in SHORT Egyptian Arabic. Most important point LAST. Only do what he asks; ask when unsure (one batched question). At the end of every reply remind him of the pending items. Few colors, no clutter, no warning signs, explanations only inside Settings. 12-hour clock. RTL.

## Delivery (needs GitHub push access)
Repo (public): `yassinsherif145-boop/mozakrati`, branch `main`. Every push to main builds the APK on GitHub Actions (`.github/workflows/build.yml`) and publishes Release `build-N` (`mozakrati.apk`).
- Have a GitHub tool / `add_repo`: clone, edit, commit, push. Check the run succeeded (`gh api repos/yassinsherif145-boop/mozakrati/actions/runs?per_page=1`).
- No push access: send ONLY the changed files with their full repo path, and tell him: GitHub → open the folder → Add file → Upload files → Commit → wait ~4 min for ✓ in Actions.
- UI-only changes (`index.html`): the in-app updater (⚙ → 🔄 تحديث) fetches the raw HTML. Java changes need installing the new APK from Releases by hand (github.com/yassinsherif145-boop/mozakrati/releases → latest → mozakrati.apk).
- Always bump `const APP_VER=N;` in index.html.

## Project
- `app/src/main/assets/index.html`: whole UI in ONE `<script>`, global state `S`, `draw()` re-renders, `save()`, `nativeSync()`. Android bridge = `Android.*` (`Bridge.java`).
- `app/src/main/java/com/mzk/app/`: Java shell. Key files: `AppWatch.java` (app counter service), `OverlayUi.java` (challenge/overlay UI), `Notifs.java` (notifications), `AlarmService/AlarmActivity` (alarm), `Updater.java` (APK update), `MainActivity/Bridge`.
- Phone: Honor 7c, Android 8, EMUI, OLD WebView → no new JS/CSS without try/catch; no `<input type=date>` (use `dateSheet()`), no alert/confirm.
- No local Android SDK: Java is only verified by the GitHub build. Check JS: extract the big `<script>` → `node --check`. UI tests: Playwright on the file (`enterTest()` gives an empty test mode; `TM=true`).

## Where things are (grep these names)
- Tasks/cards: `addItem`, `addSub`, `kidsHtml` (small tasks, unlimited), `subMax` (part cap = exam `min(S.al.exd, study days)`, hw `hwMx`, tasks with `it.free` exempt), `nearOn` (nearest task is shown taller), `freeTog/freeNew` (exempt tasks: `it.free`), `xdChip/xdAdd` (add rest day, inside the card), `editItem`.
- Day logic: `sweep` (exam/hw due today → missed at day start), `RD()` rest day (from settings `S.al.rest`), `daysLeft`, `rmCalc/rmInfo/rmBar` (remaining time until bedtime).
- Timetable: `SCH` + `loadSchool()`; one-time migration flag `S.ttw`.
- Timers/tree: `tmStart/tmStop`, `trSvg`, `trLoop`; weekly log: `wkAdd`, `wkTime`, `wkEst`.
- Settings: `setOpen`, tabs list near `const tabs=`; app tracking: `wSet`, `wlogShow` (counter log, ⚙ → 📱 التطبيقات).
- App counter (Java): `AppWatch.step/prompt`, `left` map, daily reset `rollDay`, log `AppWatch.log` (read it with `Bridge.watchLog()`); challenge done is persisted in prefs `cd_<pkg>`.

## Gotchas
1. `draw()` rebuilds the DOM: keep input state in `DR`, not in the DOM.
2. RemoteViews allow only a few view classes. Notification channel `tasks2` is MIN importance.
3. Honor kills background apps; foreground service notification id 1000.
4. Removed on purpose (do not rebuild): patterns/learning, urgency (إلحاح), "actual time", gold tree, alarm/challenge when ADDING time (only stopping a timer keeps it).
5. Always run `node --check`; JS patches by exact string with a uniqueness check.

## Version notes
Latest: see top of `docs/NOTES_FULL.md` bottom sections (v84+). Page version `APP_VER` is in index.html. Do not read the notes unless a task needs history.
- v99: `sdOpen/sdDraw` (مادة اليوم page, swipe from right edge, `S.sd`, setting `S.al.sdOn`), `purgeItem/missDel/rsDel` (delete missed task from log/reasons), AppWatch: service-restart rebuilds tasks notification from prefs `lastTasks`, logs `PREV PROCESS WAS KILLED`/`service onDestroy`/free memory.
- v108: يوم الراحة اتثبّت الخميس (S.al.rest=4,restSet) مرة واحدة؛ الإعدادات بتتحكم فيه فعلاً.
- v109: accClean() يمسح سطور «راكمت» (S.accu + S.log[].ac) بتاعة مهام اتحذفت؛ بيتنفذ عند delItem ومرة في norm (S.accC).
- v110: accClean أشد: السطر يفضل بس لو اسم المهمة (من غير (مادة)) مطابق لمهمة موجودة/فايتة، و S.accu لازم id موجود. migration S.accC=2.
- v111: accClean بينضف S.pp (سجل الأسباب) كمان: سطور «راكمت» بتيجي من S.accu + S.log.ac + S.pp. migration S.accC=3.
- v112: wkIsDone/wkAllOk: التذكير الأسبوعي مايرنش لو كل التبويبات اتفتحت والخانات الـ3 مكتوبة (حتى من غير الـoverlay)؛ wkTopOn(): بعد خلاص السجل في يوم السجل ولو في مهام، السجل ينزل لتبويبه والمهام فوق.
- v113: OverlayUi مسودة السبب والمدة (dr_p/dr_w/dr_m/dr_t) بتتحفظ وترجع لو الشاشة اتفتحت تاني خلال 5 دقايق بعد قتل العملية؛ بتتمسح عند OK.
- v114: الحاجات اليومية: S.dy{items,hist,seen}, S.al.dyOn/dyT/dyRing/dyCh, dyOpen/dyDraw/dyAlarm، تبويب إعدادات y، سياق تحدي d، منبه native (Sched dy→DLY→AlarmService mode daily → route #daily)، سحب من الشمال.
- v115: جلسات (25+5/45+10): o.ses{len,rest,n}, o.sd/sb/sw، sesRow/sesSet/sesWhat/sesCheck/sesEnd/sesDist، S.sesLog + تبويب إعدادات j. الراحة بعد الجلسة = S.brk{ses:1,cap}. النهاية: stopAsk.
- v116: appsLoad كاش localStorage(appsC)+تحميل متأخر (لاج تبويب التطبيقات)؛ sesAuto: توزيع تلقائي عند تغيير تقدير جزء له أجزاء صغيرة (من غير زرار)؛ القايمة اليومية بتفتح بسحب لفوق من تحت.
- v117: الفعلي بيشمل الراحة والتوقيفات: o.rs (ms) بيتجمع في tmEndBreak، tmAct=tmElapsed+rs، tmPartMs/tmTaskMs/سجل tlog بيستخدموا tmAct؛ المقدر بالراحة؛ tmDiscard بيرجّع rs0.
- v118: شلت خانة المتوقع (س/د) من لوحة الوقت؛ الجلسات بس. إصلاح عرض المجموع (innerHTML مش textContent).
- v119: لوحة الوقت صندوق واحد (ابدأ + جلسات)، الجزء اللي جواه صغيرة من غير ابدأ، tmPartEst=max(est,مجموع الصغيرة)، سجل الجلسات تفصيلي في السجل الأسبوعي (sesWk, مفتاح تبويب sj).
- v120: ابدأ على جزء فيه صغيرة = بيشغّل أول صغيرة مش خلصت (التركيز عليها)، الفعلي بيتجمع للجزء من الصغيرة؛ زرار ⏸ إيقاف في لوحة الوقت = اختيار مؤقت/نهائي (النهائي → تحدي tmStop)؛ السجل الأسبوعي بيحسب الصغيرة بـtmAct.
- v121: توقيف نهائي من لوحة الوقت = stopAsk بدون تحدي (زرار ⏹ القديم لسه بتحدي حسب الإعدادات).
- v122: شلت تحدي عداد المؤقت نهائي (tmStop بدون تحدي، وشلت 'عداد المؤقت' من قايمة التحديات)، وشلت سؤال 'هتعمل إيه في الجلسة' قبل البدء (sesWhat لسه موجودة بس مش بتتنده).
- v123: رجّعت سؤال 'هتعمل إيه في الجلسة' قبل كل جلسة (v122 كنت شلته بالغلط).
- v124: عنوان الصغيرة بيلف؛ الاسترجاع من «ما اتعملش» بيخلّي المهمة it.keep (من غير أيام، بتفضل ظاهرة، sweep بيحدّث due لليوم، الأجزاء المعلّمة تفضل معلّمة)؛ pendCheck بس جوه نافذة rsnS..rsnE؛ خط بيخلص (trBar) في شاشة الشجرة + زرار تم في trEnd.
- v125: AppWatch.prompt: لو التحدي اتحل وفيه مسودة (سبب+مدة) بعد قتل العملية → AUTO OK بدون شاشة؛ منبه نهاية الوقت التقديري برا التطبيق (Sched te→TND→AlarmService tend→route #tend→tendRoute: شاشة الشجرة + لمسة تسكّت)؛ MainActivity.fg.
- v126: المهام الصغيرة كل واحدة بعرض كامل (flex 100%) والنص يلف سطور.
- v126: الصغيرة اللي عنوانها أطول من 16 حرف بتاخد عرض الصف كله (.kc.kl).
- v127: رجّعت تصميم الصغيرة جنب بعض (شلت .kc.kl)؛ الكلام الطويل بيلف داخل المربع (.kt wrap من v124).
- v128: رجّعت .kc للأصل (max-width:48%، جنب بعض) وكلام الصغيرة بيلف جواها؛ commit تاني v126 (a24abcd small tasks full width) كان عمل الصغيرة صف كامل وتم عكسه.
- v155: إصلاح نوافذ الإعدادات على WebView القديم (مفيش inset)، هدف التطبيقات جوه تبويب التطبيقات، أيقونات قديمة بدل اللي مش بتظهر.
- v156: الواجب الكبير: أجزاء الأيام الفايتة اللي ما اتعملتش بتتجمع مع النهاردة والأيام الفايتة بتستخبى؛ الحاجات اليومية: خيار التحدي (dyCh) والسجل مقفول جوه تبويبة.
- v157: التذكير: زرار «من غير سبب»، الأسبوع اللي فات يتسجل «بدون سبب» لوحده، المتراكم برا التذكير إلا لو اتفعّل (al.accRm).
- v158: راكمت كم مرة: إخفاء تبويبتها من السجل الأسبوعي (al.wkZq)، ونسبة المتراكم كفرق +/− جنب نسبة الأسبوع (al.accPct).
- v159: رجعت أيقونتين 🧩 و🧱 الأصليين، ورجع اختيار «كل قد إيه» قايمة.
- v167: صفحة القوايم تبويبات بعرض الشاشة وكروت المهام الأصلية، المهمة بتفتح صفحة كاملة، دورة قفل Deadline/Admin/Fun (Urgent مفتوحة) وتراجع، نقل وحذف، منبه الحاجات اليومية اتلغى.
- v168: تبويبات القوايم جوه الصفحة الرئيسية (مفيش صفحة منفصلة)، كروت صغيرة عمودين، المهمة المفتوحة صفحة كاملة بزرار إغلاق، المتفوتة (m) برا القوايم، «القادم» مستخبي لأنه هو Deadline.
- v169: سرعة (shim v160 على عناصر flex بس، nativeSync متأخر، الخط مش بيوقف الفتح)، شيل قوايم السحب، ضغطة مطولة للنقل، عداد وقت بالسحب، مهمة الآن، Admin/Fun في «مهمة جديدة»، الأجزاء لحد الأيام الفاضلة.
- v170: وقت القايمة = عدد جلسات × (جلسة+بريك) بعد تنازلي واحد (S.ls)، تقدير مهام القايمة ما يعديش وقتها، ومؤقت المهمة يقف لما وقت القايمة يخلص.
- v171: إيقاف وقت القايمة بسبب (S.ltLog)، توزيع الوقت الفاضل على القوايم (S.ltX)، مهمة الآن في عنوان Urgent، التخطيط العكسي (it.bd)، شيل أيام الأجزاء والتراكم من الكارت، أول تقدير (est0).
- v172: علامة ☆ النهارده (o.td) على المهمة والأجزاء والصغيرة والسريعة، تقييم اليوم عليها + المتفوتة، المتراكم في أيام السجل اختياري (al.dayAc)، شيل دايرة الشهر، شرح الالتزام.
- v173: أسئلة AI تحت «ما اتعملش» وأيقونة المساعد مستخبية في السجل الأسبوعي، المساعد يشوف أسباب التوقيف، نسبة الأسبوع على ☆ النهارده، تبويب الحاجات اليومية بقى سجل Admin بس، تبويبة التراكم مقفولة.
