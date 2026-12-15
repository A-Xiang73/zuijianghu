package com.t4game;

import android.os.SystemClock;
import android.util.Log;
import com.igexin.sdk.PushConfig;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.util.ArrayDeque;

/* loaded from: classes.dex */
public final class HangupAnchor {
    private GBaseSprite approachedTarget;
    private short blockedX;
    private short blockedY;
    private GBaseSprite excludedTarget;
    private long excludedUntil;
    private int excludedX;
    private int excludedY;
    private boolean homeBlocked;
    private long homeProgressAt;
    private GBaseSprite lockedTarget;
    private final TcpNetwork network;
    private final Object output;
    private long progressAt;
    private short progressX;
    private short progressY;
    private long reportAt;
    private short reportedX;
    private short reportedY;
    private long retryAt;
    private boolean returning;
    private final int round;
    private final GScene scene;
    private final short sceneId;
    private final GUser user;

    /* renamed from: x */
    private final short f1569x;

    /* renamed from: y */
    private final short f1570y;

    public HangupAnchor(GameWorld gameWorld) {
        this.round = gameWorld.autoCombatController.getGeneration();
        this.network = gameWorld.network;
        this.output = gameWorld.network == null ? null : gameWorld.network.ownedOutput;
        this.user = gameWorld.user;
        this.scene = gameWorld.scene;
        this.sceneId = gameWorld.sceneId;
        this.f1569x = this.user.mapX;
        this.f1570y = this.user.mapY;
        this.user.GuaJiX = this.f1569x;
        this.user.GuaJiY = this.f1570y;
    }

    public static boolean acceptLeadReply(GameWorld gameWorld) {
        byte b;
        boolean z;
        int i;
        AutoCombatController context = context(gameWorld);
        if (context == null || context.v54NavRequests.isEmpty()) {
            return true;
        }
        int[] iArr = (int[]) context.v54NavRequests.removeFirst();
        AutoPathPortal.reply(gameWorld, iArr);
        if (iArr[1] == 0) {
            return true;
        }
        IoBuffer ioBuffer = gameWorld.readBuffer;
        int index = ioBuffer.getIndex();
        byte b2 = ioBuffer.getByte();
        if (b2 == 0) {
            b = ioBuffer.getByte();
        } else {
            b = -1;
        }
        if (iArr[0] == context.v54NavActive && context.v54NavActive != 0) {
            z = true;
        } else {
            z = false;
        }
        if (b2 == 0 && b == 1) {
            i = iArr[0];
        } else {
            i = 0;
        }
        context.v54NavAck = i;
        if (z) {
            if (b2 != 0) {
                context.v54NavPath = 0;
                context.v54NavActive = 0;
            }
            ioBuffer.skipByte(index - ioBuffer.getIndex());
            return true;
        }
        if (b2 == 0) {
            if (b == 2) {
                ioBuffer.getLong();
            }
        } else if (b2 > -1 || b2 < -10) {
            ioBuffer.getString();
        }
        trace(gameWorld, "stale-navigation-reply-rejected");
        return false;
    }

    public static boolean allowsTarget(GameWorld gameWorld, GBaseSprite gBaseSprite) {
        boolean z;
        if (gBaseSprite == null || gBaseSprite.type != 2 || gameWorld == null || gameWorld.user == null) {
            return true;
        }
        if (gameWorld.user.autoAttackGuaJi != 1 && current(gameWorld) == null) {
            return true;
        }
        HangupAnchor current = current(gameWorld);
        if (current != null && gameWorld.autoCombatController.getState() == 2 && gameWorld.autoCombatController.getTargetId() == gBaseSprite.intId) {
            if (current.lockedTarget == gBaseSprite) {
                z = true;
            } else {
                z = false;
            }
            return z && searchable(gameWorld, gBaseSprite);
        }
        return searchable(gameWorld, gBaseSprite);
    }

