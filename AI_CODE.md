# AI_CODE — الكود المهم (اتولّد تلقائي). افتح القسم اللي تحتاجه بس.
بصمة الكود c8c33614. الدوال مضغوطة (مسافات)، والكود الأصلي في الملفات.

## index.html
### sweep (سطر 864)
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
### preSchool (سطر 863)
```js
function preSchool(T){try{const n=NOW(),nm=n.getHours()*60+n.getMinutes(),a=firstStart(T.getDay());return a!=null&&nm<a}catch(e){return false}}
```
### todayTasks (سطر 911)
```js
function todayTasks(){const T=mid(NOW());
 return S.items.filter(i=>!i.m&&!i.done&&!exD(i,T)&&(vis(i,T)||(i.big&&i.subs.some(s=>!s.d)))).map(i=>{
 const parts=[],n0=diff(prs(i.due),T);
 if(i.type==='exam')i.subs.forEach((s,k)=>{if(s.t&&!s.d&&planned(i,k)<=T)parts.push(s.t+(isLate(i,k,T)?' (متراكم)':''))});
 else if(i.big&&!vis(i,T)){const di=Math.max(0,diff(T,prs(i.created)));i.subs.forEach((s,k)=>{if(s.t&&!s.d&&k<=di)parts.push(s.t)});if(!parts.length)parts.push('اكتب جزء النهاردة')}
 else i.subs.forEach(s=>{if(s.t&&!s.d)parts.push(s.t)});
 return{id:i.id,t:i.title+(i.sid&&sname(i.sid)?' ('+sname(i.sid)+')':''),ty:i.type,n:n0,parts,acc:acc(i),kw:i.kw||'',lv:(urg(i)||{lv:0}).lv}}).sort((a,b)=>b.lv-a.lv||a.n-b.n||(a.ty==='exam'?-1:1))}
```
### tmStart (سطر 1676)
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
### tmRem (سطر 1656)
```js
const tmRem=o=>o&&o.ses&&o.sd!=null&&o.sd<o.ses.n?(o.sb||0)+(o.sd+1)*o.ses.len*60000-tmElapsed(o):(o&&o.est>0?(o.est+(o.xt||0))*60000-tmElapsed(o):null);
```
### tmTxt (سطر 1657)
```js
const tmTxt=o=>{const r=tmRem(o);return r==null?fmtMS(tmElapsed(o)):fmtRem(r)}
```
### tmElapsed (سطر 1658)
```js
function tmElapsed(o){return (o.ac||0)+(o.ts?Date.now()-o.ts:0)}
```
### tmPause (سطر 1686)
```js
function tmPause(){const r=S.run;if(!r)return;tmPauseSilent();S.pz={id:r.id,i:r.i,j:r.j};save();tmSync();pzShow();draw()}
```
### tmStop (سطر 1695)
```js
function tmStop(){const r=tmCur();if(!r){S.stopPend=0;return}if($('saOv'))return;
 const o=tmGet(r.id,r.i,r.j);if(o&&o.est>0&&tmElapsed(o)>=o.est*60000){stopAsk({id:r.id,i:r.i==null?null:r.i,j:r.j==null?null:r.j});return}
 if(1){tmStopDo(r,true);return}if($('tsOv'))return;ringOn(true);S.stopPend=1;save();
 const c=CH('t'),qs=mkQsFor(c.ty,c.n,c.l,'q6');
 const ov=document.createElement('div');ov.id='tsOv';ov.style.cssText='position:fixed;top:0;right:0;bottom:0;left:0;z-index:99;background:#1e1b4b;color:#fff;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:12px;padding:20px;overflow:auto';document.body.appendChild(ov);
 chRun(ov,qs,'عشان تلغي العداد',()=>{ov.remove();ringOn(false);S.stopPend=0;tmStopDo(r,true)},()=>{if(window.__ringing){ringOn(false);clearTimeout(window.__rsT);window.__rsT=setTimeout(()=>{if($('tsOv'))ringOn(true)},20000)}})}
```
### tmEndBreak (سطر 1689)
```js
function tmEndBreak(){const b=S.brk;if(!b)return;ringOn(false);const it=find(b.id),o=tmGet(b.id,b.i,b.j);if(o)o.rs=(o.rs||0)+Math.max(0,brkMs(b));
 S.brl=S.brl||[];S.brl.push({id:String(b.t0),t0:b.t0,d:ymd(NOW()),what:b.what,ms:Math.max(0,brkMs(b)),task:it?it.title:'',part:(o&&o!==it&&o.t)?o.t:''});if(S.brl.length>400)S.brl.shift();S.brk=null}
```
### sesNext (سطر 1465)
```js
function sesNext(o,r){if(o&&o.ses&&o.sd!=null){const k=o.sd+1;if(k<=o.ses.n)return Date.now()+Math.max(1000,(o.sb||0)+k*o.ses.len*60000-tmElapsed(o))}return(r!=null&&r>0)?Date.now()+r:0}
```
### sesCheck (سطر 1469)
```js
function sesCheck(){const r=S.run;if(!r||$('ssE')||$('ssW')||$('saOv')||$('tsOv'))return;const o=tmGet(r.id,r.i,r.j);if(!o||!o.ses||o.sd==null)return;const k=o.sd+1;if(k>o.ses.n)return;if(tmElapsed(o)-(o.sb||0)>=k*o.ses.len*60000)sesEnd({id:r.id,i:r.i,j:r.j},o,k)}
```
### sesEnd (سطر 1470)
```js
function sesEnd(r,o,k){tmPauseSilent();o.sd=k;if(k<o.ses.n||o.ses.rest>0/*brk-last*/)S.brk={id:r.id,i:r.i,j:r.j,what:'راحة بعد الجلسة '+k,t0:Date.now(),cap:o.ses.rest*60000,ses:1};save();tmSync();draw();ringOn(true);const what=(o.sw&&o.sw[k])||'',it=find(r.id);
 trOpen();['txOv','ssE'].forEach(x=>{if($(x))$(x).remove()});const v=document.createElement('div');v.id='ssE';v.style.cssText='position:fixed;left:0;right:0;bottom:90px;z-index:97;text-align:center';v.innerHTML='<div style="background:var(--sf);color:var(--tx);border-radius:16px;padding:12px;margin:0 16px 10px"><small style="opacity:.6">جلسة '+k+'</small><br>«'+esc((S.items.find(x=>x.id===r.id)||{}).title||'')+'» خلصت؟</div><button class="go" id="ssY" style="font-size:20px;padding:12px 28px">✅ خلصت</button> <button class="ch" id="ssN" style="font-size:20px;padding:12px 28px">⏳ لسه</button>';document.body.appendChild(v);
 const fin=ok=>{ringOn(false);v.remove();S.sesLog=S.sesLog||[];S.sesLog.push({id:'s'+Date.now(),t0:Date.now(),d:ymd(NOW()),task:it?it.title:'',sj:(it&&it.sid&&sname(it.sid))||'',par:(r.j!=null&&it&&it.subs[r.i])?it.subs[r.i].t:'',part:(o!==it&&o.t)?o.t:'',k,n:o.ses.n,what,ok});if(S.sesLog.length>500)S.sesLog.shift();/*TREE-PER-SESSION*/try{const tq=S.trees&&S.trees[r.id];if(tq){const sp0=tq.sp;trPlant(r.id,true,true);if(k<o.ses.n)S.trees[r.id]=trNew(r.id,sp0)}}catch(e){}save();
 tmSync();draw()};
 $('ssY').onclick=()=>{nat('reasoned');fin(true)};$('ssN').onclick=()=>{nat('reasoned');fin(false)}}
```
### trLoop (سطر 1869)
```js
function trLoop(){try{trTick();trSweep();sesCheck();{const t0=Date.now();if(!window.__swT||t0-window.__swT>60000){window.__swT=t0;const n0=S.miss.length;sweep(mid(NOW()));if(S.miss.length!==n0)draw()}}const b=S.brk;if(b&&b.ses&&!b.pzAt&&!b.al&&brkMs(b)>=(b.cap||900000)){b.al=1;save();ringOn(true);trOpen();trDraw()}
 const r=S.run;if(r){const o=tmGet(r.id,r.i,r.j);if(o&&o.est>0&&!o.ses&&tmRem(o)<=0&&!o.alr&&!$('txOv')&&!$('saOv')&&!$('tsOv')){o.alr=1;save();trEnd()}}
 trUpd()}catch(e){}}
```
### notifPayload (سطر 1158)
```js
function notifPayload(force){const T=mid(NOW()),ty=ymd(T);const w=n=>n<=0?'النهاردة':n===1?'بكرة':n===2?'بعد يومين':'بعد '+n+' أيام';
 const all=S.items.filter(i=>!i.m&&!i.done).map(i=>({n:diff(prs(i.due),T),t:i.title+(i.sid&&sname(i.sid)?' ('+sname(i.sid)+')':''),d:DN[prs(i.due).getDay()],ty:i.type})).sort((a,b)=>a.n-b.n).map(x=>({t:x.t,w:w(x.n)+' · '+x.d,ty:x.ty}));
 const nm0=nowMin(),inWin=nm0<parseClock(S.al.bed||'22:00');let tk=(inWin||force)?todayTasks():[];if(!inWin&&!force){try{const T0=mid(NOW()),c=S.items.filter(x=>!x.done&&!x.m&&x.type==='exam'&&diff(prs(x.due),T0)>=0&&diff(prs(x.due),T0)<=1).sort((a,b)=>prs(a.due)-prs(b.due))[0];if(c){const sb=(c.subs||[]).find(q=>!q.d);tk=[{t:'🌙 '+(sb?(sb.t||sb.n||''):'راجع '+c.title),w:c.title+' · آخر يوم',ty:'exam'}]}}catch(e){}};if(T.getDay()===RD())tk=tk.filter(x=>{const q=find(x.id);return q&&((q.xd||[]).indexOf(ty)>=0||q.created===ty)});{const rx=(S.rmEx&&S.rmEx[ty])||[];if(rx.length)tk=tk.filter(x=>rx.indexOf(x.id)<0)}tk=tk.map(x=>{const q=find(x.id);return q?Object.assign({},x,{dl:diff(prs(q.due),T)}):x});
 const hush=!force&&(S.al.ntOff===ty||schoolNow(T,nm0));
 return{tasks:hush?[]:tk,hush,all,rest:T.getDay()===RD()&&!tk.length,nm:S.al.ntMode||'g',dn:S.items.filter(i=>i.done===ty).length}}
```
### scheduleList (سطر 1294)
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
### nativeSync (سطر 1308)
```js
function nativeSync(){try{if(window.Android&&!TM){if(Android.setTasks)Android.setTasks(JSON.stringify(notifPayload()));if(Android.setSchedule)Android.setSchedule(JSON.stringify(scheduleList()));tmSync();wtSync()}}catch(e){}}
```
### showAlarm (سطر 944)
```js
function showAlarm(force){if(S.al&&S.al.chOn===false){alBanner();return}if($('alOv')&&!force){alDraw();return}closeAlarm();const none=!alarmTasks().length;AL={step:'q',qs:mkQs(),ok:0,wr:[],wi:0,none:false,after:false};fetchQuotes();
 const o=document.createElement('div');o.id='alOv';o.style.cssText='position:fixed;top:0;right:0;bottom:0;left:0;z-index:90;background:#1e1b4b;color:#fff;display:flex;flex-direction:column;align-items:center;gap:12px;padding:20px;overflow:auto';
 document.body.appendChild(o);alDraw()}
```
### alBanner (سطر 940)
```js
function alBanner(){closeAlarm();if($('alBn'))return;const o=document.createElement('div');o.id='alBn';o.style.cssText='position:fixed;top:0;left:0;right:0;z-index:98;background:#1e1b4b;color:#fff;padding:12px 14px;display:flex;align-items:center;gap:10px';o.innerHTML='<div style="flex:1;font-weight:800">⏰ وقت المذاكرة · المهام اللي عليك قدامك</div><button class="go" id="alBd" style="font-size:18px;padding:10px 26px">تم</button>';document.body.appendChild(o);document.body.style.paddingTop='64px';$('alBd').onclick=()=>{const a=alState();a.st='started';save();o.remove();document.body.style.paddingTop='';nat('started');nat('openmain');draw()}}
```
### alStart (سطر 947)
```js
function alStart(){const a=alState();a.st='started';save();closeAlarm();nat('started');nat('openmain');draw()}
```
### route (سطر 1054)
```js
function route(){nat('ready');const h=(location.hash||'').replace('#','');if(h==='alarm'){if(alState().st==='started'){location.hash='';nat('started')}else showAlarm()}else if(h==='stop'){tmStop();if(!$('tsOv')){ringOn(false);location.hash='';nat('closeui')}}else if(h==='reason')reasonScreen([]);else if(h==='warn')showWarn();else if(h==='pend')pendScreen();else if(h==='wk')weeklyScreen();else if(h==='daily')dyAlarm();else if(h==='tend')tendRoute();else if(h==='pz')pzRoute()}
```
### weekData (سطر 634)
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
### restoreMiss0 (سطر 875)
```js
function restoreMiss0(id){
 const i=S.miss.findIndex(r=>r.id===id);if(i<0)return;S.miss.splice(i,1);
 const it=find(id);
 if(it){const T=mid(NOW()),ex=it.type==='exam';it.m=false;it.done=null;it.keep=true;it.due=ymd(T);it.show=ymd(T);it.start=ymd(T);if(ex)it.np='v'}
 save();draw();
}
```
### dyDraw (سطر 1504)
```js
function dyDraw(){const o=$('dyOv');if(!o)return;const n=dyD().items.length+3;let r='';for(let i=0;i<n;i++)r+=dyRow(i);
 o.innerHTML=`<div class="row" style="justify-content:space-between"><button class="ch" onclick="dyClose()">✕ إغلاق</button></div><h2>📝 <input type="text" value="${esc(S.al.dyName||'الحاجات اليومية')}" oninput="S.al.dyName=this.value;save()" style="border:0;background:transparent;color:inherit;font:inherit;width:80%"></h2><div id="dyRows" style="padding-bottom:50vh">${r}</div>`}
```
### stDraw (سطر 971)
```js
function stDraw(){const p=$('stPanel');if(!p)return;const a=S.al,T=ymd(mid(NOW())),off=a.skip===T,tom=addD(mid(NOW()),1);
 const tabs=[['t','⏰ التوقيت'],['c','🔒 التحدي'],['n','🔔 الصوت والإشعارات'],['w','📱 التطبيقات'],['y','📝 الحاجات اليومية'],['j','⏱ سجل الجلسات'],['u','🔄 التحديثات'],['k','📚 راكمت كم مرة'],['q','⏳ وقت المهام'],['p','🔁 نمط المهام'],['x','🗑 المحذوف'],['d','💾 البيانات']];
 let b='';
 if(stTab==='t'){
 b+='<div class="sd" style="margin-bottom:4px">المنبه بيرن مرة واحدة في اليوم، والشاشة بتعرض كل مهام النهاردة اللي ينطبق عليها نطاق المنبه.</div>';b+=sRow('⏰ منبه الأسباب (راكمت وما اتعملش)','',tgl('rsnOn',a.rsnOn!==false));b+=sRow('بيرن من الساعة','',`<input type="time" value="${esc(a.rsnS||'06:30')}" onchange="setAl('rsnS',this.value)">`);b+=sRow('لحد الساعة','',`<input type="time" value="${esc(a.rsnE||'07:10')}" onchange="setAl('rsnE',this.value)">`);b+=sRow('كل قد إيه','',`<input type="number" min="5" max="120" value="${a.rsnI||10}" style="width:70px" onchange="setAl('rsnI',Math.max(5,Math.min(120,+this.value||10)))"> دقيقة`);
 b+=sRow('المنبه شغال النهاردة','لو قفلته النهاردة الإشعارات والمهام تفضل شغالة عادي، والمنبه بيرجع يشتغل لوحده بكرة من غير ما تفعّله.',`<input type="checkbox" ${off?'':'checked'} onchange="setAl('skip',this.checked?null:'${T}')">`);
 if(off)b+=`<div class="sd" style="color:var(--yl);opacity:1">مقفول النهاردة · بكرة هيرن الساعة ${fmt12(alarmMinD(tom.getDay()))}</div>`;
 b+=sRow('أيام الدراسة: أول رنة بعد آخر حصة بـ','بيتحسب لوحده من آخر حص
…(مقطوع، اقرا الباقي من الملف)
```
### save (سطر 401)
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
index.html: showErr@380 sf@381 safeS@382 load@386 norm@388 nextClass@411 lbl@413 sname@414 pick@417 dueOf@418 closeSheet@419 subjSheet@420 pickSubj@424 dateBtn@425 dateSheet@427 dpDraw@428 dpNav@431 dpPick@432 subjBtn@433 msg@435 find@437 toggle@438 accClean@439 trPurge@440 trPush@441 trPushDy@442 trRestore@443 ttFmt@444 ttItemMs@445 taskTimes@446 ttText@453 pnTok@456 pnLev@458 pnSim@459 pnGroups@462 pnIcon@474 pnText@475 agFmt@477 wGoalSet@478 wGoalFor@479 agDay@480 agWeeks@481 agText@482 alChk@484 delItem@493 addSub@494 setSub@495 chkDone@496 togSub@497 kidSync@498 togK@499 togKA@500 addKid@501 togKid@502 delKid@503 kcTog@504 kidsHtml@505 delSub@510 addSubj@511 setType@512 togDay@513 expo@514 impo@515 delSubj@516 wdays@519 restDates@520 xdOpts@522 daysLeft@523 xdAdd@524 exFit@525 xdDel@526 xdChip@527 xdBtns@528 backWd@529 pinOpen@534 bigDay@535 bigSubs@536 freeMark@537 freeTog@538 freeNew@539 nearOn@540 subMax@541 adderHtml@542 urg@545 ugHtml@556 dyHtml@557 boxHtml@559 card@561 extra@574 refresh@577 mv@599 attHtml@600 attDraw@601 rdWork@602 rdRest@603 RD@604 rvHist@605 rvOn@606 rvDay@607 hadT@608 noteAny@609 lgStat@610 lgCount@611 appCount@612 rvWeek@614 wkTopOn@615 place@616 note@622 logToday@623 clp@632 weekData@633 weeksAll@643 mInfo@649 ring@656 lab2@658 bars@659 line@667 net@675 dayItems@684 closeDay@685 showDay@687 daysPage@700 wkZq@706 wkDetail@710 wkRender@731 moDetail@738 moRender@745 yrList@747 yrCal@748 yrPick@749 tlStats@750 avgRows@751 moAvg@752 allAvg@753 avgNote@754 avgOk@755 yrRender@756 yeSound@763 yEnd@764 yeClose@768 goWeek@769 commitStats@770 newCode@773 setCode@774 syncDays@775 demoData@776 resetUI@777 enterTest@778 fakeSet@780 fakeNext@781 subjIn@782 actMark@785 activeSet@786 calStats@787 calNav@789 calGrid@790 calRender@795 ycNav@801 mkCode@806 loadSchool@807 ttNm@817 ttOpen@818 ttClose@822 askDlg@824 ttDraw@825 ttAfter@837 ttPaintTog@838 ttCell@839 ttSheet@840 ttSet@842 ttMove@843 ttGhost@844 ttBind@845 ttTimes@850 ttTimesDraw@851 ttSetT@855 ttShift@856 ttPhoto@857 ttLoad@858 fsQueue@859 vis@860 shw@861 preSchool@862 sweep@863 ntToggle@871 restoreMiss0@874 redoDone@880 prevLessons@890 lsBody@891 lsPop@893 lsDone@897 isLate@900 lastEnd@903 wkAft@905 wkStartMin@906 alarmMinD@907 todayTasks@910 readiness@917 examsWeek@926 closeWarn@927 hwRate@928 ringW@929 warnRows@931 showWarn@932 alState@937 closeAlarm@938 alBanner@939 featShow@940 showAlarm@943 alStart@946 toast@947 alLater@948 closeReason@951 reasonScreen@952 rsChk@956 rsSave@957 setClose@960 setOpen@961 setAl@964 toneSet@968 stTabSet@969 stDraw@970 route@1053 alarmTasks@1061 togPick@1063 alTap@1064 QALL@1072 qShort@1073 qSel@1074 pickFrom@1076 pickQuotes@1079 fetchQuotes@1080 mkMath@1084 mk1@1089 chMig@1097 chCtxSet@1101 chSet@1102 chTogT@1103 chPage@1104 mkQsFor@1115 mkQs@1118 chRun@1119 draw@1120 alInfo@1138 drIn@1144 softDraw@1145 drRestore@1146 reSync@1147 alReg@1149 alNone@1150 partIn@1152 partDone@1153 ttMig@1154 firstStart@1155 schoolNow@1156 notifPayload@1157 editDlg@1162 editSub@1165 editKid@1166 closeEI@1167 editItem@1168 exStudyDays@1170 exPrev@1171 eiSetSub@1172 eiDays@1173 hwMx@1176 eiBig@1177 eiK@1181 eiDraw@1185 eiSave@1192 eiDel@1194 exAddDay@1195 exDelDay@1198 eiDate@1201 hwSetDue@1202 exSetDue@1205 updApply@1212 updInstall@1215 updFile@1216 updCheck@1217 updBack@1218 updReset@1219 partBlur@1221 adderBlur@1222 accList@1225 pendFor@1231 hardConfirm@1238 testRun@1241 testMenu@1242 testPend@1255 testTasks@1256 testNotif@1257 wlogShow@1258 testPrompt@1259 restoreMiss@1260 kwList@1262 kwUpdate@1263 kwTog@1267 setLead@1268 kwSet@1269 kwDel@1270 kwAdd@1271 alDraw@1272 alCheck@1284 alNew@1287 alGo@1288 wrAct@1289 wrCheck@1290 warnOk@1292 scheduleList@1293 spread@1306 nativeSync@1307 draw@1308 patKeys@1343 patFor@1346 patLearn@1347 patVal@1348 patRate@1349 patUnlearn@1350 patEval@1351 patAsk@1355 patFix@1357 patLbl@1358 patName@1359 ask2@1360 exDayList@1361 exEdit@1363 szUpdate@1366 pdAdj@1381 addItem@1382 rsDays@1400 rsRec@1405 rsTidy@1406 rsNo@1407 pendList@1408 sdOn@1413 sdKey@1414 sdNm@1415 sdElig@1416 sdAuto@1417 sdDay@1421 sdTasks@1424 sdOpen@1427 sdClose@1428 sdDraw@1429 sdPick@1440 sdRowsOf@1441 sdSet@1442 sdDel@1443 sdChk@1444 sesDur@1453 sesRow@1454 sesSet@1458 sesOff@1462 sesNeedWhat@1463 sesNext@1464 sesBox@1465 sesWhat@1466 sesCheck@1468 sesEnd@1469 tmStopChoice@1474 sesAsk@1476 sesAuto@1477 sesDist@1478 sesSettings@1484 sesPath@1486 sesWk@1487 sesLDel@1491 dyD@1496 dyOn@1497 dyN@1498 dyImp@1499 dyRow@1500 dyOpen@1501 dyClose@1502 dyDraw@1503 dySet@1505 dyDel@1507 dyChk@1508 dyBack@1510 dyHDel@1511 dySettings@1512 dyAlarm@1522 allShow@1532 allBack@1537 purgeItem@1538 missPartDel@1539 missDel@1540 rsDel@1541 pendScreen@1544 pendAsk@1548 pendGo@1552 pendLater@1553 pendForm@1554 rsChk2@1560 pendSave@1561 sentGate@1565 pendCheck@1568 wkMig@1570 closeWkS@1571 wkNeed@1572 weeklyScreen@1573 tabSeen@1579 wkAutoSoon@1580 wkAllOk@1581 wkIsDone@1587 wkAuto@1588 wkFin@1591 wkLater@1592 wkCheck@1593 tmAvg@1594 moStab@1595 wrSet@1598 ppEdit@1599 ppDel@1600 wrDel@1601 agr@1602 agAll@1603 spanTxt@1605 rrow@1608 patSet@1612 patClear@1613 patDel@1614 patRun@1615 stPat@1616 stRsn@1628 tmGet@1652 tmElapsed@1657 tmPartMs@1659 tmPartEst@1660 tmTaskMs@1661 tmTogP@1663 tmEst@1664 tmSumEst@1665 brMs@1666 brTog@1667 estBad@1668 estGate@1669 tmPanel@1670 tmHtml@1674 tmStart@1675 tmPauseSilent@1684 tmPause@1685 brkTog@1687 tmEndBreak@1688 ringOn@1691 tmCur@1693 tmStop@1694 stopAsk@1700 tmMarkDone@1705 tmRestart@1706 tmDiscard@1707 tmStopDo@1708 tmResume@1709 tmStopFor@1710 tmFin@1714 pzShow@1722 pzChk@1725 pzOk@1726 pzCheck@1727 pzRoute@1728 tmSync@1729 runBanner@1734 brkBanner@1735 trSvg@1739 trParts@1838 trWork@1839 trTot@1840 trNew@1841 trEns@1842 trCur@1843 trHealth@1845 trProg@1846 trPlant@1847 trSweep@1851 trTick@1852 trOpen@1855 trClose@1856 trDots@1857 trDraw@1858 trBarW@1863 trMore@1864 trUpd@1865 trLoop@1868 trEnd@1871 tendRoute@1872 trExt@1873 rmInfo@1875 rmPop@1877 fmtRm@1881 hhmm@1882 rmBar@1883 rmCalc@1885 rmTog@1886 rmTag@1887 forOpen@1889 delTl@1900 delBrl@1901 tlBars@1902 wkTime@1903 usageData@1910 subjOf@1911 wkEst@1915 wkAdd@1920 apxEdit@1922 appsInline@1924 appsRefresh@1932 appsLoad@1933 wtSync@1935 wSet@1936 wApp@1937 wList@1938 stWatch@1941 pzPoll@1952 tmShift@1959 tmClean@1960 stSync@1967 stRange@1968 stLabel@1974 iconsFor@1975 stAgg@1977 barChart@1982 stOpts@1989 stHtml@1993 stRender@2014 stMode@2015 stNav@2016 stN@2017 stPick@2018 stDay@2019 apkJ@2029 apkTxt@2030 aiCopy@2031 aiCp2@2037 apkWatch@2038 apkCheck@2041 apkAct@2042 apkBanner@2043
ai.js: pad@6 stamp@7 E@8 digits@9 flush@15 dayFlush@29 dayRec@39 lg@59 dig@74 ar@84 snap@120 wrap@130 logText@172 closeOv@179 logOpen@180 cp@187 today@197 iso@198 validIso@199 parseDMY@203 fmtDMY@213 subjNames@214 sysPrompt@215 thinkMode@225 nfList@226 markNF@227 freeOk@228 selRaw@230 realSel@231 freeList@232 strongModel@233 fastModel@234 needStrong@235 gem@242 errMsg@273 parseJson@280 nz@287 matchSubj@288 dupOf@295 openPreview@301 dist@331 addOne@332 applyRows@350 digest@368 sumSys@395 aiSum@402 run@413 shrink@430 hasKey@446 chSave@450 star@458 md@459 jsn@465 errLines@473 timesTxt@478 patTxt@479 goalTxt@480 nativeTxt@481 appCtx@482 g@484 sl@485 dstr@518 evLoad@519 evDiff@520 statsTxt@554 wkOf@557 avg@558 trendTxt@580 bk@582 sj@583 coachTxt@599 histTxt@612 chatSys@631 buildReport@644 getModels@657 fetchModels@666 gCss@678 setSt@684 gGrow@685 gImUi@686 gBusyUi@687 gAct@688 gTabs@694 modelRank@701 probe@705 bestFree@716 gModelUi@733 gCopy@741 gRender@746 gDrawer@771 up@780 gReport@794 codeFor@814 greet@823 sttLang@827 sttName@829 gemMic@830 sttErr@851 micUi@856 sttOff@866 gMic@867 sysMsg@877 verifyAdd@878 opRef@887 preOp@893 verifyOp@894 showVerify@906 clean@917 applyOp@922 restore@933 confirmActs@934 aiActs@950 taskSend@959 get@973 loadReport@975 loadHead@978 ciTxt@983 ciShort@1003 ciSum@1007 loadSrc@1015 block@1024 chunks@1029 ask@1045 norm@1058 locate@1059 twoPass@1069 pickCode@1078 review@1102 end@1106 add@1107 report@1116 codeAsk@1162 gSend@1173 aiOpen@1208 fab@1247 thkTxt@1253 setBlock@1254 hookSettings@1263 rmLive@1287 rmIdleDraw@1297
java: ActionActivity.java[1KB] AlarmActivity.java[4KB] AlarmReceiver.java[1KB] AlarmService.java[7KB] AppWatch.java[17KB] BootReceiver.java[0KB] Bridge.java[22KB] CheckActivity.java[7KB] EvLog.java[4KB] MainActivity.java[10KB] Notifs.java[21KB] OverlayUi.java[54KB] Sched.java[3KB] Speak.java[1KB] TimerReceiver.java[0KB] Updater.java[7KB] UsageCalc.java[9KB] Util.java[4KB]
