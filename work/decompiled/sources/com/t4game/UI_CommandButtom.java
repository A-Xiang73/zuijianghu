package com.t4game;

import java.io.DataInputStream;
import java.io.IOException;
import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public class UI_CommandButtom extends UI_Super {
    byte CommandStringId;
    byte ShowType;
    private int backColor;
    byte commandType;
    private int frontColor;
    byte imageId;
    boolean isFocus;
    public String showText;

    /* renamed from: ui */
    private GameUI f1658ui;

    public UI_CommandButtom(GameUI gameUI) {
        super(gameUI);
        this.ShowType = (byte) 0;
        this.CommandStringId = (byte) -1;
        this.commandType = (byte) 0;
        this.isFocus = false;
        this.f1658ui = gameUI;
        this.type = (byte) 11;
    }

    @Override // com.t4game.UI_Super
    public void draw(Graphics graphics, short s) {
        if (this.ShowType == 0) {
            if (this.CommandStringId != -1) {
                UtilGraphics.paintCommand(Defaults.CommandString[this.CommandStringId], this.f1685x, this.f1686y - s, this.f1684w, this.f1679h, graphics, false);
            } else if (this.showText != null) {
                UtilGraphics.paintCommand(this.showText, this.f1685x, this.f1686y - s, (Defaults.hzWidth * this.showText.length()) + (Defaults.hzWidth >> 1), this.f1679h, graphics, this.isFocus);
            }
        } else if (this.ShowType == 1) {
            UtilGraphics.drawString(Defaults.CommandString[this.CommandStringId], this.f1685x, this.f1686y - s, Defaults.TOP_LEFT, ClientPalette.diloagButtomFontOutColor, ClientPalette.diloagButtomFontInColor, graphics);
        }
        if (this.imageId != -1) {
            graphics.drawImage(Defaults.UIImage[this.imageId], this.f1685x, this.f1686y - s, Defaults.TOP_LEFT);
        }
    }

    @Override // com.t4game.UI_Super
    public void init(DataInputStream dataInputStream) {
        try {
            super.init(dataInputStream);
            this.commandType = dataInputStream.readByte();
            this.ShowType = dataInputStream.readByte();
            this.CommandStringId = dataInputStream.readByte();
            this.imageId = dataInputStream.readByte();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override // com.t4game.UI_Super
    public void initSkin() {
        this.backColor = ClientPalette.uicommandbutton_backColor;
        this.frontColor = ClientPalette.uicommandbutton_frontColor;
    }

    @Override // com.t4game.UI_Super
    public void keyEvent(int i) {
        this.f1658ui.setFocus(this.f1680id, i);
    }

    @Override // com.t4game.UI_Super
    public byte pointEvent(int i, int i2) {
        if (!PointerUtil.isPointerInArea(i, i2, new int[]{this.f1685x, this.f1686y - this.f1658ui.focusY, this.f1685x + this.f1684w, (this.f1686y + this.f1679h) - this.f1658ui.focusY})) {
            return (byte) -1;
        }
        this.f1658ui.setFocus(this.f1680id);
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
        this.isFocus = z;
    }
}
