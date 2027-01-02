const {app,BrowserWindow,Menu}=require('electron');
if(!app.requestSingleInstanceLock())app.quit();
app.whenReady().then(()=>{Menu.setApplicationMenu(null);const w=new BrowserWindow({width:1200,height:800,title:'مذاكرتي'});w.loadFile('index.html')});
app.on('window-all-closed',()=>app.quit());
