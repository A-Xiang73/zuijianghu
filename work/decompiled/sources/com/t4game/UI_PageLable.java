package com.t4game;

import java.io.DataInputStream;
import java.io.IOException;
import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public class UI_PageLable extends UI_Super {

    /* renamed from: gu */
    GameUI f1674gu;
    byte guFocus;
    private boolean isFocus;
    String lable;
    boolean selfFocus;
    boolean showInside;

    /* renamed from: ui */
    private GameUI f1675ui;

    public UI_PageLable(GameUI gameUI, GameUI gameUI2) {
        super(gameUI);
        this.showInside = false;
        this.isFocus = false;
        this.f1675ui = gameUI;
        this.f1674gu = gameUI2;
        this.f1674gu.setDepth((byte) 1);
        this.type = (byte) 10;
    }

    @Override // com.t4game.UI_Super
    /* renamed from: clone */
    public UI_Super mo1677clone() {
        UI_PageLable uI_PageLable = new UI_PageLable(this.f1675ui, this.f1674gu);
        super.copyFields(uI_PageLable);
        uI_PageLable.isFocus = this.isFocus;
        uI_PageLable.lable = this.lable;
        uI_PageLable.selfFocus = this.selfFocus;
        uI_PageLable.showInside = this.showInside;
        uI_PageLable.f1674gu = (GameUI) this.f1674gu.mo1677clone();
        return uI_PageLable;
    }

    @Override // com.t4game.UI_Super
    public void draw(Graphics graphics, short s) {
        UtilGraphics.paintPageLable2(graphics, this.lable, this.f1674gu.f1685x, (short) (this.f1686y - s), this.f1674gu.f1684w, this.f1674gu.f1679h, this.f1685x, this.f1684w, this.f1679h, this.isFocus, this.selfFocus, this.showInside);
        if (this.isFocus || this.showInside) {
            this.f1674gu.draw(graphics);
            GameUI.idOfPageLableShowInside = this.f1680id;
        }
    }

    public String getLable() {
        return this.lable;
    }

    public UI_FunctionItem getUI_FunctionItem(int i) {
        return (UI_FunctionItem) this.f1674gu.getUI((byte) i);
    }

    public UI_GoodsBox getUI_Goods(int i) {
        return (UI_GoodsBox) this.f1674gu.getUI((byte) i);
    }

    public UI_List getUI_List(int i) {
        return (UI_List) this.f1674gu.getUI((byte) i);
    }

    public UI_Tree getUI_Tree(int i) {
        return (UI_Tree) this.f1674gu.getUI((byte) i);
    }

    @Override // com.t4game.UI_Super
    public void init(DataInputStream dataInputStream) {
        try {
            super.init(dataInputStream);
            this.f1674gu.init(dataInputStream);
            this.f1679h = (short) 24;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override // com.t4game.UI_Super
    public void keyEvent(int i) {
        if (this.selfFocus) {
            this.f1675ui.actionType = (byte) -1;
            if (this.f1674gu == null || this.f1674gu.size() <= 0) {
                this.showInside = false;
                this.f1675ui.setFocus(this.f1680id, i);
                return;
            }
            switch (i) {
                case -2:
                    this.selfFocus = false;
                    this.f1674gu.setFocus((byte) 0);
                    break;
                case -1:
                    if (this.upFocusIndex <= -1) {
                        this.showInside = false;
                        this.f1675ui.setFocus(this.f1680id, i);
                        break;
                    } else {
                        this.f1675ui.setFocus(this.f1680id, i);
                        break;
                    }
                default:
                    this.showInside = false;
                    this.f1675ui.setFocus(this.f1680id, i);
                    break;
            }
        }
        switch (i) {
            case -6:
            case -5:
                this.f1674gu.keyEvent(i);
                break;
            case -4:
            case -3:
                if (this.f1674gu.size() != 0 && 8 != this.f1674gu.getUI(this.f1674gu.getFocus()).type && 13 != this.f1674gu.getUI(this.f1674gu.getFocus()).type) {
                    this.f1674gu.keyEvent(i);
                    break;
                } else {
                    this.showInside = false;
                    this.f1675ui.setFocus(this.f1680id, i);
                    break;
                }
                break;
            case -2:
                this.f1674gu.keyEvent(i);
                if (this.f1674gu.isEdge()) {
                    this.f1674gu.setEdge(false);
                    this.f1674gu.clearFocus();
                    this.selfFocus = true;
                    this.f1675ui.setFocus(this.f1674gu.getNextID());
                    break;
                }
                break;
            case -1:
                this.f1674gu.keyEvent(i);
                if (this.f1674gu.isEdge()) {
                    this.f1674gu.setEdge(false);
                    this.f1674gu.clearFocus();
                    this.selfFocus = true;
                    break;
                }
                break;
        }
    }

    public void moveToOther() {
        setFocus(false);
        this.showInside = true;
    }

    @Override // com.t4game.UI_Super
    public byte pointEvent(int i, int i2) {
        byte b = -1;
        if (PointerUtil.isPointerInArea(this.f1685x, this.f1686y - this.f1675ui.focusY, this.f1684w, this.f1679h)) {
            if (!this.isFocus) {
                return this.f1680id;
            }
            this.selfFocus = true;
            this.f1674gu.clearFocus();
            return (byte) -1;
        }
        if (!PointerUtil.isPointerInArea(this.f1674gu.f1685x, this.f1674gu.f1686y - this.f1675ui.focusY, this.f1674gu.f1684w, this.f1674gu.f1679h) || this.f1680id != GameUI.idOfPageLableShowInside) {
            return (byte) -1;
        }
        if (!this.isFocus) {
            this.f1674gu.pointEvent();
            UI_Super ui = this.f1674gu.getUI(this.f1674gu.focus);
            if (ui != null) {
                ui.setFocus(true);
            }
            this.f1675ui.setFocus(this.f1680id);
            this.selfFocus = false;
            return (byte) -1;
        }
        if (this.selfFocus) {
            this.f1674gu.pointEvent();
            UI_Super ui2 = this.f1674gu.getUI(this.f1674gu.focus);
            if (ui2 != null) {
                ui2.setFocus(true);
            }
        } else if (-5 == this.f1674gu.pointEvent()) {
            b = this.f1680id;
        }
        this.selfFocus = false;
        return b;
    }

    @Override // com.t4game.UI_Super
    public void release() {
        this.lable = null;
        this.f1674gu.release();
        this.f1674gu = null;
    }

    @Override // com.t4game.UI_Super
    public void selfAdaption() {
    }

    @Override // com.t4game.UI_Super
    public void setFocus(boolean z) {
        this.isFocus = z;
        if (this.isFocus) {
            this.showInside = true;
            this.selfFocus = true;
        } else {
            this.selfFocus = false;
            this.f1674gu.clearFocus();
        }
    }

    public void setFocusInner(byte b) {
        byte b2;
        UI_Super ui = this.f1674gu.getUI(this.f1674gu.getFocus());
        if (8 == ui.type) {
            UI_List uI_List = (UI_List) ui;
            if (uI_List.size() > 0) {
                this.selfFocus = false;
                if (b == -1) {
                    this.f1674gu.setFocus((byte) (this.f1674gu.size() - 1));
                    uI_List.setSub_Id((byte) uI_List.size());
                    uI_List.keyEvent(-1);
                    return;
                } else {
                    this.f1674gu.setFocus(this.dnFocusIndex);
                    uI_List.setSub_Id((byte) (b - 1));
                    uI_List.keyEvent(-2);
                    return;
                }
            }
            return;
        }
        if (13 == ui.type) {
            UI_Tree uI_Tree = (UI_Tree) ui;
            if (uI_Tree.sizeOfTitle() > 0) {
                this.selfFocus = false;
                if (b == -1) {
                    this.f1674gu.setFocus((byte) (this.f1674gu.size() - 1));
                    b2 = (byte) (uI_Tree.sizeOfTitle() - 1);
                } else {
                    this.f1674gu.setFocus(this.dnFocusIndex);
                    b2 = b;
                }
                uI_Tree.setCurrentTitle(b2);
                return;
            }
            return;
        }
        if (12 != ui.type) {
            if (1 == ui.type) {
                this.selfFocus = false;
                this.f1674gu.setFocus(this.dnFocusIndex);
                return;
            }
            return;
        }
        this.selfFocus = false;
        this.f1674gu.setFocus(this.dnFocusIndex);
        UI_GoodsBox uI_GoodsBox = (UI_GoodsBox) ui;
        uI_GoodsBox.setFocus(true);
        uI_GoodsBox.setIndex(b);
    }

    public void setLabel(String str) {
        this.lable = str;
    }
}
