const {chromium}=require('playwright'),assert=require('node:assert/strict');
(async()=>{
 const b=await chromium.launch({executablePath:process.env.CHROMIUM||undefined,args:['--enable-unsafe-swiftshader']});
 try{
 const p=await b.newPage({viewport:{width:800,height:450},deviceScaleFactor:2,hasTouch:true,isMobile:true});
 p.on('pageerror',e=>console.error(e.message));
 const blocked=[];
 await p.route('**/*',route=>{if(route.request().isNavigationRequest())return route.continue();blocked.push(route.request().url().slice(0,72));return route.abort()});
 await p.goto(process.argv[2]||'http://127.0.0.1:8000/Offline/Bitao.html');
 await p.waitForFunction(()=>document.querySelector('#loading').hidden,null,{timeout:45000});
 await p.context().setOffline(true);
 const read=()=>p.evaluate(()=>{let c=document.querySelector('canvas');return [c.width,c.height,c.dataset.terrain,window.trialLens()]});
 console.log('landscape',await read());const first=await read();assert.deepEqual([first[0],first[1],first[3]],[1600,900,1]);assert.ok(['source','detail'].includes(first[2]));
 await p.touchscreen.tap(751,40);await p.touchscreen.tap(622,363);assert.equal((await read())[3],2);
 await p.setViewportSize({width:1440,height:960});
 await p.waitForFunction(()=>document.querySelector('canvas').width===2560);
 console.log('desktop capped',await read());
 await p.locator('[data-lens="0"]').click();assert.equal((await read())[3],0);
 await p.setViewportSize({width:390,height:844});
 await p.waitForFunction(()=>document.querySelector('canvas').width===780);
 console.log('portrait',await read());
 await p.setViewportSize({width:690,height:388});
 await p.waitForFunction(()=>document.querySelector('canvas').width<1400);
 await p.keyboard.press('Minus');
 await p.keyboard.press('Enter');
 await p.waitForFunction(()=>window.trialState().startsWith('Meet|Talk'));
 await p.keyboard.press('Enter');await p.keyboard.press('Enter');await p.keyboard.press('3');await p.keyboard.press('Enter');
 await p.waitForFunction(()=>window.trialState().startsWith('Arrived|End'),null,{timeout:120000});
 console.log('Single file offline',await p.evaluate(()=>window.trialState()),blocked);
 assert.deepEqual(blocked,[]);
 }finally{await b.close()}
})().catch(e=>{console.error(e);process.exitCode=1})
