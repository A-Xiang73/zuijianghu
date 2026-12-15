package com.t4game;

import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public class GSEObject extends GMapObject {
    private static final byte EFFECT_MAX_ROUND = 8;
    private static final byte EFFECT_MIN_ROUND = 3;
    public static final byte PLAYTYPE_GIVENFRAME = 1;
    public static final byte PLAYTYPE_LOOP = 2;
    public static final byte PLAYTYPE_ONE = 0;
    public static byte SPECIALEFFECT_SPRITE_LAYER = 7;
    private GMapObject mapObject;
    public GSEObject nextSE;
    private short nowOffsetX;
    private short nowOffsetY;
    private GObjectData objectData;
    public byte offsetH;
    public byte offsetW;
    public byte offsetX;
    public byte offsetY;
    public boolean outfitDecoration;
    public GSEData seData;
    private byte frameIndex = -1;
    private byte delayFrameNum = 0;
    public byte playFrame = 0;
    public byte playType = 0;
    private GSEItemObject[] itemHeads = new GSEItemObject[2];

    public GSEObject() {
        this.poolId = (byte) 4;
    }

    private void addItemObject(int i, GSEItemObject gSEItemObject) {
        try {
            GSEItemObject gSEItemObject2 = this.itemHeads[i];
            if (gSEItemObject2 == null) {
                this.itemHeads[i] = gSEItemObject;
                return;
            }
            GSEItemObject gSEItemObject3 = gSEItemObject2;
            GSEItemObject gSEItemObject4 = null;
            while (gSEItemObject3 != null) {
                if ((gSEItemObject3.flag2 & 15) >= (gSEItemObject.flag2 & 15)) {
                    if (gSEItemObject4 == null) {
                        this.itemHeads[i] = gSEItemObject;
                        gSEItemObject.nextSEItem = gSEItemObject3;
                        return;
                    } else {
                        gSEItemObject4.nextSEItem = gSEItemObject;
                        gSEItemObject.nextSEItem = gSEItemObject3;
                        return;
                    }
                }
                GSEItemObject gSEItemObject5 = gSEItemObject3;
                gSEItemObject3 = gSEItemObject3.nextSEItem;
                gSEItemObject4 = gSEItemObject5;
            }
            gSEItemObject4.nextSEItem = gSEItemObject;
        } catch (Exception e) {
        }
    }

    private void cleanItems() {
        for (int i = 0; i < 2; i++) {
            GSEItemObject gSEItemObject = this.itemHeads[i];
            while (gSEItemObject != null) {
                GSEItemObject gSEItemObject2 = gSEItemObject.nextSEItem;
                gSEItemObject.release();
                GDataManager.putToPool(gSEItemObject);
                gSEItemObject = gSEItemObject2;
            }
            this.itemHeads[i] = null;
        }
    }

    private void updateOffsetPos() {
        if (this.offsetW < 1 && this.offsetH < 1) {
            this.nowOffsetX = this.offsetX;
            this.nowOffsetY = this.offsetY;
            return;
        }
        this.offsetW = this.offsetW < 8 ? (byte) 8 : this.offsetW;
        this.offsetH = this.offsetH < 8 ? (byte) 8 : this.offsetH;
        if (this.nowOffsetX == 0 && this.nowOffsetX == 0) {
            this.nowOffsetX = (short) (this.offsetX + Util.random(this.offsetW));
            this.nowOffsetY = (short) (this.offsetY + Util.random(this.offsetH));
            return;
        }
        short s = this.nowOffsetX;
        short s2 = this.nowOffsetY;
        this.nowOffsetX = (short) (this.offsetX + Util.random(this.offsetW));
        this.nowOffsetY = (short) (this.offsetY + Util.random(this.offsetH));
        if (Math.abs(s - this.nowOffsetX) > 3 || Math.abs(s2 - this.nowOffsetY) > 3) {
            return;
        }
        this.nowOffsetX = (short) (s + Util.random(this.offsetW >> 1));
        this.nowOffsetY = (short) (Util.random(this.offsetH >> 1) + s2);
    }

    @Override // com.t4game.GMapObject
    public void draw(Graphics graphics) {
        int i = this.mapX - this.scene.win_x;
        int i2 = this.mapY - this.scene.win_y;
        draw(graphics, 0, i, i2);
        draw(graphics, 1, i, i2);
    }

    public void draw(Graphics graphics, int i, int i2, int i3) {
        int i4 = i2 + this.nowOffsetX;
        int i5 = i3 + this.nowOffsetY;
        for (GSEItemObject gSEItemObject = this.itemHeads[i]; gSEItemObject != null; gSEItemObject = gSEItemObject.nextSEItem) {
            if (this.seData.suportHV) {
                gSEItemObject.draw(graphics, i4, i5, this.mirrorH, this.mirrorV);
            } else {
                gSEItemObject.draw(graphics, i4, i5);
            }
        }
    }

    @Override // com.t4game.GMapObject
    public void drawButtom(Graphics graphics) {
    }

    @Override // com.t4game.GMapObject
    public void drawName(Graphics graphics) {
    }

    public void init(GBaseSprite gBaseSprite, GSEData gSEData, GObjectData gObjectData, int i) {
        this.outfitDecoration = false;
        this.mapObject = gBaseSprite;
        this.seData = gSEData;
        this.objectData = gObjectData;
        this.scene = this.mapObject.scene;
        this.delayFrameNum = (byte) i;
    }

    @Override // com.t4game.GMapObject, com.t4game.AbstractPoolObject
    public void release() {
        super.release();
        this.seData = null;
        cleanItems();
        this.frameIndex = (byte) -1;
        this.delayFrameNum = (byte) 0;
        this.type = (byte) 0;
        this.outfitDecoration = false;
        this.offsetX = (byte) 0;
        this.offsetY = (byte) 0;
        this.offsetW = (byte) 0;
        this.offsetH = (byte) 0;
        this.mapObject = null;
        this.nowOffsetX = (short) 0;
        this.nowOffsetY = (short) 0;
        this.nextSE = null;
        this.objectData = null;
        this.mirrorH = false;
        this.mirrorV = false;
    }

    public void reset() {
        cleanItems();
        this.frameIndex = (byte) -1;
    }

    public void setOffsetPos(int i, int i2, int i3, int i4) {
        this.offsetX = (byte) i;
        this.offsetY = (byte) i2;
        this.offsetW = (byte) i3;
        this.offsetH = (byte) i4;
        updateOffsetPos();
    }

    public boolean settingsEffectVisible() {
        if (this.outfitDecoration) {
            return Defaults.testOpenSystemSet((byte) 2, (byte) 9);
        }
        return true;
    }

    @Override // com.t4game.GMapObject
    public byte update() {
        if (this.seData == null || this.objectData == null) {
            return (byte) 0;
        }
        if (this.delayFrameNum > 0) {
            this.delayFrameNum = (byte) (this.delayFrameNum - 1);
            return (byte) 1;
        }
        if (this.playType == 0) {
            this.frameIndex = (byte) (this.frameIndex + 1);
            if (this.frameIndex >= this.seData.frameNum) {
                return (byte) 0;
            }
        } else if (this.playType == 1) {
            if (this.playFrame <= 0) {
                return (byte) 0;
            }
            this.playFrame = (byte) (this.playFrame - 1);
        } else if (this.playType == 2) {
            this.frameIndex = (byte) (this.frameIndex + 1);
            if (this.frameIndex >= this.seData.frameNum) {
                if (this.playFrame > 0) {
                    if (this.playFrame == 1) {
                        return (byte) 0;
                    }
                    this.playFrame = (byte) (this.playFrame - 1);
                }
                this.frameIndex = (byte) 0;
                updateOffsetPos();
            }
        }
        byte[][] bArr = this.seData.itemDataList[this.frameIndex];
        if ((this.seData.frameTypeList[this.frameIndex] & 1) != 0 && (this.mapObject.type == 2 || this.mapObject.type == 3)) {
            ((GSprite) this.mapObject).hitMove = true;
        }
        for (int i = 0; i < 2; i++) {
            GSEItemObject gSEItemObject = this.itemHeads[i];
            GSEItemObject gSEItemObject2 = null;
            while (gSEItemObject != null) {
                GSEItemObject gSEItemObject3 = gSEItemObject.nextSEItem;
                if (gSEItemObject.update()) {
                    gSEItemObject2 = gSEItemObject;
                } else {
                    if (gSEItemObject2 == null) {
                        this.itemHeads[i] = gSEItemObject3;
                    } else {
                        gSEItemObject2.nextSEItem = gSEItemObject3;
                    }
                    gSEItemObject.release();
                    GDataManager.putToPool(gSEItemObject);
                }
                gSEItemObject = gSEItemObject3;
            }
        }
        int length = bArr.length;
        for (int i2 = 0; i2 < length; i2++) {
            byte[] bArr2 = bArr[i2];
            GSEItemObject gSEItemObject4 = (GSEItemObject) GDataManager.getFromPool((byte) 5);
            if (gSEItemObject4.init(this, this.objectData, i2, bArr2)) {
                int i3 = gSEItemObject4.flag1 & 15;
                if (i3 != 2) {
                    if (i3 == 3) {
                        this.scene.setScreenSE(gSEItemObject4, 0);
                    } else if (i3 == 4) {
                        this.scene.setScreenSE(gSEItemObject4, 1);
                    } else if (i3 == 5) {
                        if (this.mapObject == null) {
                            gSEItemObject4.offsetX = (short) (gSEItemObject4.offsetX + (this.mapX - this.scene.screen_mapx));
                            gSEItemObject4.offsetY = (short) (gSEItemObject4.offsetY + (this.mapY - this.scene.screen_mapy));
                        } else {
                            gSEItemObject4.offsetX = (short) (gSEItemObject4.offsetX + (this.mapObject.mapX - this.scene.screen_mapx));
                            gSEItemObject4.offsetY = (short) (gSEItemObject4.offsetY + (this.mapObject.mapY - this.scene.screen_mapy));
                        }
                        this.scene.setScreenSE(gSEItemObject4, 2);
                    }
                }
                if ((gSEItemObject4.flag2 & 15) < SPECIALEFFECT_SPRITE_LAYER) {
                    addItemObject(0, gSEItemObject4);
                } else {
                    addItemObject(1, gSEItemObject4);
                }
            } else {
                gSEItemObject4.release();
                GDataManager.putToPool(gSEItemObject4);
            }
        }
        return (byte) 1;
    }
}
