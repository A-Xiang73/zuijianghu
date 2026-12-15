package com.t4game;

import java.io.DataInputStream;
import java.io.IOException;
import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public class UI_InputBox extends UI_Super implements IViewText {
    private int BoxBoundColor;
    private int BoxFillColor;
    boolean IsFocus;
    String ShowString;
    byte actionType;
    private int crntDrawCursor;
    byte inputType;
    private int intputFouce;
    public byte leng;
    private int maxDrawWidth;
    private byte showOnTick;
    private int stringColor;
    private int stringColorFocus;

    /* renamed from: ui */
    private GameUI f1666ui;

    /* renamed from: xx */
    String f1667xx;

    public UI_InputBox(GameUI gameUI) {
        super(gameUI);
        this.actionType = (byte) 0;
        this.inputType = (byte) 1;
        this.ShowString = "";
        this.showOnTick = (byte) 40;
        this.f1667xx = "******************";
        this.IsFocus = false;
        this.crntDrawCursor = 0;
        this.maxDrawWidth = 0;
        this.f1666ui = gameUI;
        this.type = (byte) 2;
    }

    public void clearAction() {
    }

    public void clearInput() {
        GameCanvasController.getInputText().clearText();
        GameCanvasController.getInputText().enable = false;
        GameCanvasController.getInputText().text = null;
    }

    @Override // com.t4game.UI_Super
    public void draw(Graphics graphics, short s) {
        GameCanvasController.getInputText().paint(graphics);
        graphics.setClip(this.f1685x, this.f1686y - s, this.f1684w, this.f1679h);
        if (this.showOnTick < 40) {
            this.showOnTick = (byte) (this.showOnTick + 1);
        }
        UIPainter.getInstance().drawPanel((byte) 20, this.f1685x, this.f1686y - s, this.f1684w, this.f1679h);
        if (this.IsFocus) {
            if (this.maxDrawWidth <= 0) {
                GameUI gameUI = this.f1666ui;
                if (GameUI.tick % 6 < 3) {
                    int length = this.inputType == 2 ? (this.ShowString.length() * UtilString.stringWidth("*")) + 4 : UtilString.stringWidth(this.ShowString) + 4;
                    graphics.setColor(this.intputFouce);
                    graphics.fillRect(length + this.f1685x, (this.f1686y - s) + 3, 2, (this.f1679h - 6) - 6);
                }
            } else if (this.crntDrawCursor < this.maxDrawWidth) {
                this.crntDrawCursor++;
            } else {
                this.crntDrawCursor = 0;
            }
        }
        if (this.inputType != 2) {
            UtilGraphics.drawString(this.ShowString, (this.f1685x + 4) - this.crntDrawCursor, (this.f1686y - s) - 2, Defaults.TOP_LEFT, -1, this.IsFocus ? this.stringColorFocus : this.stringColor, graphics);
        } else if (this.showOnTick < 40) {
            UtilGraphics.drawString(this.f1667xx.substring(0, this.ShowString.length() > 0 ? this.ShowString.length() - 1 : 0) + (this.ShowString.length() >= 1 ? this.ShowString.substring(this.ShowString.length() - 1) : ""), this.f1685x + 4, (this.f1686y - s) - 2, Defaults.TOP_LEFT, -1, this.IsFocus ? this.stringColorFocus : this.stringColor, graphics);
        } else {
            UtilGraphics.drawString(this.f1667xx.substring(0, this.ShowString.length()), this.f1685x + 4, (this.f1686y - s) - 2, Defaults.TOP_LEFT, -1, this.IsFocus ? this.stringColorFocus : this.stringColor, graphics);
        }
        this.f1666ui.resetClip(graphics);
    }

    @Override // com.t4game.UI_Super
    public void init(DataInputStream dataInputStream) {
        try {
            super.init(dataInputStream);
            this.actionType = dataInputStream.readByte();
            this.inputType = dataInputStream.readByte();
            this.leng = dataInputStream.readByte();
            dataInputStream.readByte();
            dataInputStream.readByte();
            dataInputStream.readByte();
            dataInputStream.readByte();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override // com.t4game.UI_Super
    public void initSkin() {
        this.intputFouce = ClientPalette.uiinputbox_intputFouce;
        this.BoxBoundColor = 5663290;
        this.BoxFillColor = 2437423;
        this.stringColor = ClientPalette.uiinputbox_stringColor;
        this.stringColorFocus = ClientPalette.uiinputbox_stringColorFocus;
    }

    @Override // com.t4game.UI_Super
    public void keyEvent(int i) {
        if (this.actionType != 0) {
            this.f1666ui.setFocus(this.f1680id, i);
            return;
        }
        if (GameCanvasController.getInputText().inputed && (i == -1 || i == -2)) {
            this.f1666ui.setFocus(this.f1680id, i);
        }
        GameCanvasController.getInputText().onKeyInput(i);
    }

    @Override // com.t4game.UI_Super
    public byte pointEvent(int i, int i2) {
        if (!PointerUtil.isPointerInArea(i, i2, new int[]{this.f1685x, this.f1686y - this.f1666ui.focusY, this.f1685x + this.f1684w, (this.f1686y + this.f1679h) - this.f1666ui.focusY})) {
            return (byte) -1;
        }
        if (this.focus) {
            this.f1666ui.setFocus(this.f1680id);
        }
        return this.f1680id;
    }

    @Override // com.t4game.IViewText
    public void refreshView(String str) {
        if (this.inputType == 2 && this.ShowString.length() < str.length()) {
            this.showOnTick = (byte) 0;
        }
        this.ShowString = str;
    }

    @Override // com.t4game.UI_Super
    public void release() {
    }

    @Override // com.t4game.UI_Super
    public void selfAdaption() {
    }

    @Override // com.t4game.UI_Super
    public void setFocus(boolean z) {
        if (z) {
            setInput(this.ShowString, this.inputType, this.leng);
        } else {
            clearInput();
        }
        this.IsFocus = z;
    }

    public void setInput(String str, byte b, int i) {
        GameCanvasController.getInputText().enable = true;
        GameCanvasController.getInputText().text = this;
        GameCanvasController.getInputText().setInputLength(i);
        GameCanvasController.getInputText().setText(str);
        if (b == 0) {
            GameCanvasController.getInputText().setMunLock();
        } else {
            GameCanvasController.getInputText().clearMunLock();
        }
        this.crntDrawCursor = 0;
    }

    public void setString(String str, boolean z) {
        this.ShowString = str;
        if (z) {
            GameCanvasController.getInputText().setText(str);
        }
        this.crntDrawCursor = 0;
        if (UtilString.stringWidth(this.ShowString) > this.f1684w) {
            this.maxDrawWidth = this.f1684w + 20;
        } else {
            this.maxDrawWidth = 0;
        }
    }
}