    public static void applyNavigationPath(GameWorld gameWorld) {
        int i;
        boolean z;
        IoBuffer ioBuffer = gameWorld.readBuffer;
        int i2 = ioBuffer.getInt();
        short s = ioBuffer.getShort();
        if (s > (ioBuffer.messageEnd() - ioBuffer.getIndex()) / 8) {
            throw new IllegalArgumentException("invalid navigation point count");
        }
        int max = Math.max(0, (int) s) * 2;
        int[] iArr = new int[max];
        boolean z2 = true;
        for (int i3 = 0; i3 < max; i3++) {
            iArr[i3] = ioBuffer.getInt();
            if (iArr[i3] >= 0 && iArr[i3] <= 4095) {
                z = true;
            } else {
                z = false;
            }
            z2 &= z;
        }
        AutoCombatController context = context(gameWorld);
        if (context == null) {
            i = 0;
        } else if (context.v54NavAck != 0) {
            i = context.v54NavAck;
        } else {
            i = context.v54NavActive;
        }
        if (context != null) {
            context.v54NavAck = 0;
        }
        if (context != null && i != 0 && i == context.v54NavActive && i2 == gameWorld.sceneId && gameWorld.user.attr_baseHP > 0 && z2) {
            gameWorld.setLoadingState(GameWorld.NOLOADING);
            if (s <= 0) {
                if (s == 0) {
                    AutoPathPortal.arrived(gameWorld, 1);
                }
                gameWorld.user.resetWalk();
                context.v54NavPath = 0;
                return;
            }
            gameWorld.setServerControl(true);
            context.v54NavPath = i;
            for (int i4 = 0; i4 < max; i4 += 2) {
                gameWorld.user.addDestPos(iArr[i4], iArr[i4 + 1]);
            }
            gameWorld.user.setBubble("导航中");
            gameWorld.user.setSuspend(false);
            gameWorld.user.nowMoveTick = (short) 0;
            trace(gameWorld, "navigation-path-accepted");
            return;
        }
        trace(gameWorld, "stale-navigation-path-rejected");
    }

    public static void beforeServerControl(GameWorld gameWorld, boolean z) {
        if (z && gameWorld != null && gameWorld.user != null) {
            gameWorld.v6CancelAutoCombat();
            gameWorld.user.autoAttackGuaJi = (byte) 0;
            gameWorld.user.guajiChoice = null;
            trace(gameWorld, "navigation-takeover");
        }
    }

    public static void beginExplicit(GUser gUser, boolean z) {
        if (z && gUser != null && gUser.scene != null && gUser.attr_baseHP > 0) {
            GameWorld gameWorld = gUser.scene.gameWorld;
            if (context(gameWorld) != null && gameWorld.user == gUser) {
                invalidateNavigation(gUser);
                gameWorld.v6CancelAutoCombat();
                if (gUser.controlType == 1 || gUser.controlType == 3 || gUser.controlType == 5) {
                    gUser.resetWalk();
                    gUser.controlType = (byte) 0;
                }
                gUser.guajiChoice = null;
                gUser.GuaJiX = gUser.mapX;
                gUser.GuaJiY = gUser.mapY;
                trace(gameWorld, "explicit-begin");
            }
        }
    }

    public static boolean canRequestLead(GameWorld gameWorld, byte b) {
        if (b != 1 && b != 6 && b != 9) {
            return gameWorld.testCanChangeMap();
        }
        if (gameWorld.user != null) {
            if (gameWorld.user.spriteState != 1 && gameWorld.user.actionType != 2) {
                return true;
            }
            return false;
        }
        return true;
    }

