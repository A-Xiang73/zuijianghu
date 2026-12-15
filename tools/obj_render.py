"""Render .obj frames (com.t4game.GObjectData.drawClipLayer + GImageData.drawClip1)."""
import os, struct, sys
from PIL import Image

def read_obj(path):
    d = open(path, "rb").read()
    st = {"p": 0}
    def u8():
        v = d[st["p"]]; st["p"] += 1; return v
    def u16():
        v = struct.unpack_from(">H", d, st["p"])[0]; st["p"] += 2; return v
    def i16():
        v = struct.unpack_from(">h", d, st["p"])[0]; st["p"] += 2; return v
    r = {}
    r["imageType"] = u8(); r["objectType"] = u8(); packed = u8()
    n_img = packed & 15; n_sub = (packed >> 4) & 15
    r["imgs"] = [(u16(), u8()) for _ in range(n_img)]
    r["subs"] = [u16() for _ in range(n_sub)]
    r["bound"] = (i16(), i16(), i16(), i16())
    # objectType 3/6 在 frame 块前多一段分帧包围盒: u8 n + n * (4 x i16)
    if r["objectType"] in (3, 6):
        nfb = u8()
        r["frameBounds"] = [(i16(), i16(), i16(), i16()) for _ in range(nfb)]
    def block():
        n = u8()
        if n == 0: return [], b""
        total = u16(); offs = [i16() for _ in range(n)]
        body = d[st["p"]:st["p"]+total]; st["p"] += total
        return offs, body
    r["frameOffs"], r["frameData"] = block()
    r["animOffs"], r["animData"] = block()
    if r["objectType"] == 5:
        ns = u16()
        r["gse"] = [(u16(), u16()) for _ in range(ns)]
    # objectType 4/7 尾部才有 u8 pad + 80B actionAnimList；type 1/3/5/6 到此为止
    if r["objectType"] in (4, 7):
        r["pad"] = u8(); r["aal"] = list(d[st["p"]:st["p"]+80]); st["p"] += 80
    return r

def load_img(iid):
    sys.path.insert(0, "tools")
    import img_decode as dec
    p = f"work/res/resources/data/img/{iid}.img"
    info = dec.decode_file(p)
    from io import BytesIO
    im = Image.open(BytesIO(info["png"])).convert("RGBA")
    clips = []
    if "clips" in info and len(info["clips"]) >= 6:
        b = info["clips"]
        for i in range(len(b)//6):
            clips.append((b[i*6]&255, b[i*6+1]&255, b[i*6+2]&0x7f, b[i*6+3]&255, b[i*6+4]&255, b[i*6+5]&255))
    return im, clips

def read_layers(obj, f):
    """GObjectData.drawClipLayer / drawObjectFrame: 层数在 off+2，每层 4 字节。
    b4: 低4位=图片/子对象索引, 0x40=flipX, 0x80=flipY, 高2位=绘制分组
    b5: 0x80=引用 subObj, 0x40=dx 取负, 低6位=dx 幅值; 第4字节=dy(i8)
    """
    fd = obj["frameData"]; off = obj["frameOffs"][f]
    n = fd[off + 2]
    out = []
    i = off + 3
    for _ in range(n):
        b4, clip_i, b5, dy = fd[i], fd[i + 1], fd[i + 2], fd[i + 3]
        i += 4
        dx = -(b5 & 63) if (b5 & 0x40) else (b5 & 63)
        if dy >= 128:
            dy -= 256
        out.append(dict(idx=b4 & 15, group=(b4 >> 4) & 3, clip=clip_i,
                        dx=dx, dy=dy, sub=bool(b5 & 0x80),
                        flipx=bool(b4 & 0x40), flipy=bool(b4 & 0x80)))
    return out


def render_frame(obj, f, imgs, pad=60):
    """returns RGBA image of one frame, (0,0) = 精灵锚点（脚底中心）。"""
    layers = read_layers(obj, f)
    bx, by, bw, bh = obj["bound"]
    W, H = bw + pad * 2, bh + pad * 2
    out = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    for L in layers:
        if L["sub"]:      # 引用子对象：预览里跳过（117/102 这类组合体需要管理器注入贴图）
            continue
        if L["idx"] >= len(obj["imgs"]):
            continue
        iid = obj["imgs"][L["idx"]][0]
        if iid == 65535:
            continue
        im, clips = imgs.setdefault(iid, load_img(iid))
        if L["clip"] >= len(clips):
            continue
        cx, cy, cw, ch, cdx, cdy = clips[L["clip"]]
        # GImageData.drawClip1 里 clips[4]/clips[5] 是 Java byte，按有符号解释
        if cdx >= 128: cdx -= 256
        if cdy >= 128: cdy -= 256
        if cw <= 2 and ch <= 2:
            continue
        piece = im.crop((cx, cy, cx + cw, cy + ch))
        if L["flipx"]: piece = piece.transpose(Image.FLIP_LEFT_RIGHT)
        if L["flipy"]: piece = piece.transpose(Image.FLIP_TOP_BOTTOM)
        out.alpha_composite(piece, (int(-bx + L["dx"] + cdx + pad), int(-by + L["dy"] + cdy + pad)))
    return out

if __name__ == "__main__":
    import sys
    ids = [int(x) for x in sys.argv[1:]] or [85]
    os.makedirs("work/objprev/frames", exist_ok=True)
    for oid in ids:
        obj = read_obj(f"work/res/resources/data/obj/{oid}.obj")
        imgs = {}
        n = len(obj["frameOffs"])
        tiles = []
        for f in range(n):
            tiles.append(render_frame(obj, f, imgs))
        wmax = max(t.width for t in tiles); hmax = max(t.height for t in tiles)
        sheet = Image.new("RGBA", (wmax*len(tiles), hmax), (240,240,240,255))
        for i,t in enumerate(tiles):
            sheet.alpha_composite(t, (i*wmax, 0))
        out = f"work/objprev/frames/obj_{oid}.png"
        sheet.save(out)
        print(oid, "frames=", n, "->", out, sheet.size)
