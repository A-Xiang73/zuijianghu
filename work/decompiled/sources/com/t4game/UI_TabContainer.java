package com.t4game;

import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public class UI_TabContainer extends UI_Super {
    public UI_TabContainer(GameUI gameUI) {
        super(gameUI);
        this.type = (byte) -2;
    }

    @Override // com.t4game.UI_Super
    public void addChild(UI_Super uI_Super) {
        super.addChild(uI_Super);
        UI_PageLable uI_PageLable = (UI_PageLable) uI_Super;
        super.addChild(uI_PageLable.f1674gu);
        this.f1684w = this.f1684w > uI_PageLable.f1674gu.f1684w ? this.f1684w : uI_PageLable.f1674gu.f1684w;
        int i = uI_PageLable.f1679h + uI_PageLable.f1674gu.f1679h;
        if (this.f1679h > i) {
            i = this.f1679h;
        }
        this.f1679h = (short) i;
    }

    @Override // com.t4game.UI_Super
    public void autoLayout() {
        int size = this.childList.size() >> 1;
        UI_Super[] uI_SuperArr = new UI_Super[size];
        UI_Super[] uI_SuperArr2 = new UI_Super[size];
        for (byte b = 0; b < size; b = (byte) (b + 1)) {
            uI_SuperArr[b] = (UI_Super) this.childList.elementAt(b << 1);
            uI_SuperArr2[b] = (UI_Super) this.childList.elementAt((b << 1) + 1);
        }
        setAlignment((byte) 3, uI_SuperArr[0], uI_SuperArr, (short) 0);
        setAlignment((byte) 4, uI_SuperArr[0], uI_SuperArr, (short) 0);
        setAlignment((byte) 13, this, uI_SuperArr, (short) 0);
        setAlignment((byte) 11, this, uI_SuperArr, (short) 0);
        setAlignment((byte) 15, this, uI_SuperArr2, (short) 0);
        setAlignment((byte) 12, this, uI_SuperArr2, (short) 0);
        super.autoLayout();
    }

    @Override // com.t4game.UI_Super
    public void draw(Graphics graphics, short s) {
        byte b = 0;
        while (true) {
            byte b2 = b;
            if (b2 >= this.childList.size()) {
                return;
            }
            ((UI_Super) this.childList.elementAt(b2)).draw(graphics, this.focusY);
            b = (byte) (b2 + 2);
        }
    }

    @Override // com.t4game.UI_Super
    public void keyEvent(int i) {
    }

    @Override // com.t4game.UI_Super
    public byte pointEvent(int i, int i2) {
        return PointerUtil.isPointerInArea(i, i2, new int[]{this.f1685x, this.f1686y, this.f1685x + this.f1684w, this.f1686y + this.f1679h}) ? (byte) 0 : (byte) -1;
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