    public static boolean canStart(GameWorld gameWorld, int i, boolean z) {
        GBaseSprite spriteFromHash;
        boolean z2;
        if (gameWorld == null || gameWorld.scene == null || gameWorld.user == null || (spriteFromHash = gameWorld.scene.getSpriteFromHash(i, (byte) 2)) == null) {
            return false;
        }
        HangupAnchor current = current(gameWorld);
        if (current != null && gameWorld.autoCombatController.getState() == 2 && gameWorld.autoCombatController.getTargetId() == i) {
            if (current.lockedTarget != spriteFromHash) {
                z2 = false;
            } else {
                z2 = true;
            }
            return z2 && searchable(gameWorld, spriteFromHash);
        }
        if (z) {
            return within(gameWorld.user.mapX, gameWorld.user.mapY, AutoAttackApproach.targetX(spriteFromHash), AutoAttackApproach.targetY(spriteFromHash), MessageCommands.ROLE_QUEST_LIST_MESSAGE);
        }
        return searchable(gameWorld, spriteFromHash);
    }

    public static void cancelled(GameWorld gameWorld) {
        if (gameWorld != null && gameWorld.user != null) {
            gameWorld.user.autoAttackGuaJi = (byte) 0;
            gameWorld.user.guajiChoice = null;
            if (gameWorld.user.attr_baseHP <= 0) {
                invalidateNavigation(gameWorld.user);
            }
            trace(gameWorld, "cancel");
        }
    }

    public static void clear(GameWorld gameWorld) {
        boolean z;
        if (gameWorld != null && gameWorld.autoCombatController != null) {
            HangupAnchor hangupAnchor = gameWorld.autoCombatController.v13Anchor;
            if (hangupAnchor != null && hangupAnchor.owns(gameWorld)) {
                z = true;
            } else {
                z = false;
            }
            trace(gameWorld, "anchor-clear");
            gameWorld.autoCombatController.v13Anchor = null;
            if (z && hangupAnchor.returning) {
                GUser gUser = hangupAnchor.user;
                if (gUser.controlType == 5) {
                    if (gUser.actionType == 0 || gUser.actionType == 1) {
                        gUser.resetWalk();
                        gUser.controlType = (byte) 0;
                        gameWorld.sendSpriteMoveMessage(gUser);
                    }
                }
            }
        }
    }

    public static void clearForSceneEntry(GameWorld gameWorld) {
        int i;
        AutoCombatController context = context(gameWorld);
        if (context == null) {
            i = 0;
        } else {
            i = context.v54NavActive;
        }
        gameWorld.user.clearGuaJi();
        if (context != null && gameWorld.user.attr_baseHP > 0) {
            context.v54NavActive = i;
        }
    }

    private static AutoCombatController context(GameWorld gameWorld) {
        if (gameWorld != null && gameWorld.user != null && gameWorld.autoCombatController != null) {
            AutoCombatController autoCombatController = gameWorld.autoCombatController;
            if (autoCombatController.v54NavNetwork != gameWorld.network || autoCombatController.v54NavUser != gameWorld.user) {
                autoCombatController.v54NavNetwork = gameWorld.network;
                autoCombatController.v54NavUser = gameWorld.user;
                autoCombatController.v54NavRequests = new ArrayDeque();
                autoCombatController.v54NavPath = 0;
                autoCombatController.v54NavAck = 0;
                autoCombatController.v54NavActive = 0;
            }
            if (autoCombatController.v54NavRequests == null) {
                autoCombatController.v54NavRequests = new ArrayDeque();
            }
            return autoCombatController;
        }
        return null;
    }

    private static HangupAnchor current(GameWorld gameWorld) {
        if (gameWorld == null || gameWorld.autoCombatController == null) {
            return null;
        }
        AutoCombatController autoCombatController = gameWorld.autoCombatController;
        HangupAnchor hangupAnchor = autoCombatController.v13Anchor;
        byte state = autoCombatController.getState();
        if (hangupAnchor != null && hangupAnchor.owns(gameWorld) && ((state == 2 || state == 3) && !autoCombatController.isPlayerCustom())) {
            return hangupAnchor;
        }
        return null;
    }

    public static void invalidateNavigation(GUser gUser) {
        GameWorld gameWorld;
        AutoCombatController context;
        if (gUser != null && gUser.scene != null && (context = context((gameWorld = gUser.scene.gameWorld))) != null && gameWorld.user == gUser) {
            context.v54NavPath = 0;
            context.v54NavActive = 0;
            trace(gameWorld, "navigation-invalidated");
        }
    }

