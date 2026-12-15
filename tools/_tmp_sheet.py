import sys
sys.path.insert(0,"tools")
import obj_render as o
from PIL import Image, ImageDraw
ids=[24500,24507,24509,24510,24513,24514,24517,24520,24521,24522,24523,24526,24527,24529,24530,24532,24533,24534,24535,24538,24539]
imgs={}; CELL=220
sheet=Image.new("RGBA",(CELL*7,CELL*3),(235,235,235,255)); d=ImageDraw.Draw(sheet)
for n,oid in enumerate(ids):
    obj=o.read_obj(f"work/res/resources/data/obj/{oid}.obj")
    f=min(2,len(obj["frameOffs"])-1)
    t=o.render_frame(obj,f,imgs)
    t=t.resize((t.width*2,t.height*2),Image.NEAREST)
    cx=(n%7)*CELL; cy=(n//7)*CELL
    label=f"{oid} f{f}/{len(obj['frameOffs'])} b{obj['bound']}"
    d.text((cx+4,cy+2),label,fill=(0,0,0,255))
    sheet.alpha_composite(t,(cx+max(0,(CELL-t.width)//2),cy+20+max(0,(CELL-20-t.height)//2)))
sheet.save("work/objprev/mon2.png")
print("ok")
