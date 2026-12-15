package com.t4game;

import java.io.DataInputStream;
import java.io.IOException;
import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public class UI_TitleBar extends UI_Super {
    int anchor;
    int color_BG;
    int color_BORDER;
    public String[] content;
    byte[] content_color;
    short[] space_X;
    short text_y;

    /* renamed from: ui */
    private GameUI f1689ui;

    public UI_TitleBar(GameUI gameUI) {
        super(gameUI);
        this.anchor = Defaults.TOP_HCENTER;
        this.f1689ui = gameUI;
        this.type = (byte) 5;
    }

    public void clearAction() {
    }

    @Override // com.t4game.UI_Super
    public void draw(Graphics graphics, short s) {
        if (this.space_X.length > 0) {
            int i = 0;
            while (i < this.content.length) {
                if (this.anchor == Defaults.TOP_HCENTER) {
                    UtilGraphics.drawString(this.content[i], i != this.content.length - 1 ? this.f1685x + ((this.space_X[i + 1] - this.space_X[i]) >> 1) + this.space_X[i] : this.f1685x + this.space_X[this.content.length - 1] + (this.f1684w >> 1), this.text_y - s, this.anchor, -1, Defaults.color[this.content_color[i]], graphics);
                } else if (this.anchor == Defaults.TOP_LEFT) {
                    String[] split = UtilString.split(this.content[i], i != this.content.length - 1 ? this.space_X[i + 1] - this.space_X[i] : (this.f1685x + this.f1684w) - this.space_X[i]);
                    for (int i2 = 0; i2 < split.length; i2++) {
                        UtilGraphics.drawString(split[i2], this.space_X[i], (this.text_y - s) + (Defaults.sfh * i2), this.anchor, -1, Defaults.color[this.content_color[i]], graphics);
                    }
                }
                i++;
            }
        }
    }

    @Override // com.t4game.UI_Super
    public void init(DataInputStream dataInputStream) {
        try {
            super.init(dataInputStream);
            int readByte = dataInputStream.readByte();
            dataInputStream.readByte();
            this.content = new String[readByte];
            this.space_X = new short[readByte];
            this.content_color = new byte[readByte];
            for (int i = 0; i < readByte; i++) {
                this.space_X[i] = dataInputStream.readShort();
                this.content_color[i] = dataInputStream.readByte();
            }
            dataInputStream.readByte();
            this.text_y = dataInputStream.readShort();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override // com.t4game.UI_Super
    public void initSkin() {
        super.initSkin();
        this.color_BG = -1;
        this.color_BORDER = -1;
    }

    @Override // com.t4game.UI_Super
    public void keyEvent(int i) {
    }

    @Override // com.t4game.UI_Super
    public byte pointEvent(int i, int i2) {
        if (!PointerUtil.isPointerInArea(i, i2, new int[]{this.f1685x, this.f1686y - this.f1689ui.focusY, this.f1685x + this.f1684w, (this.f1686y + this.f1679h) - this.f1689ui.focusY})) {
            return (byte) -1;
        }
        this.f1689ui.setFocus(this.f1680id);
        byte b = this.f1680id;
        PointerUtil.clearReleasePointer();
        return b;
    }

    @Override // com.t4game.UI_Super
    public void release() {
        this.content = null;
    }

    @Override // com.t4game.UI_Super
    public void selfAdaption() {
    }

    @Override // com.t4game.UI_Super
    public void setFocus(boolean z) {
    }
}