    public static void lockTarget(GameWorld gameWorld) {
        HangupAnchor current = current(gameWorld);
        if (current != null) {
            current.lockedTarget = gameWorld.scene.getSpriteFromHash(gameWorld.autoCombatController.getTargetId(), (byte) 2);
            trace(gameWorld, "target-lock");
        }
    }

    private boolean owns(GameWorld gameWorld) {
        if (gameWorld.autoCombatController != null && gameWorld.autoCombatController.v13Anchor == this && gameWorld.user == this.user && gameWorld.scene == this.scene && gameWorld.sceneId == this.sceneId && this.user.scene == this.scene && gameWorld.network == this.network && (this.network == null || this.network.ownedOutput == this.output)) {
            return true;
        }
        return false;
    }

    public static void pollReturn(GameWorld gameWorld) {
        String str;
        HangupAnchor current = current(gameWorld);
        if (current != null && current.returning) {
            GUser gUser = current.user;
            if (gUser.controlType == 5 && (gUser.FP_speed2 <= 0 || gUser.isSuspend() || gUser.isXianZhi(0))) {
                current.homeProgressAt = SystemClock.uptimeMillis();
                return;
            }
            if (gUser.controlType == 5 && gUser.actionType == 1 && gUser.mapX == current.reportedX && gUser.mapY == current.reportedY && SystemClock.uptimeMillis() - current.homeProgressAt >= 5000) {
                gUser.resetWalk();
                gUser.controlType = (byte) 0;
                current.returning = false;
                current.homeBlocked = true;
                current.blockedX = gUser.mapX;
                current.blockedY = gUser.mapY;
                if (!gameWorld.sendSpriteMoveMessage(gUser)) {
                    gUser.clearGuaJi();
                }
                trace(gameWorld, "return-no-progress");
                return;
            }
            if ((gUser.controlType == 5 || gUser.controlType == 0) && gUser.actionType == 0 && gUser.leftStep == 0) {
                if (gUser.controlType == 5) {
                    gUser.controlType = (byte) 0;
                }
                current.returning = false;
                if (gUser.mapX == current.f1569x && gUser.mapY == current.f1570y) {
                    str = "return-arrived";
                } else {
                    str = "return-interrupted";
                }
                trace(gameWorld, str);
                if (!gameWorld.sendSpriteMoveMessage(gUser)) {
                    gUser.clearGuaJi();
                    return;
                }
                return;
            }
            if (gUser.controlType == 5 && gUser.actionType == 1) {
                if ((gUser.mapX != current.reportedX || gUser.mapY != current.reportedY) && SystemClock.uptimeMillis() >= current.reportAt) {
                    current.homeProgressAt = SystemClock.uptimeMillis();
                    current.reportAt = current.homeProgressAt + 500;
                    current.reportedX = gUser.mapX;
                    current.reportedY = gUser.mapY;
                    if (!gameWorld.sendSpriteMoveMessage(gUser)) {
                        gUser.clearGuaJi();
                    }
                }
            }
        }
    }

    public static boolean readyToSearch(GameWorld gameWorld) {
        pollReturn(gameWorld);
        return !CastRoundProtocol.waiting(gameWorld);
    }

