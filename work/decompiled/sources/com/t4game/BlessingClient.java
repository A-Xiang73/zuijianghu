package com.t4game;

import com.t4game.mmorpg.dreamgame.MessageCommands;

/* loaded from: classes.dex */
public final class BlessingClient {
    private BlessingClient() {
    }

    public static void notify(GameWorld gameWorld) {
        int i = gameWorld.readBuffer.getInt();
        int i2 = gameWorld.readBuffer.getInt();
        String string = gameWorld.readBuffer.getString();
        if (i <= 0 || i2 <= 0) {
            return;
        }
        AlertAction actionAlert = gameWorld.alertManager.getActionAlert(string, MessageCommands.CONGRATULATION_NOTIFY_MESSAGE);
        actionAlert.f1478id = i;
        actionAlert.npcId = i2;
        actionAlert.subType = (byte) 0;
        gameWorld.alertManager.addNomalAlert(actionAlert);
    }

    public static boolean answer(GameWorld gameWorld, AlertAction alertAction, boolean z) {
        if (alertAction.type != 499 || alertAction.f1478id <= 0 || alertAction.npcId <= 0 || alertAction.subType != 0) {
            return true;
        }
        gameWorld.setLoadingState(GameWorld.NOLOADING);
        gameWorld.sendBuffer.clearSend();
        gameWorld.sendBuffer.putInt(alertAction.f1478id);
        gameWorld.sendBuffer.putInt(z ? alertAction.npcId : -alertAction.npcId);
        boolean SendData = gameWorld.network.SendData(500, gameWorld.sendBuffer.toBuffer());
        if (SendData) {
            alertAction.subType = (byte) 1;
        }
        return SendData;
    }

    public static final class Before {
        final long experience;
        final int level;
        final long required;

        Before(GUser gUser) {
            this.level = gUser.grade;
            this.experience = gUser.getExp();
            this.required = gUser.getNextExp();
        }
    }

    public static Before capture(GUser gUser, int i) {
        if ((i & 12) != 12 || gUser == null) {
            return null;
        }
        return new Before(gUser);
    }

    public static long gain(Before before, GUser gUser, int i) {
        if (before != null && gUser.grade == before.level + 1 && before.experience >= 0 && before.required >= before.experience && gUser.getExp() >= 0) {
            long j = before.required - before.experience;
            if (j <= Long.MAX_VALUE - gUser.getExp()) {
                return j + gUser.getExp();
            }
        }
        return i;
    }
}
