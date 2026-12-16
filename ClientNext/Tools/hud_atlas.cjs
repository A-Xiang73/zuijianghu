const {chromium}=require('playwright'),fs=require('fs');
const path=require('node:path');
const output=path.resolve(__dirname,'../Build/HUD');
fs.mkdirSync(output,{recursive:true});
(async()=>{
const b=await chromium.launch({executablePath:process.env.CHROMIUM||undefined});
try{
const p=await b.newPage({viewport:{width:2048,height:1280}});
const study=fs.readFileSync(path.resolve(__dirname,'../Design/Studies/jianghu-layout.html'),'utf8');
await p.setContent(study.slice(study.indexOf('<div id="zjh-screen-breakdown"'),study.lastIndexOf('</script>')+9));
await p.addStyleTag({content:'html,body{background:none!important;margin:0;}#zjh-screen-breakdown .jh-wrap{width:1280px!important;overflow:visible!important}#zjh-screen-breakdown .jh{display:block!important;overflow:visible!important;border-radius:0!important;background:transparent!important;box-shadow:none!important}#zjh-screen-breakdown .jh:before,#zjh-screen-breakdown .jh:after{display:none!important}'})
await p.evaluate(()=>{
const game=document.querySelector('.jh.revised'),wrap=game.closest('.jh-wrap'),root=wrap.closest('#zjh-screen-breakdown');
const selectors=['s1','s2','s3','s4','s5','s6','s7','s8','portrait','guide','chat','inter','menu','directions','target','confirm','flip'];
let items=selectors.map(s=>{let a=game.querySelector('.'+s);return [a.cloneNode(true),a.offsetWidth,a.offsetHeight]});
game.replaceChildren();wrap.replaceChildren(game);root.replaceChildren(...root.querySelectorAll('style'),wrap);document.body.replaceChildren(root);
function place(e,i,w,h){
 game.append(e);
 const s=e.style;s.position='absolute';s.left=256*(i%8)+8+'px';s.top=256*Math.floor(i/8)+8+'px';s.width=w+'px';s.height=h+'px';s.transformOrigin='0 0';s.transform='scale('+240/w+','+240/h+')';s.filter='none';s.boxShadow='none'
}
items.forEach(([a,w,h],i)=>{if(i===9){const el=a.querySelector('.guidebox');el.replaceChildren(el.querySelector('.atlas'))}place(a,i,w,h)});
for(let i=0;i<8;i++){let e=document.createElement('span');e.className="atlas";e.style.cssText='--ax:'+i%4*100/3+'%;--ay:'+(2+Math.floor(i/4))*100/3+'%;border-radius:20%;border:3px solid #ffe3a3';place(e,i+17,160,160)}
function icon(i,css,svg='',w=200,h=200){
 let e=document.createElement('div');e.style.cssText=css;e.innerHTML=svg;place(e,i,w,h)
}
icon(25,'border-radius:100%;background:radial-gradient(ellipse closest-side,#251424bf,#27110655 75%,transparent)');
icon(26,'border-radius:100%;background:radial-gradient(ellipse closest-side,transparent 61%,#42ffbb33 68%,#a4ffff 77%,#2efdf685 82%,transparent 96%)');
icon(27,'border-radius:100%;background:radial-gradient(ellipse closest-side,#fffce4 26%,#fff19f 40%,#f8e15777 55%,transparent 90%)');
icon(28,'border:3px solid #f6d48b;border-radius:22px;background:linear-gradient(#104957,#082636 30%,#093343);outline:2px solid #092532;outline-offset:-7px', '',700,400);
icon(29,'border:3px solid #fbd78f;border-radius:15px;background:linear-gradient(#327f87,#0a394b 65%,#0d6373);outline:1px solid #7bb9b5;outline-offset:-7px','',300,86);
icon(30,'border:3px solid #fff1ad;border-radius:15px;background:linear-gradient(#e7a750,#9d451c 62%,#bd7323);outline:1px solid #ffc477;outline-offset:-7px','',300,86);
icon(31,'background:radial-gradient(ellipse closest-side,#fff 16%,#bafaffcc,#36cef777,transparent);border-radius:100%');
icon(32,'','<svg viewBox="0 0 100 100"><path fill="#56c8ff" stroke="#e2ffff" stroke-width="3" d="M5 70L68 2 92 69 52 96Z"/><path fill="#dfffff" d="M5 70L68 2 48 66 52 96Z"/><path fill="#2c71cd" d="M48 66L92 69 52 96Z"/></svg>');
icon(33,'border-radius:100%;background:radial-gradient(ellipse closest-side,transparent 59%,#ffcd23 69%,#fffbda 74%,#ffe144 78%,transparent 99%)');
icon(34,'border-radius:100%;background:radial-gradient(ellipse at 50% 15%,#fff3f5,#ffa6c2 60%,#ed5392);transform-origin:50%');
icon(35,'border-radius:100%;border:8px solid #fff7c9;background:#113e42df');
icon(36,'border-radius:18px;background:linear-gradient(90deg,transparent,#072934db 14%,#072934db 86%,transparent)','',500,80);
icon(37,'border-radius:100%;background:#082236d0');
icon(38,'border-radius:100%;border:8px solid #183c4d;background:#ffdd66;outline:4px solid white;outline-offset:-16px');
icon(39,'border-radius:100%;border:8px solid #144b41;background:#69ffc4;outline:4px solid white;outline-offset:-16px')
});
await p.waitForTimeout(180);await p.screenshot({path:path.join(output,'Hud.png'),omitBackground:true});
}finally{await b.close()}
})();
