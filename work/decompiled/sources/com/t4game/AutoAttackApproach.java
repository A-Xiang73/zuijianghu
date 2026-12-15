package com.t4game;

import android.os.SystemClock;
import android.util.Log;
import com.t4game.mmorpg.dreamgame.MessageCommands;

/* loaded from: classes.dex */
public final class AutoAttackApproach {
    private static final long MOVE_REPORT_MS = 200;
    private static final long MOVE_SETTLE_MS = 450;
    private static int traceCount;
    private static long traceWindow;

    private AutoAttackApproach() {
    }

    private static boolean automatic(GameWorld gameWorld) {
        if (gameWorld.v6IsAutoCombatActive() || gameWorld.v6IsAwaitingNormalResult() || gameWorld.user.autoAttackGuaJi == 1) {
            return true;
        }
        return false;
    }

    public static void cancel(GameWorld gameWorld) {
        boolean z;
        if (gameWorld != null && gameWorld.user != null) {
            GUser gUser = gameWorld.user;
            if (gUser.v6ApproachScene != null && gUser.controlType == 3) {
                z = true;
            } else {
                z = false;
            }
            clearPhase(gUser);
            gUser.v8AttackSyncScene = null;
            if (z && gUser.actionType != 4) {
                gUser.leftStep = 0;
                gUser.controlType = (byte) 0;
                gUser.setActType((byte) 0);
                gUser.setAction((byte) 0, gUser.dir);
            }
        }
    }

    private static void clearPhase(GUser gUser) {
        gUser.v9CorrectionPending = false;
        gUser.v6ApproachReadyAt = 0L;
        gUser.v6ApproachRetryAt = 0L;
        gUser.v6ApproachTargetId = 0;
        gUser.v6ApproachTargetType = (byte) 0;
        gUser.v6ApproachScene = null;
    }

    public static void diagnostic(GameWorld gameWorld, int i) {
        if (Log.isLoggable("ZjhRecovery", 3) && gameWorld != null && gameWorld.user != null) {
            long uptimeMillis = SystemClock.uptimeMillis();
            if (uptimeMillis - traceWindow >= 1000) {
                traceWindow = uptimeMillis;
                traceCount = 0;
            }
            int i2 = traceCount;
            traceCount = i2 + 1;
            if (i2 < 16) {
                Log.d("ZjhRecovery", "event=" + i + " uptime=" + uptimeMillis + " role=" + gameWorld.user.intId + " target=" + (gameWorld.scene != null ? gameWorld.scene.choicedSpriteId : 0) + " slot=" + ((int) gameWorld.user.skillPos) + " control=" + ((int) gameWorld.user.controlType));
            }
        }
    }

    public static void onCorrection(GameWorld gameWorld) {
        boolean z;
        int i;
        byte b;
        if (gameWorld != null && gameWorld.user != null) {
            GUser gUser = gameWorld.user;
            if (gUser.v6ApproachScene != gameWorld.scene && !automatic(gameWorld)) {
                z = false;
            } else {
                z = true;
            }
            if (gUser.v6ApproachScene == gameWorld.scene) {
                i = gUser.v6ApproachTargetId;
            } else {
                i = gameWorld.scene.choicedSpriteId;
            }
            if (gUser.v6ApproachScene == gameWorld.scene) {
                b = gUser.v6ApproachTargetType;
            } else {
                b = gameWorld.scene.choicedSpriteType;
            }
            clearPhase(gUser);
            gUser.v8AttackSyncScene = null;
            gUser.leftStep = 0;
            gUser.FP_destMapX = gUser.mapX << 4;
            gUser.FP_destMapY = gUser.mapY << 4;
            if (gUser.actionType == 1) {
                gUser.setActType((byte) 0);
                gUser.setAction((byte) 0, gUser.dir);
            }
            if (!z || gUser.attr_baseHP <= 0 || gUser.scene != gameWorld.scene || i <= 0) {
                return;
            }
            if (b == 2 || b == 3 || b == 8) {
                gUser.v6ApproachScene = gameWorld.scene;
                gUser.v6ApproachTargetId = i;
                gUser.v6ApproachTargetType = b;
                gUser.v9IntentSkillPos = gUser.skillPos;
                gUser.v9CorrectionPending = true;
                diagnostic(gameWorld, MessageCommands.SPRITE_MOVE_MESSAGE);
            }
        }
    }

