package com.t4game;

/* loaded from: classes.dex */
final class AutoPathWalk {
    final int generation;
    int lastX;
    int lastY;
    final TcpNetwork network;
    final byte[] packet;
    boolean previous;
    final boolean retried;
    final GScene scene;
    final int sceneId;
    final GUser user;
    private double waypointTickRemainder;

    static void paceNewWaypoint(GUser gUser, int i) {
        int i2;
        GameWorld gameWorld;
        AutoPathWalk autoPathWalk;
        if (i == 0 && gUser.leftStep > 0 && gUser.isMainHero && gUser.controlType == 1 && (i2 = gUser.FP_speed) > 0 && (autoPathWalk = (gameWorld = gUser.scene.gameWorld).autoPathWalk) != null && gUser == autoPathWalk.user && autoPathWalk.owns(gameWorld)) {
            double hypot = (Math.hypot(gUser.FP_destMapX - gUser.FP_mapX, gUser.FP_destMapY - gUser.FP_mapY) / i2) + autoPathWalk.waypointTickRemainder;
            int round = (int) Math.round(hypot);
            if (round <= 0) {
                round = 1;
            }
            gUser.totalStep = round;
            gUser.leftStep = round;
            autoPathWalk.waypointTickRemainder = Math.max(hypot - round, -0.5d);
        }
    }

    AutoPathWalk(GameWorld gameWorld, int i, byte[] bArr, boolean z) {
        this.user = gameWorld.user;
        this.scene = gameWorld.scene;
        this.network = gameWorld.network;
        this.sceneId = gameWorld.sceneId;
        this.generation = i;
        this.packet = bArr;
        this.retried = z;
    }

    static void sent(GameWorld gameWorld, int[] iArr, byte[] bArr) {
        AutoPathWalk autoPathWalk;
        AutoPathWalk autoPathWalk2 = gameWorld.autoPathWalk;
        if (iArr[1] == 0) {
            autoPathWalk = null;
        } else {
            autoPathWalk = new AutoPathWalk(gameWorld, iArr[0], bArr, autoPathWalk2 != null && autoPathWalk2.packet == bArr);
        }
        gameWorld.autoPathWalk = autoPathWalk;
    }

    private boolean owns(GameWorld gameWorld) {
        AutoCombatController autoCombatController = gameWorld.autoCombatController;
        return this.user == gameWorld.user && this.scene == gameWorld.scene && this.network == gameWorld.network && this.sceneId == gameWorld.sceneId && this.user.attr_baseHP > 0 && autoCombatController != null && this.generation != 0 && autoCombatController.v54NavPath == this.generation && autoCombatController.v54NavActive == this.generation;
    }

    static void correction(GameWorld gameWorld) {
        AutoPathWalk autoPathWalk = gameWorld.autoPathWalk;
        if (autoPathWalk == null || !autoPathWalk.owns(gameWorld)) {
            return;
        }
        autoPathWalk.replan(gameWorld);
    }

    private void replan(GameWorld gameWorld) {
        HangupAnchor.invalidateNavigation(this.user);
        this.user.resetWalk();
        gameWorld.setServerControl(false);
        if (this.retried || !HangupAnchor.sendLead(gameWorld, this.packet)) {
            gameWorld.autoPathWalk = null;
            gameWorld.autoPathPortal = null;
            gameWorld.setLoadingState(GameWorld.NOLOADING);
            gameWorld.alertManager.addMsg("前方无法通行，请重新选择路线。");
        }
    }

    static boolean beforeWaypoint(GUser gUser) {
        GameWorld gameWorld;
        AutoPathWalk autoPathWalk;
        if (!gUser.isMainHero || gUser.controlType != 1 || gUser.leftStep != 0 || gUser.DestPos.isEmpty() || gUser.actionType == 2 || gUser.actionType == 4 || gUser.actionType == 5 || (autoPathWalk = (gameWorld = gUser.scene.gameWorld).autoPathWalk) == null || !autoPathWalk.owns(gameWorld)) {
            return false;
        }
        int[] iArr = (int[]) gUser.DestPos.firstElement();
        short s = gUser.mapX;
        short s2 = gUser.mapY;
        int worldX2SceneX = GMap.worldX2SceneX(iArr[0]);
        int worldY2SceneY = GMap.worldY2SceneY(iArr[1]);
        if (!clear(gUser.scene, s, s2, worldX2SceneX, worldY2SceneY)) {
            autoPathWalk.replan(gameWorld);
            return true;
        }
        if (s == worldX2SceneX && s2 == worldY2SceneY) {
            return false;
        }
        int i = worldX2SceneX - s;
        int i2 = worldY2SceneY - s2;
        if (autoPathWalk.previous) {
            int i3 = s - autoPathWalk.lastX;
            int i4 = s2 - autoPathWalk.lastY;
            if (i3 * i2 != i4 * i || (i3 * i) + (i4 * i2) <= 0) {
                if (!gameWorld.sendSpriteMoveMessage(gUser)) {
                    autoPathWalk.replan(gameWorld);
                    return true;
                }
                gUser.nowMoveTick = (short) 0;
            }
        }
        autoPathWalk.previous = true;
        autoPathWalk.lastX = s;
        autoPathWalk.lastY = s2;
        return false;
    }

    static boolean clear(GScene gScene, int i, int i2, int i3, int i4) {
        if (i < 0 || i3 < 0 || i2 < 0 || i4 < 0 || i >= gScene.map_w || i3 >= gScene.map_w || i2 >= gScene.map_h || i4 >= gScene.map_h) {
            return false;
        }
        int i5 = i / 2;
        int i6 = (i3 / 2) - i5;
        int abs = Math.abs(i6);
        int i7 = i4 - i2;
        int abs2 = Math.abs(i7);
        int signum = Integer.signum(i6);
        int signum2 = Integer.signum(i7);
        if (blocked(gScene, i5, i2)) {
            return false;
        }
        int i8 = 0;
        int i9 = 0;
        do {
            if (i8 < abs || i9 < abs2) {
                int i10 = (((i8 * 2) + 1) * abs2) - (((i9 * 2) + 1) * abs);
                if (i10 == 0 && (blocked(gScene, i5 + signum, i2) || blocked(gScene, i5, i2 + signum2))) {
                    return false;
                }
                if (i10 <= 0) {
                    i5 += signum;
                    i8++;
                }
                if (i10 >= 0) {
                    i2 += signum2;
                    i9++;
                }
            } else {
                return true;
            }
        } while (!blocked(gScene, i5, i2));
        return false;
    }

    private static boolean blocked(GScene gScene, int i, int i2) {
        int i3 = i * 2;
        int gridBlock = gScene.getGridBlock(gScene.sceneX2GridX(i3), gScene.sceneY2GridY(i2));
        if (gridBlock != 0) {
            if (gridBlock > GUtil.HITMASK.length || gridBlock == 13) {
                return true;
            }
            if ((GUtil.BYTEMASK[gScene.getGridRemainderX(i3) >> 1] & GUtil.HITMASK[gridBlock - 1][gScene.getGridRemainderY(i2)]) != 0) {
                return true;
            }
        }
        return false;
    }
}
