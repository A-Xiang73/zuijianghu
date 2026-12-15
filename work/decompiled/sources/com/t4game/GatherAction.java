package com.t4game;

import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.io.DataInputStream;

/* loaded from: classes.dex */
public final class GatherAction {
    static final int CASTING = 2;
    static final int MAGIC = 1195463729;
    static final int WAIT_RESULT = 3;
    static final int WAIT_START = 1;
    private GUser actor;
    private boolean canceled;
    private DataInputStream input;
    private int phase;
    private long request;
    private GScene scene;
    private int sceneId;
    private long sequence;
    private int startX;
    private int startY;
    private long started;
    private int target;

    private static GatherAction state(GameWorld gameWorld) {
        if (gameWorld.gatherAction == null) {
            gameWorld.gatherAction = new GatherAction();
        }
        GatherAction gatherAction = gameWorld.gatherAction;
        if (gatherAction.phase != 0 && (gatherAction.actor != gameWorld.user || gatherAction.input != gameWorld.network.ownedInput)) {
            gatherAction.phase = 0;
        }
        return gatherAction;
    }

    public static boolean begin(GameWorld gameWorld, GCollection gCollection) {
        GatherAction state = state(gameWorld);
        if (state.phase != 0) {
            gameWorld.alertManager.addMsg(state.phase == 3 ? "采集结果正在确认，请稍候。" : "正在采集，请勿重复点击。");
            return false;
        }
        if (gCollection == null || gameWorld.scene.collection.get(String.valueOf(gCollection.intId)) != gCollection || gCollection.canCaiJi != 1) {
            gameWorld.alertManager.addMsg("请重新选择当前地图可采集的材料。");
            return false;
        }
        if (!Util.testInterRound(gCollection.mapX, gCollection.mapY, gameWorld.user.mapX, gameWorld.user.mapY, 200)) {
            gameWorld.alertManager.addMsg("采集距离太远，请靠近材料后再试。");
            return false;
        }
        state.actor = gameWorld.user;
        state.scene = gameWorld.scene;
        state.sceneId = gameWorld.scene.intId;
        state.input = gameWorld.network.ownedInput;
        state.target = gCollection.intId;
        state.startX = gameWorld.user.mapX;
        state.startY = gameWorld.user.mapY;
        long j = state.sequence + 1;
        state.sequence = j;
        state.request = j;
        if (state.request <= 0) {
            state.sequence = 1L;
            state.request = 1L;
        }
        state.canceled = false;
        state.phase = 1;
        GameWorld.caiJiFinalCD = 1000;
        GameWorld.caiJiCDTime = 0;
        if (state.send(gameWorld, 0)) {
            return true;
        }
        state.phase = 0;
        gameWorld.clearCaiJi();
        gameWorld.alertManager.addMsg("采集请求未发送，请检查连接后重试。");
        return false;
    }

    private boolean send(GameWorld gameWorld, int i) {
        IoBuffer ioBuffer = new IoBuffer();
        ioBuffer.putByte((byte) 9);
        ioBuffer.putInt(this.target);
        ioBuffer.putByte((byte) i);
        ioBuffer.putLong(this.request);
        return gameWorld.network.SendData(MessageCommands.COLLECTION_MESSAGE, ioBuffer.toBuffer());
    }

    private boolean samePosition(GameWorld gameWorld) {
        return this.scene == gameWorld.scene && this.sceneId == gameWorld.scene.intId && this.actor == gameWorld.user && this.startX == gameWorld.user.mapX && this.startY == gameWorld.user.mapY;
    }

    public static boolean receive(GameWorld gameWorld) {
        IoBuffer ioBuffer = gameWorld.readBuffer;
        if (ioBuffer.messageEnd() - ioBuffer.getIndex() != 14) {
            return false;
        }
        int index = ioBuffer.getIndex();
        byte b = ioBuffer.getByte();
        if (ioBuffer.getInt() != MAGIC) {
            ioBuffer.skipByte(index - ioBuffer.getIndex());
            return false;
        }
        long j = ioBuffer.getLong();
        byte b2 = ioBuffer.getByte();
        GatherAction state = state(gameWorld);
        if (state.phase == 0 || state.request != j) {
            return true;
        }
        if (b2 == 0 && state.phase == 1) {
            if (b != 1 || state.canceled || !state.samePosition(gameWorld)) {
                state.phase = 0;
                if (!state.canceled) {
                    gameWorld.clearCaiJi();
                }
            } else {
                state.phase = 2;
                state.started = FrameClock.elapsed();
                GameWorld.caiJiCDTime = 0;
                GameWorld.caiJiFinalCD = 1000;
            }
        } else if (b2 == 1 && state.phase == 3) {
            state.phase = 0;
        }
        return true;
    }

    public static void tick(GameWorld gameWorld) {
        GatherAction state = state(gameWorld);
        if (state.phase == 0) {
            return;
        }
        if (!state.samePosition(gameWorld)) {
            if (!state.canceled) {
                state.canceled = true;
                if (state.phase == 2) {
                    state.phase = 0;
                }
                gameWorld.clearCaiJi();
                return;
            }
            return;
        }
        if (state.phase != 2) {
            return;
        }
        long elapsed = FrameClock.elapsed() - state.started;
        GameWorld.caiJiCDTime = (int) Math.max(0L, Math.min(1000L, elapsed));
        if (elapsed >= 1000) {
            state.phase = 3;
            if (!state.send(gameWorld, 1)) {
                gameWorld.alertManager.addMsg("采集结果尚未确认，请检查连接并稍后查看背包。");
            }
            gameWorld.clearCaiJi();
        }
    }

    public static void cancel(GameWorld gameWorld) {
        GatherAction state = state(gameWorld);
        state.canceled = true;
        if (state.phase == 2) {
            state.phase = 0;
        }
    }
}
