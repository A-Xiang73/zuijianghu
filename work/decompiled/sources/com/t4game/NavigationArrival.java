package com.t4game;

import android.os.SystemClock;
import java.nio.ByteBuffer;
import java.util.Arrays;

/* loaded from: classes.dex */
public final class NavigationArrival {
    private static NavigationArrival fighting;
    private static NavigationArrival pending;
    private HangupAnchor anchor;
    private boolean arrived;
    private final int generation;
    private int[] ids;
    private int kind;
    private final TcpNetwork network;
    private long nextCheck;
    private int objective;
    private final Object output;
    private final byte[] request;
    private GScene scene;
    private short sceneId;
    private final int selector;
    private boolean starting;
    private final int task;
    private final GUser user;
    private boolean visitingIssuer;
    private final GameWorld world;

    private NavigationArrival(GameWorld gameWorld, int i, int i2, int i3, byte[] bArr) {
        this.world = gameWorld;
        this.user = gameWorld.user;
        this.network = gameWorld.network;
        this.output = this.network.ownedOutput;
        this.generation = i;
        this.task = i2;
        this.selector = i3;
        this.request = bArr;
    }

    public static boolean send(TcpNetwork tcpNetwork, int i, byte[] bArr, GameWorld gameWorld) {
        int i2;
        AutoCombatController autoCombatController = gameWorld.autoCombatController;
        if (autoCombatController != null && autoCombatController.v54NavActive > 0 && bArr.length > 0 && ((((i2 = bArr[0] & 255) == 1 || i2 == 6) && bArr.length == 7) || (i2 == 9 && bArr.length == 9))) {
            return SmoothNavigationClient.sendTracked(tcpNetwork, i, ByteBuffer.allocate(bArr.length + 8).put(bArr).putInt(1312904753).putInt(autoCombatController.v54NavActive).array());
        }
        return SmoothNavigationClient.sendTracked(tcpNetwork, i, bArr);
    }

    public static void sent(GameWorld gameWorld, int[] iArr, byte[] bArr) {
        NavigationArrival navigationArrival = pending;
        pending = null;
        fighting = null;
        if (iArr[1] == 0) {
            return;
        }
        int i = bArr[0] & 255;
        if ((i == 1 || i == 6) && bArr.length == 7) {
            pending = new NavigationArrival(gameWorld, iArr[0], 0, ByteBuffer.wrap(bArr).getInt(3), bArr);
        } else if (i == 9 && bArr.length == 9) {
            ByteBuffer wrap = ByteBuffer.wrap(bArr);
            pending = new NavigationArrival(gameWorld, iArr[0], wrap.getInt(1), wrap.getInt(5), bArr);
            if (navigationArrival != null && navigationArrival.request == bArr && navigationArrival.owns(gameWorld)) {
                pending.visitingIssuer = navigationArrival.visitingIssuer;
            } else {
                pending.visitingIssuer = gameWorld.screen != null && gameWorld.screen.isFormQuickStarManager && gameWorld.roleQuestList != null && pending.quest() == null;
            }
        }
        if (pending != null) {
            if ((navigationArrival == null || navigationArrival.request != bArr) && gameWorld.screen != null) {
                gameWorld.screen.setState((short) 10, false);
            }
        }
    }

