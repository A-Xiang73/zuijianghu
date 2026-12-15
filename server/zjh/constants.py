"""M2/M3 协议常量与客户端数据表（依据见 docs/CODEX-M2M3.md）."""

from __future__ import annotations

JOBS = 6
MAX_ROLES = 4

# Defaults.java:462 PlayerObj[(job << 1) + sex][col]
# col 0 是空手模型之外的第一列；客户端 readAnim 传 weaponIdx 后用 col = weaponIdx + 1。
# 这里给定每个 job/sex 组合一个在 /data/obj 中真实存在的 col，避免 -1 白模。
BODY_OBJ = [
    128, 127,   # job0 男/女
    120, 102,   # job1
    106, 105,   # job2
    109, 108,   # job3
    130, 129,   # job4
    112, 126,   # job5
]
BODY_WEAPON_IDX = [
    0, 0,
    1, 1,
    2, 2,
    5, 5,
    4, 4,
    3, 3,
]

DEFAULT_OBJ_ID = 117
DEFAULT_FEMALE_OBJ_ID = 116
DEFAULT_SCENE_ID = 1001
DEFAULT_MAP_NAME = "新手村"
# 新手出生点：建角落点与「回城复活」共用同一坐标。
# 两处曾各自硬编码（建角 121,163 / 复活 450,450），角色死后会被传送到村中央，
# 与出生点不一致。要改出生点只改这里，建角与复活一起生效。
BIRTH_X, BIRTH_Y = 121, 163
IMG_SLOT_COUNT = 12

# Defaults.java:462 PlayerObj[(job << 1) + sex]：客户端 GUser.changeObject 按
# col = actionState 段 + weaponType + 1 取模型，-1 表示该职业没有该武器形态。
# 服务端下发的武器外观必须落在这里非 -1 的列上，否则人物整只 sprite 隐身。
PLAYER_OBJ = (
    (117, 128, -1, -1, -1, -1, 115, 147, 121, -1, -1, -1, -1, 123),   # job0 男
    (116, 127, -1, -1, -1, -1, 114, 104, 118, -1, -1, -1, -1, 122),   # job0 女
    (117, -1, 120, -1, 113, -1, -1, 147, -1, 138, -1, 139, -1, -1),   # job1 男
    (116, -1, 102, -1, 119, -1, -1, 104, -1, 140, -1, 141, -1, -1),   # job1 女
    (117, -1, 146, 106, -1, -1, -1, 147, -1, 143, 142, -1, -1, -1),   # job2 男
    (116, -1, 145, 105, -1, -1, -1, 104, -1, 152, 144, -1, -1, -1),   # job2 女
    (117, -1, -1, -1, -1, 124, 109, 147, -1, -1, -1, -1, 134, 135),   # job3 男
    (116, -1, -1, -1, -1, 107, 108, 104, -1, -1, -1, -1, 136, 137),   # job3 女
    (117, 103, -1, -1, -1, 130, -1, 147, 131, -1, -1, -1, 125, -1),   # job4 男
    (116, 101, -1, -1, -1, 129, -1, 104, 133, -1, -1, -1, 132, -1),   # job4 女
    (117, -1, -1, 111, 112, -1, -1, 147, -1, -1, 153, 154, -1, -1),   # job5 男
    (116, -1, -1, 110, 126, -1, -1, 104, -1, -1, 155, 156, -1, -1),   # job5 女
)

# Constants.java:1210 OUTFIT_IMAGEPOS_MAPPING（装备槽 0..15 -> 纸娃娃图集槽 0..12）
OUTFIT_IMAGEPOS_MAPPING = (0, 1, 2, 3, 4, 7, 8, -1, -1, -1, -1, -1, -1, 10, 12, 9)

# 12 个 (job * 2 + sex) 组合对应的门派默认古风套装：
#   (slot1_chest, slot2_leg, slot3_foot, slot4_weapon, slot8_wrist)
# 全部 .img ID 均与 obj 149/150 clip 数匹配、在 asset_index.json 中存在且经离线渲染校验。
BODY_OUTFITS = [
    (121, 161, 162, 901, 111),  # job0 飘渺宫 男（单持）
    (123, 344, 145, 901, -1),   # job0 飘渺宫 女
    (336, 158, 162, 901, -1),   # job1 无花岛 男（双持）
    (114, 139, 140, 901, -1),   # job1 无花岛 女
    (113, 158, 162, 905, -1),   # job2 铁血门 男（长柄）
    (364, 335, 348, 905, -1),   # job2 铁血门 女
    (156, 144, 159, 907, -1),   # job3 天魔教 男（琴类）
    (205, 355, 356, 910, -1),   # job3 天魔教 女
    (810, 161, 162, 900, -1),   # job4 逍遥派 男（扇类）
    (814, 344, 145, 900, -1),   # job4 逍遥派 女
    (121, 158, 162, 906, -1),   # job5 轩辕社 男（弓类）
    (114, 335, 140, 914, -1),   # job5 轩辕社 女
]