    public static boolean prepare(GameWorld gameWorld, int i, byte b, boolean z) {
        GUser gUser;
        byte b2;
        boolean z2;
        boolean z3;
        if (gameWorld == null || gameWorld.user == null || gameWorld.scene == null) {
            return false;
        }
        GUser gUser2 = gameWorld.user;
        boolean automatic = automatic(gameWorld);
        if (automatic && CastRoundProtocol.waiting(gameWorld)) {
            return false;
        }
        if (automatic && (gameWorld.quickLeadIndex != -1 || gUser2.actionType == 4 || gUser2.actionType == 5)) {
            return false;
        }
        if (gUser2.attr_baseHP > 0 && i > 0) {
            int i2 = gameWorld.scene.choicedSpriteId;
            byte b3 = gameWorld.scene.choicedSpriteType;
            if (i2 <= 0) {
                gUser = gUser2;
            } else {
                if ((b3 == 2 || b3 == 3 || b3 == 8) && !(b3 == 3 && i2 == gUser2.intId)) {
                    GBaseSprite spriteFromHash = gameWorld.scene.getSpriteFromHash(i2, b3);
                    if ((spriteFromHash instanceof GSprite) && spriteFromHash.intId == i2 && spriteFromHash.type == b3) {
                        GSprite gSprite = (GSprite) spriteFromHash;
                        if (!HangupAnchor.allowsTarget(gameWorld, gSprite)) {
                            cancel(gameWorld);
                            return false;
                        }
                        int targetX = targetX(gSprite);
                        int targetY = targetY(gSprite);
                        if (gSprite.attr_baseHP > 0 && gSprite.visible && gSprite.visibleReady && gSprite.canHit == 1 && gSprite.actionType != 2 && targetX >= 0 && targetY >= 0 && targetX <= 4095 && targetY <= 4095) {
                            if (gUser2.v6ApproachScene != null && (gUser2.v6ApproachScene != gameWorld.scene || gUser2.v6ApproachTargetId != i2 || gUser2.v6ApproachTargetType != b3 || gUser2.controlType != 3)) {
                                clearPhase(gUser2);
                            }
                            long j = targetX - gUser2.mapX;
                            long j2 = targetY - gUser2.mapY;
                            long j3 = i;
                            if ((j * j) + (j2 * j2) > j3 * j3) {
                                if (!automatic && !z) {
                                    clearPhase(gUser2);
                                    return true;
                                }
                                if (z || !automatic || !HangupAnchor.approachProgress(gameWorld, gSprite)) {
                                    return false;
                                }
                                clearPhase(gUser2);
                                long approachPoint = approachPoint(gUser2, targetX, targetY, i);
                                if (approachPoint >= 0) {
                                    targetX = (int) (approachPoint >>> 32);
                                    targetY = (int) approachPoint;
                                }
                                if (gUser2.testCanMovep2p(targetX, targetY)) {
                                    if (gUser2.controlType == 3 && gUser2.leftStep > 0 && gUser2.FP_destMapX == (targetX << 4) && gUser2.FP_destMapY == (targetY << 4)) {
                                        b2 = 3;
                                    } else {
                                        b2 = 3;
                                        gUser2.setMoveDestPos(targetX, targetY, (byte) 3);
                                    }
                                    gUser2.v6ApproachScene = gameWorld.scene;
                                    gUser2.v6ApproachTargetId = i2;
                                    gUser2.v6ApproachTargetType = b3;
                                    gUser2.controlType = b2;
                                    gUser2.skillPos = b;
                                    gameWorld.comeOnAttack = true;
                                    return false;
                                }
                                if (gUser2.controlType == 3) {
                                    gUser2.leftStep = 0;
                                    gUser2.setActType((byte) 0);
                                    gUser2.setAction((byte) 0, gUser2.dir);
                                    gUser2.controlType = (byte) 0;
                                    clearPhase(gUser2);
                                    return false;
                                }
                                return false;
                            }
                            if (gUser2.v8AttackSyncScene == gameWorld.scene && gUser2.v8AttackSyncX == gUser2.mapX && gUser2.v8AttackSyncY == gUser2.mapY) {
                                z2 = false;
                            } else {
                                z2 = true;
                            }
                            if (gUser2.controlType == 3 || z2) {
                                long uptimeMillis = SystemClock.uptimeMillis();
                                if (z) {
                                    if (gUser2.controlType != 3 || (gUser2.v6ApproachReadyAt != 0 && uptimeMillis >= gUser2.v6ApproachReadyAt)) {
                                        return true;
                                    }
                                    return false;
                                }
                                if (gUser2.v6ApproachReadyAt != 0) {
                                    z3 = false;
                                } else {
                                    if (uptimeMillis < gUser2.v6ApproachRetryAt) {
                                        return false;
                                    }
                                    gUser2.leftStep = 0;
                                    gUser2.setActType((byte) 0);
                                    gUser2.setAction((byte) 0, gUser2.dir);
                                    if (!gameWorld.sendSpriteMoveMessage(gUser2)) {
                                        gUser2.v6ApproachRetryAt = uptimeMillis + MOVE_REPORT_MS;
                                        return false;
                                    }
                                    gUser2.controlType = (byte) 3;
                                    gUser2.skillPos = b;
                                    gUser2.v6ApproachScene = gameWorld.scene;
                                    gUser2.v6ApproachTargetId = i2;
                                    gUser2.v6ApproachTargetType = b3;
                                    gUser2.v6ApproachReadyAt = (b >= 0 ? MOVE_SETTLE_MS : 0L) + uptimeMillis;
                                    z3 = false;
                                    gUser2.nowMoveTick = (short) 0;
                                    if (b >= 0) {
                                        return false;
                                    }
                                }
                                if (uptimeMillis >= gUser2.v6ApproachReadyAt) {
                                    gUser2.v8AttackSyncScene = gameWorld.scene;
                                    gUser2.v8AttackSyncX = gUser2.mapX;
                                    gUser2.v8AttackSyncY = gUser2.mapY;
                                    clearPhase(gUser2);
                                    gUser2.controlType = (byte) 0;
                                } else {
                                    return z3;
                                }
                            }
                            return true;
                        }
                        if (automatic || gUser2.v6ApproachScene != null) {
                            cancel(gameWorld);
                            return false;
                        }
                        return false;
                    }
                    if (automatic || gUser2.v6ApproachScene != null) {
                        cancel(gameWorld);
                        return false;
                    }
                    return false;
                }
                gUser = gUser2;
            }
            if (automatic || gUser.v6ApproachScene != null) {
                cancel(gameWorld);
                return false;
            }
            return false;
        }
        if (automatic || gUser2.v6ApproachScene != null) {
            cancel(gameWorld);
            return false;
        }
        return false;
    }

