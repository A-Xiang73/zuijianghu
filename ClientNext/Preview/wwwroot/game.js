import {dotnet} from './_framework/dotnet.js';
import {createStage} from './stage.js';
const $=x=>document.querySelector(x),view=$('canvas'),g=view.getContext('2d',{alpha:false});
const keys=new Set();
let stick=null;
async function image(url){const im=new Image();im.src=url;await im.decode();return im}
async function start(){
 const [rt,level,hud,land]=await Promise.all([
   dotnet.withConfigSrc(new URL('./_framework/blazor.boot.json',import.meta.url).href).create(),
   fetch('./Bitao.txt').then(r=>r.text()),image('./Hud.png'),image('./Mountain.png'),document.fonts.load('14px Jianghu')]);
 const {Bridge:B}=await rt.getAssemblyExports('Preview.dll');
 B.Start(level);
 const drawActors=createStage(B);
 window.trialState=()=>B.Status();
 const point=e=>{const r=view.getBoundingClientRect();return [(e.clientX-r.left)*640/r.width,(e.clientY-r.top)*360/r.height]};
 function direct(e){const [x,y]=point(e);let u=x-67.5,v=y-282.5;
   if(Math.hypot(u,v)<10)u=v=0; stick={id:e.pointerId,u,v};}
 view.onpointerdown=e=>{
   e.preventDefault();view.setPointerCapture(e.pointerId);
   const [x,y]=point(e);
   if(x>=7&&x<=128&&y>=222&&y<=343&&B.Status().split('|')[1]==='None')direct(e);
   else B.Tap(x,y);
 };
 view.onpointermove=e=>{if(stick?.id===e.pointerId)direct(e)};
 view.onpointerup=view.onpointercancel=view.onlostpointercapture=e=>{if(stick?.id===e.pointerId)stick=null};
 window.onkeydown=e=>{
   if(!/^(Arrow(Up|Left|Down|Right)|Key[WASD]|Digit[1-8]|Enter|Escape)$/.test(e.code))return;
   e.preventDefault();keys.add(e.code);
   if(!e.repeat && /^Digit/.test(e.code))B.Key(+e.code.slice(-1));
   if(e.code==='Enter'&&!e.repeat)B.Key(9);
   if(e.code==='Escape')B.Key(0);
 };
 window.onkeyup=e=>keys.delete(e.code);
 window.onblur=()=>{keys.clear();stick=null};
 const held=(a,b)=>+(keys.has(a)||keys.has(b));
 g.setTransform(2,0,0,2,0,0);g.textBaseline='middle';g.textAlign='center';g.lineJoin='round';g.imageSmoothingQuality='high';
 let last=performance.now();
 function animate(now){
   const x=stick?stick.u:held('ArrowRight','KeyD')-held('ArrowLeft','KeyA');
   const y=stick?stick.v:held('ArrowDown','KeyS')-held('ArrowUp','KeyW');
   const cmd=B.Frame((now-last)*.001,x,y),labels=B.Text();last=now;
   let j=0;
   for(let i=0;i<cmd.length;i+=8){
     const id=cmd[i],x=cmd[i+1],y=cmd[i+2],w=cmd[i+3],h=cmd[i+4];
     g.globalAlpha=cmd[i+5];
     if(id>=0)g.drawImage(hud,id%8*256+8,Math.floor(id/8)*256+8,240,240,x,y,w,h);
     else if(id===-3)g.drawImage(land,x,y,w,h);
     else if(id===-4)g.drawImage(drawActors(B.Actors()),0,0,640,360);
     else {
       g.fillStyle='#'+cmd[i+6].toString(16).padStart(6,'0');
       if(id===-1)g.fillRect(x,y,w,h);
       else{
         const t=labels[j++],sz=cmd[i+7];g.font=sz+'px Jianghu,sans-serif';
         g.strokeStyle='#142128ef';g.lineWidth=Math.max(1.8,sz*.16);
         g.strokeText(t,x+w/2,y+h/2+1);g.fillText(t,x+w/2,y+h/2);
       }
     }
   }
   $('#loading').hidden=true;requestAnimationFrame(animate);
 }
 animate(last);
}
$('#full').onclick=async()=>{try{await $('section').requestFullscreen();await screen.orientation?.lock?.('landscape')}catch{if(!document.fullscreenElement)$('#full').textContent='请横屏体验'}};
start().catch(e=>{console.error(e);$('#loading').textContent='载入失败，请使用支持 WebGL 2 和 WebAssembly 的浏览器，通过 HTTP 访问。'+e.message});
