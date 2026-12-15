# A8 offline patches, applied on the baksmali output of work/apk/classes.dex.
#
# D1: ConnectionConstants.DNS_4_NET / DNS_4_WAP -> 127.0.0.1:29001
# D2: hot-update offline (manifest URL -> 127.0.0.1, local dex still loaded)
# D3: LoginNotices.refresh(Context) -> return-void
#
# usage: python tools/patch_a8_smali.py work/apk/smali
import io
import pathlib
import re
import sys

SMALI = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else "work/apk/smali")


def read(p):
    # universal newlines: smali files from baksmali are CRLF on Windows
    return io.open(p, encoding="utf-8").read()


def write(p, text):
    io.open(p, "w", encoding="utf-8", newline="\n").write(text)


def replace_method(text, signature, body):
    pattern = re.compile(
        r"\n\.method " + re.escape(signature) + r"\n.*?\n\.end method\n", re.S
    )
    new_text, count = pattern.subn("\n" + body.strip("\n") + "\n", text, count=1)
    if count != 1:
        raise SystemExit(f"method not found: {signature}")
    return new_text


# ---- D1: 服务器地址 ----
p = SMALI / "com" / "t4game" / "ConnectionConstants.smali"
text = read(p)
text = text.replace(
    '.field public static final DNS_4_NET:Ljava/lang/String; = "pay.zjh.open91.cc.cd:29001"',
    '.field public static final DNS_4_NET:Ljava/lang/String; = "127.0.0.1:29001"',
)
text = text.replace(
    '.field public static final DNS_4_WAP:Ljava/lang/String; = "pay.zjh.open91.cc.cd:2888"',
    '.field public static final DNS_4_WAP:Ljava/lang/String; = "127.0.0.1:29001"',
)
assert "pay.zjh.open91.cc.cd" not in text, "D1 field patch failed"
write(p, text)
print("D1 ok")

# ---- D2: offline hot-update entry ----
# The game code lives in the hot-update dex (files/zjh-online-v1/game-356-*.zip) and its
# com.t4game.ConnectionConstants shadows the base-dex copy, so the base dex alone is the old
# 1.0.228 build and its auth handshake stalls after cmd=99. Offline shipping therefore:
#   1. bundles a rewritten hot dex as assets/zjh-offline.zip (see tools/patch_a8_hot.py),
#   2. replaces prepare() with a self-contained loader that copies that asset to
#      files/zjh-offline/game-offline.zip and hands it to GameLoader.
# Network fetch, manifest signature checks and prune/rollback re-verification are all skipped,
# so the APK runs with no WAN access at all.
S2 = SMALI / "com" / "zjh" / "update" / "OnlineUpdate.smali"
text = read(S2)
text = replace_method(
    text,
    "public static prepare(Landroid/content/Context;)Ljava/lang/ClassLoader;",
    """
.method public static prepare(Landroid/content/Context;)Ljava/lang/ClassLoader;
    .registers 12

    sget-object v0, Lcom/zjh/update/OnlineUpdate;->loader:Ljava/lang/ClassLoader;

    if-eqz v0, :cond_boot

    return-object v0

    :cond_boot
    const-class v0, Lcom/zjh/update/OnlineUpdate;

    invoke-virtual {v0}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    move-result-object v0

    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    move-result-object v1

    const-string v2, "zjh-online-v1"

    const/4 v3, 0x0

    invoke-virtual {v1, v2, v3}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object v2

    sput-object v2, Lcom/zjh/update/OnlineUpdate;->state:Landroid/content/SharedPreferences;

    const/4 v2, 0x0

    :try_start_payload
    invoke-static {v1}, Lcom/zjh/update/OnlineUpdate;->offlineDex(Landroid/content/Context;)Ljava/io/File;

    move-result-object v2
    :try_end_payload
    .catch Ljava/lang/Throwable; {:try_start_payload .. :try_end_payload} :catch_payload

    goto :cond_payload

    :catch_payload
    move-exception v3

    const-string v4, "ZjhUpdate"

    const-string v5, "offline payload unavailable"

    invoke-static {v4, v5, v3}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    :cond_payload
    if-nez v2, :cond_loader

    sput-object v0, Lcom/zjh/update/OnlineUpdate;->loader:Ljava/lang/ClassLoader;

    return-object v0

    :cond_loader
    new-instance v3, Ljava/io/File;

    invoke-virtual {v1}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    move-result-object v4

    const-string v5, "zjh-oat"

    invoke-direct {v3, v4, v5}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    invoke-virtual {v3}, Ljava/io/File;->isDirectory()Z

    move-result v4

    if-nez v4, :cond_loader2

    invoke-virtual {v3}, Ljava/io/File;->mkdirs()Z

    :cond_loader2
    new-instance v4, Lcom/zjh/update/GameLoader;

    invoke-virtual {v2}, Ljava/io/File;->getPath()Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v3}, Ljava/io/File;->getPath()Ljava/lang/String;

    move-result-object v6

    invoke-direct {v4, v5, v6, v0}, Lcom/zjh/update/GameLoader;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/ClassLoader;)V

    const-string v5, "com.t4game.GameMIDlet"

    invoke-virtual {v4, v5}, Lcom/zjh/update/GameLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;

    sput-object v4, Lcom/zjh/update/OnlineUpdate;->loader:Ljava/lang/ClassLoader;

    const/4 v5, 0x1

    sput-boolean v5, Lcom/zjh/update/OnlineUpdate;->patchRunning:Z

    const-wide/16 v5, 0x164

    sput-wide v5, Lcom/zjh/update/OnlineUpdate;->runningRelease:J

    const-string v5, "ZjhUpdate"

    const-string v6, "offline ready release=356"

    invoke-static {v5, v6}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    return-object v4
.end method
""".strip(),
)

