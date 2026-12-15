"""离线 .scn 传送门索引.

不解析整张地图（资源量太大且 M3 只需要传送门），只按
GTransferArea.init（GTransferArea.java:29-71）的落盘模式扫描：

    byte areaId, byte areaType(0), short targetSceneId, UTF name,
    byte targetAreaId, byte pointCount, pointCount * (byte gx, byte gy)

扫描时用"目标场景文件存在 + UTF-8 名字可解 + 网格坐标范围合法"三重校验，
避免把地图二进制里的随机字节误判为传送门。目标坐标优先取目标场景中
areaId == targetAreaId 的区域中心；找不到就用目标场景第一个传送门中心，
再退到 (100, 100)。
"""

from __future__ import annotations

import json
import heapq
import math
import os
import struct
import threading

GRID = 20  # GMap.setWinGridSize(20, 20)，gridX2SceneX = 20 * grid


class SceneIndex:
    def __init__(
        self,
        scn_dir: str | None,
        scene_names: dict[str, str] | None = None,
        config_path: str | None = None,
    ):
        self.scn_dir = scn_dir
        self.scene_names = {int(k): v for k, v in (scene_names or {}).items()}
        self.config_path = config_path
        self._scenes: dict[str, dict] | None = None
        if config_path and os.path.isfile(config_path):
            with open(config_path, encoding="utf-8") as f:
                self._scenes = json.load(f).get("scenes", {})
        self._cache: dict[int, dict[int, dict]] = {}
        self._walk_cache: dict[int, tuple[int, int, bytes] | None] = {}
        self._lock = threading.Lock()

    # ---------- public ----------

    def name(self, scene_id: int) -> str:
        scene_id = int(scene_id)
        if scene_id in self.scene_names:
            return self.scene_names[scene_id]
        if self._scenes:
            scene = self._scenes.get(str(scene_id))
            if scene and scene.get("name"):
                return scene["name"]
        return f"地图{scene_id}"

    def areas(self, scene_id: int) -> dict[int, dict]:
        scene_id = int(scene_id)
        with self._lock:
            if scene_id in self._cache:
                return self._cache[scene_id]
        data = self._from_config(scene_id) if self._scenes is not None else self._scan(scene_id)
        with self._lock:
            self._cache[scene_id] = data
        return data

    def _from_config(self, scene_id: int) -> dict[int, dict]:
        """优先读 tools/extract_scn.py 生成的 scenes.json；缺失时回退到扫描。"""
        scene = (self._scenes or {}).get(str(scene_id))
        if not scene:
            return self._scan(scene_id)
        out: dict[int, dict] = {}
        for a in scene.get("areas", []):
            out[int(a["id"])] = {
                "target": int(a["target"]) if a.get("target") is not None else -1,
                "target_area": int(a["target_area"]) if a.get("target_area") is not None else -1,
                "name": a.get("name", ""),
                "points": [tuple(p) for p in a.get("points", [])],
                "center": tuple(a.get("center") or (100, 100)),
            }
        return out

    # 落点与任意传送门点集至少隔 3 格（60px）：客户端 GTransferArea.isInArea
    # 是精确格判定，贴边落地后玩家往门的方向走半步就会再次触发 45 回弹。
    PORTAL_CLEARANCE = 4

    def _portal_points(self, scene_id: int) -> set[tuple[int, int]]:
        pts: set[tuple[int, int]] = set()
        for area in self.areas(scene_id).values():
            pts.update((int(px), int(py)) for px, py in (area.get("points") or ()))
        return pts

    def _safe_landing(self, scene_id: int, dst: dict) -> tuple[int, int]:
        """在目标传送门外围挑一个可行走落点，且离本场景所有门 ≥3 格。"""
        cx, cy = int(dst["center"][0]), int(dst["center"][1])
        wg = self.walk_grid(scene_id)
        if wg is None:
            return cx, cy
        gw, gh, map_gs = wg
        all_pts = self._portal_points(scene_id)
        if not all_pts:
            return cx, cy
        cgx, cgy = cx // GRID, cy // GRID
        clear2 = self.PORTAL_CLEARANCE ** 2

        def far_from_portals(gx: int, gy: int) -> bool:
            return all((gx - px) ** 2 + (gy - py) ** 2 >= clear2 for px, py in all_pts)

        def walkable(gx: int, gy: int, strict: bool = True) -> bool:
            if not (1 <= gx < gw - 1 and 1 <= gy < gh - 1):
                return False
            if (map_gs[(gy * gw + gx) * 2] & 15) != 0:
                return False
            if not strict:
                return True
            return all(
                (map_gs[((gy + dy) * gw + gx + dx) * 2] & 15) == 0
                for dy in (-1, 0, 1) for dx in (-1, 0, 1)
            )

        # 优先落在"门内侧"（朝地图中心方向），4 格起跳，避免中心点本身就在门点集里。
        mx, my = gw * GRID / 2.0, gh * GRID / 2.0
        vx, vy = mx - cx, my - cy
        norm = math.hypot(vx, vy) or 1.0
        for strict in (True, False):
            for step in (4, 5, 6, 8, 10, 12):
                tx = cgx + int(round(vx / norm * step))
                ty = cgy + int(round(vy / norm * step))
                if far_from_portals(tx, ty) and walkable(tx, ty, strict):
                    return tx * GRID + GRID // 2, ty * GRID + GRID // 2

        # 沿门中心向外扩环找最近的可站点；3x3 不可用时退回单格可行走。
        for strict in (True, False):
            for max_r in (6, 10, 16):
                best = None
                best_d2 = 1 << 60
                x0, x1 = max(1, cgx - max_r), min(gw - 2, cgx + max_r)
                y0, y1 = max(1, cgy - max_r), min(gh - 2, cgy + max_r)
                for gy in range(y0, y1 + 1):
                    for gx in range(x0, x1 + 1):
                        if not far_from_portals(gx, gy) or not walkable(gx, gy, strict):
                            continue
                        d2 = (gx - cgx) ** 2 + (gy - cgy) ** 2
                        if d2 < best_d2:
                            best_d2 = d2
                            best = (gx * GRID + GRID // 2, gy * GRID + GRID // 2)
                if best is not None:
                    return best
        if not self.is_walkable(scene_id, cx, cy, margin=0):
            return self.nearest_walkable(scene_id, cx, cy, margin=0)
        return cx, cy

    def resolve(self, scene_id: int, area_id: int) -> tuple[int, int, int, int] | None:
        """返回 (target_scene, target_area, spawn_x, spawn_y)。

        .scn 约定：出发传送门为偶数 areaId（0/2/4/8…），对端传回的 target_area
        为对应出发门 id+1（奇数落点区）。但多出入口地图（如 1015）里 target_area
        可能指向属于别的来源场景的门，因此按「是否真能走回来源图」选择：
          1. target_area 且该门反向指回 scene_id；
          2. target_area - 1 且该门反向指回 scene_id；
          3. 目标场景中任意反向指回 scene_id 的门；
          4. 都没有（副本/单向入口）才退回 target_area、target_area - 1、首个门。
        """
        src = self.areas(scene_id).get(int(area_id))
        if not src or src["target"] < 0:
            return None
        target = int(src["target"])
        target_area = int(src["target_area"])
        dst_areas = self.areas(target)

        def points_back(area) -> bool:
            return area is not None and int(area.get("target", -1)) == int(scene_id)

        # 优先级：真正指回来源场景的门优先。旧实现先信 target_area-1，
        # 遇到 1010→1015（ta=1，area0 其实属于 1009）这种多出入口地图会落错门。
        dst = None
        cand = dst_areas.get(target_area)
        if points_back(cand):
            dst = cand
        if dst is None and target_area > 0:
            cand = dst_areas.get(target_area - 1)
            if points_back(cand):
                dst = cand
        if dst is None:
            # 目标图有多扇反向门时，按"镜像几何"选：把来源门中心按目标图尺寸
            # 水平/垂直镜像，取中心最近的那扇。旧实现取 dict 第一扇，
            # 多出入口地图（如 1015）会落到上一张图的初始门。
            src_cx, src_cy = int(src["center"][0]), int(src["center"][1])
            wg = self.walk_grid(scene_id)
            wa = (wg[0] * GRID) if wg else 0
            ha = (wg[1] * GRID) if wg else 0
            wg2 = self.walk_grid(target)
            wb = (wg2[0] * GRID) if wg2 else 0
            hb = (wg2[1] * GRID) if wg2 else 0
            mirrors = [(src_cx, src_cy)]
            if wa and wb:
                mirrors.append((wb - src_cx, src_cy))
            if ha and hb:
                mirrors.append((src_cx, hb - src_cy))
            if wa and wb and ha and hb:
                mirrors.append((wb - src_cx, hb - src_cy))
            best = None
            best_d = float("inf")
            for cand in dst_areas.values():
                if not points_back(cand):
                    continue
                ccx, ccy = int(cand["center"][0]), int(cand["center"][1])
                d = min(math.hypot(ccx - mx, ccy - my) for mx, my in mirrors)
                if d < best_d:
                    best_d, best = d, cand
            dst = best
        # 副本 / 单向入口没有反向门，target_area 仍是最可信的入口。
        if dst is None:
            dst = dst_areas.get(target_area)
        if dst is None and target_area > 0:
            dst = dst_areas.get(target_area - 1)
        if dst is not None:
            x, y = self._safe_landing(target, dst)
        else:
            first = next(iter(dst_areas.values()), None)
            x, y = self._safe_landing(target, first) if first else (100, 100)
        if not self.is_walkable(target, x, y, margin=0):
            x, y = self.nearest_walkable(target, x, y, margin=0)
        return target, target_area, int(x), int(y)

    # ---------- walkability ----------

    def walk_grid(self, scene_id: int) -> tuple[int, int, bytes] | None:
        """从 .scn 读取 (gw, gh, map_gs)，失败返回 None。"""
        scene_id = int(scene_id)
        with self._lock:
            if scene_id in self._walk_cache:
                return self._walk_cache[scene_id]
        parsed = self._parse_walk_grid(scene_id)
        with self._lock:
            self._walk_cache[scene_id] = parsed
        return parsed

    def _parse_walk_grid(self, scene_id: int) -> tuple[int, int, bytes] | None:
        path = self._path(scene_id)
        if not path:
            return None
        try:
            with open(path, "rb") as f:
                data = f.read()
            pos = 0
            gw = struct.unpack_from(">H", data, pos)[0] & 0x3FFF
            gh = struct.unpack_from(">H", data, pos + 2)[0]
            pos += 6  # gw, gh, packed
            if not (1 <= gw <= 512 and 1 <= gh <= 512):
                return None
            img_cnt = data[pos]
            pos += 1
            for _ in range(img_cnt):
                n = struct.unpack_from(">H", data, pos + 2)[0]
                pos += 4 + n * 4
            anim_cnt = data[pos]
            pos += 1
            for _ in range(anim_cnt):
                fr = data[pos + 3]
                pos += 4 + fr * 3
            need = gw * gh * 2
            if pos + need > len(data):
                return None
            return gw, gh, data[pos:pos + need]
        except (OSError, IndexError, struct.error):
            return None

    def is_walkable(self, scene_id: int, x: int, y: int, margin: int = 1) -> bool:
        """判断世界坐标 (x, y) 所在格（及周围 margin 格）是否全为可行走平地 (block==0)。"""
        wg = self.walk_grid(scene_id)
        if wg is None:
            return True
        gw, gh, map_gs = wg
        gx, gy = int(x) // GRID, int(y) // GRID
        if not (margin <= gx < gw - margin and margin <= gy < gh - margin):
            return False
        for dy in range(-margin, margin + 1):
            row_off = (gy + dy) * gw
            for dx in range(-margin, margin + 1):
                if (map_gs[(row_off + gx + dx) * 2] & 15) != 0:
                    return False
        return True

    def nearest_walkable(self, scene_id: int, x: int, y: int, margin: int = 1) -> tuple[int, int]:
        """将 (x, y) 吸附到最近的可行走格中心；无 .scn 时原样返回。"""
        wg = self.walk_grid(scene_id)
        if wg is None:
            return int(x), int(y)
        gw, gh, map_gs = wg
        tx, ty = int(x) // GRID, int(y) // GRID
        for m in (margin, 0):
            best = None
            best_d2 = 1 << 60
            for gy in range(m, gh - m):
                for gx in range(m, gw - m):
                    ok = True
                    for dy in range(-m, m + 1):
                        row_off = (gy + dy) * gw
                        for dx in range(-m, m + 1):
                            if (map_gs[(row_off + gx + dx) * 2] & 15) != 0:
                                ok = False
                                break
                        if not ok:
                            break
                    if not ok:
                        continue
                    d2 = (gx - tx) ** 2 + (gy - ty) ** 2
                    if d2 < best_d2:
                        best_d2 = d2
                        best = (gx * GRID + GRID // 2, gy * GRID + GRID // 2)
            if best is not None:
                return best
        return int(x), int(y)

    def line_clear(
        self, scene_id: int, x0: int, y0: int, x1: int, y1: int, step: int = 16
    ) -> bool:
        """A→B 的直线是否整段可走（按 step 采样，端点本身不检查）。"""
        dx, dy = float(x1) - float(x0), float(y1) - float(y0)
        dist = math.hypot(dx, dy)
        if dist < 1.0:
            return True
        steps = max(1, int(dist // step))
        for i in range(1, steps):
            t = i / steps
            if not self.is_walkable(
                scene_id, int(round(x0 + dx * t)), int(round(y0 + dy * t)), margin=0
            ):
                return False
        return True

    def find_path(
        self, scene_id: int, x0: int, y0: int, x1: int, y1: int, max_nodes: int = 40000
    ) -> list[tuple[int, int]]:
        """A* 网格寻路，返回世界坐标路径点（格中心，已按视线做拉直平滑）。

        8 邻接，直走 10 / 斜走 14；斜走要求两个正交邻格都空，避免切墙角。
        超出地形或目标不可达时返回空列表，由调用方回退。
        """
        wg = self.walk_grid(scene_id)
        if wg is None:
            return []
        gw, gh, map_gs = wg

        def free(gx: int, gy: int) -> bool:
            return (
                0 <= gx < gw
                and 0 <= gy < gh
                and (map_gs[(gy * gw + gx) * 2] & 15) == 0
            )

        sx, sy = int(x0) // GRID, int(y0) // GRID
        tx, ty = int(x1) // GRID, int(y1) // GRID
        if not free(sx, sy):
            sx, sy = (
                int(self.nearest_walkable(scene_id, x0, y0, margin=0)[0]) // GRID,
                int(self.nearest_walkable(scene_id, x0, y0, margin=0)[1]) // GRID,
            )
        if not free(tx, ty):
            nx, ny = self.nearest_walkable(scene_id, x1, y1, margin=0)
            tx, ty = int(nx) // GRID, int(ny) // GRID
        if not free(sx, sy) or not free(tx, ty):
            return []
        if (sx, sy) == (tx, ty):
            return [(tx * GRID + GRID // 2, ty * GRID + GRID // 2)]

        def h(gx: int, gy: int) -> int:
            dx, dy = abs(gx - tx), abs(gy - ty)
            return 10 * (dx + dy) - 6 * min(dx, dy)

        open_heap: list[tuple[int, int, int]] = [(h(sx, sy), sx, sy)]
        g_score = {(sx, sy): 0}
        came: dict[tuple[int, int], tuple[int, int]] = {}
        seen = 0
        found = False
        while open_heap and seen < max_nodes:
            _f, cx, cy = heapq.heappop(open_heap)
            if (cx, cy) == (tx, ty):
                found = True
                break
            seen += 1
            base = g_score[(cx, cy)]
            for dx in (-1, 0, 1):
                for dy in (-1, 0, 1):
                    if dx == 0 and dy == 0:
                        continue
                    nx, ny = cx + dx, cy + dy
                    if not free(nx, ny):
                        continue
                    if dx and dy and not (free(cx + dx, cy) and free(cx, cy + dy)):
                        continue  # 不允许贴角穿越
                    cost = 14 if (dx and dy) else 10
                    ng = base + cost
                    key = (nx, ny)
                    if ng >= g_score.get(key, 1 << 60):
                        continue
                    g_score[key] = ng
                    came[key] = (cx, cy)
                    heapq.heappush(open_heap, (ng + h(nx, ny), nx, ny))
        if not found:
            return []

        cells = [(tx, ty)]
        while cells[-1] != (sx, sy):
            cells.append(came[cells[-1]])
        cells.reverse()
        pts = [(gx * GRID + GRID // 2, gy * GRID + GRID // 2) for gx, gy in cells]
        if self.is_walkable(scene_id, int(x0), int(y0), margin=0):
            pts[0] = (int(x0), int(y0))
        # 视线拉直：从当前点贪心跳到最远可见点，减少下发点数
        out: list[tuple[int, int]] = []
        i = 0
        n = len(pts)
        while i < n - 1:
            j = n - 1
            while j > i + 1 and not self.line_clear(
                scene_id, pts[i][0], pts[i][1], pts[j][0], pts[j][1], step=10
            ):
                j -= 1
            out.append(pts[j])
            i = j
        return out

    def pick_spawn_points(
        self,
        scene_id: int,
        count: int,
        min_dist: int = 120,
        avoid: list[tuple[int, int]] | tuple[tuple[int, int], ...] = (),
        seed_offset: int = 0,
        near: tuple[int, int] | None = None,
        near_count: int = 0,
        near_min: int = 170,
        near_max: int = 500,
    ) -> list[tuple[int, int]]:
        """在 scene_id 的可行走平地上确定性地挑选 count 个互不重叠的世界坐标。

        near/near_count：优先把 near_count 个点放在 near 周围 near_min~near_max
        的环带内，且与 near 之间直线可走。野怪必须刷在玩家视野/仇恨可达范围，
        旧实现均匀撒满整张图，玩家出生点附近往往一只怪都看不到。
        """
        wg = self.walk_grid(scene_id)
        if wg is None:
            return []
        gw, gh, map_gs = wg
        # 优先 3x3 全可行走平地，不足时退回单格可行走
        cands: list[tuple[int, int]] = []
        for margin in (1, 0):
            cands = []
            for gy in range(margin, gh - margin):
                for gx in range(margin, gw - margin):
                    ok = True
                    for dy in range(-margin, margin + 1):
                        row_off = (gy + dy) * gw
                        for dx in range(-margin, margin + 1):
                            if (map_gs[(row_off + gx + dx) * 2] & 15) != 0:
                                ok = False
                                break
                        if not ok:
                            break
                    if ok:
                        cands.append((gx * GRID + GRID // 2, gy * GRID + GRID // 2))
            if len(cands) >= count:
                break
        if not cands:
            return []

        # 避开全部传送门格子（含中心）和已占用点
        portal_pts: list[tuple[int, int]] = []
        for a in self.areas(scene_id).values():
            if a.get("center"):
                portal_pts.append(tuple(a["center"]))
            for px_g, py_g in a.get("points") or ():
                portal_pts.append((int(px_g) * GRID + GRID // 2, int(py_g) * GRID + GRID // 2))
        blocked = list(avoid) + portal_pts

        # 确定性打散：按步长均匀采样整张地图的可行走区域
        step = max(1, len(cands) // max(count * 3, 1))
        start = (int(scene_id) * 13 + int(seed_offset) * 7) % len(cands)
        ordered = [cands[(start + i * step) % len(cands)] for i in range(len(cands))]

        picked: list[tuple[int, int]] = []
        if near is not None and near_count > 0:
            nx, ny = int(near[0]), int(near[1])
            near_count = min(int(near_count), count)
            ring: list[tuple[int, int, int]] = []
            lo, hi = int(near_min) ** 2, int(near_max) ** 2
            for px, py in cands:
                d2 = (px - nx) ** 2 + (py - ny) ** 2
                if lo <= d2 <= hi:
                    ring.append((d2, px, py))
            ring.sort()
            min2 = min_dist * min_dist
            for _d2, px, py in ring:
                if len(picked) >= near_count:
                    break
                if any((px - bx) ** 2 + (py - by) ** 2 < min2 for bx, by in blocked):
                    continue
                if any((px - ox) ** 2 + (py - oy) ** 2 < min2 for ox, oy in picked):
                    continue
                if not self.line_clear(scene_id, nx, ny, px, py):
                    continue
                picked.append((px, py))

        for md in (min_dist, min_dist // 2, 60, 40, 20):
            md2 = md * md
            for px, py in ordered:
                if len(picked) >= count:
                    break
                if any((px - bx) ** 2 + (py - by) ** 2 < md2 for bx, by in blocked):
                    continue
                if any((px - ox) ** 2 + (py - oy) ** 2 < md2 for ox, oy in picked):
                    continue
                picked.append((px, py))
            if len(picked) >= count:
                break
        return picked[:count]

    # ---------- scan ----------

    def _path(self, scene_id: int) -> str | None:
        if not self.scn_dir:
            return None
        path = os.path.join(self.scn_dir, f"{int(scene_id)}.scn")
        return path if os.path.isfile(path) else None

    def _scan(self, scene_id: int) -> dict[int, dict]:
        path = self._path(scene_id)
        if not path:
            return {}
        with open(path, "rb") as f:
            data = f.read()
        out: dict[int, dict] = {}
        n = len(data)
        for off in range(n - 14):
            target = struct.unpack_from(">h", data, off + 2)[0]
            if not (1000 <= target <= 9999) or not self._path(target):
                continue
            name, pos = self._utf(data, off + 4)
            if not name:
                continue
            if pos + 2 > n:
                continue
            area_id = data[off]
            target_area = data[pos]
            count = data[pos + 1]
            if area_id in out or not (1 <= count <= 64):
                continue
            pts, end = self._points(data, pos + 2, count)
            if pts is None:
                continue
            if end > n:
                continue
            center = self._center(pts)
            out[area_id] = {
                "target": target,
                "target_area": target_area,
                "name": name,
                "points": pts,
                "center": center,
            }
        return out

    @staticmethod
    def _utf(data: bytes, off: int) -> tuple[str, int] | tuple[None, int]:
        if off + 2 > len(data):
            return None, off
        size = struct.unpack_from(">H", data, off)[0]
        if size < 1 or size > 40 or off + 2 + size > len(data):
            return None, off
        try:
            text = data[off + 2:off + 2 + size].decode("utf-8")
        except UnicodeDecodeError:
            return None, off
        if any(ord(ch) < 32 for ch in text):
            return None, off
        return text, off + 2 + size

    @staticmethod
    def _points(data: bytes, off: int, count: int):
        pts: list[tuple[int, int]] = []
        for _ in range(count):
            if off + 2 > len(data):
                return None, off
            # GTransferArea.init (classes.dex:77-89): 先 gy 后 gx
            gy, gx = data[off], data[off + 1]
            off += 2
            if gx > 200 or gy > 200:
                return None, off
            pts.append((gx, gy))
        return pts, off

    @staticmethod
    def _center(pts: list[tuple[int, int]]) -> tuple[int, int]:
        xs = [p[0] for p in pts]
        ys = [p[1] for p in pts]
        # GTransferArea.java:69-70: 中心 = gridX2SceneX(max+min+1) / 2
        return (
            GRID * (max(xs) + min(xs) + 1) // 2,
            GRID * (max(ys) + min(ys) + 1) // 2,
        )

from zjh import quests


# 进场景后刷出的静态 NPC：(相对角色的 x, y, 名字, 模型 objId, 等级)
# 实际取值来自 server/config/npcs.json（mtime 热重载），下面是内置兜底表。
# 24900–24929 段为全身人形 NPC（1012–1052 段是 32×32 半身像，落世界会放大成一张脸）。
SCENE_NPCS = [
    (80, 60, quests.QUEST_NPC_NAME, 24907, 1),
    (-80, 60, "杂货商人", 24911, 1),
    (80, -60, "药师", 24926, 1),
    (-80, -60, "江湖郎中", 24925, 1),
]


def scene_npc_id(scene_id: int, index: int) -> int:
    return 900000 + int(scene_id) * 10 + int(index)


__all__ = ["GRID", "SCENE_NPCS", "SceneIndex", "scene_npc_id"]
