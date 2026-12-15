package com.t4game;

/* loaded from: classes.dex */
public abstract class AbstractFunctionSet implements IFuntionSet {
    protected UI_Menu menu;

    /* renamed from: ui */
    protected GameUI f1469ui;
    protected GameScreen screen = GameScreen.getInstance();
    protected GameWorld gameWorld = this.screen.gameWorld;
    protected IoBuffer readBuffer = this.gameWorld.readBuffer;
    protected IoBuffer sendBuffer = this.gameWorld.sendBuffer;
    protected TcpNetwork network = this.gameWorld.network;

    private void clearUI() {
        if (this.f1469ui != null) {
            this.f1469ui.release();
            this.f1469ui = null;
        }
        if (this.menu != null) {
            this.menu.release();
            this.menu = null;
        }
    }

    protected void addAlert(String str, int i) {
        if (this.screen == null || this.gameWorld == null || this.readBuffer == null || this.sendBuffer == null || this.network == null) {
            this.screen = GameScreen.getInstance();
            this.gameWorld = this.screen.gameWorld;
            this.readBuffer = this.gameWorld.readBuffer;
            this.sendBuffer = this.gameWorld.sendBuffer;
            this.network = this.gameWorld.network;
        }
        this.gameWorld.alertManager.addNomalAlert(str, i);
    }

    protected void addMsg(String str) {
        if (this.screen == null || this.gameWorld == null || this.readBuffer == null || this.sendBuffer == null || this.network == null) {
            this.screen = GameScreen.getInstance();
            this.gameWorld = this.screen.gameWorld;
            this.readBuffer = this.gameWorld.readBuffer;
            this.sendBuffer = this.gameWorld.sendBuffer;
            this.network = this.gameWorld.network;
        }
        this.gameWorld.alertManager.addMsg(str);
    }

    protected void back() {
        back((short) 18);
    }

    protected void back(short s) {
        clear();
        setState(s);
    }

    protected void back2Pre() {
        back(this.screen.PreState);
    }

    protected void clear() {
        clearUI();
    }

    protected void initMenu(String[] strArr) {
        this.menu = new UI_Menu(strArr);
        this.screen.menu = this.menu;
    }

    protected void initUI(String str) {
        clearUI();
        this.f1469ui = new GameUI();
        this.f1469ui.init(str);
        this.screen.f1563ui = this.f1469ui;
    }

    public void release() {
        clear();
        this.gameWorld = null;
        this.screen = null;
        this.readBuffer = null;
        this.sendBuffer = null;
        this.network = null;
    }

    protected void setDialog(short s) {
        this.screen.setDialog(s);
    }

    protected void setLoadingState(byte b) {
        if (this.screen == null || this.gameWorld == null || this.readBuffer == null || this.sendBuffer == null || this.network == null) {
            this.screen = GameScreen.getInstance();
            this.gameWorld = this.screen.gameWorld;
            this.readBuffer = this.gameWorld.readBuffer;
            this.sendBuffer = this.gameWorld.sendBuffer;
            this.network = this.gameWorld.network;
        }
        this.gameWorld.setLoadingState(b);
    }

    protected void setState(short s) {
        this.screen.setState(s, true);
    }
}
