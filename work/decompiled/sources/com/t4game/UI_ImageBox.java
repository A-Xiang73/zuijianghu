package com.t4game;

import java.io.DataInputStream;
import java.io.IOException;
import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public class UI_ImageBox extends UI_Super {
    public byte content;
    byte target_x;
    byte target_y;
    int transform;

    /* renamed from: ui */
    private GameUI f1665ui;

    public UI_ImageBox(GameUI gameUI) {
        super(gameUI);
        this.f1665ui = gameUI;
        this.type = (byte) 4;
        this.focus = false;
    }

    public void clearAction() {
    }

    @Override // com.t4game.UI_Super
    public void draw(Graphics graphics, short s) {
        UtilGraphics.drawImageRegion(graphics, Defaults.UIImage[this.content], this.target_x, this.target_y, this.f1684w, this.f1679h, this.transform, this.f1685x, this.f1686y - s, Defaults.TOP_LEFT);
    }

    @Override // com.t4game.UI_Super
    public void init(DataInputStream dataInputStream) {
        try {
            super.init(dataInputStream);
            this.focus = false;
            this.target_x = dataInputStream.readByte();
            this.target_y = dataInputStream.readByte();
            this.transform = dataInputStream.readInt();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override // com.t4game.UI_Super
    public void keyEvent(int i) {
    }

    @Override // com.t4game.UI_Super
    public byte pointEvent(int i, int i2) {
        if (!PointerUtil.isPointerInArea(i, i2, new int[]{this.f1685x, this.f1686y - this.f1665ui.focusY, this.f1685x + this.f1684w, (this.f1686y + this.f1679h) - this.f1665ui.focusY})) {
            return (byte) -1;
        }
        this.f1665ui.setFocus(this.f1680id);
        byte b = this.f1680id;
        PointerUtil.clearReleasePointer();
        return b;
    }

    @Override // com.t4game.UI_Super
    public void release() {
    }

    @Override // com.t4game.UI_Super
    public void selfAdaption() {
    }

    @Override // com.t4game.UI_Super
    public void setFocus(boolean z) {
    }
}