# Cmd 18 的发型/脸型候选（slot 0 = 10/11 clips 发型图集，slot 11 = 5 clips 人脸图集）。
# 保留 3001..3004 / 4001..4004 的 data_id 以兼容既有存档角色。
HAIR_MALE = [
    (3001, 800, "束发"),
    (3002, 2048, "墨发"),
    (3005, 102, "侠客发"),
    (3006, 2054, "飒发"),
]
HAIR_FEMALE = [
    (3003, 2041, "垂发"),
    (3004, 801, "盘发"),
    (3007, 711, "双髻"),
    (3008, 2053, "紫烟"),
]
FACE_MALE = [
    (4001, 2030, "刚毅"),
    (4002, 2031, "清秀"),
    (4005, 2032, "英挺"),
]
FACE_FEMALE = [
    (4003, 2036, "柔美"),
    (4004, 2037, "明媚"),
    (4006, 2038, "清丽"),
]

# Cmd 609 SPRITE_PROP_UPDATE_LIST。每项 (propId, fmt, sizeType)。
# sizeType: 0=byte, 1=short, 2=int；fmt 0 表示 39 包里不追加修正值。
# 5/6 被 readUserAtrrbuiteList 直接用于 setMaxHp/setMaxMp（GameWorld.java:9781-9782）。
PROPS = [
    (5, 0, 2),    # 最大生命
    (6, 0, 2),    # 最大内力
    (0, 0, 2),    # 攻击
    (1, 0, 2),    # 防御
    (2, 0, 2),    # 命中/闪避类占位
    (3, 0, 2),    # 暴击类占位
]

PROP_SIZE = {pid: size for pid, _fmt, size in PROPS}

SPEED = 40             # 客户端 GameScreen.java:816 默认步行速度 userspeed = 40
MOUNT_SPEED_BONUS = 12 # 基础白马骑乘 +12 -> 52（对齐 GUser.java:1137 骑马基准 50）
ATTACK_SPEED = 15      # 客户端 attackSpeed * 100 ms
COMMON_CD = 10         # 客户端 commonCd * 100 ms

BASE_HP = 100
BASE_MP = 100


def body_index(job: int, sex: int) -> int:
    """返回 BODY_OBJ / BODY_WEAPON_IDX 的下标，非法 job/sex 收敛到 0."""
    job = job if 0 <= job < JOBS else 0
    sex = 1 if sex else 0
    return job * 2 + sex


def player_obj_id(job: int, sex: int, weapon_type: int) -> int:
    """取 PlayerObj 表中某个武器列对应的 objId；非法列返回 -1（客户端隐身）."""
    row = PLAYER_OBJ[body_index(job, sex)]
    col = int(weapon_type) + 1
    return int(row[col]) if 0 <= col < len(row) else -1


def weapon_type_for(job: int, sex: int, sub_type: int | None) -> int:
    """RoleGoods.sub_type -> 客户端 setWeapon 的 weaponType。

    客户端 RoleOutfit.getSubTypeHigh() 取 sub_type 高 4 位当武器形态
    （GUser.java:392 / 1364-1369），若该形态在当前职业 PlayerObj 行里是 -1，
    人物会整只不画。这里把不匹配的武器收敛到本门派默认武器列，空手返回 0xFF。
    """
    if sub_type is None:
        return 0xFF
    wt = (int(sub_type) >> 4) & 0xF
    if player_obj_id(job, sex, wt) >= 0:
        return wt
    fallback = int(BODY_WEAPON_IDX[body_index(job, sex)])
    return fallback if player_obj_id(job, sex, fallback) >= 0 else 0xFF


def normalized_weapon_sub_type(job: int, sex: int, sub_type: int) -> int:
    """保留物品低 4 位（品质/材质），把高 4 位改成该职业可用的武器形态."""
    wt = weapon_type_for(job, sex, sub_type)
    if wt == 0xFF:
        return int(sub_type) & 0x0F
    return ((wt & 0xF) << 4) | (int(sub_type) & 0x0F)


def looks_for(job: int, sex: int, hair_id: int = 0, face_id: int = 0) -> tuple[int, int]:
    """把创建角色时选中的 dataId 映射成 .img ID；未知 dataId 退回该性别首个候选."""
    hair_group = HAIR_FEMALE if sex else HAIR_MALE
    face_group = FACE_FEMALE if sex else FACE_MALE
    hair_img = next((img for did, img, _ in hair_group if did == hair_id), hair_group[0][1])
    face_img = next((img for did, img, _ in face_group if did == face_id), face_group[0][1])
    return hair_img, face_img


def valid_looks(sex: int, hair_id: int, face_id: int) -> bool:
    hair_group = HAIR_FEMALE if sex else HAIR_MALE
    face_group = FACE_FEMALE if sex else FACE_MALE
    return (
        any(did == hair_id for did, _img, _n in hair_group)
        and any(did == face_id for did, _img, _n in face_group)
    )
