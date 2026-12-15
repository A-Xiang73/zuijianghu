package com.t4game;

import java.io.DataInputStream;
import java.io.IOException;
import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public class UI_FunctionItem extends UI_Super {
    boolean fouceBack;
    boolean fouceBound;
    boolean fouceFont;
    RoleGoods hatchLevelItem;
    int hatchTitleColor;
    boolean isFocus;
    boolean needDrawFocusBar;
    int showFocusBackColor;
    byte showImageIndex;
    String showText;
    int showTextColor;
    int showTextFocusBoxColor;
    int showTextFocusColor;
    byte showType;

    /* renamed from: ui */
    private GameUI f1659ui;

    public UI_FunctionItem(GameUI gameUI) {
        super(gameUI);
        this.isFocus = false;
        this.type = (byte) 1;
        this.f1659ui = gameUI;
    }

    public static UI_Super newText(GameUI gameUI, byte b, short s, short s2, String str) {
        UI_FunctionItem uI_FunctionItem = new UI_FunctionItem(gameUI);
        uI_FunctionItem.f1680id = b;
        uI_FunctionItem.f1685x = s;
        uI_FunctionItem.f1686y = s2;
        uI_FunctionItem.f1679h = (short) Defaults.sfh;
        uI_FunctionItem.focus = false;
        uI_FunctionItem.showText = str;
        uI_FunctionItem.showTextColor = ClientPalette.WHITE;
        return uI_FunctionItem;
    }

    @Override // com.t4game.UI_Super
    public void draw(Graphics graphics, short s) {
        RoleGoods roleGoods = this.hatchLevelItem;
        if (roleGoods != null) {
            this.showTextColor = PetEggDisplay.nameColor(roleGoods, null, this.hatchTitleColor);
        }
        if (this.showType != 0) {
            if (this.showType == 1) {
                graphics.drawImage(Defaults.UIImage[this.showImageIndex], this.f1685x, this.f1686y - s, Defaults.TOP_LEFT);
                if (this.isFocus) {
                    graphics.setColor(this.showTextFocusBoxColor);
                    graphics.drawRect(this.f1685x, this.f1686y - s, this.f1684w, this.f1679h);
                    return;
                }
                return;
            }
            return;
        }
        if (!this.isFocus) {
            UtilGraphics.drawString(this.showText, this.f1685x, this.f1686y - s, Defaults.TOP_LEFT, -1, this.showTextColor, graphics);
            return;
        }
        if (this.fouceBack) {
            graphics.setColor(this.showFocusBackColor);
            graphics.fillRect(this.f1685x, this.f1686y - s, this.f1684w, this.f1679h);
        }
        if (this.fouceBound) {
            graphics.setColor(this.showTextFocusBoxColor);
            graphics.drawRect(this.f1685x, this.f1686y - s, this.f1684w, this.f1679h);
            UtilGraphics.drawString(this.showText, this.f1685x, this.f1686y - s, Defaults.TOP_LEFT, -1, this.showTextColor, graphics);
        }
        if (this.fouceFont) {
            UtilGraphics.drawString(this.showText, this.f1685x, this.f1686y - s, Defaults.TOP_LEFT, -1, this.showTextFocusColor, graphics);
        } else {
            UtilGraphics.drawString(this.showText, this.f1685x, this.f1686y - s, Defaults.TOP_LEFT, -1, this.showTextColor, graphics);
        }
        if (this.needDrawFocusBar) {
            UtilGraphics.paintFunction_S_Select_Bar(graphics, this.f1685x + 13, this.f1686y, this.f1684w, this.f1679h);
        }
    }

    @Override // com.t4game.UI_Super
    public void init(DataInputStream dataInputStream) {
        try {
            super.init(dataInputStream);
            this.showType = dataInputStream.readByte();
            this.showImageIndex = dataInputStream.readByte();
            this.fouceBound = dataInputStream.readBoolean();
            this.fouceFont = dataInputStream.readBoolean();
            this.fouceBack = dataInputStream.readBoolean();
            dataInputStream.readByte();
            dataInputStream.readByte();
            dataInputStream.readByte();
            dataInputStream.readByte();
            this.needDrawFocusBar = true;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override // com.t4game.UI_Super
    public void initSkin() {
        super.initSkin();
        this.showTextColor = 7586515;
        this.showTextFocusColor = 16777215;
        this.showFocusBackColor = ClientPalette.uifunctionitem_showFocusBackColor;
        this.showTextFocusBoxColor = 6178362;
    }

    public boolean isNeedDrawFocusBar() {
        return this.needDrawFocusBar;
    }

    @Override // com.t4game.UI_Super
    public void keyEvent(int i) {
        this.f1659ui.setFocus(this.f1680id, i);
        if (this.f1659ui.lose_focus != -1000) {
            this.f1659ui.setEdge(true);
        }
    }

    @Override // com.t4game.UI_Super
    public byte pointEvent(int i, int i2) {
        if (!PointerUtil.isPointerInArea(i, i2, new int[]{this.f1685x, this.f1686y - this.f1659ui.focusY, this.f1685x + this.f1684w, (this.f1686y + this.f1679h) - this.f1659ui.focusY}) || !this.focus) {
            return (byte) -1;
        }
        byte b = this.isFocus ? this.f1680id : (byte) -1;
        this.isFocus = true;
        UI_Super ui = this.f1659ui.getUI(this.f1659ui.focus);
        this.f1659ui.setFocus(this.f1680id);
        if (ui.type == 10) {
            ((UI_PageLable) ui).showInside = true;
        }
        this.f1659ui.setFocus(this.f1680id);
        byte b2 = b;
        PointerUtil.clearReleasePointer();
        return b2;
    }

    @Override // com.t4game.UI_Super
    public void release() {
        this.showText = null;
    }

    @Override // com.t4game.UI_Super
    public void selfAdaption() {
    }

    @Override // com.t4game.UI_Super
    public void setFocus(boolean z) {
        this.isFocus = z;
    }

    public void setNeedDrawFocusBar(boolean z) {
        this.needDrawFocusBar = z;
    }
}
