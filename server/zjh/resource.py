"""Cmd 11 → Cmd 12 资源下发.

客户端 requestUpdateResource（GameWorld.java:13492-13499）把 (type,id) 放进
updatingDataIndexInfoMap 并等 Cmd 12 回包；服务端不回，该条目就永久驻留。
下一次 Cmd 32（isNewScene=1）在 processUpdateSceneResourceList
（GameWorld.java:17100-17158）里 updatingDataIndexInfoSize != 0，不进入
initScene()，画面停在「读取中...0%」，现象在 45 跨图传送上必现。

回包格式（GameWorld.processUpdateResMessage, GameWorld.java:17488-17570）：
  数据块  u8 flag(非0) | u8 type | i16 id | i32 totalSize | i16 chunkLen | bytes
  删除块  u8 0 | u8 count | [u8 type, i16 id]*

**上行**格式与下行不同（GameWorld.sendUpdateResMessage, GameWorld.java:15614-15625）：
  u8 requestResFlag | u16 count | [u8 type, i16 id]*
count 是 2 字节，不是 1 字节。

请求真实存在的资源就给数据；文件缺失回 totalSize=0 的空块——客户端照样把条目
从 map 摘掉（state=3）并继续 initScene，不会弹「资源版本错误」。
"""

from __future__ import annotations

import os

from .protocol import Reader, Writer

# 与 GDataManager.DATATYPE_NAMES（GDataManager.java:63）同序
DATATYPE_NAMES = ("img", "obj", "scn", "pgg", "wmp")

# 客户端 i16 读 chunkLen，留几百字节余量
MAX_CHUNK = 32000

SERVER_BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DEFAULT_RES_ROOT = os.path.join(
    os.path.dirname(SERVER_BASE), "work", "res", "resources"
)


def resolve_res_root(cfg: dict | None) -> str | None:
    """cfg["res_root"] 支持绝对路径或相对 server/ 的路径；缺省用仓库内解包资源."""
    raw = (cfg or {}).get("res_root")
    if not raw:
        return DEFAULT_RES_ROOT if os.path.isdir(DEFAULT_RES_ROOT) else None
    if os.path.isabs(raw):
        return raw
    return os.path.normpath(os.path.join(SERVER_BASE, raw))


def _read_resource(res_root: str | None, dtype: int, did: int) -> bytes | None:
    if res_root is None or dtype < 0 or dtype >= len(DATATYPE_NAMES):
        return None
    name = DATATYPE_NAMES[dtype]
    path = os.path.join(res_root, "data", name, f"{did}.{name}")
    try:
        with open(path, "rb") as f:
            return f.read()
    except OSError:
        return None


def build_update_res_frames(payload: bytes, res_root: str | None) -> list[bytes]:
    """解析 Cmd 11，产出若干 Cmd 12 payload（每帧一条资源，必要时分块）."""
    r = Reader(payload)
    try:
        r.u8()            # requestResFlag：0/1/2 只影响客户端落 Rms 还是 RecordStore
        count = r.u16()
    except ValueError:
        return []

    frames: list[bytes] = []
    for _ in range(count):
        try:
            dtype = r.u8()
            did = r.i16()
        except ValueError:
            break
        data = _read_resource(res_root, dtype, did)
        if not data:
            # 空块也要回：不回复 = 条目留在 map，后续 32 全卡 0%
            frames.append(Writer().u8(1).u8(dtype).i16(did).i32(0).i16(0).data())
            continue
        total = len(data)
        for off in range(0, total, MAX_CHUNK):
            chunk = data[off:off + MAX_CHUNK]
            # GameWorld.processUpdateResMessage (GameWorld.java:17525-17542):
            # 首个分块 (bufferedData == null) 把 i2 当作总长度建缓冲区后清零偏移，
            # 后续分块直接把 i2 当作写入偏移 offset。
            header_val = total if off == 0 else off
            frames.append(
                Writer()
                .u8(1)
                .u8(dtype)
                .i16(did)
                .i32(header_val)
                .i16(len(chunk))
                .raw(chunk)
                .data()
            )
    return frames
