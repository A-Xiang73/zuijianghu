# A8 offline patches for the hot-update dex (com.t4game.* only, from
# files/zjh-online-v1/game-356-*.zip). The hot dex defines its own
# com.t4game.ConnectionConstants, so the base-dex D1 patch alone is shadowed by
# the child-first GameLoader; both dexes must be rewritten.
#
# usage: python tools/patch_a8_hot.py work/apk/hot_smali
import io
import pathlib
import sys

SMALI = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else "work/apk/hot_smali")


def read(p):
    return io.open(p, encoding="utf-8").read()


def write(p, text):
    io.open(p, "w", encoding="utf-8", newline="\n").write(text)


# Longest-first: entries carrying a port must win over the bare host.
HOST_MAP = [
    ("pay.zjh.open91.cc.cd:29001", "127.0.0.1:29001"),
    ("pay.zjh.open91.cc.cd:2888", "127.0.0.1:29001"),
    ("pay.zjh.open91.cc.cd", "127.0.0.1"),
    ("sdk.open.inc2.igexin.com", "127.0.0.1"),
    ("sdk.open.phone.igexin.com", "127.0.0.1"),
    ("sdk.open.talk.igexin.com", "127.0.0.1"),
    ("39.109.109.38", "127.0.0.1"),
    ("zjh.t4game.com", "127.0.0.1"),
    ("catfk.com", "127.0.0.1"),
    ("mobilegw.alipay.com", "127.0.0.1"),
    ("mcgw.alipay.com", "127.0.0.1"),
    ("mclient.alipay.com", "127.0.0.1"),
    ("wappaygw.alipay.com", "127.0.0.1"),
    ("m.alipay.com", "127.0.0.1"),
    ("h5.m.taobao.com", "127.0.0.1"),
    ("hydra.alibaba.com", "127.0.0.1"),
]

changed = 0
for f in SMALI.rglob("*.smali"):
    text = read(f)
    new = text
    for old, repl in HOST_MAP:
        if old in new:
            new = new.replace(old, repl)
    if new != text:
        write(f, new)
        changed += 1
print(f"hot host rewrite ok ({changed} files)")

cc = SMALI / "com" / "t4game" / "ConnectionConstants.smali"
text = read(cc)
if "pay.zjh" in text or "39.109" in text:
    raise SystemExit("hot ConnectionConstants still carries a remote host")
print("hot D1 ok")

# ---- D5: preset the demo account ----
# The offline build ships one single-player account (seeded by the bundled server DB) and the
# login form is a self-drawn Canvas input that cannot be filled from adb reliably. Defaults.<clinit>
# seeds userInfo[0]=account, userInfo[1]=password, which AuthenticateCommon pushes into the two
# UI_InputBox widgets when remember-password is on (default true).
df = SMALI / "com" / "t4game" / "Defaults.smali"
text = read(df)
MARK = "    sput-object v0, Lcom/t4game/Defaults;->userInfo:[Ljava/lang/String;\n"
if "Lcom/t4game/Defaults;->userInfo:[Ljava/lang/String;\n" not in text:
    raise SystemExit("Defaults.userInfo assignment missing")
if 'const-string v2, "60718"' not in text:
    preset = (
        "    const/4 v1, 0x0\n\n"
        '    const-string v2, "60718"\n\n'
        "    aput-object v2, v0, v1\n\n"
        "    const/4 v1, 0x1\n\n"
        '    const-string v2, "123456"\n\n'
        "    aput-object v2, v0, v1\n\n"
    )
    text = text.replace(MARK, preset + MARK, 1)
    write(df, text)
    print("hot D5 ok")
else:
    print("hot D5 already applied")