    public static void apply(GameWorld gameWorld) {
        IoBuffer ioBuffer = gameWorld.readBuffer;
        int index = ioBuffer.getIndex();
        int i = ioBuffer.getInt();
        short s = ioBuffer.getShort();
        AutoCombatController autoCombatController = gameWorld.autoCombatController;
        int i2 = autoCombatController == null ? 0 : autoCombatController.v54NavAck != 0 ? autoCombatController.v54NavAck : autoCombatController.v54NavActive;
        int messageEnd = ioBuffer.messageEnd();
        int max = index + 6 + (Math.max(0, (int) s) * 8);
        if (s >= 0 && max <= messageEnd - 8) {
            ioBuffer.skipByte(max - ioBuffer.getIndex());
            if (ioBuffer.getInt() == 1312904753 && ioBuffer.getInt() != i2) {
                ioBuffer.skipByte(messageEnd - ioBuffer.getIndex());
                return;
            }
        }
        ioBuffer.skipByte(index - ioBuffer.getIndex());
        SmoothNavigationClient.applyNavigationPath(gameWorld);
        NavigationArrival navigationArrival = pending;
        if (navigationArrival != null && navigationArrival.owns(gameWorld) && i2 == navigationArrival.generation && autoCombatController.v54NavActive == i2 && i == gameWorld.sceneId && s >= 0 && (s == 0 || autoCombatController.v54NavPath == i2)) {
            navigationArrival.ids = null;
            navigationArrival.arrived = false;
        }
        int messageEnd2 = ioBuffer.messageEnd() - ioBuffer.getIndex();
        if (messageEnd2 == 0) {
            return;
        }
        if (messageEnd2 < 21) {
            ioBuffer.skipByte(messageEnd2);
            return;
        }
        int i3 = ioBuffer.getInt();
        int i4 = ioBuffer.getInt();
        int i5 = ioBuffer.getInt();
        int i6 = ioBuffer.getInt();
        byte b = ioBuffer.getByte();
        short s2 = ioBuffer.getShort();
        int i7 = ioBuffer.getShort();
        int messageEnd3 = ioBuffer.messageEnd() - ioBuffer.getIndex();
        if (i3 != 1312904753 || b < 1 || b > 2 || i7 < 1 || i7 > 2048 || messageEnd3 != i7 * 4 || ((b == 1 && (i7 != 1 || s2 != -1)) || (b == 2 && (s2 < 0 || s2 > 126)))) {
            ioBuffer.skipByte(messageEnd3);
            return;
        }
        int[] iArr = new int[i7];
        boolean z = true;
        for (int i8 = 0; i8 < i7; i8++) {
            iArr[i8] = ioBuffer.getInt();
            z &= iArr[i8] > 0;
        }
        if (z && navigationArrival != null && navigationArrival.owns(gameWorld) && i2 != 0 && i4 == i2 && i2 == navigationArrival.generation && autoCombatController.v54NavActive == i2 && i == gameWorld.sceneId && s >= 0) {
            if ((s <= 0 || autoCombatController.v54NavPath == i2) && gameWorld.user.attr_baseHP > 0 && i5 == navigationArrival.task && i6 == navigationArrival.selector) {
                if (b == 2 && i5 <= 0) {
                    return;
                }
                navigationArrival.scene = gameWorld.scene;
                navigationArrival.sceneId = gameWorld.sceneId;
                navigationArrival.kind = b;
                navigationArrival.objective = s2;
                Arrays.sort(iArr);
                navigationArrival.ids = iArr;
                navigationArrival.arrived = s == 0;
                navigationArrival.nextCheck = 0L;
            }
        }
    }

    public static boolean completed(GameWorld gameWorld, byte[] bArr) {
        boolean sendNavigationCompletion = HangupAnchor.sendNavigationCompletion(gameWorld, bArr);
        NavigationArrival navigationArrival = pending;
        if (sendNavigationCompletion && navigationArrival != null && navigationArrival.owns(gameWorld) && navigationArrival.ids != null && gameWorld.autoCombatController.v54NavActive == navigationArrival.generation) {
            navigationArrival.arrived = true;
        }
        return sendNavigationCompletion;
    }

    private boolean owns(GameWorld gameWorld) {
        return this.world == gameWorld && this.user == gameWorld.user && this.network == gameWorld.network && this.network.ownedOutput == this.output;
    }

    private RoleQuest quest() {
        if (this.world.roleQuestList == null) {
            return null;
        }
        return (RoleQuest) this.world.roleQuestList.questList.get(String.valueOf(this.task));
    }

    private boolean sameScene(GameWorld gameWorld) {
        return this.scene == gameWorld.scene && this.sceneId == gameWorld.sceneId && this.user.scene == this.scene;
    }

    private boolean unfinished(RoleQuest roleQuest) {
        return roleQuest != null && roleQuest.state == 0 && roleQuest.finishedTotalNum != null && roleQuest.allreadyFinishNum != null && this.objective < roleQuest.finishedTotalNum.length && this.objective < roleQuest.allreadyFinishNum.length && roleQuest.allreadyFinishNum[this.objective] < roleQuest.finishedTotalNum[this.objective];
    }

    public static boolean allows(GameWorld gameWorld, GBaseSprite gBaseSprite) {
        NavigationArrival navigationArrival = fighting;
        if (navigationArrival == null || gBaseSprite == null) {
            return true;
        }
        AutoCombatController autoCombatController = gameWorld.autoCombatController;
        if (navigationArrival.owns(gameWorld) && navigationArrival.sameScene(gameWorld) && autoCombatController != null && (navigationArrival.starting || (navigationArrival.anchor != null && autoCombatController.v13Anchor == navigationArrival.anchor))) {
            return navigationArrival.unfinished(navigationArrival.quest()) && Arrays.binarySearch(navigationArrival.ids, gBaseSprite.intId) >= 0;
        }
        fighting = null;
        return true;
    }

