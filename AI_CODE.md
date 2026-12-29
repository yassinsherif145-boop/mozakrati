# AI_CODE — الكود المهم (اتولّد تلقائي). افتح القسم اللي تحتاجه بس.
بصمة الكود f749ba4c. الدوال مضغوطة (مسافات)، والكود الأصلي في الملفات.

## index.html
### sweep (سطر 869)
```js
function sweep(T){ let ch=false; S.items.forEach(it=>{ if(!it.done&&!it.m&&diff(prs(it.due),T)===0&&preSchool(T)&&Array.isArray(it.subs)&&!it.subs.some(q=>q.t&&!q.d)&&it.subs.length<subMax(it)){it.subs.push({t:'🌙 مهام صغيرة',d:false,on:null,ad:ymd(T)});ch=true}
 if(it.keep){if(it.done||it.m){delete it.keep;ch=true}else if(it.due!==ymd(T)){it.due=ymd(T);if(prs(it.show)>T)it.show=ymd(T);ch=true}}
 if(it.type==='exam'&&it.np==='d'&&diff(prs(it.due),T)<=4){it.np='v';ch=true}
 if(!it.done&&!it.m&&(prs(it.due)<T||(!TM&&it.created!==ymd(T)&&diff(prs(it.due),T)===0&&!preSchool(T)&&!it.keep/*kp*/))){it.m=true;patEval(it);it.mday=prs(it.due)<T?null:ymd(T);S.miss=S.miss.filter(r=>r.id!==it.id);S.miss.push({id:it.id,t:it.title+(it.sid&&sname(it.sid)?' ('+sname(it.sid)+')':''),ty:it.type,due:it.due,subs:it.subs.filter(s=>s.t&&!s.d).map(s=>s.t)});ch=true}
 });
 const n0=S.miss.length;S.miss=S.miss.filter(r=>{const it=find(r.id);return !it||it.m});if(S.miss.length!==n0)ch=true;
 if(ch)save();
}
```
### preSchool (سطر 868)
```js
function preSchool(T){try{const n=NOW(),nm=n.getHours()*60+n.getMinutes(),a=firstStart(T.getDay());return a!=null&&nm<a}catch(e){return false}}
```
### todayTasks (سطر 916)
```js
function todayTasks(){const T=mid(NOW());
 return S.items.filter(i=>!i.m&&!i.done&&!exD(i,T)&&(vis(i,T)||(i.big&&i.subs.some(s=>!s.d)))).map(i=>{
 const parts=[],n0=diff(prs(i.due),T);
 if(i.type==='exam')i.subs.forEach((s,k)=>{if(s.t&&!s.d&&planned(i,k)<=T)parts.push(s.t+(isLate(i,k,T)?' (متراكم)':''))});
 else if(i.big&&!vis(i,T)){const di=Math.max(0,diff(T,prs(i.created)));i.subs.forEach((s,k)=>{if(s.t&&!s.d&&k<=di)parts.push(s.t)});if(!parts.length)parts.push('اكتب جزء النهاردة')}
 else i.subs.forEach(s=>{if(s.t&&!s.d)parts.push(s.t)});
 return{id:i.id,t:i.title+(i.sid&&sname(i.sid)?' ('+sname(i.sid)+')':''),ty:i.type,n:n0,parts,acc:acc(i),kw:i.kw||'',lv:(urg(i)||{lv:0}).lv}}).sort((a,b)=>b.lv-a.lv||a.n-b.n||(a.ty==='exam'?-1:1))}
```
### tmStart (سطر 1682)
```js
function tmStart(id,i,j,sk){const o=tmGet(id,i,j);if(!o)return;
 if(i!=null&&j==null&&o.c&&o.c.length){const k=o.c.findIndex(q=>!q.d);if(k>=0){tmStart(id,i,k,sk);return}}
 if(!(o.est>0)){toast('حدد عدد الجلسات الأول');OP['t'+kpath(id,i,j)]=true;draw();return}
 if(o.ses&&o.sd==null){o.sd=0;o.sb=o.ac||0;o.sw={}}
 if(!sk&&sesNeedWhat(o)){sesWhat(id,i,j);return}
 if(S.pz){pzShow();return}
 if(S.brk)tmEndBreak();
 if(S.run)tmPauseSilent();
 if(o.ss==null){o.ss=o.ac||0;o.s0=Date.now();o.rs0=o.rs||0}o.ts=Date.now();S.run={id,i:i==null?null:i,j:j==null?null:j};trEns(id);save();tmSync();draw();trOpen()}
```
### tmRem (سطر 1662)
```js
const tmRem=o=>o&&o.ses&&o.sd!=null&&o.sd<o.ses.n?(o.sb||0)+(o.sd+1)*o.ses.len*60000-tmElapsed(o):(o&&o.est>0?(o.est+(o.xt||0))*60000-tmElapsed(o):null);
```
### tmTxt (سطر 1663)
```js
const tmTxt=o=>{const r=tmRem(o);return r==null?fmtMS(tmElapsed(o)):fmtRem(r)}
```
### tmElapsed (سطر 1664)
```js
function tmElapsed(o){return (o.ac||0)+(o.ts?Date.now()-o.ts:0)}
```
### tmPause (سطر 1692)
```js
function tmPause(){const r=S.run;if(!r)return;tmPauseSilent();S.pz={id:r.id,i:r.i,j:r.j};save();tmSync();pzShow();draw()}
```
### tmStop (سطر 1701)
```js
function tmStop(){const r=tmCur();if(!r){S.stopPend=0;return}if($('saOv'))return;
 const o=tmGet(r.id,r.i,r.j);if(o&&o.est>0&&tmElapsed(o)>=o.est*60000){stopAsk({id:r.id,i:r.i==null?null:r.i,j:r.j==null?null:r.j});return}
 if(1){tmStopDo(r,true);return}if($('tsOv'))return;ringOn(true);S.stopPend=1;save();
 const c=CH('t'),qs=mkQsFor(c.ty,c.n,c.l,'q6');
 const ov=document.createElement('div');ov.id='tsOv';ov.style.cssText='position:fixed;top:0;right:0;bottom:0;left:0;z-index:99;background:#1e1b4b;color:#fff;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:12px;padding:20px;overflow:auto';document.body.appendChild(ov);
 chRun(ov,qs,'عشان تلغي العداد',()=>{ov.remove();ringOn(false);S.stopPend=0;tmStopDo(r,true)},()=>{if(window.__ringing){ringOn(false);clearTimeout(window.__rsT);window.__rsT=setTimeout(()=>{if($('tsOv'))ringOn(true)},20000)}})}
```
### tmEndBreak (سطر 1695)
```js
function tmEndBreak(){const b=S.brk;if(!b)return;ringOn(false);const it=find(b.id),o=tmGet(b.id,b.i,b.j);if(o)o.rs=(o.rs||0)+Math.max(0,brkMs(b));
 S.brl=S.brl||[];S.brl.push({id:String(b.t0),t0:b.t0,d:ymd(NOW()),what:b.what,ms:Math.max(0,brkMs(b)),task:it?it.title:'',part:(o&&o!==it&&o.t)?o.t:''});if(S.brl.length>400)S.brl.shift();S.brk=null}
```
### sesNext (سطر 1479)
```js
function sesNext(o,r){if(o&&o.ses&&o.sd!=null){const k=o.sd+1;if(k<=o.ses.n)return Date.now()+Math.max(1000,(o.sb||0)+k*o.ses.len*60000-tmElapsed(o))}return(r!=null&&r>0)?Date.now()+r:0}
```
### sesCheck (سطر 1483)
```js
function sesCheck(){const r=S.run;if(!r||$('ssE')||$('ssW')||$('saOv')||$('tsOv'))return;const o=tmGet(r.id,r.i,r.j);if(!o||!o.ses||o.sd==null)return;const k=o.sd+1;if(k>o.ses.n)return;if(tmElapsed(o)-(o.sb||0)>=k*o.ses.len*60000)sesEnd({id:r.id,i:r.i,j:r.j},o,k)}
```
### sesEnd (سطر 1484)
```js
function sesEnd(r,o,k){tmPauseSilent();o.sd=k;if(k<o.ses.n||o.ses.rest>0/*brk-last*/)S.brk={id:r.id,i:r.i,j:r.j,what:'راحة بعد الجلسة '+k,t0:Date.now(),cap:o.ses.rest*60000,ses:1};save();tmSync();draw();ringOn(true);const what=(o.sw&&o.sw[k])||'',it=find(r.id);
 trOpen();['txOv','ssE'].forEach(x=>{if($(x))$(x).remove()});const v=document.createElement('div');v.id='ssE';v.style.cssText='position:fixed;left:0;right:0;bottom:90px;z-index:97;text-align:center';v.innerHTML='<div style="background:var(--sf);color:var(--tx);border-radius:16px;padding:12px;margin:0 16px 10px"><small style="opacity:.6">جلسة '+k+'</small><br>«'+esc((S.items.find(x=>x.id===r.id)||{}).title||'')+'» خلصت؟</div><button class="go" id="ssY" style="font-size:20px;padding:12px 28px">✅ خلصت</button> <button class="ch" id="ssN" style="font-size:20px;padding:12px 28px">⏳ لسه</button>';document.body.appendChild(v);
 const fin=ok=>{ringOn(false);v.remove();S.sesLog=S.sesLog||[];S.sesLog.push({id:'s'+Date.now(),t0:Date.now(),d:ymd(NOW()),task:it?it.title:'',sj:(it&&it.sid&&sname(it.sid))||'',par:(r.j!=null&&it&&it.subs[r.i])?it.subs[r.i].t:'',part:(o!==it&&o.t)?o.t:'',k,n:o.ses.n,what,ok});if(S.sesLog.length>500)S.sesLog.shift();/*TREE-PER-SESSION*/try{const tq=S.trees&&S.trees[r.id];if(tq){const sp0=tq.sp;trPlant(r.id,true,true);if(k<o.ses.n)S.trees[r.id]=trNew(r.id,sp0)}}catch(e){}save();
 tmSync();draw()};
 $('ssY').onclick=()=>{nat('reasoned');fin(true)};$('ssN').onclick=()=>{nat('reasoned');fin(false)}}
```
### trLoop (سطر 1875)
```js
function trLoop(){try{trTick();trSweep();sesCheck();{const t0=Date.now();if(!window.__swT||t0-window.__swT>60000){window.__swT=t0;const n0=S.miss.length;sweep(mid(NOW()));if(S.miss.length!==n0)draw()}}const b=S.brk;if(b&&b.ses&&!b.pzAt&&!b.al&&brkMs(b)>=(b.cap||900000)){b.al=1;save();ringOn(true);trOpen();trDraw()}
 const r=S.run;if(r){const o=tmGet(r.id,r.i,r.j);if(o&&o.est>0&&!o.ses&&tmRem(o)<=0&&!o.alr&&!$('txOv')&&!$('saOv')&&!$('tsOv')){o.alr=1;save();trEnd()}}
 trUpd()}catch(e){}}
```
### notifPayload (سطر 1174)
```js
function notifPayload(force){const T=mid(NOW()),ty=ymd(T);const w=n=>n<=0?'النهاردة':n===1?'بكرة':n===2?'بعد يومين':'بعد '+n+' أيام';
 const all=S.items.filter(i=>!i.m&&!i.done).map(i=>({n:diff(prs(i.due),T),t:i.title+(i.sid&&sname(i.sid)?' ('+sname(i.sid)+')':''),d:DN[prs(i.due).getDay()],ty:i.type})).sort((a,b)=>a.n-b.n).map(x=>({t:x.t,w:w(x.n)+' · '+x.d,ty:x.ty}));
 const nm0=nowMin(),inWin=nm0<parseClock(S.al.bed||'22:00');let tk=(inWin||force)?todayTasks():[];if(!inWin&&!force){try{const T0=mid(NOW()),c=S.items.filter(x=>!x.done&&!x.m&&x.type==='exam'&&diff(prs(x.due),T0)>=0&&diff(prs(x.due),T0)<=1).sort((a,b)=>prs(a.due)-prs(b.due))[0];if(c){const sb=(c.subs||[]).find(q=>!q.d);tk=[{t:'🌙 '+(sb?(sb.t||sb.n||''):'راجع '+c.title),w:c.title+' · آخر يوم',ty:'exam'}]}}catch(e){}};if(T.getDay()===RD())tk=tk.filter(x=>{const q=find(x.id);return q&&((q.xd||[]).indexOf(ty)>=0||q.created===ty)});{const rx=(S.rmEx&&S.rmEx[ty])||[];if(rx.length)tk=tk.filter(x=>rx.indexOf(x.id)<0)}tk=tk.map(x=>{const q=find(x.id);return q?Object.assign({},x,{dl:diff(prs(q.due),T)}):x});
 const hush=!force&&(S.al.ntOff===ty||schoolNow(T,nm0));
 return{tasks:hush?[]:tk,hush,all,rest:T.getDay()===RD()&&!tk.length,nm:S.al.ntMode||'g',dn:S.items.filter(i=>i.done===ty).length}}
```
### scheduleList (سطر 1310)
```js
function scheduleList(){const out={rings:[],cuts:[],rsn:[],wk:[],dy:[],te:[]},now=Date.now(),T=mid(NOW());
 try{if(S.run){const o=tmGet(S.run.id,S.run.i,S.run.j);if(o&&o.est>0&&o.ts&&!o.alr){const r=tmRem(o);if(r>1000)out.te.push(now+r)}}}catch(e){}
 if(dyOn()&&S.al.dyRing!==false&&dyD().items.some(x=>x.t&&!x.d)){for(let d=0;d<10;d++){const day=addD(T,d),t=day.getTime()+parseClock(S.al.dyT||'19:00')*60000;if(t>now&&!(d===0&&S.dy.seen===ymd(day)))out.dy.push(t)}}
 const a0=parseClock(S.al.rsnS||'06:30'),a1=Math.max(a0,parseClock(S.al.rsnE||'07:10')),gp=Math.max(5,S.al.rsnI||10);
 const wins=day=>{const o=[];for(let m=a0;m<=a1;m+=gp)o.push(day.getTime()+m*60000);return o};
 for(let d=0;d<10;d++){const day=addD(T,d),dm=alarmMinD(day.getDay()),rest=day.getDay()===RD()&&!S.items.some(i=>!i.done&&!i.m&&(i.xd||[]).indexOf(ymd(day))>=0);
 if(!rest&&S.al.skip!==ymd(day)){const r=day.getTime()+dm*60000;if(r>now)out.rings.push(r)}
 const c=day.getTime()+(S.al.cut||20)*3600000;if(!rest&&c>now)out.cuts.push(c);
 if(day.getDay()===rvOn(ymd(day))){if(S.al.wkf!==false&&!(d===0&&!wkNeed())){const w0=wkStartMin(day.getDay());for(let m=w0;m<=w0+(a1-a0);m+=gp){const t=day.getTime()+m*60000;if(t>now)out.wk.push(t)}}}
 if(day.getDay()!==RD()&&day.getDay()!==rvOn(ymd(day))&&S.al.rsnOn!==false&&!(d===0&&!pendList().length))wins(day).forEach(t=>{if(t>now)out.rsn.push(t)})}
 try{const G=300000,pl=[],put=t=>{let m=true,g=0;while(m&&g++<60){m=false;for(const p of pl){if(Math.abs(t-p)<G){t=p+G;m=true;bre
…(مقطوع، اقرا الباقي من الملف)
```
### nativeSync (سطر 1324)
```js
function nativeSync(){try{if(window.Android&&!TM){if(Android.setTasks)Android.setTasks(JSON.stringify(notifPayload()));if(Android.setSchedule)Android.setSchedule(JSON.stringify(scheduleList()));tmSync();wtSync()}}catch(e){}}
```
### showAlarm (سطر 949)
```js
function showAlarm(force){if(S.al&&S.al.chOn===false){alBanner();return}if($('alOv')&&!force){alDraw();return}closeAlarm();const none=!alarmTasks().length;AL={step:'q',qs:mkQs(),ok:0,wr:[],wi:0,none:false,after:false};fetchQuotes();
 const o=document.createElement('div');o.id='alOv';o.style.cssText='position:fixed;top:8px;right:8px;left:8px;max-height:62%;z-index:90;background:#1e1b4b;color:#fff;border-radius:16px;box-shadow:0 0 0 100vmax rgba(0,0,0,.25);display:flex;flex-direction:column;align-items:center;gap:8px;padding:12px;overflow:auto';
 document.body.appendChild(o);document.body.classList.add('alB');const h=document.createElement('div');h.textContent='👀 بص على المهام اللي عليك';h.style.cssText='font-weight:800';o.appendChild(h);alDraw()}
```
### alBanner (سطر 945)
```js
function alBanner(){closeAlarm();if($('alBn'))return;const o=document.createElement('div');o.id='alBn';o.style.cssText='position:fixed;top:0;left:0;right:0;z-index:98;background:#1e1b4b;color:#fff;padding:12px 14px;display:flex;align-items:center;gap:10px';o.innerHTML='<div style="flex:1;font-weight:800">⏰ وقت المذاكرة · المهام اللي عليك قدامك</div><button class="go" id="alBd" style="font-size:18px;padding:10px 26px">تم</button>';document.body.appendChild(o);document.body.style.paddingTop='64px';$('alBd').onclick=()=>{const a=alState();a.st='started';save();o.remove();document.body.style.paddingTop='';nat('started');nat('openmain');draw()}}
```
### alStart (سطر 952)
```js
function alStart(){const a=alState();a.st='started';save();closeAlarm();nat('started');nat('openmain');draw()}
```
### route (سطر 1070)
```js
function route(){nat('ready');const h=(location.hash||'').replace('#','');if(h==='alarm'){if(alState().st==='started'){location.hash='';nat('started')}else showAlarm()}else if(h==='stop'){tmStop();if(!$('tsOv')){ringOn(false);location.hash='';nat('closeui')}}else if(h==='reason')reasonScreen([]);else if(h==='warn')showWarn();else if(h==='pend')pendScreen();else if(h==='wk')weeklyScreen();else if(h==='daily')dyAlarm();else if(h==='tend')tendRoute();else if(h==='pz')pzRoute()}
```
### weekData (سطر 637)
```js
function weekData(k){
 const days=FD.map((n,i)=>{const d=ymd(addD(prs(k),i));return{n,dt:d,e:S.log[d]||null}});
 const sc=days.filter(x=>x.e).map(x=>x.e.sc);
 const wE_=ymd(addD(prs(k),6)),dn_=(S.items||[]).filter(i=>i.done&&i.done>=k&&i.done<=wE_).length,un_=(S.miss||[]).filter(r=>r.due>=k&&r.due<=wE_).length,pct=(dn_+un_)?Math.round(dn_/(dn_+un_)*100):null;
 const acm={};
 days.forEach(x=>{if(!x.e)return;x.e.ac.forEach(t=>{if(!acm[t])acm[t]={t,n:x.n,dt:x.dt}})});
 (S.accu||[]).forEach(a=>{if(a.d>=k&&a.d<=ymd(addD(prs(k),6))&&!Object.keys(acm).some(q=>q===a.t||q.startsWith(a.t+' — ')))acm[a.t]={t:a.t,n:DN[prs(a.d).getDay()],dt:a.d}});
 const w0=prs(k),w1=addD(w0,6),mr=S.miss.filter(r=>{const d=prs(r.due);return d>=w0&&d<=w1}),dnm=r=>DN[prs(r.due).getDay()];
 return{days,pct,never:mr.map(r=>({id:r.id,t:r.t,ty:r.ty,n:dnm(r),dt:r.due})),nsubs:mr.flatMap(r=>r.subs.map((x,j)=>({id:r.id,j,p:r.t,t:x,ty:r.ty,n:dnm(r),dt:r.due}))),acl:Object.values(acm)};
}
```
### restoreMiss0 (سطر 880)
```js
function restoreMiss0(id){
 const i=S.miss.findIndex(r=>r.id===id);if(i<0)return;S.miss.splice(i,1);
 const it=find(id);
 if(it){const T=mid(NOW()),ex=it.type==='exam';it.m=false;it.done=null;it.keep=true;it.due=ymd(T);it.show=ymd(T);it.start=ymd(T);if(ex)it.np='v'}
 save();draw();
}
```
### dyDraw (سطر 1518)
```js
function dyDraw(){const o=$('dyOv');if(!o)return;const n=dyD().items.length+3;let r='';for(let i=0;i<n;i++)r+=dyRow(i);
 o.innerHTML=`<div class="row" style="justify-content:space-between"><button class="ch" onclick="dyClose()">✕ إغلاق</button></div><h2>📝 <input type="text" value="${esc(S.al.dyName||'الحاجات اليومية')}" oninput="S.al.dyName=this.value;save()" style="border:0;background:transparent;color:inherit;font:inherit;width:80%"></h2><div id="dyRows" style="padding-bottom:50vh">${r}</div>`}
```
### stDraw (سطر 983)
```js
function stDraw(){const p=$('stPanel');if(!p)return;const a=S.al,T=ymd(mid(NOW())),off=a.skip===T,tom=addD(mid(NOW()),1);
 const tabs=[['t','⏰ التوقيت'],['c','🧩 التحدي'],['n','🔔 الصوت والإشعارات'],['w','📱 التطبيقات'],['y','🗂 سجل Admin'],['u','🔄 التحديثات'],['k','🧱 راكمت كم مرة'],['q','⏳ وقت المهام'],['p','🔁 نمط المهام'],['x','🗑 المحذوف'],['l','🗒 باقي اللي الـ AI شايفه'],['d','💾 البيانات']];
 let b='';
 if(stTab==='l'){b+=aiMore()}else if(stTab==='t'){b+=ltPzSettings();
 b+='<div class="sd" style="margin-bottom:4px">المنبه بيرن مرة واحدة في اليوم، والشاشة بتعرض كل مهام النهاردة اللي ينطبق عليها نطاق المنبه.</div>';b+=sRow('⏰ منبه الأسباب (راكمت وما اتعملش)','',tgl('rsnOn',a.rsnOn!==false));b+=sRow('بيرن من الساعة','',`<input type="time" value="${esc(a.rsnS||'06:30')}" onchange="setAl('rsnS',this.value)">`);b+=sRow('لحد الساعة','',`<input type="time" value="${esc(a.rsnE||'07:10')}" onchange="setAl('rsnE',this.value)">`);b+=sRow('كل قد إيه','',selH('rsnI',[[5,'5 دقايق'],[10,'10 دقايق'],[15,'15 دقيقة'],[20,'20 دقيقة']].concat([5,10,15,20].includes(+a.rsnI||10)?[]:[[+a.rsnI,a.rsnI+' دقيقة']]),a.rsnI||10));
 b+=sRow('المنبه شغال النهاردة','لو قفلته النهاردة الإشعارات والمهام تفضل شغالة عادي، والمنبه بيرجع يشتغل لوحده بكرة من غير ما تفعّله.',`<input type="checkbox" ${off?'':'checked'} onchange="setAl('skip',this.checked?null:'${T}')">`);
 if(off)b+=`<div class="sd" style="color:var(--yl);opacity:1">مقفول النهاردة · بكرة هيرن الساعة ${fmt12(alarmMinD(tom.getDay()))}</div>`;
 b+=sRow(
…(مقطوع، اقرا الباقي من الملف)
```
### save (سطر 405)
```js
const save=()=>{trPurge();S.ts=Date.now();let js='';try{js=JSON.stringify(S);localStorage.setItem(K,js)}catch(e){};try{if(!TM&&window.Android&&Android.saveState)Android.saveState(js)}catch(e){};fsQueue()}
```
## ai.js
### gem (سطر 243)
```js
  function gem(parts, cb, o) {
 var key = ''; try { key = localStorage.getItem(KK) || ''; } catch (e) { }
 if (!key) return cb({ nokey: 1 });
 var sel = (o && o.model) || selRaw();
 var pick = sel === 'auto' ? ((o && o.strong) ? strongModel() : fastModel()) : sel;
 var models = [pick], fbk = [fastModel(), 'gemini-2.5-flash-lite', 'gemini-2.5-flash'], fi;
 for (fi = 0; fi < fbk.length; fi++) if (models.indexOf(fbk[fi]) < 0) models.push(fbk[fi]);
 var tk = (thinkMode() === 'on') || (thinkMode() === 'auto' && !!(o && (o.think || (o.strong && !o.nothink))));
 var tj = 0, i = 0, sp = (o && o.sys) ? o.sys : sysPrompt(), gc = { temperature: (o && o.temp != null) ? o.temp : 0.2 };
 if (!o || o.json !== false) gc.responseMimeType = 'application/json';
 var cont = (o && o.contents) ? o.contents : [{ role: 'user', parts: parts }];
 (function go() {
 var m = models[i], url = 'https://generativelanguage.googleapis.com/v1beta/models/' + m + ':generateContent?key=' + encodeURIComponent(key);
 var lad = [], gcm = {}, kk; for (kk in gc) gcm[kk] = gc[kk];
 lad = /^gemini-2\.5-/.test(m) ? [{ thinkingBudget: /pro/.test(m) ? 128 : 0 }] : (/^gemini-[3-9]/.test(m) ? [{ thinkingLevel: 'minimal' }, { thinkingLevel: 'low' }] : []);
 if (!tk && tj < lad.length) gcm.thinkingConfig = lad[tj];
 var body = JSON.stringify({ systemInstruction: { parts: [{ text: sp }] }, contents: cont, generationConfig: gcm });
 var ctl = null, to = null; try { ctl = new AbortController(); to = setTimeout(function () { ctl.a
…(مقطوع، اقرا الباقي من الملف)
```
### gSend (سطر 1174)
```js
  function gSend() {
 if (BUSY) return;
 sttOff();
 var ta = $('gTx'), tx = ta.value.trim();
 if (!tx && !IMG) return;
 if (MODE === 'task') return taskSend(tx);
 setSt('');
 if (!CUR) { CUR = { id: 'c' + Date.now(), t: '', ts: Date.now(), m: [] }; CHATS.unshift(CUR); }
 if (!CUR.t) CUR.t = (tx || 'صورة').slice(0, 40);
 var img = IMG; CUR.m.push({ r: 'u', x: tx || '(صورة)', i: img ? 1 : 0 }); CUR.ts = Date.now();
 IMG = null; ta.value = ''; gGrow(); gImUi(); gAct(); chSave();
 var ca = img ? 0 : codeAsk(tx);
 if (ca) {
 var cc = CUR, msg = { r: 'a', x: '' }; cc.m.push(msg);
 var upd = function (x) { msg.x = x; if (CUR === cc) gRender(true); };
 gRender(true);
 return review(tx, ca === 2, errLines(15), upd, function (x) { upd(x); chSave(); });
 }
 BUSY = true; gBusyUi(); gRender(true);
 var con = [], k, mm = CUR.m.filter(function (z) { return z.r === 'u' || z.r === 'a'; }).slice(-13);
 while (mm.length && mm[0].r !== 'u') mm.shift();
 for (k = 0; k < mm.length; k++) {
 var pt = [{ text: mm[k].x }];
 if (k === mm.length - 1 && img) pt.push({ inlineData: { mimeType: 'image/jpeg', data: img } });
 con.push({ role: mm[k].r === 'u' ? 'user' : 'model', parts: pt });
 }
 var cur = CUR, strongQ = needStrong(tx), pick = selRaw() === 'auto' ? (strongQ ? strongModel() : fastModel()) : selRaw();
 lg('ai', 'chat q ' + tx.length + ' chars');
 gem(null, function (e, t, used) {
 BUSY = false; gBusyUi();
 if (e) cur.m.push({ r: 'e', x: errMsg(e) });
 else { t = aiActs(String(t || '')); var a =
…(مقطوع، اقرا الباقي من الملف)
```
### chatSys (سطر 632)
```js
  function chatSys(q) {
 return 'You are the built-in assistant of ONE student\'s study app "مذاكرتي". The student studies in an Italian-language school: subjects and terms may be Italian (keep Italian terms as they are, explain in Egyptian Arabic).\n' +
 'YOUR JOB: DO what he asks, immediately, in the first reply. No small talk, no greeting, no "how are you", no asking what he wants when he already said it, no repeating his request back, no long intro. If one detail is truly missing, ask ONE short question, otherwise act.\n' +
 'WHAT YOU CAN DO:\n' +
 '1. Add / edit / delete app data (tasks, subjects, timetable) using the actions block described below. When he asks for tasks, build them from his words and the APP DATA (subjects, dates), do not ask for details you can infer.\n' +
 '2. Study help for his tasks and subjects: short summaries, explanations, practice questions with answers, study plans split over the days left. Use general knowledge for study content; keep it correct and concise.\n' +
 '3. Questions about his own data (tasks, logs, missed items, reasons, habits): answer ONLY from APP DATA. Never invent tasks, dates, numbers or reasons about him. If the data does not contain the answer, say "معنديش فكرة" + one short line why.\n' +
 '4. Problems/bugs: quote RECENT_ERRORS / RECENT_LOG_LINES / NATIVE_EVENTS exactly (NATIVE_EVENTS is the phone-side Java log and the ONLY real evidence for alarm, timer, notification and app-usage problems: ARM OVERLAP = two reminders sch
…(مقطوع، اقرا الباقي من الملف)
```
### appCtx (سطر 483)
```js
  function appCtx(q) {
 var o = [];
 function g(k) { try { return S[k]; } catch (e) { return null; } }
 function sl(k, n) { var a = g(k); return (a && a.slice) ? a.slice(-n) : a; }
 o.push('TODAY: ' + iso(today()) + ' (' + DAYS[today().getDay()] + ')');
 try { o.push('APP_VER: ' + APP_VER); } catch (e) { }
 o.push('SUBJECTS: ' + jsn(g('subjects'), 3000));
 var lean = (typeof q === 'string') && !/(وقت|سجل|استراح|فات|فاتن|متأخر|سبب|تطبيق|استخدام|خطأ|مشكل|اسبوع|أسبوع|شهر|سنة|سنه|هدف|التزم|التزمت|نمط|أنماط|انماط|متوسط|بتاخد|بياخد|ساعة|ساعات|دقايق|دقيقة|أخدت|اخدت|مدة|منبه|تنبيه|عداد|إشعار|اشعار|رنين|نمط|حلل|log|error|time|usage|week|month)/i.test(q);
 if (lean) {
 var op = []; try { op = (g('items') || []).filter(function (x) { return !x.done; }); } catch (e) { }
 o.push('ITEMS (open exams/homework only; type hw|exam, due = date, subs = parts): ' + jsn(op, 9000));
 o.push('TIMETABLE (raw): ' + jsn(g('tt'), 3000));
 return o.join('\n\n');
 }
 o.push('ITEMS (exams/homework; type hw|exam, due = date, done, subs = parts): ' + jsn(g('items'), 30000));
 o.push('TIMETABLE (raw): ' + jsn(g('tt'), 6000));
 o.push('TIME_LOG (raw, last 150): ' + jsn(sl('tlog', 150), 12000));
 o.push('BREAK_LOG (raw, last 80): ' + jsn(sl('brl', 80), 5000));
 o.push('MISSED (raw, last 80): ' + jsn(sl('miss', 80), 6000));
 o.push('WEEKLY_REASONS (raw): ' + jsn(g('wrs'), 5000));
 o.push('WEEKLY_DONE (raw): ' + jsn(g('wkd'), 2000));
 o.push('RUNNING_NOW (timer/break/pause): ' + jsn({ run: g('run'), brk: g('brk'),
…(مقطوع، اقرا الباقي من الملف)
```
### review (سطر 1103)
```js
  function review(q, full, extra, show, done) {
 if (RV) return done('فيه فحص شغال دلوقتي. استنى لما يخلص.');
 RV = true;
 var found = [], notes = [], fails = [], model = {}, seen = {}, shown = '', cv = [], ciRep = null, ciHead = [];
 function end(t) { RV = false; lg('ai', 'review done ' + found.length); done(t); }
 function add(files, js, m) {
 if (m) model[m] = 1;
 if (js.answer) notes.push(String(js.answer));
 (js.cannotVerify || []).forEach(function (z) { z = String(z || ''); if (z && cv.indexOf(z) < 0) cv.push(z); });
 (js.findings || []).forEach(function (x) {
 var at = locate(files, x), k = x.file + '|' + norm(x.quote);
 if (!at || seen[k]) return; seen[k] = 1; x.at = at; found.push(x);
 });
 }
 function report(files, total, ok) {
 var o = ['=== سجل فحص الكود — مذاكرتي ===', 'الوقت: ' + stamp() + ' | ' + dig() + ' | ai' + AI_VER, 'السؤال: ' + (q || 'مراجعة كاملة'),
 full ? 'التغطية: ' + ok + ' من ' + total + ' أجزاء (' + files.length + ' ملف) | كود GitHub main' : 'فحص مركز على الأجزاء المرتبطة بس | كود GitHub main',
 'الموديل: ' + (Object.keys(model).join(', ') || '؟')];
 o.push('', ciSum(ciRep, ciHead));
 if (notes.length && q) o.push('', 'الإجابة (تقدير Gemini): ' + notes.join('\n'));
 o.push('', 'مشاكل عدّت المراجعة التانية وسطرها موجود فعلاً: ' + found.length);
 found.slice(0, 15).forEach(function (x, n) {
 var f = x.at.f, i = x.at.i;
 o.push('', (n + 1) + ') [' + x.severity + '] ' + f.p + ':' + (i + 1), 'المشكلة: ' + x.problem, 'السبب: ' + x.why, 'الحل المقترح: ' 
…(مقطوع، اقرا الباقي من الملف)
```
### twoPass (سطر 1070)
```js
  function twoPass(code, q, extra, cb) {
 var head = (q ? 'سؤال المستخدم / المشكلة: ' + q + '\n' : '') + (extra ? 'سجل التطبيق:\n' + extra + '\n' : '');
 ask(BASE + (q ? 'Focus on the user question and put the direct answer in "answer"; if the shown code is not enough say so. ' : '') + FMT, head + code, function (e, a, m) {
 if (e) return cb(e);
 if (!(a.findings || []).length) return cb(null, a, m);
 ask(CHECK + FMT, head + 'CANDIDATES:\n' + JSON.stringify(a) + '\nCODE:\n' + code, cb);
 });
 }
```
### gemMic (سطر 831)
```js
  function gemMic() {
 if (!window.Android || !Android.recStart) { setSt('المايك ده محتاج تحديث التطبيق'); return; }
 if (!GREC) {
 var ok = false; try { ok = Android.recStart(); } catch (e) { lg('ERR', 'recStart ' + e.message); }
 if (!ok) { setSt('وافق على إذن الميكروفون ودوس تاني'); return; }
 GREC = true; STT.on = true; setSt('🔴 بسجّل… دوس ■ لما تخلص', 1); micUi(); return;
 }
 GREC = false; STT.on = false; micUi();
 var d = ''; try { d = Android.recStop(); } catch (e) { }
 if (!d) { setSt('التسجيل فشل. جرّب تاني.'); return; }
 setSt('⏳ بكتب كلامك…', 1);
 gem(null, function (e, t) {
 var ta = $('gTx'); if (!ta) return;
 if (e) { setSt(errMsg(e)); return; }
 setSt(''); ta.value += (ta.value ? ' ' : '') + String(t || '').trim(); gGrow(); gAct();
 }, { json: false, temp: 0, strong: true, nothink: true, sys: 'You are a speech-to-text engine. Transcribe the audio exactly as spoken, in whatever language is spoken: Arabic (keep the Egyptian dialect), English, Italian, or any other language, and several languages mixed inside one sentence. Detect the language of EVERY word separately. NEVER translate and NEVER transliterate: Arabic words are written in Arabic script, and Italian, English or other foreign words are written in their own language with Latin letters (example: write Ciao come stai, not تشاو كومي ستاي; write verifica, not فيريفيكا). Output only the transcript, empty if silent.', contents: [{ role: 'user', parts: [{ text: 'Transcribe this audio. Keep every language as sp
…(مقطوع، اقرا الباقي من الملف)
```
### aiOpen (سطر 1209)
```js
  function aiOpen() {
 closeOv('aiMain'); if (!$('gOne')) { var cs = document.createElement('style'); cs.id = 'gOne'; cs.textContent = '#gNw,#gTc,#gTt{display:none!important}'; document.head.appendChild(cs); } IMG = null; CUR = null; MODE = 'chat'; BUSY = false; gCss();
 var o = document.createElement('div'); o.id = 'aiMain';
 o.style.cssText = 'position:fixed;top:0;right:0;bottom:0;left:0;z-index:98;background:rgba(0,0,0,.45);display:flex;align-items:center;justify-content:center;padding:14px';
 var bt = 'border:0;background:none;font-family:inherit;color:#1f1f1f;box-shadow:none;';
 o.innerHTML = '<div id="gCard" style="position:relative;width:100%;max-width:520px;height:58vh;min-height:430px;max-height:660px;border-radius:28px;background:linear-gradient(180deg,#fbfcfe 0%,#f3f7fd 55%,#d9e7fa 100%);color:#1f1f1f;display:flex;flex-direction:column;overflow:hidden;font-family:inherit">' +
 '<div style="display:flex;align-items:center;gap:4px;padding:10px 12px 4px"><button id="gMenu" style="' + bt + 'font-size:24px;padding:2px 6px">☰</button><select id="gMd" style="border:0;background:transparent;font-size:15px;font-weight:600;color:#1f1f1f;max-width:48%;min-width:0;box-shadow:none;text-overflow:ellipsis"></select><span style="flex:1"></span><button id="gNw" style="' + bt + 'font-size:21px;padding:2px 3px">✎</button><button id="gQ" style="' + bt + 'font-size:21px;padding:2px 3px">✕</button></div>' +
 '<div id="gBody" style="flex:1;overflow:auto;padding:4px 16px"></div>' +
 '<div
…(مقطوع، اقرا الباقي من الملف)
```
### histTxt (سطر 613)
```js
  function histTxt() {
 var ev = evLoad(), td = dstr(new Date()), o = '\nHISTORY (recorded by the app since ' + (ev.length ? dstr(new Date(ev[0][0])) : 'now') + '; never invent older data; say clearly when data is missing). When the user asks for a weekly/monthly/yearly summary or an analysis, these rules override the brevity rule above; give a complete, accurate summary: created, done, deleted before/after due date, carried over, usage. ';
 var mo = {}, wk = {};
 ev.forEach(function (e) {
 var d = new Date(e[0]), m = dstr(d).slice(0, 7), w = dstr(new Date(d.getTime() - ((d.getDay() + 6) % 7) * 864e5));
 [[mo, m], [wk, w]].forEach(function (z) { var b = z[0][z[1]] = z[0][z[1]] || {}; b[e[1]] = (b[e[1]] || 0) + 1; });
 });
 var wks = {}; Object.keys(wk).sort().slice(-10).forEach(function (k) { wks[k] = wk[k]; });
 var late = (S.items || []).filter(function (x) { return !x.done && x.due && x.due < td; }).slice(0, 25).map(function (x) { return [x.title, x.due]; });
 o += JSON.stringify({ perMonth: mo, perWeekStartingMonday: wks, overdueNotDone: late, recentEvents: ev.slice(-60).map(function (e) { return [dstr(new Date(e[0])), e[1], e[2], e[3], e[4], e[5]]; }) }).slice(0, 9000);
 o += '\nevents: add=created, done, undone, del-done=deleted after finishing, del-notdone=deleted without finishing (last field says how early).';
 o += coachTxt() + trendTxt();
 try { var u = window.Android && Android.usageData && Android.usageData(); if (u) o += '\nAPP USAGE of apps the user chose to tr
…(مقطوع، اقرا الباقي من الملف)
```
## Notifs.java
### Notifs.java:timer
```java

 static void timer(Context c, String json) {
 EvLog.add(c, "TIMER", json);
 try {
 OverlayUi.bubble(c, json);
 NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
 if (json == null || json.isEmpty()) {
 nm.cancel(1001);
 // رجّع إشعار المهام اللي كان مستخبي وقت العداد
 SharedPreferences sp = c.getSharedPreferences("mzk", Context.MODE_PRIVATE);
 sp.edit().putBoolean("tmrOn", false).apply();
 String lt = sp.getString("lastTasks", "");
 if (!lt.isEmpty()) show(c, lt);
 else if (AppWatch.running) idle(c, "مفيش مهام دلوقتي");
 else nm.cancel(1000);
 return;
 }
 ensure(c);
 JSONObject o = new JSONObject(json);
 String k = o.optString("k");
 String l = o.optString("l");
 long s = o.optLong("s", System.currentTimeMillis());
 long e = o.optLong("e", 0);
 long fz = o.optLong("fz", -1L);
 String mt = o.optString("m");
 c.getSharedPreferences("mzk", Context.MODE_PRIVATE).edit().putBoolean("tmrOn", true).apply();
 Notification.Builder b = new Notification.Builder(c, CH)
 .setSmallIcon(R.drawable.ic_stat)
 .setContentTitle(l.isEmpty() ? "عداد" : l)
 .setContentText(fz >= 0 ? "متوقفة مؤقتًا · " + OverlayUi.clk(fz) : mt)
 .setOngoing(true)
 .setOnlyAlertOnce(true)
 .setShowWhen(true)
 .setUsesChronometer(fz < 0)
 .setWhen(e > System.currentTimeMillis() ? e : s)
 .setChronometerCountDown(fz < 0 && e > System.currentTimeMillis())
 .setVisibility(Notification.VISIBILITY_PUBLIC)
 .setContentIntent(PendingIntent.getActivity(c, 1, new Intent(c, MainAct
…(مقطوع، اقرا الباقي من الملف)
```
### Notifs.java:show
```java

 static void show(Context c, String json) {
 try {
 SharedPreferences p = c.getSharedPreferences("mzk", Context.MODE_PRIVATE);
 NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
 ensure(c);
 try {
 if (new JSONObject(json).optBoolean("hush", false)) {
 NotificationManager nmh = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
 nmh.cancel(1000);
 nmh.cancel(900);
 cancelKids(nmh);
 p.edit().putString("nids", "").putString("lastjson", "").putString("lastTasks", "").apply();
 if (AppWatch.running) idle(c, "مفيش مهام دلوقتي");
 return;
 }
 if (new JSONObject(json).optBoolean("rest", false)) {
 p.edit().putString("lastTasks", "").apply();
 clear(c);
 return;
 }
 } catch (Exception e) {
 }
 p.edit().putString("lastTasks", json).apply();
 boolean present = false;
 boolean tmr = false;
 try {
 for (StatusBarNotification sbn : nm.getActiveNotifications()) {
 if (sbn.getId() == 1000) present = true;
 if (sbn.getId() == 1001) tmr = true;
 }
 } catch (Exception e) {
 }
 if (p.getBoolean("tmrOn", false)) tmr = true;
 if (tmr) {
 holdForTimer(c);
 return;
 }
 if (present && json.equals(p.getString("lastjson", ""))) return;
 clear(c);
 JSONArray a;
 String jt = json.trim();
 if (jt.startsWith("{")) {
 a = new JSONObject(jt).optJSONArray("tasks");
 } else {
 a = new JSONArray(jt);
 }
 if (a == null || a.length() == 0) return;
 RemoteViews small = new RemoteViews(c.getPackageName(), R.layout.notif_row);
 fillRow(small, a.g
…(مقطوع، اقرا الباقي من الملف)
```
## Bridge.java
### Bridge.java:onAlarm
```java
    public void onAlarm(String ev, int v) {
 if ("started".equals(ev) || "reasoned".equals(ev)) {
 Util.stopAlarm(c);
 Util.closeAlarmUi(c);
 } else if ("snooze".equals(ev)) {
 Util.stopAlarm(c);
 Sched.snooze(c, v);
 Util.closeAlarmUi(c);
 } else if ("reason".equals(ev)) {
 Util.silence(c, 0);
 } else if ("silence".equals(ev)) {
 Util.silence(c, v);
 } else if ("closeui".equals(ev)) {
 Util.closeAlarmUi(c);
 } else if ("openmain".equals(ev)) {
 Util.openMain(c);
 } else if ("ready".equals(ev)) {
 AlarmActivity.ready = true;
 }
 }
```
### Bridge.java:setSchedule
```java
    public void setSchedule(String json) {
 Sched.save(c, json);
 Sched.arm(c);
 }
```
### Bridge.java:setTimer
```java
    public void setTimer(String json) {
 Notifs.timer(c, json);
 }
```
### Bridge.java:setTasks
```java
    public void setTasks(String json) {
 Notifs.show(c, json);
 }
```
### Bridge.java:usageData
```java
    public String usageData() {
 try {
 UsageCalc.refresh(c);
 EvLog.add(c, "USAGE", "read usageChars=" + c.getSharedPreferences("watch", Context.MODE_PRIVATE).getString("usage", "{}").length());
 SharedPreferences s = c.getSharedPreferences("watch", Context.MODE_PRIVATE);
 return "{\"u\":" + s.getString("usage", "{}") + ",\"h\":" + s.getString("hours", "{}")
 + ",\"n\":" + s.getString("names", "{}") + ",\"c\":" + s.getString("commits", "[]") + "}";
 } catch (Exception e) {
 return "{}";
 }
 }
```
### Bridge.java:saveState
```java
    public void saveState(String json) {
 try {
 c.getSharedPreferences("mzk", Context.MODE_PRIVATE).edit().putString("state", json).apply();
 } catch (Exception e) {
 }
 }
```
## AlarmService.java
### AlarmService.java:onStartCommand
```java
    public int onStartCommand(Intent i, int flags, int startId) {
 String a = (i == null) ? null : i.getAction();
 if ("SILENCE".equals(a)) {
 if (!running) {
 stopSelf();
 return START_NOT_STICKY;
 }
 int sec = i.getIntExtra("sec", 0);
 quietUntil = sec > 0 ? System.currentTimeMillis() + sec * 1000L : Long.MAX_VALUE;
 stopSound();
 return START_NOT_STICKY;
 }
 Notifs.ensure(this);
 String mode = (i == null) ? null : i.getStringExtra("mode");
 EvLog.add(this, "SVC", "start mode=" + mode + " alreadyRinging=" + running);
 boolean weekly = "weekly".equals(mode);
 boolean reason = "reason".equals(mode) || weekly;
 boolean daily = "daily".equals(mode);
 boolean tend = "tend".equals(mode);
 route = tend ? "#tend" : (daily ? "#daily" : (weekly ? "#wk" : (reason ? "#pend" : "#alarm")));
 silent = "reason".equals(mode);
 Intent ai = new Intent(this, AlarmActivity.class);
 ai.putExtra("route", route);
 ai.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
 PendingIntent pi = PendingIntent.getActivity(this, 77, ai,
 PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
 Notification n = new Notification.Builder(this, Notifs.ALARM)
 .setSmallIcon(R.drawable.ic_stat)
 .setContentTitle(tend ? "الوقت خلص" : daily ? "الحاجات اليومية" : (weekly ? "السجل الأسبوعي" : (reason ? "اكتب الأسباب" : "وقت المذاكرة")))
 .setContentText(tend ? "الوقت التقديري خلص" : daily ? "افتح وشوف حاجات النهاردة" : (weekly ? "افتح واكتب السجل الأسبوعي" : (reason ? "افتح واكتب الأسباب" : "افتح وابدأ")))
 .setCateg
…(مقطوع، اقرا الباقي من الملف)
```
## Sched.java
### Sched.java:arm
```java

 static void arm(Context c) {
 try {
 JSONObject o = new JSONObject(prefs(c).getString("sched", "{}"));
 long now = System.currentTimeMillis();
 AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
 long r = next(o.optJSONArray("rings"), now);
 long k = next(o.optJSONArray("cuts"), now);
 long q = next(o.optJSONArray("rsn"), now);
 long w = next(o.optJSONArray("wk"), now);
 long y = next(o.optJSONArray("dy"), now);
 long te = next(o.optJSONArray("te"), now);
 EvLog.arm(c, now, r, k, q, w, y, te);
 if (r > 0) {
 am.setAlarmClock(new AlarmManager.AlarmClockInfo(r, showPi(c)), firePi(c, 1, "RING"));
 } else {
 am.cancel(firePi(c, 1, "RING"));
 }
 if (k > 0) {
 exact(am, k, firePi(c, 3, "CUT"));
 } else {
 am.cancel(firePi(c, 3, "CUT"));
 }
 if (q > 0) {
 exact(am, q, firePi(c, 4, "RSN"));
 } else {
 am.cancel(firePi(c, 4, "RSN"));
 }
 if (w > 0) {
 exact(am, w, firePi(c, 5, "WKL"));
 } else {
 am.cancel(firePi(c, 5, "WKL"));
 }
 if (te > 0) {
 exact(am, te, firePi(c, 7, "TND"));
 } else {
 am.cancel(firePi(c, 7, "TND"));
 }
 if (y > 0) {
 exact(am, y, firePi(c, 6, "DLY"));
 } else {
 am.cancel(firePi(c, 6, "DLY"));
 }
 } catch (Exception e) {
 }
 }
```
## AppWatch.java
### AppWatch.java:onStartCommand
```java
    public int onStartCommand(Intent i, int flags, int startId) {
 log(this, "service cmd=" + (i == null ? "null" : i.getAction()) + " running=" + running);
 startFg();
 if (!running) {
 running = true;
 load();
 lastEv = System.currentTimeMillis() - 600000L;
 h.post(tick);
 }
 String a = (i == null) ? null : i.getAction();
 if ("CFG".equals(a)) {
 readCfg();
 } else if ("COMMIT".equals(a)) {
 addCommit(i.getStringExtra("p"), i.getStringExtra("n"), i.getStringExtra("w"), i.getLongExtra("u", 0L));
 }
 return START_STICKY;
 }
```
### AppWatch.java:load
```java

 void load() {
 until.clear();
 lastCommit.clear();
 try {
 JSONArray commits = new JSONArray(sp().getString("commits", "[]"));
 for (int k = 0; k < commits.length(); k++) {
 JSONObject c = commits.optJSONObject(k);
 if (c == null) continue;
 String p = c.optString("p");
 until.put(p, Long.valueOf(c.optLong("u")));
 left.put(p, Long.valueOf(Math.max(0L, c.optLong("u") - System.currentTimeMillis())));
 lastCommit.put(p, Long.valueOf(c.optLong("id")));
 }
 } catch (Exception e) {
 }
 try {
 JSONObject lo = new JSONObject(dayKey(System.currentTimeMillis()).equals(sp().getString("leftDay", "")) ? sp().getString("left", "{}") : "{}");
 java.util.Iterator<String> it = lo.keys();
 while (it.hasNext()) {
 String k = it.next();
 left.put(k, Long.valueOf(lo.optLong(k)));
 }
 } catch (Exception e) {
 }
 readCfg();
 }
```
### AppWatch.java:step
```java

 void step() throws Exception {
 long now = System.currentTimeMillis();
 if (tracked.isEmpty() || !hasUsage(this)) return;
 if (usm == null) usm = (UsageStatsManager) getSystemService(Context.USAGE_STATS_SERVICE);
 UsageEvents ue = usm.queryEvents(lastEv, now);
 UsageEvents.Event e = new UsageEvents.Event();
 while (ue.hasNextEvent()) {
 ue.getNextEvent(e);
 int t = e.getEventType();
 String p = e.getPackageName();
 if (t == 1) {
 cur = p;
 } else if (t == 2) {
 if (p.equals(cur)) cur = "";
 } else if (t == 16) {
 cur = "";
 }
 }
 lastEv = now - 3000L;
 if (now - lastRefresh > 1800000L) {
 lastRefresh = now;
 new Thread(new Runnable() {
 @Override
 public void run() {
 UsageCalc.refresh(AppWatch.this);
 }
 }).start();
 }
 PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
 boolean on = pm.isInteractive();
 // لو خرجت من التطبيق (أو قفلت الشاشة) وشاشة السؤال لسه ظاهرة: تتقفل لوحدها
 String cp = OverlayUi.checkPkg;
 if (OverlayUi.checkShown && cp != null && !"__test".equals(cp)) {
 // بنعتبره «خرج» بس لو الشاشة اتقفلت أو دخل تطبيق تاني فعلاً لمدة ~3 ثواني (مش مجرد حدث وقتي من الكيبورد/النافذة)
 boolean imeNow = on && cur.length() > 0 && isIme(cur); /*away-fix*/
 boolean awayNow = !on || cur.length() == 0 || (!cp.equals(cur) && !imeNow);
 int needAway = !on ? 1 : (cur.length() == 0 ? 10 : (cur.equals(homePkg()) ? 1 : 3));
 if (imeNow) {
 } else if (awayNow) {
 away++;
 if (away >= needAway) {
 away = 0;
 fresh.add(cp);
 log(this, "DISMISS away pkg=" + cp 
…(مقطوع، اقرا الباقي من الملف)
```
## فهرس كل الدوال
index.html: showErr@384 sf@385 safeS@386 load@390 norm@392 nextClass@415 lbl@417 sname@418 pick@421 dueOf@422 closeSheet@423 subjSheet@424 pickSubj@428 dateBtn@429 dateSheet@431 dpDraw@432 dpNav@435 dpPick@436 subjBtn@437 msg@439 find@441 toggle@442 accClean@443 trPurge@444 trPush@445 trPushDy@446 trRestore@447 ttFmt@448 ttItemMs@449 taskTimes@450 ttText@457 pnTok@460 pnLev@462 pnSim@463 pnGroups@466 pnIcon@478 pnText@479 agFmt@481 wGoalSet@482 wGoalFor@483 agDay@484 agWeeks@485 agText@486 alChk@488 delItem@497 addSub@498 setSub@499 chkDone@500 togSub@501 kidSync@502 togK@503 togKA@504 addKid@505 togKid@506 delKid@507 kcTog@508 kidsHtml@509 delSub@514 addSubj@515 setType@516 togDay@517 expo@518 impo@519 delSubj@520 wdays@523 restDates@524 xdOpts@526 daysLeft@527 xdAdd@528 exFit@529 xdDel@530 xdChip@531 xdBtns@532 backWd@533 pinOpen@538 bigDay@539 bigSubs@540 freeMark@541 freeTog@542 freeNew@543 nearOn@544 subMax@545 adderHtml@546 urg@549 ugHtml@560 dyHtml@561 boxHtml@563 card@565 extra@577 refresh@580 mv@602 attHtml@603 attDraw@604 rdWork@605 rdRest@606 RD@607 rvHist@608 rvOn@609 rvDay@610 hadT@611 noteAny@612 lgStat@613 lgCount@614 appCount@615 rvWeek@617 wkTopOn@618 place@619 note@625 logToday@626 clp@635 weekData@636 weeksAll@646 mInfo@652 ring@659 lab2@661 bars@662 line@670 net@678 dayItems@687 closeDay@688 showDay@690 daysPage@703 wkZq@709 wkDetail@713 accDiff@734 accTag@735 wkRender@736 moDetail@743 moRender@750 yrList@752 yrCal@753 yrPick@754 tlStats@755 avgRows@756 moAvg@757 allAvg@758 avgNote@759 avgOk@760 yrRender@761 yeSound@768 yEnd@769 yeClose@773 goWeek@774 commitStats@775 newCode@778 setCode@779 syncDays@780 demoData@781 resetUI@782 enterTest@783 fakeSet@785 fakeNext@786 subjIn@787 actMark@790 activeSet@791 calStats@792 calNav@794 calGrid@795 calRender@800 ycNav@806 mkCode@811 loadSchool@812 ttNm@822 ttOpen@823 ttClose@827 askDlg@829 ttDraw@830 ttAfter@842 ttPaintTog@843 ttCell@844 ttSheet@845 ttSet@847 ttMove@848 ttGhost@849 ttBind@850 ttTimes@855 ttTimesDraw@856 ttSetT@860 ttShift@861 ttPhoto@862 ttLoad@863 fsQueue@864 vis@865 shw@866 preSchool@867 sweep@868 ntToggle@876 restoreMiss0@879 redoDone@885 prevLessons@895 lsBody@896 lsPop@898 lsDone@902 isLate@905 lastEnd@908 wkAft@910 wkStartMin@911 alarmMinD@912 todayTasks@915 readiness@922 examsWeek@931 closeWarn@932 hwRate@933 ringW@934 warnRows@936 showWarn@937 alState@942 closeAlarm@943 alBanner@944 featShow@945 showAlarm@948 alStart@951 toast@952 alLater@953 closeReason@956 reasonScreen@957 rsChk@961 rsSave@962 setClose@965 setOpen@966 setAl@969 toneSet@973 aiMore@975 stTabSet@981 stDraw@982 route@1069 alarmTasks@1077 togPick@1079 alTap@1080 QALL@1088 qShort@1089 qSel@1090 pickFrom@1092 pickQuotes@1095 fetchQuotes@1096 mkMath@1100 mk1@1105 chMig@1113 chCtxSet@1117 chSet@1118 chTogT@1119 chPage@1120 mkQsFor@1131 mkQs@1134 chRun@1135 draw@1136 alInfo@1154 drIn@1160 softDraw@1161 drRestore@1162 reSync@1163 alReg@1165 alNone@1166 partIn@1168 partDone@1169 ttMig@1170 firstStart@1171 schoolNow@1172 notifPayload@1173 editDlg@1178 editSub@1181 editKid@1182 closeEI@1183 editItem@1184 exStudyDays@1186 exPrev@1187 eiSetSub@1188 eiDays@1189 hwMx@1192 eiBig@1193 eiK@1197 eiDraw@1201 eiSave@1208 eiDel@1210 exAddDay@1211 exDelDay@1214 eiDate@1217 hwSetDue@1218 exSetDue@1221 updApply@1228 updInstall@1231 updFile@1232 updCheck@1233 updBack@1234 updReset@1235 partBlur@1237 adderBlur@1238 accList@1241 pendFor@1247 hardConfirm@1254 testRun@1257 testMenu@1258 testPend@1271 testTasks@1272 testNotif@1273 wlogShow@1274 testPrompt@1275 restoreMiss@1276 kwList@1278 kwUpdate@1279 kwTog@1283 setLead@1284 kwSet@1285 kwDel@1286 kwAdd@1287 alDraw@1288 alCheck@1300 alNew@1303 alGo@1304 wrAct@1305 wrCheck@1306 warnOk@1308 scheduleList@1309 spread@1322 nativeSync@1323 draw@1324 patKeys@1359 patFor@1362 patLearn@1363 patVal@1364 patRate@1365 patUnlearn@1366 patEval@1367 patAsk@1371 patFix@1373 patLbl@1374 patName@1375 ask2@1376 exDayList@1377 exEdit@1379 szUpdate@1382 pdAdj@1397 addItem@1398 rsDays@1416 rsRec@1421 rsTidy@1422 rsNo@1423 pendList@1424 sdOn@1429 sdKey@1430 sdNm@1431 sdElig@1432 sdAuto@1433 sdDay@1437 sdTasks@1440 sdOpen@1443 sdClose@1444 sdDraw@1445 sdPick@1456 sdRowsOf@1457 sdSet@1458 sdDel@1459 sdChk@1460 sesDur@1467 sesRow@1468 sesSet@1472 sesOff@1476 sesNeedWhat@1477 sesNext@1478 sesBox@1479 sesWhat@1480 sesCheck@1482 sesEnd@1483 tmStopChoice@1488 sesAsk@1490 sesAuto@1491 sesDist@1492 sesSettings@1498 sesPath@1500 sesWk@1501 sesLDel@1505 dyD@1510 dyOn@1511 dyN@1512 dyImp@1513 dyRow@1514 dyOpen@1515 dyClose@1516 dyDraw@1517 dySet@1519 dyDel@1521 dyChk@1522 dyBack@1524 dyHDel@1525 dySettings@1526 dyAlarm@1530 allShow@1538 allBack@1543 purgeItem@1544 missPartDel@1545 missDel@1546 rsDel@1547 pendScreen@1550 pendAsk@1554 pendGo@1558 pendLater@1559 pendForm@1560 rsChk2@1566 pendSave@1567 sentGate@1571 pendCheck@1574 wkMig@1576 closeWkS@1577 wkNeed@1578 weeklyScreen@1579 tabSeen@1585 wkAutoSoon@1586 wkAllOk@1587 wkIsDone@1593 wkAuto@1594 wkFin@1597 wkLater@1598 wkCheck@1599 tmAvg@1600 moStab@1601 wrSet@1604 ppEdit@1605 ppDel@1606 wrDel@1607 agr@1608 agAll@1609 spanTxt@1611 rrow@1614 patSet@1618 patClear@1619 patDel@1620 patRun@1621 stPat@1622 stRsn@1634 tmGet@1658 tmElapsed@1663 tmPartMs@1665 tmPartEst@1666 tmTaskMs@1667 tmTogP@1669 tmEst@1670 tmSumEst@1671 brMs@1672 brTog@1673 estBad@1674 estGate@1675 tmPanel@1676 tmHtml@1680 tmStart@1681 tmPauseSilent@1690 tmPause@1691 brkTog@1693 tmEndBreak@1694 ringOn@1697 tmCur@1699 tmStop@1700 stopAsk@1706 tmMarkDone@1711 tmRestart@1712 tmDiscard@1713 tmStopDo@1714 tmResume@1715 tmStopFor@1716 tmFin@1720 pzShow@1728 pzChk@1731 pzOk@1732 pzCheck@1733 pzRoute@1734 tmSync@1735 runBanner@1740 brkBanner@1741 trSvg@1745 trParts@1844 trWork@1845 trTot@1846 trNew@1847 trEns@1848 trCur@1849 trHealth@1851 trProg@1852 trPlant@1853 trSweep@1857 trTick@1858 trOpen@1861 trClose@1862 trDots@1863 trDraw@1864 trBarW@1869 trMore@1870 trUpd@1871 trLoop@1874 trEnd@1877 tendRoute@1878 trExt@1879 rmInfo@1881 rmPop@1883 fmtRm@1887 hhmm@1888 rmBar@1889 rmCalc@1891 rmTog@1892 rmTag@1893 forOpen@1895 delTl@1906 delBrl@1907 tlBars@1908 wkTime@1909 usageData@1916 subjOf@1917 wkEst@1921 wkAdd@1926 apxEdit@1928 appsInline@1930 appsRefresh@1938 appsLoad@1939 wtSync@1941 wSet@1942 wApp@1943 wList@1944 stWatch@1947 pzPoll@1958 tmShift@1965 tmClean@1966 stSync@1973 stRange@1974 stLabel@1980 iconsFor@1981 stAgg@1983 barChart@1988 stOpts@1995 stHtml@1999 stRender@2020 stMode@2021 stNav@2022 stN@2023 stPick@2024 stDay@2025 apkJ@2035 apkTxt@2036 aiCopy@2037 aiCp2@2043 apkWatch@2044 apkCheck@2047 apkAct@2048 apkBanner@2049 ltS@2057 ltLeft@2058 ltLock@2059 ltSnap@2060 ltSet@2061 ltStart@2062 ltUndo@2063 ltEnd@2064 hbLists@2068 hbArr@2074 hbChk@2075 hbDel@2076 hbMove@2077 hbLst@2078 hbAdd@2079 hbSel@2080 hbCard@2081 hbDraw@2087 hbTab@2099 hbOpen@2100 hbMount@2101 hbHM@2112 hbWheel@2113 hbBind@2114 ltNote@2116 hbNow@2119 hbMenu@2120 hbKey@2135 hbUsed@2136 hbSes@2137 tmEst0@2144 ltClock@2145 ltResume@2146 ltPauseGo@2147 hbPop@2148 ltPause@2149 hbShut@2150 ltPauseOk@2151 ltPzSettings@2152 bdOpen@2153 tdB@2171 tdTog@2172 tdFree@2173 tdPlan@2174 tdBadge@2176 aiQs@2185 aiQ@2186 aiFabVis@2187 fix@2200 addTree@2218 run@2219 later@2220
ai.js: pad@6 stamp@7 E@8 digits@9 flush@15 dayFlush@29 dayRec@39 lg@59 dig@74 ar@84 snap@120 wrap@130 logText@172 closeOv@179 logOpen@180 cp@187 today@197 iso@198 validIso@199 parseDMY@203 fmtDMY@213 subjNames@214 sysPrompt@215 thinkMode@225 nfList@226 markNF@227 freeOk@228 selRaw@230 realSel@231 freeList@232 strongModel@233 fastModel@234 needStrong@235 gem@242 errMsg@273 parseJson@280 nz@287 matchSubj@288 dupOf@295 openPreview@301 dist@331 addOne@332 applyRows@350 digest@368 sumSys@395 aiSum@402 run@413 shrink@430 hasKey@446 chSave@450 star@458 md@459 jsn@465 errLines@473 timesTxt@478 patTxt@479 goalTxt@480 nativeTxt@481 appCtx@482 g@484 sl@485 dstr@518 evLoad@519 evDiff@520 statsTxt@554 wkOf@557 avg@558 trendTxt@580 bk@582 sj@583 coachTxt@599 histTxt@612 chatSys@631 buildReport@644 getModels@657 fetchModels@666 gCss@678 setSt@684 gGrow@685 gImUi@686 gBusyUi@687 gAct@688 gTabs@694 modelRank@701 probe@705 bestFree@716 gModelUi@733 gCopy@741 gRender@746 gDrawer@771 up@780 gReport@794 codeFor@814 greet@823 sttLang@827 sttName@829 gemMic@830 sttErr@851 micUi@856 sttOff@866 gMic@867 sysMsg@877 verifyAdd@878 opRef@887 preOp@893 verifyOp@894 showVerify@906 clean@917 applyOp@922 restore@933 confirmActs@934 aiActs@950 taskSend@959 get@973 loadReport@975 loadHead@978 ciTxt@983 ciShort@1003 ciSum@1007 loadSrc@1015 block@1024 chunks@1029 ask@1045 norm@1058 locate@1059 twoPass@1069 pickCode@1078 review@1102 end@1106 add@1107 report@1116 codeAsk@1162 gSend@1173 aiOpen@1208 fab@1247 thkTxt@1253 setBlock@1254 hookSettings@1263 rmLive@1287 rmIdleDraw@1297
java: ActionActivity.java[1KB] AlarmActivity.java[4KB] AlarmReceiver.java[1KB] AlarmService.java[7KB] AppWatch.java[17KB] BootReceiver.java[0KB] Bridge.java[22KB] CheckActivity.java[7KB] EvLog.java[4KB] MainActivity.java[10KB] Notifs.java[21KB] OverlayUi.java[54KB] Sched.java[3KB] Speak.java[1KB] TimerReceiver.java[0KB] Updater.java[7KB] UsageCalc.java[9KB] Util.java[4KB]
