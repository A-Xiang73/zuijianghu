const {chromium}=require('playwright'), fs=require('fs');
const path=require('node:path');
const output=path.resolve(__dirname,'../Build/Legacy');
fs.mkdirSync(output,{recursive:true});
(async()=>{
const browser=await chromium.launch({executablePath:process.env.CHROMIUM||undefined});
try {
const pg=await browser.newPage();pg.on('console',x=>console.log(x.text()));
const exports=await pg.evaluate(async ([d,loc])=>{
const {tiles,cells,oid,dood,clips,iid,bid,bclips,fills,objs,players,npcs,mobs,imgs}=d
await Promise.all(Object.entries(imgs).map(async ([id,im])=>{let img=new Image();img.src='data:image/png;base64,'+im.png;await img.decode(); im.img=img}))
const ret={};let cv,ctx
function reset(w,h,scale=1,bg){
 cv=document.createElement('canvas');cv.width=w*scale;cv.height=h*scale;ctx=cv.getContext('2d');ctx.imageSmoothingEnabled=false;ctx.scale(scale,scale);if(bg){ctx.fillStyle=bg;ctx.fillRect(0,0,w,h)}
}
function save(k){ret[k]=cv.toDataURL().split(',')[1]}
function draw(img,s,t,w,h,x,y,fx,fy){ctx.save();ctx.translate(x+(fx?w:0),y+(fy?h:0));ctx.scale(fx?-1:1,fy?-1:1);ctx.drawImage(img,s,t,w,h,0,0,w,h);ctx.restore()}
const signed=n=>n>127?n-256:n;
let faults=new Set();
function clip(id,i,x,y,fx=false,fy=false){
 if(!imgs[id])return
 let {img,clips:c}=imgs[id];if(i*6>=c.length){faults.add([id,i].join(':'));return}
 let [s,t,w,h,dx,dy]=c.slice(i*6,i*6+6)
 if(w&128)return clip(id,dx,x,y,fx^!!(dy&64),fy^!!(dy&128))
 if(w<=2&&h<=2)return
 dx=signed(dx);dy=signed(dy);
 draw(img,s,t,w,h,x+(fx?1-w-dx:dx),y+(fy?1-h-dy:dy),fx,fy)
}
function frame(id,f,x,y,fx,fy,override=[]){
 let o=objs[id],a=o.frames[f]
 if(!a){faults.add('frame'+id+'_'+f);return}
 for(let j=0;j<a.length;j+=4){
  const [b,c,z,t]=a.slice(j,j+4), k=b&15, dx=o.type===4?(z&64?-1:1)*(z&63):signed(z),dy=signed(t);
  const xx=x+(fx?-dx:dx),yy=y+(fy?-dy:dy),fh=fx^!!(b&64),fv=fy^!!(b&128);
  if(o.type===4&&(z&128)){frame(k===15?id:o.subs[k],c,xx,yy,fh,fv,override);continue}
  clip(override[k]>0?override[k]:o.imgs[k],c,xx,yy,fh,fv)
 }
}
function anim(id,a,x,y,fx,fy,override=[]){
 const [f,op]=objs[id].anims[a]
 frame(id,f,x+((op&32)?1:-1)*((op>>2)&3),y+((op&16)?1:-1)*(op&3),fx^!!(op&64),fy^!!(op&128),override)
}
function actor({obj_id:id,imgs},x,y,dir=2){
 const at=objs[id].aal[dir]
 anim(id,at===255?objs[id].aal[3]:at,x,y,at===255,false,imgs)
}
function bg(){
 ctx.save();ctx.scale(900/320,840/400)
 fills.forEach((c,i)=>{ctx.fillStyle='#'+c.toString(16).padStart(6,'0');ctx.fillRect(0,i*8,320,8.4)})
 bclips.forEach(([x,y,b])=>clip(bid,b&255,x,y,b&32768,b&16384));ctx.restore()
}
function layer(k,j,units=[]){
 const ordered=clips[k].map(([x,y,q])=>[y,()=>clip(iid[(q>>2)&63],q>>8,x,y,q&2,q&1)])
 const obs=dood[j].map(([x,y,q,a])=>[y,()=>(((q>>10)&3)===2?anim:frame)(oid[a],q&255,x,y,q&512,q&256)])
 const group=ordered.concat(obs,units)
 if(k===1)group.sort((a,b)=>a[0]-b[0])
 group.forEach(([,fn])=>fn())
}
function scene(show,rect,key){
 reset(rect[2],rect[3],rect[4]);ctx.translate(-rect[0],-rect[1]);bg()
 for(let i=0;i<cells.length;i+=2){
  let b=cells[i],p=cells[i+1];if(!(b&64))continue
  const [id,s,t]=tiles[p+((b&128)?256:0)]
  draw(imgs[id].img,s*20,t*20,20,20,((i>>1)%45)*20,Math.floor(i/90)*20,b&16,b&32)
 }
 layer(0,0);let units=[]
 if(show){
  units=loc.npc.map(([x,y],i)=>[y,()=>actor(npcs[i],x,y)])
  if(show===2)units.push(...loc.mon.map(([x,y],i)=>[y,()=>actor(mobs[i],x,y)]))
  units.push([163,()=>actor(players[0],121,163,1)])
 }
 layer(1,2,units);layer(2,3)
 save(key)
}
scene(0,[0,0,900,840,1],'bitao-original')
scene(2,[0,0,900,840,1],'bitao-living')
scene(1,[0,19,480,270,3],'bitao-start')
scene(1,[0,19,480,270,1],'before-start')
reset(112,63,1,'#fff1e0')
actor(players[0],24,59)
actor(players[1],55,59)
actor(npcs[5],86,59)
save('before-roles')
reset(6*58,4*65,3,'#efefed')
players.forEach((a,i)=>{actor(a,29+Math.floor(i/2)*58,58+(i%2)*130);actor(a,29+Math.floor(i/2)*58,123+(i%2)*130,1)})
save('cast-six')
reset(3*70,3*70,5,'#f7f4ed')
for (let r=0;r<3;r++)for (let j=0;j<3;j++)actor([players[0],players[1],npcs[5]][r],35+70*j,63+r*70,[2,1,0][j])
save('cast-1001')
reset(6*55,67,4,'#f7f4ed')
npcs.forEach((a,i)=>actor(a,i*55+27,61))
save('cast-npc')
console.log('unmatched clips: '+[...faults].join(','))
return ret
},[require(path.join(output,'scene-data.json')),require('../Design/Legacy/map-1001.json')]);
for(const [k,v] of Object.entries(exports))fs.writeFileSync(path.join(output,k+'.png'),Buffer.from(v,'base64'))
} finally {await browser.close()}
})()