    public static int findNext(GameWorld gameWorld) {
        if (!readyToSearch(gameWorld) || gameWorld.user == null || gameWorld.scene == null) {
            return 0;
        }
        GUser gUser = gameWorld.user;
        HangupAnchor current = current(gameWorld);
        boolean z = current != null && current.returning && gUser.controlType == 5;
        if ((!z && (gUser.actionType != 0 || gUser.controlType == 1 || gUser.controlType == 5)) || ((z && gUser.actionType != 0 && gUser.actionType != 1) || gameWorld.quickLeadIndex != -1)) {
            return 0;
        }
        GSprite guaJiAttackSprite = gameWorld.scene.getGuaJiAttackSprite();
        if (guaJiAttackSprite != null) {
            if (z) {
                gUser.resetWalk();
                gUser.controlType = (byte) 0;
                current.returning = false;
                if (!gameWorld.sendSpriteMoveMessage(gUser)) {
                    gUser.clearGuaJi();
                    return 0;
                }
            }
            AutoAttackApproach.cancel(gameWorld);
            if (current != null) {
                current.lockedTarget = null;
                current.homeBlocked = false;
            }
            if (gUser.autoAttackGuaJi == 1) {
                gUser.guajiChoice = guaJiAttackSprite;
                gUser.skillPos = (byte) -1;
            }
            return guaJiAttackSprite.intId;
        }
        returnHome(gameWorld);
        return 0;
    }

    static boolean approachProgress(GameWorld gameWorld, GBaseSprite gBaseSprite) {
        HangupAnchor current = current(gameWorld);
        if (current == null) {
            return true;
        }
        GUser gUser = gameWorld.user;
        if (gUser.FP_speed2 <= 0 || gUser.isSuspend() || gUser.isXianZhi(0)) {
            current.progressAt = SystemClock.uptimeMillis();
            return true;
        }
        long uptimeMillis = SystemClock.uptimeMillis();
        if (current.approachedTarget != gBaseSprite || current.progressX != gUser.mapX || current.progressY != gUser.mapY) {
            current.approachedTarget = gBaseSprite;
            current.progressX = gUser.mapX;
            current.progressY = gUser.mapY;
            current.progressAt = uptimeMillis;
        } else if (uptimeMillis - current.progressAt >= 5000) {
            current.excludedTarget = gBaseSprite;
            current.excludedUntil = uptimeMillis + 5000;
            current.excludedX = AutoAttackApproach.targetX(gBaseSprite);
            current.excludedY = AutoAttackApproach.targetY(gBaseSprite);
            current.approachedTarget = null;
            AutoAttackApproach.cancel(gameWorld);
            trace(gameWorld, "approach-no-progress");
            return false;
        }
        return true;
    }

    public static void returnHome(GameWorld gameWorld) {
        HangupAnchor current = current(gameWorld);
        if (current != null && !CastRoundProtocol.waiting(gameWorld)) {
            GUser gUser = current.user;
            if ((!current.homeBlocked || current.blockedX != gUser.mapX || current.blockedY != gUser.mapY) && gUser.attr_baseHP > 0 && !gUser.isSuspend() && gUser.actionType == 0 && gUser.controlType != 5 && gameWorld.quickLeadIndex == -1 && gUser.FP_speed2 > 0 && !gUser.isXianZhi(0)) {
                if (gUser.mapX == current.f1569x && gUser.mapY == current.f1570y) {
                    current.returning = false;
                    return;
                }
                long uptimeMillis = SystemClock.uptimeMillis();
                if (uptimeMillis >= current.retryAt) {
                    current.retryAt = 1000 + uptimeMillis;
                    if (!gUser.testCanMovep2p(current.f1569x, current.f1570y)) {
                        current.homeBlocked = true;
                        current.blockedX = gUser.mapX;
                        current.blockedY = gUser.mapY;
                        trace(gameWorld, "return-blocked");
                        return;
                    }
                    gUser.guajiChoice = null;
                    sceneSelectSelf(gameWorld, gUser);
                    gUser.setMoveDestPos(current.f1569x, current.f1570y, (byte) 3);
                    if (gUser.leftStep <= 0) {
                        if (gUser.actionType == 1) {
                            gUser.resetWalk();
                            gUser.setPos(gUser.mapX, gUser.mapY, true);
                            gUser.controlType = (byte) 5;
                            current.returning = true;
                            pollReturn(gameWorld);
                            return;
                        }
                        return;
                    }
                    if (gUser.actionType == 1) {
                        gUser.controlType = (byte) 5;
                        current.returning = true;
                        current.homeProgressAt = uptimeMillis;
                        trace(gameWorld, "return-start");
                        current.reportAt = uptimeMillis + 500;
                        current.reportedX = gUser.mapX;
                        current.reportedY = gUser.mapY;
                        if (!gameWorld.sendSpriteMoveMessage(gUser)) {
                            gUser.clearGuaJi();
                        }
                    }
                }
            }
        }
    }

