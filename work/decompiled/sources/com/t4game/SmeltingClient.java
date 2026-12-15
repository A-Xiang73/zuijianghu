package com.t4game;

/* loaded from: classes.dex */
public final class SmeltingClient {
    public static void reply(GameWorld gameWorld, int i) {
        IoBuffer ioBuffer = gameWorld.readBuffer;
        byte b = ioBuffer.getByte();
        String string = ioBuffer.getString();
        if (ioBuffer.messageEnd() - ioBuffer.getIndex() == 8) {
            long j = ioBuffer.getLong();
            long j2 = gameWorld.smeltOperationId;
            if (j2 <= 0 || j != j2) {
                return;
            }
            gameWorld.smeltReplyTerminal = false;
            gameWorld.setLoadingState(GameWorld.LOADINGBACK);
            gameWorld.loadBackState = b;
            if (b == 2) {
                gameWorld.alertManager.addNomalAlert(string, i, 0);
            } else {
                if (b < 0 || b > 1) {
                    return;
                }
                gameWorld.smeltReplyTerminal = true;
                gameWorld.smeltOperationId = 0L;
                gameWorld.alertManager.addMsg(string);
            }
        }
    }
}