    private static long approachPoint(GUser gUser, int i, int i2, int i3) {
        if (gUser.testCanMovep2p(i, i2)) {
            return (i << 32) | (i2 & 4294967295L);
        }
        long j = i;
        long j2 = j - gUser.mapX;
        long j3 = i2;
        long j4 = j3 - gUser.mapY;
        double sqrt = Math.sqrt((j2 * j2) + (j4 * j4));
        if (sqrt == 0.0d || i3 <= 0) {
            return -1L;
        }
        double min = Math.min(sqrt, Math.max(0, i3 - 1));
        double d = j2;
        Double.isNaN(d);
        int round = i - ((int) Math.round((d * min) / sqrt));
        double d2 = j4;
        Double.isNaN(d2);
        int round2 = i2 - ((int) Math.round((d2 * min) / sqrt));
        long j5 = round;
        long j6 = j5 - j;
        long j7 = round2;
        long j8 = j7 - j3;
        if (round >= 0 && round2 >= 0 && round <= 4095 && round2 <= 4095) {
            long j9 = (j6 * j6) + (j8 * j8);
            long j10 = i3;
            if (j9 <= j10 * j10 && gUser.testCanMovep2p(round, round2)) {
                return (j5 << 32) | (j7 & 4294967295L);
            }
        }
        return -1L;
    }