    private static void sceneSelectSelf(GameWorld gameWorld, GUser gUser) {
        gameWorld.scene.choicedSpriteId = gUser.intId;
        gameWorld.scene.choicedSpriteType = (byte) 3;
    }

    public static int searchRange(GameWorld gameWorld) {
        if (gameWorld == null) {
            return 0;
        }
        return MessageCommands.ROLE_QUEST_LIST_MESSAGE;
    }

    public static int searchX(GameWorld gameWorld) {
        HangupAnchor current = current(gameWorld);
        if (current == null) {
            return gameWorld.user.mapX;
        }
        return current.f1569x;
    }

    public static int searchY(GameWorld gameWorld) {
        HangupAnchor current = current(gameWorld);
        if (current == null) {
            return gameWorld.user.mapY;
        }
        return current.f1570y;
    }

    public static boolean searchable(GameWorld gameWorld, GBaseSprite gBaseSprite) {
        if (!NavigationArrival.allows(gameWorld, gBaseSprite) || gameWorld == null || gameWorld.user == null || gBaseSprite == null) {
            return false;
        }
        int targetX = AutoAttackApproach.targetX(gBaseSprite);
        int targetY = AutoAttackApproach.targetY(gBaseSprite);
        HangupAnchor current = current(gameWorld);
        if (current != null && current.excludedTarget == gBaseSprite && SystemClock.uptimeMillis() < current.excludedUntil && targetX == current.excludedX && targetY == current.excludedY) {
            return false;
        }
        int searchRange = searchRange(gameWorld);
        if (targetX < 0 || targetY < 0 || targetX > 4095 || targetY > 4095 || !within(searchX(gameWorld), searchY(gameWorld), targetX, targetY, searchRange)) {
            return false;
        }
        return true;
    }

    public static void selectInitial(GameWorld gameWorld) {
        if (gameWorld != null && gameWorld.scene != null && gameWorld.user != null && current(gameWorld) == null) {
            if (gameWorld.autoCombatController == null || !gameWorld.autoCombatController.isPlayerCustom()) {
                gameWorld.user.guajiChoice = gameWorld.scene.getGuaJiAttackSprite();
                if (gameWorld.user.guajiChoice == null) {
                    gameWorld.scene.choicedSpriteId = -1;
                    gameWorld.scene.choicedSpriteType = (byte) 2;
                }
            }
        }
    }

    public static boolean sendLead(GameWorld gameWorld, byte[] bArr) {
        int i;
        int i2;
        int i3;
        String str;
        AutoCombatController context = context(gameWorld);
        if (context == null) {
            return gameWorld.network.SendData(8, bArr);
        }
        if (context.v54NavRequests.size() >= 16) {
            gameWorld.setLoadingState(GameWorld.NOLOADING);
            trace(gameWorld, "navigation-rejected-pending-limit");
            return false;
        }
        if (bArr.length == 0) {
            i = -1;
        } else {
            i = bArr[0] & 255;
        }
        if (i != 1 && i != 6 && i != 9) {
            i2 = 0;
        } else {
            if (!gameWorld.sendSpriteMoveMessage(gameWorld.user)) {
                return false;
            }
            i2 = 1;
        }
        if (i2 != 0) {
            gameWorld.v6CancelAutoCombat();
            gameWorld.user.resetWalk();
            gameWorld.user.controlType = (byte) 0;
            i3 = context.getGeneration();
            context.v54NavActive = i3;
            context.v54NavPath = 0;
        } else {
            if (context.v54NavActive != 0) {
                invalidateNavigation(gameWorld.user);
                if (gameWorld.user.controlType == 1) {
                    gameWorld.user.resetWalk();
                    gameWorld.user.controlType = (byte) 0;
                }
            }
            i3 = 0;
        }
        boolean send = NavigationArrival.send(gameWorld.network, 8, bArr, gameWorld);
        if (send) {
            ArrayDeque arrayDeque = context.v54NavRequests;
            int[] iArr = {i3, i2};
            AutoPathPortal.sent(gameWorld, iArr, bArr);
            AutoPathWalk.sent(gameWorld, iArr, bArr);
            NavigationArrival.sent(gameWorld, iArr, bArr);
            arrayDeque.addLast(iArr);
        } else if (i2 != 0) {
            context.v54NavActive = 0;
        }
        if (send) {
            str = "lead-request";
        } else {
            str = "lead-send-failed";
        }
        trace(gameWorld, str);
        return send;
    }

