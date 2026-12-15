package com.t4game;

import java.io.DataInputStream;
import java.io.IOException;
import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public class UI_GoodBox extends UI_Super {
    static final byte topAletIntroMaxTick = 40;
    static final byte topAletIntroMinTick = 1;
    RoleGoods GoodItem;

    /* renamed from: gs */
    GameScreen f1660gs;
    boolean isFocus;
    boolean isOpen;
    byte subType;
    private byte topAletIntroTick;

    /* renamed from: ui */
    private GameUI f1661ui;

    public UI_GoodBox(GameUI gameUI) {
        super(gameUI);
        this.GoodItem = null;
        this.isFocus = false;
        this.isOpen = false;
        this.subType = (byte) 0;
        this.f1660gs = null;
        this.topAletIntroTick = (byte) 0;
        this.type = (byte) 7;
        this.f1661ui = gameUI;
    }

    private boolean testShowTopAletIntro() {
        return this.topAletIntroTick >= 1 && this.topAletIntroTick <= 40;
    }

    private void topAletIntroTick() {
        if (this.topAletIntroTick < 42) {
            this.topAletIntroTick = (byte) (this.topAletIntroTick + 1);
        }
    }

    @Override // com.t4game.UI_Super
    public void draw(Graphics graphics, short s) {
        if (FrameClock.isLogicFrame()) {
            topAletIntroTick();
        }
        if (this.isOpen) {
            if (this.GoodItem != null) {
                if (this.f1660gs != null) {
                    this.f1660gs.paintGoodsIcon(this.f1685x + 2, this.f1686y - s, graphics, this.GoodItem, false, false);
                }
            } else if (this.f1660gs != null) {
                UtilGraphics.drawIconBlock(this.f1685x, this.f1686y - s, graphics);
            }
        } else if (this.f1660gs != null) {
            UtilGraphics.drawIconBlockNoOpen(this.f1685x, this.f1686y - s, graphics);
        }
        if (this.isFocus) {
            UtilGraphics.paintFunctionBlockSelect(this.f1685x + 1, (this.f1686y - s) + 1, graphics);
            if (testShowTopAletIntro()) {
                this.f1660gs.paintGoodsName(this.GoodItem, this.f1685x + 20, this.f1686y - s, graphics);
            }
        }
    }

    @Override // com.t4game.UI_Super
    public void init(DataInputStream dataInputStream) {
        try {
            super.init(dataInputStream);
            this.isFocus = dataInputStream.readBoolean();
            this.isOpen = dataInputStream.readBoolean();
            this.subType = dataInputStream.readByte();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override // com.t4game.UI_Super
    public void keyEvent(int i) {
        this.f1661ui.setFocus(this.f1680id, i);
    }

    @Override // com.t4game.UI_Super
    public byte pointEvent(int i, int i2) {
        if (!PointerUtil.isPointerInArea(i, i2, new int[]{this.f1685x, this.f1686y - this.f1661ui.focusY, this.f1685x + this.f1684w, (this.f1686y + this.f1679h) - this.f1661ui.focusY})) {
            return (byte) -1;
        }
        this.f1661ui.setFocus(this.f1680id);
        byte b = this.f1680id;
        PointerUtil.clearReleasePointer();
        return b;
    }

    @Override // com.t4game.UI_Super
    public void release() {
        this.GoodItem = null;
    }

    @Override // com.t4game.UI_Super
    public void selfAdaption() {
    }

    @Override // com.t4game.UI_Super
    public void setFocus(boolean z) {
        this.isFocus = z;
        if (this.isFocus) {
            this.topAletIntroTick = (byte) 0;
        }
    }

    public void setGameScreen(GameScreen gameScreen) {
        this.f1660gs = gameScreen;
    }
}
