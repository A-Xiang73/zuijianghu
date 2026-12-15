package com.t4game;

import com.t4game.mmorpg.dreamgame.MessageCommands;
import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public final class RevengePrompt extends AlertAction {
    private int pendingPhysical;
    private final GameScreen screen;

    RevengePrompt(AlertProcess alertProcess, String str, int i, GameScreen gameScreen) {
        super(alertProcess, str, MessageCommands.TEAM_SHARE_QUEST_MESSAGE, AlertObj.SHOWCYCLE_ALERT);
        this.f1478id = i;
        this.screen = gameScreen;
    }

    @Override // com.t4game.AlertAction, com.t4game.AlertObj
    public void draw(Graphics graphics) {
    }

    static RevengePrompt paintCurrent(GameScreen gameScreen, Graphics graphics) {
        if (graphics == null || gameScreen.gameWorld == null || gameScreen.gameWorld.alertManager == null) {
            return null;
        }
        AlertObj curAlert = gameScreen.gameWorld.alertManager.getCurAlert((byte) 1);
        if (!(curAlert instanceof RevengePrompt) || !gameScreen.revengeEligible()) {
            return null;
        }
        RevengePrompt revengePrompt = (RevengePrompt) curAlert;
        UtilGraphics.resetClip(graphics);
        revengePrompt.paintOn(graphics);
        return revengePrompt;
    }

    boolean ownsInput() {
        return this.screen.revengeVisible == this && this.screen.gameWorld.alertManager != null && this.screen.gameWorld.alertManager.getCurAlert((byte) 1) == this && this.screen.revengeEligible();
    }

    private void paintOn(Graphics graphics) {
        super.draw(graphics);
    }

    static int physicalBit(int i) {
        if (i < -7 || i > -5) {
            return 0;
        }
        return 1 << (i + 7);
    }

    synchronized void pressPhysical(int i) {
        if (this.pendingPhysical == 0) {
            this.pendingPhysical = i;
        }
    }

    synchronized void discardPhysical() {
        this.pendingPhysical = 0;
    }

    @Override // com.t4game.AlertAction, com.t4game.AlertObj
    public boolean update() {
        int i;
        if (!ownsInput()) {
            discardPhysical();
            return false;
        }
        synchronized (this) {
            i = this.pendingPhysical;
            this.pendingPhysical = 0;
        }
        if (i != 0) {
            this.screen.setKeyCode(Device.KEY_NULL);
            return i == -7 || this.screen.gameWorld.sendAcceptShareQuestMessage(this.f1478id);
        }
        if (this.screen.getKeyCode() != -1000 && this.screen.revengePress != this) {
            this.screen.setKeyCode(Device.KEY_NULL);
        }
        return super.update();
    }
}