    public static void tick(GameWorld gameWorld) {
        NavigationArrival navigationArrival = fighting;
        if (navigationArrival != null && !navigationArrival.owns(gameWorld)) {
            fighting = null;
            navigationArrival = null;
        }
        if (navigationArrival != null && navigationArrival.owns(gameWorld)) {
            AutoCombatController autoCombatController = gameWorld.autoCombatController;
            if (!navigationArrival.sameScene(gameWorld) || autoCombatController == null || navigationArrival.anchor == null || autoCombatController.v13Anchor != navigationArrival.anchor) {
                fighting = null;
            } else if (!navigationArrival.unfinished(navigationArrival.quest()) || gameWorld.user.attr_baseHP <= 0) {
                fighting = null;
                gameWorld.user.clearGuaJi();
            }
        }
        NavigationArrival navigationArrival2 = pending;
        if (navigationArrival2 == null) {
            return;
        }
        if (navigationArrival2.world != gameWorld) {
            pending = null;
            return;
        }
        AutoCombatController autoCombatController2 = gameWorld.autoCombatController;
        if (!navigationArrival2.owns(gameWorld) || autoCombatController2 == null || autoCombatController2.v54NavActive != navigationArrival2.generation || gameWorld.user.attr_baseHP <= 0) {
            pending = null;
            return;
        }
        if (navigationArrival2.ids == null || !navigationArrival2.arrived || !navigationArrival2.sameScene(gameWorld) || autoCombatController2.v54NavPath != 0 || gameWorld.user.controlType == 1 || gameWorld.user.leftStep != 0) {
            return;
        }
        if (gameWorld.user.DestPos != null && !gameWorld.user.DestPos.isEmpty()) {
            return;
        }
        RoleQuest quest = navigationArrival2.task == 0 ? null : navigationArrival2.quest();
        if (navigationArrival2.visitingIssuer) {
            if (quest != null || navigationArrival2.kind != 1 || navigationArrival2.ids.length != 1 || navigationArrival2.ids[0] != navigationArrival2.selector) {
                pending = null;
                return;
            }
        } else if (navigationArrival2.task != 0 && (quest == null || (navigationArrival2.kind == 2 && !navigationArrival2.unfinished(quest)))) {
            pending = null;
            return;
        }
        if (gameWorld.screen == null || !gameWorld.screen.isInDefaultStateAndNotHaveDailog() || gameWorld.loading != GameWorld.NOLOADING || gameWorld.user.spriteState == 1 || gameWorld.user.actionType == 2 || gameWorld.RoleDeathCommTitleMenuOn || Defaults.lockKeyPress || gameWorld.isLockDeliverQuest) {
            return;
        }
        if (gameWorld.guideManager != null && gameWorld.guideManager.isOn()) {
            return;
        }
        long uptimeMillis = SystemClock.uptimeMillis();
        if (uptimeMillis < navigationArrival2.nextCheck) {
            return;
        }
        navigationArrival2.nextCheck = uptimeMillis + 500;
        if (navigationArrival2.kind == 1) {
            GNPC gnpc = (GNPC) gameWorld.scene.npcs.get(String.valueOf(navigationArrival2.ids[0]));
            if (gnpc != null && gnpc.visibleReady && gnpc.canHit == 0 && gnpc.actionType != 2 && gnpc.Flag != null) {
                if ((Util.testNpcFlag(gnpc.Flag, (byte) 4) && gnpc.Flag.length == 1) || !Util.testInterRound(gnpc.mapX, gnpc.mapY, gameWorld.user.mapX, gameWorld.user.mapY, 80)) {
                    return;
                }
                gameWorld.scene.choicedSpriteId = gnpc.intId;
                gameWorld.scene.choicedSpriteType = (byte) 2;
                if (quest != null && TaskNavigationUi.ready(gameWorld, quest, gnpc.intId)) {
                    pending = null;
                    HangupAnchor.invalidateNavigation(gameWorld.user);
                    return;
                } else {
                    if (gameWorld.sendGetNpcMissionListMessage(gnpc.intId)) {
                        pending = null;
                        HangupAnchor.invalidateNavigation(gameWorld.user);
                        gameWorld.setLoadingState(GameWorld.ONLOADING);
                        return;
                    }
                    return;
                }
            }
            return;
        }
        if (gameWorld.v6CanContinueAutoCombat(gameWorld.sceneId)) {
            navigationArrival2.starting = true;
            fighting = navigationArrival2;
            if (gameWorld.scene.getGuaJiAttackSprite() == null) {
                fighting = null;
                navigationArrival2.starting = false;
                return;
            }
            pending = null;
            gameWorld.user.setGuaJi(true);
            navigationArrival2.starting = false;
            navigationArrival2.anchor = autoCombatController2.v13Anchor;
            if (navigationArrival2.anchor == null) {
                fighting = null;
            }
        }
    }
}