OFFLINE_METHOD = """

.method static offlineDex(Landroid/content/Context;)Ljava/io/File;
    .registers 9

    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    move-result-object v0

    new-instance v1, Ljava/io/File;

    invoke-virtual {v0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    move-result-object v2

    const-string v3, "zjh-offline"

    invoke-direct {v1, v2, v3}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    invoke-virtual {v1}, Ljava/io/File;->isDirectory()Z

    move-result v2

    if-nez v2, :cond_dir

    invoke-virtual {v1}, Ljava/io/File;->mkdirs()Z

    :cond_dir
    new-instance v2, Ljava/io/File;

    const-string v3, "game-offline.zip"

    invoke-direct {v2, v1, v3}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    invoke-virtual {v2}, Ljava/io/File;->isFile()Z

    move-result v3

    if-eqz v3, :cond_zip

    invoke-virtual {v2}, Ljava/io/File;->length()J

    move-result-wide v3

    const-wide/16 v5, 0x0

    cmp-long v3, v3, v5

    if-lez v3, :cond_zip

    return-object v2

    :cond_zip
    invoke-virtual {v0}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;

    move-result-object v3

    const-string v4, "zjh-offline.zip"

    invoke-virtual {v3, v4}, Landroid/content/res/AssetManager;->open(Ljava/lang/String;)Ljava/io/InputStream;

    move-result-object v3

    new-instance v4, Ljava/io/FileOutputStream;

    invoke-direct {v4, v2}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V

    const/16 v5, 0x4000

    new-array v5, v5, [B

    :goto_read
    invoke-virtual {v3, v5}, Ljava/io/InputStream;->read([B)I

    move-result v6

    if-lez v6, :goto_done

    const/4 v7, 0x0

    invoke-virtual {v4, v5, v7, v6}, Ljava/io/FileOutputStream;->write([BII)V

    goto :goto_read

    :goto_done
    invoke-virtual {v4}, Ljava/io/FileOutputStream;->flush()V

    invoke-virtual {v4}, Ljava/io/FileOutputStream;->close()V

    invoke-virtual {v3}, Ljava/io/InputStream;->close()V

    return-object v2
.end method
"""

if "static offlineDex" in text:
    text = replace_method(
        text, "static offlineDex(Landroid/content/Context;)Ljava/io/File;", OFFLINE_METHOD
    )
else:
    text += OFFLINE_METHOD

write(S2, text)
print("D2 offline prepare ok")

# ---- D3: 公告网络刷新 ----
p = SMALI / "com" / "t4game" / "LoginNotices.smali"
text = read(p)
if "private static refresh(Landroid/content/Context;)V" not in text:
    raise SystemExit("refresh signature missing")
text = replace_method(
    text,
    "private static refresh(Landroid/content/Context;)V",
    """
.method private static refresh(Landroid/content/Context;)V
    .locals 0

    return-void
.end method
""".strip(),
)
write(p, text)
print("D3 ok")

# ---- D1b/D3b: 所有外网主机名（含静态内联副本与第三方 SDK 端点）----
# 顺序敏感：带端口的长串必须先替换。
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
print(f"host rewrite ok ({changed} files)")
