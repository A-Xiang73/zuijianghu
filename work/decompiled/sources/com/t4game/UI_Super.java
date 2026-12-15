package com.t4game;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.Vector;
import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public abstract class UI_Super {
    public static final byte ACTION_BACK = 1;
    public static final byte ACTION_DOWN = 3;
    public static final byte ACTION_OK = 0;
    public static final byte ACTION_UP = 2;
    public static int tick = 0;
    Vector alignmentList;
    Vector childList;
    protected byte dnFocusIndex;
    protected boolean focus;
    public short focusY;

    /* renamed from: h */
    protected short f1679h;

    /* renamed from: id */
    protected byte f1680id;
    protected byte lfFocusIndex;
    protected byte rtFocusIndex;

    /* renamed from: rx */
    short f1681rx;

    /* renamed from: ry */
    short f1682ry;
    public byte type;

    /* renamed from: ui */
    protected UI_Super f1683ui;
    protected byte upFocusIndex;

    /* renamed from: w */
    protected short f1684w;

    /* renamed from: x */
    protected short f1685x;

    /* renamed from: y */
    protected short f1686y;
    public byte dob = -1;
    protected boolean isConfirmed = true;
    protected boolean isDrawSeparatingCharacter = false;
    protected boolean visible = true;
    protected byte gravity = 0;
    protected byte nextID = -1;
    protected boolean isEdge = false;
    protected byte depth = 0;
    public boolean highLightType = true;

    public UI_Super(UI_Super uI_Super) {
        this.f1683ui = uI_Super;
    }

    private void coordinateTransfer() {
        if (this.f1683ui == null) {
            setX(this.f1681rx);
            setY(this.f1682ry);
        } else {
            setX((short) (this.f1683ui.f1685x + this.f1681rx));
            setY((short) (this.f1683ui.f1686y + this.f1682ry));
        }
        if (isHasChild()) {
            int size = this.childList.size();
            for (byte b = 0; b < size; b = (byte) (b + 1)) {
                UI_Super uI_Super = (UI_Super) this.childList.elementAt(b);
                uI_Super.setX((short) (this.f1685x + uI_Super.f1681rx));
                uI_Super.setY((short) (this.f1686y + uI_Super.f1682ry));
                uI_Super.autoLayout();
            }
        }
    }

    private int getAlignmentValue(Alignment alignment) {
        short s = alignment.value;
        if (s >= 0) {
            return s;
        }
        switch (alignment.alignType) {
        }
        return s;
    }

    public void addChild(UI_Super uI_Super) {
        if (this.childList == null) {
            this.childList = new Vector();
        }
        this.childList.addElement(uI_Super);
    }

    public void autoLayout() {
        if (this.alignmentList == null || this.alignmentList.size() == 0) {
            return;
        }
        for (int i = 0; i < this.alignmentList.size(); i++) {
            Alignment alignment = (Alignment) this.alignmentList.elementAt(i);
            if (alignment.referenceUI.visible) {
                UI_Super uI_Super = alignment.referenceUI;
                UI_Super[] uI_SuperArr = alignment.arrayUI;
                byte b = alignment.alignType;
                int alignmentValue = getAlignmentValue(alignment);
                short s = uI_Super.f1681rx;
                short s2 = uI_Super.f1682ry;
                short s3 = uI_Super.f1684w;
                short s4 = uI_Super.f1679h;
                if (b == 11) {
                    alignment.calculateBorder();
                    int minLeft = alignment.getMinLeft();
                    int maxRight = ((s3 / 2) + 0) - (((alignment.getMaxRight() - minLeft) / 2) + minLeft);
                    for (UI_Super uI_Super2 : uI_SuperArr) {
                        if (uI_Super2.visible && uI_Super2 != uI_Super && uI_Super2.gravity == 0) {
                            uI_Super2.f1681rx = (short) (uI_Super2.f1681rx + maxRight);
                        }
                    }
                } else if (b == 10) {
                    alignment.calculateBorder();
                    int minTop = alignment.getMinTop();
                    int maxBottom = ((s4 / 2) + 0) - (((alignment.getMaxBottom() - minTop) / 2) + minTop);
                    for (UI_Super uI_Super3 : uI_SuperArr) {
                        if (uI_Super3.visible && uI_Super3 != uI_Super && uI_Super3.gravity == 0) {
                            uI_Super3.f1682ry = (short) (uI_Super3.f1682ry + maxBottom);
                        }
                    }
                } else if (b == 12) {
                    alignment.calculateBorder();
                    int minLeft2 = alignment.getMinLeft() - alignmentValue;
                    for (UI_Super uI_Super4 : uI_SuperArr) {
                        if (uI_Super4.visible && uI_Super4 != uI_Super && uI_Super4.gravity == 0) {
                            uI_Super4.f1681rx = (short) (uI_Super4.f1681rx - minLeft2);
                        }
                    }
                } else if (b == 14) {
                    alignment.calculateBorder();
                    int maxRight2 = (this.f1684w - alignment.getMaxRight()) - alignmentValue;
                    for (UI_Super uI_Super5 : uI_SuperArr) {
                        if (uI_Super5.visible && uI_Super5 != uI_Super && uI_Super5.gravity == 0) {
                            uI_Super5.f1681rx = (short) (uI_Super5.f1681rx + maxRight2);
                        }
                    }
                } else if (b == 13) {
                    alignment.calculateBorder();
                    int minTop2 = alignment.getMinTop() - alignmentValue;
                    for (UI_Super uI_Super6 : uI_SuperArr) {
                        if (uI_Super6.visible && uI_Super6 != uI_Super && uI_Super6.gravity == 0) {
                            uI_Super6.f1682ry = (short) (uI_Super6.f1682ry - minTop2);
                        }
                    }
                } else if (b == 15) {
                    alignment.calculateBorder();
                    int maxBottom2 = (this.f1679h - alignment.getMaxBottom()) - alignmentValue;
                    for (UI_Super uI_Super7 : uI_SuperArr) {
                        if (uI_Super7.visible && uI_Super7 != uI_Super && uI_Super7.gravity == 0) {
                            uI_Super7.f1682ry = (short) (uI_Super7.f1682ry + maxBottom2);
                        }
                    }
                } else {
                    short s5 = s;
                    short s6 = s4;
                    short s7 = s3;
                    short s8 = s2;
                    for (UI_Super uI_Super8 : uI_SuperArr) {
                        if (uI_Super8.visible && uI_Super8 != uI_Super) {
                            if (b == 0 && uI_Super8.gravity == 0) {
                                uI_Super8.f1681rx = s5;
                            }
                            if (b == 1 && uI_Super8.gravity == 0) {
                                uI_Super8.f1681rx = (short) ((s7 - uI_Super8.f1684w) + s5);
                            }
                            if (b == 2 && uI_Super8.gravity == 0) {
                                uI_Super8.f1681rx = (short) (((s7 - uI_Super8.f1684w) / 2) + s5);
                            }
                            if (b == 4 && uI_Super8.gravity == 0) {
                                uI_Super8.f1682ry = s8;
                            }
                            if (b == 5 && uI_Super8.gravity == 0) {
                                uI_Super8.f1682ry = (short) ((s6 - uI_Super8.f1679h) + s8);
                            }
                            if (b == 6 && uI_Super8.gravity == 0) {
                                uI_Super8.f1682ry = (short) (((s6 - uI_Super8.f1679h) / 2) + s8);
                            }
                            if (b == 3 && uI_Super8.gravity == 0) {
                                uI_Super8.f1681rx = (short) (s5 + s7 + alignmentValue);
                                s5 = (short) (s7 + alignmentValue + s5);
                                s7 = uI_Super8.f1684w;
                            }
                            if (b == 7 && uI_Super8.gravity == 0) {
                                uI_Super8.f1682ry = (short) (s8 + s6 + alignmentValue);
                                s8 = (short) (s6 + alignmentValue + s8);
                                s6 = uI_Super8.f1679h;
                            }
                            if (b == 8 && uI_Super8.gravity == 0) {
                                uI_Super8.f1684w = s7;
                            }
                            if (b == 9 && uI_Super8.gravity == 0) {
                                uI_Super8.f1679h = s6;
                            }
                        }
                    }
                }
            }
        }
        coordinateTransfer();
    }

    @Override // 
    /* renamed from: clone, reason: merged with bridge method [inline-methods] */
    public UI_Super mo1677clone() {
        return null;
    }

    protected UI_Super copyFields(UI_Super uI_Super) {
        if (uI_Super != null) {
            uI_Super.f1685x = this.f1685x;
            uI_Super.f1686y = this.f1686y;
            uI_Super.f1684w = this.f1684w;
            uI_Super.f1679h = this.f1679h;
            uI_Super.isConfirmed = this.isConfirmed;
            uI_Super.isDrawSeparatingCharacter = this.isDrawSeparatingCharacter;
            uI_Super.highLightType = this.highLightType;
            uI_Super.f1680id = this.f1680id;
            uI_Super.type = this.type;
            uI_Super.f1683ui = this.f1683ui;
            uI_Super.focus = this.focus;
            uI_Super.upFocusIndex = this.upFocusIndex;
            uI_Super.dnFocusIndex = this.dnFocusIndex;
            uI_Super.lfFocusIndex = this.lfFocusIndex;
            uI_Super.rtFocusIndex = this.rtFocusIndex;
        }
        return uI_Super;
    }

    public void draw(Graphics graphics, short s) {
        if (FrameClock.isLogicFrame()) {
            if (tick < 16777215) {
                tick++;
            } else {
                tick = 0;
            }
        }
    }

    protected void drawSeparatingCharacter(Graphics graphics, short s) {
        if (this.isDrawSeparatingCharacter) {
            graphics.setColor(ClientPalette.FBBodyFontColor);
            graphics.fillRect(this.f1685x, (this.f1686y - s) + this.f1679h, Defaults.CANVAS_W - (this.f1685x << 1), 2);
        }
    }

    public byte getDepth() {
        return this.depth;
    }

    public byte getDnFocusIndex() {
        return this.dnFocusIndex;
    }

    public byte getLfFocusIndex() {
        return this.lfFocusIndex;
    }

    public byte getNextID() {
        return this.nextID;
    }

    public byte getRtFocusIndex() {
        return this.rtFocusIndex;
    }

    public UI_Super getUi() {
        return this.f1683ui;
    }

    public byte getUpFocusIndex() {
        return this.upFocusIndex;
    }

    public void init(DataInputStream dataInputStream) throws IOException {
        if (dataInputStream == null) {
            return;
        }
        this.f1680id = dataInputStream.readByte();
        this.f1685x = dataInputStream.readShort();
        this.f1686y = dataInputStream.readShort();
        this.f1684w = dataInputStream.readShort();
        this.f1679h = dataInputStream.readShort();
        this.focus = dataInputStream.readBoolean();
        if (this.focus) {
            this.upFocusIndex = dataInputStream.readByte();
            this.dnFocusIndex = dataInputStream.readByte();
            this.lfFocusIndex = dataInputStream.readByte();
            this.rtFocusIndex = dataInputStream.readByte();
        }
    }

    public void initSkin() {
    }

    public boolean isEdge() {
        return this.isEdge;
    }

    public boolean isHasChild() {
        return this.childList != null && this.childList.size() > 0;
    }

    public abstract void keyEvent(int i);

    public abstract byte pointEvent(int i, int i2);

    public abstract void release();

    public abstract void selfAdaption();

    public void setAlignment(byte b, UI_Super uI_Super, UI_Super[] uI_SuperArr, short s) {
        if (this.alignmentList == null) {
            this.alignmentList = new Vector();
        }
        this.alignmentList.addElement(new Alignment(b, uI_Super, uI_SuperArr, s));
    }

    public void setDepth(byte b) {
        this.depth = b;
    }

    public void setDnFocusIndex(byte b) {
        this.dnFocusIndex = b;
    }

    public void setEdge(boolean z) {
        this.isEdge = z;
    }

    public abstract void setFocus(boolean z);

    public void setLfFocusIndex(byte b) {
        this.lfFocusIndex = b;
    }

    public void setNextID(byte b) {
        this.nextID = b;
    }

    public void setRtFocusIndex(byte b) {
        this.rtFocusIndex = b;
    }

    public void setSeparatingCharacter(boolean z) {
        this.isDrawSeparatingCharacter = z;
    }

    public void setUpFoucsIndex(byte b) {
        this.upFocusIndex = b;
    }

    public void setX(short s) {
        this.f1685x = s;
    }

    public void setY(short s) {
        this.f1686y = s;
    }
}
