package com.t4game;

import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public class Recharge implements IRecharge {
    private static Recharge instance = null;
    private IRecharge attct;

    /* renamed from: gs */
    public GameScreen f1612gs;
    public TcpNetwork network;
    public IoBuffer readBuffer;
    public IoBuffer sendBuffer;

    private Recharge() {
        this.attct = null;
        this.attct = new T4gameRecharge(this);
    }

    public static Recharge getInstance() {
        if (instance == null) {
            instance = new Recharge();
        }
        return instance;
    }

    @Override // com.t4game.IRecharge
    public boolean SendRecharge_Card_Message(String str, String str2, String str3, String str4) {
        return this.attct.SendRecharge_Card_Message(str, str2, str3, str4);
    }

    @Override // com.t4game.IRecharge
    public boolean SendRecharge_Consume_Message(int i) {
        return this.attct.SendRecharge_Consume_Message(i);
    }

    public void addMsg(String str) {
        this.f1612gs.gameWorld.alertManager.addMsg(str);
    }

    @Override // com.t4game.IRecharge
    public void draw(Graphics graphics) {
        this.attct.draw(graphics);
    }

    public void getInto(TcpNetwork tcpNetwork, IoBuffer ioBuffer, IoBuffer ioBuffer2) {
        this.network = tcpNetwork;
        this.sendBuffer = ioBuffer;
        this.readBuffer = ioBuffer2;
    }

    @Override // com.t4game.IRecharge
    public int pointer() {
        return this.attct.pointer();
    }

    @Override // com.t4game.IRecharge
    public void processLoadingBack(byte b) {
        this.attct.processLoadingBack(b);
    }

    @Override // com.t4game.IRecharge
    public void processMessage(int i) {
        this.attct.processMessage(i);
    }

    @Override // com.t4game.IRecharge
    public void processServiveListMessage(byte b, String str) {
        this.attct.processServiveListMessage(b, str);
    }

    @Override // com.t4game.IRecharge
    public void processkeyEvent(int i) {
        this.attct.processkeyEvent(i);
    }

    @Override // com.t4game.IRecharge
    public void release() {
        this.attct.release();
        instance = null;
        this.attct = null;
        this.f1612gs = null;
        this.network = null;
    }

    @Override // com.t4game.IRecharge
    public boolean sendAliPay_Message(String str, String str2, String str3, String str4, String str5) {
        return this.attct.sendAliPay_Message(str, str2, str3, str4, str5);
    }

    @Override // com.t4game.IRecharge
    public boolean sendSecretKey_AliPay_Message(String str, String str2, String str3, int i) {
        return this.attct.sendSecretKey_AliPay_Message(str, str2, str3, i);
    }

    public void setLoadingState(byte b) {
        this.f1612gs.gameWorld.setLoadingState(b);
    }

    public void setRecharge(GameScreen gameScreen) {
        this.f1612gs = gameScreen;
    }

    public void setState(byte b, boolean z) {
        this.f1612gs.setState(b, z);
    }

    public void showAlert(String str, int i) {
        this.f1612gs.showAlert(str, i);
    }

    public void showCanvas() {
        this.f1612gs.showCanvas();
    }

    public void stopMainRun() {
        this.f1612gs.mainRun = false;
    }
}
