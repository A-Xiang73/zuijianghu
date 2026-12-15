package com.t4game;

import com.igexin.getuiext.data.Consts;
import com.t4game.GameWorld;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.microedition.lcdui.Alert;
import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public final class BossSkillVisuals {
    private static final int OPCODE = 885;
    private static final int VERSION = 1;
    private static boolean acknowledged;
    private static long lastHello;
    private static long lastUpdate;
    private static boolean manifest;
    private static int nonce;
    private static GScene scene;
    private static int sceneId;
    private static int statusObject;
    private static final Map<Integer, int[]> bosses = new LinkedHashMap();
    private static final Map<Integer, Cast> casts = new LinkedHashMap();
    private static final Map<String, Status> statuses = new LinkedHashMap();
    private static final ArrayList<Visual> visuals = new ArrayList<>();

    private static final class Visual {
        GSprite anchor;
        GSEObject effect;
        long end;
        boolean fixed;
        int target;
        int type;

        private Visual() {
        }

        void close() {
            if (this.effect != null) {
                this.effect.release();
                this.effect = null;
            }
        }
    }

    private static final class Cast {
        int action;

        /* renamed from: ax */
        int f1494ax;

        /* renamed from: ay */
        int f1495ay;
        int boss;
        int direction;
        int heading;
        int hit;
        boolean impacted;
        String name;
        int object;
        int range;
        int recovery;
        int shape;
        int skill;
        long started;
        int windup;

        /* renamed from: x */
        int f1496x;

        /* renamed from: y */
        int f1497y;

        private Cast() {
        }
    }

    private static final class Status {
        int duration;
        long end;
        int kind;
        String name;
        int percent;
        int source;
        int target;
        int type;
        Visual visual;

        private Status() {
        }
    }

    private BossSkillVisuals() {
    }

    private static void send(GameWorld gameWorld, int i) {
        IoBuffer ioBuffer = new IoBuffer();
        ioBuffer.clearSend();
        ioBuffer.putByte((byte) i);
        ioBuffer.putInt(1);
        ioBuffer.putInt(sceneId);
        ioBuffer.putInt(nonce);
        gameWorld.network.SendData(OPCODE, ioBuffer.toBuffer());
    }

    public static void update(GScene gScene) {
        if (gScene == null || gScene.gameWorld == null || gScene.user == null) {
            return;
        }
        if (scene != gScene || sceneId != gScene.getIntId()) {
            clear();
            scene = gScene;
            sceneId = gScene.getIntId();
            nonce++;
            manifest = false;
            acknowledged = false;
            lastHello = 0L;
        }
        long currentTimeMillis = System.currentTimeMillis();
        if (!manifest && currentTimeMillis - lastHello >= Alert.DEFAULT_TIMEOUT) {
            lastHello = currentTimeMillis;
            send(gScene.gameWorld, 1);
        }
        if (manifest && !acknowledged) {
            boolean objectReady = objectReady(statusObject);
            for (int[] iArr : bosses.values()) {
                int[] iArr2 = {0, 2, 3};
                for (int i = 0; i < 3; i++) {
                    objectReady = objectReady(iArr[iArr2[i]]) && objectReady;
                }
            }
            if (objectReady) {
                acknowledged = true;
                send(gScene.gameWorld, 2);
            }
        }
        if (acknowledged) {
            for (Map.Entry<Integer, int[]> entry : bosses.entrySet()) {
                GBaseSprite spriteFromHash = gScene.getSpriteFromHash(entry.getKey().intValue(), (byte) 2);
                if (spriteFromHash != null && spriteFromHash.objectDataId != entry.getValue()[0]) {
                    spriteFromHash.setObjectDataId((short) entry.getValue()[0]);
                }
            }
        }
        Iterator<Status> it = statuses.values().iterator();
        while (it.hasNext()) {
            Status next = it.next();
            if (next.end > 0 && currentTimeMillis >= next.end) {
                if (next.visual != null) {
                    next.visual.close();
                }
                it.remove();
            }
        }
        Iterator<Cast> it2 = casts.values().iterator();
        while (it2.hasNext()) {
            if (currentTimeMillis - it2.next().started > r1.recovery + 1000) {
                it2.remove();
            }
        }
        for (Status status : statuses.values()) {
            if (status.kind == 19) {
                GBaseSprite spriteFromHash2 = gScene.getSpriteFromHash(status.target, (byte) 2);
                if ((spriteFromHash2 instanceof GSprite) && ((GSprite) spriteFromHash2).attr_baseHP > 0) {
                    spriteFromHash2.setAction((byte) 10, spriteFromHash2.dir);
                    if (spriteFromHash2.nowFrame >= spriteFromHash2.animFrameNum - 1) {
                        spriteFromHash2.nowFrame = (byte) -1;
                    }
                }
            }
        }
        if (currentTimeMillis - lastUpdate < 130) {
            return;
        }
        lastUpdate = currentTimeMillis;
        Iterator<Visual> it3 = visuals.iterator();
        while (it3.hasNext()) {
            Visual next2 = it3.next();
            if (next2.effect == null || currentTimeMillis >= next2.end) {
                next2.close();
                it3.remove();
            } else {
                if (!next2.fixed) {
                    GBaseSprite spriteFromHash3 = scene.getSpriteFromHash(next2.target, (byte) next2.type);
                    if (spriteFromHash3 == null) {
                        next2.close();
                        it3.remove();
                    } else {
                        next2.anchor.mapX = spriteFromHash3.mapX;
                        next2.anchor.mapY = spriteFromHash3.mapY;
                    }
                }
                if (next2.effect.update() == 0) {
                    next2.close();
                    it3.remove();
                }
            }
        }
    }

    private static boolean objectReady(int i) {
        GObjectData cachedObjectData = scene.getCachedObjectData(String.valueOf(i));
        return cachedObjectData != null && cachedObjectData.isReady();
    }

    private static Visual effect(int i, int i2, int i3, int i4, int i5, int i6, boolean z, long j, boolean z2) {
        GObjectData cachedObjectData;
        GSEData specialEffectData;
        GBaseSprite spriteFromHash;
        if (i < 0 || i2 < 0 || (cachedObjectData = scene.getCachedObjectData(String.valueOf(i))) == null || !cachedObjectData.isReady() || (specialEffectData = cachedObjectData.getSpecialEffectData(i2)) == null) {
            return null;
        }
        Visual visual = new Visual();
        visual.target = i3;
        visual.type = i4;
        visual.fixed = z;
        visual.end = System.currentTimeMillis() + j;
        visual.anchor = new GNPC();
        visual.anchor.scene = scene;
        visual.anchor.mapX = (short) GMap.worldX2SceneX(i5);
        visual.anchor.mapY = (short) GMap.worldY2SceneY(i6);
        if (!z && (spriteFromHash = scene.getSpriteFromHash(i3, (byte) i4)) != null) {
            visual.anchor.mapX = spriteFromHash.mapX;
            visual.anchor.mapY = spriteFromHash.mapY;
        }
        visual.effect = new GSEObject();
        visual.effect.reset();
        visual.effect.init(visual.anchor, specialEffectData, cachedObjectData, 0);
        visual.effect.playType = (byte) (z2 ? 2 : 0);
        visual.effect.playFrame = Byte.MAX_VALUE;
        visuals.add(visual);
        return visual;
    }

    public static boolean handle(GameWorld gameWorld, int i) {
        if (i != OPCODE) {
            return false;
        }
        if (gameWorld.scene != scene) {
            update(gameWorld.scene);
        }
        IoBuffer ioBuffer = gameWorld.readBuffer;
        int unsignedByte = ioBuffer.getUnsignedByte();
        if (unsignedByte == 0) {
            int i2 = ioBuffer.getInt();
            int i3 = ioBuffer.getInt();
            int i4 = ioBuffer.getInt();
            int unsignedShort = ioBuffer.getUnsignedShort();
            if (i2 != 1 || unsignedShort > 35) {
                throw new IllegalArgumentException("Boss resource manifest");
            }
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            for (int i5 = 0; i5 < unsignedShort; i5++) {
                linkedHashMap.put(Integer.valueOf(ioBuffer.getInt()), new int[]{ioBuffer.getUnsignedShort(), ioBuffer.getUnsignedShort(), ioBuffer.getUnsignedShort(), ioBuffer.getUnsignedShort()});
            }
            int unsignedShort2 = ioBuffer.getUnsignedShort();
            if (i3 != sceneId || i4 != nonce) {
                return true;
            }
            bosses.clear();
            bosses.putAll(linkedHashMap);
            statusObject = unsignedShort2;
            manifest = true;
            return true;
        }
        if (scene != null && acknowledged) {
            if (unsignedByte == 1) {
                Cast cast = new Cast();
                cast.boss = ioBuffer.getInt();
                cast.skill = ioBuffer.getUnsignedShort();
                cast.shape = ioBuffer.getUnsignedByte();
                cast.f1496x = ioBuffer.getShort();
                cast.f1497y = ioBuffer.getShort();
                cast.f1494ax = ioBuffer.getShort();
                cast.f1495ay = ioBuffer.getShort();
                cast.range = ioBuffer.getUnsignedShort();
                cast.direction = ioBuffer.getUnsignedByte();
                cast.heading = ioBuffer.getUnsignedByte();
                cast.windup = ioBuffer.getUnsignedShort();
                cast.hit = ioBuffer.getUnsignedShort();
                cast.recovery = ioBuffer.getUnsignedShort();
                cast.action = ioBuffer.getUnsignedByte();
                cast.object = ioBuffer.getUnsignedShort();
                cast.name = ioBuffer.getString();
                cast.started = System.currentTimeMillis();
                if (cast.shape > 9 || cast.range > 512 || cast.recovery > 15000 || !bosses.containsKey(Integer.valueOf(cast.boss))) {
                    throw new IllegalArgumentException("Boss cast boundary");
                }
                casts.put(Integer.valueOf(cast.boss), cast);
                GBaseSprite spriteFromHash = scene.getSpriteFromHash(cast.boss, (byte) 2);
                if (spriteFromHash != null) {
                    spriteFromHash.setAction((byte) cast.action, (byte) cast.direction);
                }
                effect(cast.object, cast.action == 11 ? 3 : 4, cast.boss, 2, cast.shape == 7 ? cast.f1494ax : cast.f1496x, cast.shape == 7 ? cast.f1495ay : cast.f1497y, true, cast.recovery + 500, false);
            } else if (unsignedByte == 2) {
                int i6 = ioBuffer.getInt();
                int unsignedShort3 = ioBuffer.getUnsignedShort();
                Cast cast2 = casts.get(Integer.valueOf(i6));
                if (cast2 != null && cast2.skill == unsignedShort3) {
                    cast2.impacted = true;
                }
            } else if (unsignedByte == 3) {
                Status status = new Status();
                status.source = ioBuffer.getInt();
                status.target = ioBuffer.getInt();
                status.type = ioBuffer.getUnsignedByte();
                status.kind = ioBuffer.getUnsignedByte();
                short s = ioBuffer.getShort();
                short s2 = ioBuffer.getShort();
                int i7 = ioBuffer.getInt();
                status.percent = ioBuffer.getInt();
                status.name = ioBuffer.getString();
                if (i7 < 0 || i7 > 60000 || status.kind > 20) {
                    throw new IllegalArgumentException("Boss status boundary");
                }
                status.duration = i7;
                status.end = i7 == 0 ? 0L : System.currentTimeMillis() + i7;
                String key = key(status.source, status.target, status.type, status.kind);
                Status remove = statuses.remove(key);
                if (remove != null && remove.visual != null) {
                    remove.visual.close();
                }
                if (scene.getSpriteFromHash(status.target, (byte) status.type) != null) {
                    status.visual = effect(s, s2, status.target, status.type, 0, 0, false, i7 == 0 ? Consts.TIME_24HOUR : i7, true);
                }
                statuses.put(key, status);
            } else if (unsignedByte == 4) {
                Status remove2 = statuses.remove(key(ioBuffer.getInt(), ioBuffer.getInt(), ioBuffer.getUnsignedByte(), ioBuffer.getUnsignedByte()));
                if (remove2 != null && remove2.visual != null) {
                    remove2.visual.close();
                }
                if (remove2 != null && remove2.kind == 19) {
                    casts.remove(Integer.valueOf(remove2.source));
                    GBaseSprite spriteFromHash2 = scene.getSpriteFromHash(remove2.source, (byte) 2);
                    if (spriteFromHash2 != null) {
                        spriteFromHash2.setAction((byte) 0, spriteFromHash2.dir);
                    }
                }
            } else if (unsignedByte == 5) {
                int i8 = ioBuffer.getInt();
                casts.remove(Integer.valueOf(i8));
                Iterator<Status> it = statuses.values().iterator();
                while (it.hasNext()) {
                    Status next = it.next();
                    if (next.source == i8) {
                        if (next.visual != null) {
                            next.visual.close();
                        }
                        it.remove();
                    }
                }
                Iterator<Visual> it2 = visuals.iterator();
                while (it2.hasNext()) {
                    Visual next2 = it2.next();
                    if (next2.target == i8 && next2.type == 2) {
                        next2.close();
                        it2.remove();
                    }
                }
            } else if (unsignedByte == 6) {
                int i9 = ioBuffer.getInt();
                ioBuffer.getInt();
                int i10 = ioBuffer.getInt();
                int i11 = ioBuffer.getInt();
                int i12 = ioBuffer.getInt();
                GBaseSprite spriteFromHash3 = scene.getSpriteFromHash(i9, (byte) 2);
                if (spriteFromHash3 instanceof GSprite) {
                    GSprite gSprite = (GSprite) spriteFromHash3;
                    gSprite.setMaxHp(i11);
                    gSprite.attr_baseHP = i10;
                    gSprite.setBooldUp(-i12, gSprite.mapX, gSprite.mapY, (byte) 0, (byte) 0, i10, 0);
                }
            } else {
                throw new IllegalArgumentException("Boss opcode subtype");
            }
            return true;
        }
        ioBuffer.skipByte(ioBuffer.messageEnd() - ioBuffer.getIndex());
        return true;
    }

    public static void actorAction(GameWorld gameWorld, GSprite gSprite, byte b, byte b2) {
        Cast cast = casts.get(Integer.valueOf(gSprite.intId));
        if (gameWorld.scene != scene || gSprite.type != 2 || gSprite.attr_baseHP <= 0 || cast == null || System.currentTimeMillis() - cast.started >= cast.recovery) {
            CastRoundProtocol.actorAction(gameWorld, gSprite, b, b2);
        }
    }

    private static String key(int i, int i2, int i3, int i4) {
        return i + ":" + i3 + ":" + i2 + ":" + i4;
    }

    private static void clear() {
        Iterator<Visual> it = visuals.iterator();
        while (it.hasNext()) {
            it.next().close();
        }
        visuals.clear();
        casts.clear();
        statuses.clear();
        bosses.clear();
    }

    public static void release(GScene gScene) {
        if (scene == gScene) {
            clear();
            scene = null;
            manifest = false;
            acknowledged = false;
        }
    }

    private static boolean worldBoss(int i) {
        switch (i) {
            case 1003074972:
            case 1003074973:
                return sceneId == 1013;
            case 1003074974:
            case 1003074975:
                return sceneId == 1014;
            case 1003075179:
            case 1003075180:
                return sceneId == 1023;
            case 1003075229:
            case 1003075230:
                return sceneId == 1024;
            case 1003075325:
            case 1003075326:
                return sceneId == 1036;
            case 1003075439:
                return sceneId == 1037;
            case 1003075522:
            case 1003075523:
                return sceneId == 1039;
            case 1003075525:
            case 1003075527:
                return sceneId == 1040;
            case 1003075731:
                return sceneId == 1038;
            case 1003075816:
                return sceneId == 1101;
            case 1003075817:
                return sceneId == 1100;
            case 1003075818:
                return sceneId == 1107;
            case 1003075819:
                return sceneId == 1106;
            case 1003075820:
                return sceneId == 1105;
            default:
                return false;
        }
    }

    private static void line(Graphics graphics, int i, int i2, int i3, int i4) {
        int worldX2SceneX = GMap.worldX2SceneX(i) - scene.screen_mapx;
        int worldY2SceneY = GMap.worldY2SceneY(i2) - scene.screen_mapy;
        int worldX2SceneX2 = GMap.worldX2SceneX(i3) - scene.screen_mapx;
        int worldY2SceneY2 = GMap.worldY2SceneY(i4) - scene.screen_mapy;
        graphics.drawLine(worldX2SceneX, worldY2SceneY, worldX2SceneX2, worldY2SceneY2);
        graphics.drawLine(worldX2SceneX + 1, worldY2SceneY, worldX2SceneX2 + 1, worldY2SceneY2);
    }

    private static void circle(Graphics graphics, int i, int i2, int i3) {
        int worldX2SceneX = GMap.worldX2SceneX(i - i3) - scene.screen_mapx;
        int worldY2SceneY = GMap.worldY2SceneY(i2 - i3) - scene.screen_mapy;
        int i4 = i3 * 2;
        int worldX2SceneX2 = GMap.worldX2SceneX(i4);
        int worldY2SceneY2 = GMap.worldY2SceneY(i4);
        graphics.drawArc(worldX2SceneX, worldY2SceneY, worldX2SceneX2, worldY2SceneY2, 0, Defaults.FLOATING_DIALOG_WIDTH);
        graphics.drawArc(worldX2SceneX + 1, worldY2SceneY + 1, worldX2SceneX2 - 2, worldY2SceneY2 - 2, 0, Defaults.FLOATING_DIALOG_WIDTH);
    }

    /* JADX WARN: Removed duplicated region for block: B:74:0x00d8  */
    /* JADX WARN: Removed duplicated region for block: B:77:0x00dc  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static void drawFloor(com.t4game.GScene r27, javax.microedition.lcdui.Graphics r28) {
        /*
            Method dump skipped, instructions count: 441
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.t4game.BossSkillVisuals.drawFloor(com.t4game.GScene, javax.microedition.lcdui.Graphics):void");
    }

    static boolean equipmentDungeon(int i) {
        return i == 3004 || i == 3005 || i == 3008 || i == 3009 || i == 3010 || i == 3011 || i == 3020 || i == 3021;
    }

    static String navigationPrefix(GameWorld gameWorld, String str, int i, GameWorld.NpcList npcList) {
        return (i == 1 && gameWorld.scene != null && equipmentDungeon(gameWorld.scene.getIntId()) && npcList.NpcListNameInMap.startsWith("【精】")) ? "" : str;
    }

    public static void drawTop(GScene gScene, Graphics graphics) {
        LinkedHashMap linkedHashMap;
        Iterator<Status> it;
        boolean z;
        GBaseSprite spriteFromHash;
        if (gScene != scene) {
            return;
        }
        int color = graphics.getColor();
        long currentTimeMillis = System.currentTimeMillis();
        Iterator<Visual> it2 = visuals.iterator();
        while (it2.hasNext()) {
            Visual next = it2.next();
            if (next.effect != null && (spriteFromHash = scene.getSpriteFromHash(next.target, (byte) next.type)) != null && spriteFromHash.visible) {
                int i = next.anchor.mapX - scene.screen_mapx;
                int i2 = next.anchor.mapY - scene.screen_mapy;
                next.effect.draw(graphics, 0, i, i2);
                next.effect.draw(graphics, 1, i, i2);
            }
        }
        boolean equipmentDungeon = equipmentDungeon(sceneId);
        LinkedHashMap linkedHashMap2 = new LinkedHashMap();
        Iterator<Status> it3 = statuses.values().iterator();
        while (it3.hasNext()) {
            Status next2 = it3.next();
            if (!worldBoss(next2.source)) {
                GBaseSprite spriteFromHash2 = scene.getSpriteFromHash(next2.target, (byte) next2.type);
                if (spriteFromHash2 == null) {
                    it3 = it3;
                } else if (spriteFromHash2.visible) {
                    String str = next2.type + ":" + next2.target;
                    Integer num = (Integer) linkedHashMap2.get(str);
                    int intValue = num == null ? 0 : num.intValue();
                    linkedHashMap2.put(str, Integer.valueOf(intValue + 1));
                    if (intValue < 5) {
                        if (!equipmentDungeon) {
                            graphics.setColor(next2.kind == 18 ? 16738519 : 16770723);
                            String str2 = "";
                            StringBuilder append = new StringBuilder().append(next2.name).append(next2.percent > 0 ? " " + next2.percent + "%" : "");
                            it = it3;
                            if (next2.end > 0) {
                                z = equipmentDungeon;
                                linkedHashMap = linkedHashMap2;
                                str2 = " " + Math.max(0L, ((next2.end - currentTimeMillis) + 999) / 1000) + "s";
                            } else {
                                z = equipmentDungeon;
                                linkedHashMap = linkedHashMap2;
                            }
                            graphics.drawString(append.append(str2).toString(), spriteFromHash2.mapX - scene.screen_mapx, ((spriteFromHash2.mapY - scene.screen_mapy) - 70) - (intValue * 14), 33);
                        } else {
                            linkedHashMap = linkedHashMap2;
                            it = it3;
                            z = equipmentDungeon;
                        }
                        if (next2.kind == 19 && next2.duration > 0) {
                            int i3 = (spriteFromHash2.mapX - scene.screen_mapx) - 42;
                            int i4 = ((spriteFromHash2.mapY - scene.screen_mapy) - 67) - (intValue * 14);
                            graphics.setColor(1321764);
                            graphics.fillRect(i3, i4, 84, 5);
                            graphics.setColor(7012279);
                            graphics.fillRect(i3 + 1, i4 + 1, (int) ((Math.max(0L, next2.end - currentTimeMillis) * 82) / next2.duration), 3);
                        }
                        equipmentDungeon = z;
                        it3 = it;
                        linkedHashMap2 = linkedHashMap;
                    }
                }
            }
        }
        if (!equipmentDungeon) {
            for (Cast cast : casts.values()) {
                if (!worldBoss(cast.boss) && !cast.impacted) {
                    graphics.setColor(16769674);
                    graphics.drawString(cast.name, GMap.worldX2SceneX(cast.f1496x) - scene.screen_mapx, (GMap.worldY2SceneY(cast.f1497y) - scene.screen_mapy) - 86, 33);
                }
            }
        }
        graphics.setColor(color);
    }
}
