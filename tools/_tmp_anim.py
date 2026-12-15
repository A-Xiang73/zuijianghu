import sys
sys.path.insert(0,"tools")
import obj_render as o
from PIL import Image, ImageDraw
ids=[24520,24522,24526,24539,24513,24507]
imgs={}
for oid in ids:
    obj=o.read_obj(f"work/res/resources/data/obj/{oid}.obj")
    n=len(obj["frameOffs"])
    picks=list(range(0,n,max(1,n//8)))[:8]
    tiles=[]
    for f in picks:
        t=o.render_frame(obj,f,imgs)
        tiles.append(t)
    W=sum(t.width for t in tiles); H=max(t.height for t in tiles)
    strip=Image.new("RGBA",(W+len(tiles)*4,H+20),(235,235,235,255))
    d=ImageDraw.Draw(strip); x=0
    for f,t in zip(picks,tiles):
        d.text((x+2,2),f"f{f}",fill=(0,0,0,255))
        strip.alpha_composite(t,(x,18)); x+=t.width+4
    strip.save(f"work/objprev/anim_{oid}.png")
    print(oid,n,strip.size)
