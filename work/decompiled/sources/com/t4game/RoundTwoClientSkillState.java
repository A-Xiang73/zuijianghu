package com.t4game;

import javax.microedition.lcdui.Alert;

/* loaded from: classes.dex */
public final class RoundTwoClientSkillState {
    private int following;
    private long nextAttempt;
    private final GUser owner;
    private final GScene scene;
    private final short sceneId;
    private long sequence;
    private final int[] sources = new int[128];
    private final int[] statusIds = new int[128];
    private final long[] sourceUntil = new long[128];
    private final long[] statusUntil = new long[128];
    private final long[] order = new long[128];

    public static boolean friendly(int i) {
        return i == 1401;
    }

    private RoundTwoClientSkillState(GameWorld gameWorld) {
        this.owner = gameWorld.user;
        this.scene = gameWorld.scene;
        this.sceneId = gameWorld.sceneId;
    }

    private static RoundTwoClientSkillState state(GameWorld gameWorld, boolean z) {
        RoundTwoClientSkillState roundTwoClientSkillState = null;
        if (gameWorld == null || gameWorld.user == null || gameWorld.scene == null) {
            return null;
        }
        RoundTwoClientSkillState roundTwoClientSkillState2 = gameWorld.roundTwoSkillState;
        if (roundTwoClientSkillState2 != null && (roundTwoClientSkillState2.owner != gameWorld.user || roundTwoClientSkillState2.scene != gameWorld.scene || roundTwoClientSkillState2.sceneId != gameWorld.sceneId)) {
            roundTwoClientSkillState2.clear(gameWorld);
            gameWorld.roundTwoSkillState = null;
        } else {
            roundTwoClientSkillState = roundTwoClientSkillState2;
        }
        if (roundTwoClientSkillState != null || !z) {
            return roundTwoClientSkillState;
        }
        RoundTwoClientSkillState roundTwoClientSkillState3 = new RoundTwoClientSkillState(gameWorld);
        gameWorld.roundTwoSkillState = roundTwoClientSkillState3;
        return roundTwoClientSkillState3;
    }

    public static void onResult(GameWorld gameWorld, int i, int i2, int i3, int i4) {
        onResultAt(gameWorld, i, i2, i3, i4, System.currentTimeMillis());
    }

    static void onResultAt(GameWorld gameWorld, int i, int i2, int i3, int i4, long j) {
        RoundTwoClientSkillState state;
        if (gameWorld == null || gameWorld.user == null || i2 != 1204 || i3 != gameWorld.user.intId || i <= 0 || i == i3 || i4 == 0 || (state = state(gameWorld, true)) == null) {
            return;
        }
        int i5 = 0;
        for (int i6 = 0; i6 < state.sources.length; i6++) {
            if (state.sources[i6] == i && state.sourceUntil[i6] > j) {
                return;
            }
            if (state.sourceUntil[i6] < state.sourceUntil[i5]) {
                i5 = i6;
            }
        }
        for (int i7 = 0; i7 < state.sources.length; i7++) {
            state.sourceUntil[i7] = 0;
        }
        state.sources[i5] = i;
        state.sourceUntil[i5] = j + Alert.DEFAULT_TIMEOUT;
        long[] jArr = state.order;
        long j2 = state.sequence + 1;
        state.sequence = j2;
        jArr[i5] = j2;
    }

    public static void onStatus(GameWorld gameWorld, int i, int i2, int i3, String str) {
        onStatusAt(gameWorld, i, i2, i3, str, System.currentTimeMillis());
    }

    static void onStatusAt(GameWorld gameWorld, int i, int i2, int i3, String str, long j) {
        if (gameWorld == null || gameWorld.user == null || i2 != gameWorld.user.intId) {
            return;
        }
        boolean z = (i == 0 || i == 3) && "冷嘲".equals(str);
        RoundTwoClientSkillState state = state(gameWorld, z);
        if (state == null) {
            return;
        }
        int i4 = 0;
        for (int i5 = 0; i5 < state.statusIds.length; i5++) {
            if (state.statusIds[i5] != i3 || state.statusUntil[i5] <= 0) {
                if (state.statusUntil[i5] < state.statusUntil[i4]) {
                    i4 = i5;
                }
            } else {
                if (i != 2) {
                    if (z) {
                        state.statusUntil[i5] = j + Alert.DEFAULT_TIMEOUT;
                        return;
                    }
                    return;
                }
                state.statusUntil[i5] = 0;
                return;
            }
        }
        if (z) {
            state.statusIds[i4] = i3;
            state.statusUntil[i4] = j + Alert.DEFAULT_TIMEOUT;
        }
    }