    public static boolean sendNavigationCompletion(GameWorld gameWorld, byte[] bArr) {
        AutoCombatController context = context(gameWorld);
        if (context != null && context.v54NavActive != 0 && context.v54NavPath == context.v54NavActive && gameWorld.user.controlType == 1) {
            context.v54NavPath = 0;
            trace(gameWorld, "navigation-path-complete");
            boolean SendData = gameWorld.network.SendData(MessageCommands.ROLE_MOVE_LIST, bArr);
            if (SendData) {
                AutoPathPortal.arrived(gameWorld, 1);
            }
            return SendData;
        }
        trace(gameWorld, "stale-navigation-completion-rejected");
        return false;
    }

    private static void trace(GameWorld gameWorld, String str) {
        int i;
        String str2;
        if (Log.isLoggable("ZjhAnchor", 3) && gameWorld != null && gameWorld.user != null && gameWorld.autoCombatController != null) {
            AutoCombatController autoCombatController = gameWorld.autoCombatController;
            long uptimeMillis = SystemClock.uptimeMillis();
            if (uptimeMillis - autoCombatController.v54TraceWindow >= 1000) {
                autoCombatController.v54TraceWindow = uptimeMillis;
                autoCombatController.v54TraceCount = 0;
            }
            int i2 = autoCombatController.v54TraceCount;
            autoCombatController.v54TraceCount = i2 + 1;
            if (i2 < 12) {
                HangupAnchor hangupAnchor = autoCombatController.v13Anchor;
                StringBuilder append = new StringBuilder().append("event=").append(str).append(" role=").append(gameWorld.user.intId).append(" connection=").append(System.identityHashCode(gameWorld.network)).append(" scene=").append((int) gameWorld.sceneId).append(" generation=").append(autoCombatController.getGeneration()).append(" round=");
                if (hangupAnchor == null) {
                    i = -1;
                } else {
                    i = hangupAnchor.round;
                }
                StringBuilder append2 = append.append(i).append(" anchor=");
                if (hangupAnchor != null) {
                    str2 = ((int) hangupAnchor.f1569x) + "," + ((int) hangupAnchor.f1570y);
                } else {
                    str2 = PushConfig.sdk_conf_debug_level;
                }
                Log.d("ZjhAnchor", append2.append(str2).append(" position=").append((int) gameWorld.user.mapX).append(",").append((int) gameWorld.user.mapY).append(" target=").append(autoCombatController.getTargetId()).append(" incarnation=").append(hangupAnchor != null ? System.identityHashCode(hangupAnchor.lockedTarget) : 0).append(" navigation=").append(autoCombatController.v54NavActive).toString());
            }
        }
    }

    private static boolean within(int i, int i2, int i3, int i4, int i5) {
        long j = i3 - i;
        long j2 = i4 - i2;
        if (i5 > 0) {
            long j3 = i5;
            if ((j * j) + (j2 * j2) <= j3 * j3) {
                return true;
            }
            return false;
        }
        return false;
    }
}
