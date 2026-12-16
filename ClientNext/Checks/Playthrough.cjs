// Run against the published static host with Playwright and Chromium.
const {chromium}=require('playwright'),assert=require('node:assert/strict'),fs=require('node:fs');
(async()=>{
 const b=await chromium.launch({executablePath:process.env.CHROMIUM||undefined,args:['--enable-unsafe-swiftshader']});
 const out=process.argv[3]||'Build/shots';
 fs.mkdirSync(out,{recursive:true});
 try{
 for(const mobile of [false,true]){
 const p=await b.newPage({viewport:mobile?{width:844,height:390}:{width:1440,height:832},hasTouch:mobile,isMobile:mobile});
 const errors=[];
 p.on('pageerror',e=>errors.push(e.message));p.on('console',m=>{if(m.type()==='error')errors.push(m.text().slice(0,200))});
 await p.goto(process.argv[2]||'http://localhost:8000/');
 await p.waitForFunction(()=>document.querySelector('#loading').hidden,null,{timeout:20000});
 const state=()=>p.evaluate(()=>window.trialState().split('|'));
 const wait=async(prefix)=>{await p.waitForFunction(s=>window.trialState().startsWith(s),prefix,{timeout:65000});console.log(mobile?'touch':'desktop',await state())};
 const c=p.locator('canvas'),r=await c.boundingBox();
 const click=async(x,y)=>{let args=[r.x+x*r.width/640,r.y+y*r.height/360];if(mobile)await p.touchscreen.tap(...args);else await p.mouse.click(...args)};
 const snap=async name=>{await p.waitForTimeout(150);await c.screenshot({path:out+'/'+name+'.png'})};
 await wait('Meet|None');
 if(mobile){
   await click(601,50);await wait('Meet|Map');await snap('touch-map');
   await click(498,291);assert.equal(await p.evaluate(()=>window.trialLens()),2);
   await click(601,50);await wait('Meet|Map');
   await click(487,232);assert.equal((await state())[9],'True');
   await click(62,78);await wait('Meet|Talk');await click(321,273);await click(320,272);await wait('Practice|None');
   await click(295,321);await wait('Travel|None');await snap('touch-ice');
 }else{
   await snap('home');await click(536,24);await wait('Meet|Menu');await snap('menu');
   await click(490,62);await click(603,55);await wait('Meet|Map');await snap('map');await click(490,64);
   await click(316,161);await wait('Meet|Talk');await snap('talk');
   await click(320,273);await wait('Accepted|Talk');await click(320,273);await wait('Practice|None');
   assert.deepEqual((await state()).slice(4,7),['100','35','2']);
   await click(295,321);await wait('Travel|None');fs.writeFileSync(out+"/ice.png",Buffer.from(await c.evaluate(el=>el.toDataURL().split(",")[1]),"base64"));
   await click(64,75);await p.waitForTimeout(4250);await snap('road');await wait('Arrived|End');await snap('end');
   await click(320,279);await wait('Meet|None|121|163|0|0|0');
   await p.keyboard.down('d');await p.waitForTimeout(390);await p.keyboard.up('d');assert.ok(+(await state())[2]>121);
   await click(445,323);assert.equal((await state())[10],'1');
 }
 assert.deepEqual(errors,[]);await p.close();
 }
 console.log('PASS Chromium desktop and touch');
 }finally{await b.close()}
})().catch(e=>{console.error(e);process.exitCode=1});