    private boolean active(long j) {
        if (this.owner.attr_baseHP <= 0 || this.owner.actionType == 2) {
            return false;
        }
        for (long j2 : this.statusUntil) {
            if (j2 > j) {
                return true;
            }
        }
        return false;
    }

    private int source(long j) {
        long j2 = 0;
        int i = 0;
        for (int i2 = 0; i2 < this.sources.length; i2++) {
            if (this.sourceUntil[i2] > j && this.order[i2] > j2) {
                GBaseSprite spriteFromHash = this.scene.getSpriteFromHash(this.sources[i2], (byte) 3);
                if ((spriteFromHash instanceof GSprite) && spriteFromHash.visible && spriteFromHash.canHit != 0 && spriteFromHash.actionType != 2 && ((GSprite) spriteFromHash).attr_baseHP > 0) {
                    i = this.sources[i2];
                    j2 = this.order[i2];
                }
            }
        }
        return i;
    }

    private void clear(GameWorld gameWorld) {
        if (this.following != 0) {
            AutoAttackApproach.cancel(gameWorld);
        }
        this.following = 0;
        this.nextAttempt = 0L;
        for (int i = 0; i < this.sources.length; i++) {
            this.sourceUntil[i] = 0;
            this.statusUntil[i] = 0;
        }
    }

    public static boolean blocksSkill(GameWorld gameWorld) {
        RoundTwoClientSkillState state = state(gameWorld, false);
        return state != null && state.active(System.currentTimeMillis());
    }

    public static boolean prepareNormal(GameWorld gameWorld) {
        return prepareNormalAt(gameWorld, System.currentTimeMillis());
    }

    static boolean prepareNormalAt(GameWorld gameWorld, long j) {
        RoundTwoClientSkillState state = state(gameWorld, false);
        if (state == null || !state.active(j)) {
            return true;
        }
        int source = state.source(j);
        if (source == 0) {
            return false;
        }
        gameWorld.scene.choicedSpriteId = source;
        gameWorld.scene.choicedSpriteType = (byte) 3;
        return true;
    }

    public static void tick(GameWorld gameWorld) {
        tickAt(gameWorld, System.currentTimeMillis());
    }

    static void tickAt(GameWorld gameWorld, long j) {
        RoundTwoClientSkillState state = state(gameWorld, false);
        if (state == null) {
            return;
        }
        if (!state.active(j)) {
            if (state.following != 0) {
                AutoAttackApproach.cancel(gameWorld);
            }
            state.following = 0;
            state.nextAttempt = 0L;
            return;
        }
        int source = state.source(j);
        if (source == 0) {
            if (state.following != 0) {
                AutoAttackApproach.cancel(gameWorld);
            }
            state.following = 0;
            return;
        }
        if (state.following != source) {
            if (gameWorld.autoCombatController != null) {
                gameWorld.autoCombatController.cancel();
            }
            gameWorld.clearSkillLead();
            AutoAttackApproach.cancel(gameWorld);
            state.following = source;
            state.nextAttempt = 0L;
        }
        gameWorld.scene.choicedSpriteId = source;
        gameWorld.scene.choicedSpriteType = (byte) 3;
        if (j >= state.nextAttempt) {
            state.nextAttempt = j + 100;
            gameWorld.useQuickNomarlAttack(false);
        }
    }

    public static int friendlyTarget(GameWorld gameWorld, int i, int i2) {
        if (gameWorld == null || gameWorld.user == null) {
            return 0;
        }
        if (i == 3 && i2 == gameWorld.user.intId) {
            return i2;
        }
        GBaseSprite spriteFromHash = gameWorld.scene == null ? null : gameWorld.scene.getSpriteFromHash(i2, (byte) i);
        return (i == 3 && (spriteFromHash instanceof GSprite) && spriteFromHash.visible && spriteFromHash.actionType != 2 && spriteFromHash.canHit == 0 && ((GSprite) spriteFromHash).attr_baseHP > 0) ? i2 : gameWorld.user.intId;
    }

    public static boolean friendlySelf(GameWorld gameWorld, int i) {
        return (!friendly(i) || gameWorld == null || gameWorld.scene == null || gameWorld.user == null || friendlyTarget(gameWorld, gameWorld.scene.choicedSpriteType, gameWorld.scene.choicedSpriteId) != gameWorld.user.intId) ? false : true;
    }
}