    public static boolean canReach(GameWorld gameWorld, GBaseSprite gBaseSprite) {
        return approachPoint(gameWorld.user, targetX(gBaseSprite), targetY(gBaseSprite), gameWorld.normalAttackHitDistance) >= 0;
    }

    public static boolean settling(GameWorld gameWorld) {
        if (gameWorld == null || gameWorld.user == null) {
            return false;
        }
        GUser gUser = gameWorld.user;
        if ((!gUser.v9CorrectionPending && (gUser.controlType != 3 || gUser.v6ApproachReadyAt == 0)) || gUser.v6ApproachScene != gameWorld.scene) {
            return false;
        }
        return true;
    }

    public static int targetX(GBaseSprite gBaseSprite) {
        if (gBaseSprite instanceof GNPC) {
            GNPC gnpc = (GNPC) gBaseSprite;
            if (gnpc.combatPositionValid) {
                return gnpc.combatPositionX;
            }
        }
        return gBaseSprite.mapX;
    }

    public static int targetY(GBaseSprite gBaseSprite) {
        if (gBaseSprite instanceof GNPC) {
            GNPC gnpc = (GNPC) gBaseSprite;
            if (gnpc.combatPositionValid) {
                return gnpc.combatPositionY;
            }
        }
        return gBaseSprite.mapY;
    }

    public static boolean tick(GUser gUser) {
        GameWorld gameWorld;
        boolean useQuickSkill;
        if (gUser == null || gUser.scene == null || !gUser.isMainHero || (gameWorld = gUser.scene.gameWorld) == null || gameWorld.user != gUser) {
            return false;
        }
        if (CastRoundProtocol.waiting(gameWorld)) {
            return gUser.controlType == 3 && gUser.v6ApproachScene == gameWorld.scene;
        }
        if (gUser.v9CorrectionPending) {
            if (gUser.controlType != 0 || gUser.v6ApproachScene != gameWorld.scene || gUser.attr_baseHP <= 0 || gameWorld.scene.choicedSpriteId != gUser.v6ApproachTargetId || gameWorld.scene.choicedSpriteType != gUser.v6ApproachTargetType) {
                clearPhase(gUser);
                return false;
            }
            if (gameWorld.quickLeadIndex != -1 || gUser.actionType == 4 || gUser.actionType == 5) {
                return false;
            }
            gUser.v9CorrectionPending = false;
            gUser.skillPos = gUser.v9IntentSkillPos;
            gUser.controlType = (byte) 3;
            diagnostic(gameWorld, 1);
        }
        if (!automatic(gameWorld) && gUser.v6ApproachScene == null) {
            return false;
        }
        if (gUser.controlType != 3) {
            if (gUser.v6ApproachScene != null) {
                clearPhase(gUser);
            }
            return false;
        }
        if (gUser.attr_baseHP <= 0 || gUser.scene != gameWorld.scene || (gUser.v6ApproachScene != null && gUser.v6ApproachScene != gameWorld.scene)) {
            cancel(gameWorld);
            return true;
        }
        if (gameWorld.quickLeadIndex != -1 || gUser.actionType == 4) {
            return true;
        }
        if (gUser.actionType == 1) {
            gUser.moveNPC();
            if (!gUser.moved || gUser.leftStep <= 0) {
                gUser.setActType((byte) 0);
                gUser.setAction((byte) 0, gUser.dir);
            }
            gUser.nowMoveTick = (short) (gUser.nowMoveTick + GameScreen.lastFrameTimeTaken);
            if (gUser.nowMoveTick >= MOVE_REPORT_MS) {
                gameWorld.sendSpriteMoveMessage(gUser);
                gUser.nowMoveTick = (short) 0;
            }
        }
        if (gUser.skillPos >= 0) {
            useQuickSkill = gameWorld.useQuickSkill(gUser.skillPos, false);
        } else {
            useQuickSkill = gameWorld.useQuickNomarlAttack(false);
        }
        if (!useQuickSkill && gUser.v6ApproachReadyAt != 0 && SystemClock.uptimeMillis() >= gUser.v6ApproachReadyAt) {
            clearPhase(gUser);
            gUser.controlType = (byte) 0;
            gUser.leftStep = 0;
        }
        gameWorld.v6SyncAutoCombatFlag();
        return true;
    }
}
