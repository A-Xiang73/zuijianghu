package com.t4game;

import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/* loaded from: classes.dex */
public class Icon implements IDrawable {
    private byte gridStyle;
    private short iconId;

    /* renamed from: id */
    private short f1574id;
    private Image image;
    private byte level;
    private String nameString;

    /* renamed from: on */
    private boolean f1575on;
    private byte state;

    public static boolean isMatched(Icon icon, Icon icon2) {
        return icon.gridStyle == icon2.gridStyle;
    }

    public static void releaseArray(Icon[] iconArr) {
        for (int i = 0; iconArr != null && i < iconArr.length; i++) {
            if (iconArr[i] != null) {
                iconArr[i].release();
                iconArr[i] = null;
            }
        }
    }

    public static void releaseArrays(Icon[][] iconArr) {
        for (int i = 0; iconArr != null && i < iconArr.length; i++) {
            releaseArray(iconArr[i]);
        }
    }

    public static void setNotActivated(Icon[][] iconArr, short s) {
        for (int i = 0; iconArr != null && i < iconArr.length; i++) {
            for (int i2 = 0; iconArr[i] != null && i2 < iconArr[i].length; i2++) {
                if (iconArr[i][i2] != null && s == iconArr[i][i2].getId()) {
                    iconArr[i][i2].setActivated(false);
                }
            }
        }
    }

    @Override // com.t4game.IDrawable
    public void draw(Graphics graphics, int i, int i2) {
        UtilGraphics.drawBlocksImg(graphics, this.gridStyle, i, i2);
        if (isActivated()) {
            UtilGraphics.drawBlocksImg(graphics, (byte) 0, i, i2);
        }
        if (this.image == null) {
            return;
        }
        int width = i + ((28 - this.image.getWidth()) >> 1);
        int height = i2 + ((28 - this.image.getHeight()) >> 1);
        if (this.f1575on) {
            graphics.drawImage(this.image, width, height, 0);
        } else {
            UtilGraphics.drawImageBlackWhite(this.image, graphics, width, height, 0, 0, this.image.getWidth(), this.image.getHeight());
        }
    }

    @Override // com.t4game.IDrawable
    public void drawDownInfo(Graphics graphics, int i, int i2) {
        if (this.level > 0) {
            UtilGraphics.showNumberNormal(i, i2 - 10, this.level, graphics);
        }
    }

    @Override // com.t4game.IDrawable
    public void drawLeftInfo(Graphics graphics, int i, int i2) {
    }

    @Override // com.t4game.IDrawable
    public void drawRightInfo(Graphics graphics, int i, int i2) {
    }

    public void equip(Icon icon) {
        if (icon == null) {
            return;
        }
        this.image = icon.image;
        this.state = icon.state;
        this.f1574id = icon.f1574id;
        this.iconId = icon.iconId;
        this.level = icon.level;
        this.f1575on = icon.f1575on;
        this.nameString = icon.nameString;
        icon.setActivated(true);
    }

    @Override // com.t4game.IDrawable
    public int getHeight() {
        return 0;
    }

    public short getIconId() {
        return this.iconId;
    }

    public short getId() {
        return this.f1574id;
    }

    public byte getLevel() {
        return this.level;
    }

    public String getNameString() {
        return this.nameString;
    }

    @Override // com.t4game.IDrawable
    public int getWidth() {
        return 0;
    }

    public void init(short s, short s2, String str, byte b, byte b2, byte b3) {
        this.f1574id = s;
        this.iconId = s2;
        this.nameString = str;
        this.level = b;
        this.gridStyle = b2;
        this.state = b3;
        if (this.iconId > 0) {
            this.image = Util.getImageFromPngGroup(this.iconId);
        }
        switch (b3) {
            case 0:
                this.f1575on = false;
                break;
            case 1:
            case 2:
                this.f1575on = true;
                break;
        }
    }

    public boolean isActivated() {
        return this.state == 2;
    }

    public boolean isOn() {
        return this.f1575on;
    }

    public void read(IoBuffer ioBuffer) {
        init(ioBuffer.getShort(), ioBuffer.getShort(), ioBuffer.getString(), ioBuffer.getByte(), ioBuffer.getByte(), ioBuffer.getByte());
    }

    public void release() {
        this.image = null;
        this.nameString = null;
    }

    public void setActivated(boolean z) {
        this.state = z ? (byte) 2 : (byte) 1;
    }

    public void setLevel(byte b) {
        this.level = b;
    }

    public void unequip() {
        this.image = null;
        this.state = (byte) -1;
        this.f1574id = (short) -1;
        this.iconId = (short) -1;
        this.level = (byte) 0;
        this.f1575on = false;
        this.nameString = null;
    }
}
