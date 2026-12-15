package com.t4game;

import com.t4game.mmorpg.dreamgame.Constants;
import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public class GSEItemObject extends AbstractPoolObject {
    public int[] effectColorList;
    public byte flag1;
    public byte flag2;
    public byte flag3;
    public byte flag4;
    public GImageData imageData;
    public GSEItemObject nextSEItem;
    private GObjectData objectData;
    private GObjectData otherFrameObjectData;
    public GSEItemObject preSEItem;
    private GSEObject seObject;
    public byte nowFrameNum = -1;
    public short offsetX = 0;
    public short offsetY = 0;
    public byte objectFrameDataIndex = -1;
    public byte animDataIndex = -1;
    public boolean inited = false;

    public GSEItemObject() {
        this.poolId = (byte) 5;
    }

    public boolean draw(Graphics graphics, int i, int i2) {
        return draw(graphics, i, i2, false, false);
    }

    public boolean draw(Graphics graphics, int i, int i2, boolean z, boolean z2) {
        GScene gScene = this.seObject.scene;
        if (this.nowFrameNum == -1) {
            this.nowFrameNum = (byte) 0;
        }
        int i3 = this.flag1 & 15;
        boolean z3 = (this.flag1 & 32) > 0;
        boolean z4 = (this.flag1 & 16) > 0;
        this.offsetX = (FrameClock.isLogicFrame() && z) ? (byte) (-this.offsetX) : this.offsetX;
        this.offsetY = (FrameClock.isLogicFrame() && z2) ? (byte) (-this.offsetY) : this.offsetY;
        boolean z5 = z ? !z3 : z3;
        boolean z6 = z2 ? !z4 : z4;
        if (i3 == 0) {
            this.imageData.drawClip(graphics, this.flag3 & 255, i + this.offsetX, i2 + this.offsetY, z5, z6, (byte) 0);
            return false;
        }
        if (i3 == 1) {
            int i4 = this.objectFrameDataIndex & 255;
            if (i4 != 255 && this.objectData.isReady()) {
                this.objectData.setClip(gScene);
                this.objectData.drawObjectFrame(graphics, i4, i + this.offsetX, i2 + this.offsetY, z5, z6, null, (byte) 0, null);
                this.objectData.resetClip();
                return false;
            }
        } else if (i3 == 8) {
            int i5 = this.objectFrameDataIndex & 255;
            if (i5 != 255 && this.objectData.isReady()) {
                this.otherFrameObjectData.setClip(gScene);
                this.otherFrameObjectData.drawObjectFrame(graphics, i5, i + this.offsetX, i2 + this.offsetY, z5, z6, null, (byte) 0, null);
                this.otherFrameObjectData.resetClip();
                return false;
            }
        } else {
            if (i3 == 2) {
                this.objectData.setClip(gScene);
                this.objectData.drawAnimFrame(graphics, this.animDataIndex, this.nowFrameNum, i + this.offsetX, i2 + this.offsetY, z5, z6, null, (byte) 0);
                this.objectData.resetClip();
                return false;
            }
            if (i3 == 4) {
                int length = this.effectColorList.length;
                if (length > 0) {
                    if (length != 1) {
                        graphics.setColor(this.effectColorList[this.nowFrameNum % length]);
                        graphics.fillRect(gScene.f1550WX, gScene.f1551WY, gScene.f1549WW, gScene.f1548WH);
                        return true;
                    }
                    if (this.nowFrameNum % 2 == 0) {
                        graphics.setColor(this.effectColorList[0]);
                        graphics.fillRect(gScene.f1550WX, gScene.f1551WY, gScene.f1549WW, gScene.f1548WH);
                        return true;
                    }
                }
            } else {
                if (i3 == 5) {
                    int i6 = (this.flag3 >> 2) & 7;
                    int i7 = this.flag4 & 15;
                    int i8 = (this.flag3 >> 5) & 7;
                    int length2 = this.effectColorList.length;
                    if (length2 > 0 && i7 > 0) {
                        int i9 = GScene.WIN_DIAGONAL;
                        int i10 = this.offsetX - i9;
                        int i11 = this.offsetY - i9;
                        int i12 = Defaults.FLOATING_DIALOG_WIDTH / i7;
                        int i13 = this.nowFrameNum + 1;
                        int i14 = i13 * (i6 + ((i8 * i13) / 2));
                        int i15 = 0;
                        for (int i16 = 0; i16 < i7; i16++) {
                            graphics.setColor(this.effectColorList[i16 % length2]);
                            graphics.fillArc(i10, i11, i9 << 1, i9 << 1, i15, i14);
                            i15 += i12;
                        }
                    }
                    return false;
                }
                if (i3 == 6) {
                    int i17 = (this.flag3 >> 2) & 7;
                    int i18 = this.flag4 & 15;
                    int i19 = (this.flag3 >> 5) & 7;
                    int i20 = this.flag3 & 3;
                    int i21 = this.flag2 & 15;
                    int length3 = this.effectColorList.length;
                    if (length3 > 0 && i20 > 0) {
                        int i22 = this.nowFrameNum / i20;
                        int i23 = this.nowFrameNum % i20;
                        int i24 = i22 >= i18 ? i18 - 1 : i22;
                        if (i21 < GSEObject.SPECIALEFFECT_SPRITE_LAYER) {
                            for (int i25 = i24; i25 >= 0; i25--) {
                                int i26 = (i25 * i20) + i23 + 1;
                                int i27 = i26 * (((i26 * i19) / 2) + i17);
                                int i28 = i - i27;
                                graphics.setColor(this.effectColorList[i25 % length3]);
                                graphics.fillRect((this.offsetX + i) - i27, (i2 - 200) + this.offsetY, i27 * 2, 200);
                                graphics.fillArc((this.offsetX + i) - i27, (this.offsetY + i2) - (i27 / 2), i27 * 2, i27, 0, -180);
                            }
                        } else {
                            int i29 = (i24 * i20) + i23 + 1;
                            int i30 = i29 * (((i29 * i19) / 2) + i17);
                            graphics.setColor(this.effectColorList[i24 % length3]);
                            graphics.fillRect((this.offsetX + i) - i30, (i2 - 200) + this.offsetY, i30 * 2, 200);
                            graphics.fillArc((this.offsetX + i) - i30, (this.offsetY + i2) - (i30 / 2), i30 * 2, i30, 0, -180);
                        }
                    }
                    return false;
                }
                if (i3 == 7) {
                    int i31 = (this.flag3 >> 2) & 7;
                    int i32 = this.flag4 & 15;
                    int i33 = (this.flag3 >> 5) & 7;
                    int i34 = this.flag3 & 3;
                    int length4 = this.effectColorList.length;
                    if (length4 > 0 && i34 > 0) {
                        int i35 = this.nowFrameNum / i34;
                        int i36 = this.nowFrameNum % i34;
                        int i37 = 0;
                        while (true) {
                            int i38 = i37;
                            int i39 = i35;
                            if (i38 >= i32) {
                                break;
                            }
                            int i40 = (i39 * i34) + i36 + 1;
                            int i41 = i40 * (((i40 * i33) / 2) + i31);
                            graphics.setColor(this.effectColorList[i39 % length4]);
                            graphics.drawArc((this.offsetX + i) - i41, (this.offsetY + i2) - (i41 / 2), i41 * 2, i41, 0, Defaults.FLOATING_DIALOG_WIDTH);
                            graphics.drawArc(((this.offsetX + i) - i41) - 2, ((this.offsetY + i2) - (i41 / 2)) - 1, (i41 * 2) + 4, i41 + 2, 0, Defaults.FLOATING_DIALOG_WIDTH);
                            i35 = i39 - 1;
                            if (i35 < 0) {
                                return false;
                            }
                            i37 = i38 + 1;
                        }
                    }
                }
            }
        }
        return false;
    }

    public boolean init(GSEObject gSEObject, GObjectData gObjectData, int i, byte[] bArr) {
        this.seObject = gSEObject;
        this.objectData = gObjectData;
        int i2 = 0 + 1;
        this.flag1 = bArr[0];
        int i3 = this.flag1 & 15;
        if (this.objectData.objectType == 5) {
            this.offsetX = GUtil.readShort(bArr, i2);
            int i4 = i2 + 2;
            this.offsetY = GUtil.readShort(bArr, i4);
            i2 = i4 + 2;
        } else if (this.objectData.objectType == 2) {
            int i5 = i2 + 1;
            this.offsetX = (short) (bArr[i2] & 255);
            i2 = i5 + 1;
            this.offsetY = (short) (bArr[i5] & 255);
            if ((this.flag1 & 64) > 0) {
                this.offsetX = (short) (this.offsetX - 256);
            }
            if ((this.flag1 & Constants.REWARD_TYPE_GOODCOIN) > 0) {
                this.offsetY = (short) (this.offsetY - 256);
            }
        }
        int i6 = i2 + 1;
        this.flag2 = bArr[i2];
        if (i3 == 0) {
            int i7 = i6 + 1;
            this.imageData = this.objectData.imageDatas[bArr[i6]];
            int i8 = i7 + 1;
            this.flag3 = bArr[i7];
        } else if (i3 == 1) {
            int i9 = i6 + 1;
            this.objectFrameDataIndex = (byte) (bArr[i6] & 255);
        } else if (i3 == 8) {
            this.otherFrameObjectData = (GObjectData) GDataManager.getObjectData(GDataManager.DATATYPE_OBJECT, String.valueOf((int) GUtil.readShort(bArr, i6)), false);
            int i10 = i6 + 2;
            int i11 = i10 + 1;
            this.objectFrameDataIndex = (byte) (bArr[i10] & 255);
        } else if (i3 == 2) {
            int i12 = i6 + 1;
            byte b = bArr[i6];
            this.flag3 = (byte) ((b >> 7) & 1);
            this.animDataIndex = (byte) (b & Byte.MAX_VALUE);
        } else {
            int i13 = i6 + 1;
            this.flag3 = bArr[i6];
            int i14 = i13 + 1;
            this.flag4 = bArr[i13];
            int i15 = (this.flag4 >> 4) & 15;
            if (i15 > 0) {
                this.effectColorList = new int[i15];
                int i16 = i14;
                for (int i17 = 0; i17 < i15; i17++) {
                    this.effectColorList[i17] = GUtil.readInt(bArr, i16);
                    i16 += 4;
                }
            }
        }
        this.inited = true;
        return true;
    }

    @Override // com.t4game.AbstractPoolObject
    public void release() {
        this.seObject = null;
        this.objectData = null;
        if (this.otherFrameObjectData != null) {
            GDataManager.releaseObjectData(this.otherFrameObjectData);
        }
        this.otherFrameObjectData = null;
        this.preSEItem = null;
        this.nextSEItem = null;
        this.nowFrameNum = (byte) -1;
        this.imageData = null;
        this.effectColorList = null;
        this.inited = false;
    }

    public boolean update() {
        this.nowFrameNum = (byte) (this.nowFrameNum + 1);
        if (this.nowFrameNum >= ((this.flag2 >> 4) & 15)) {
            return false;
        }
        if ((this.flag1 & 15) == 3) {
            int i = (this.flag3 >> 2) & 7;
            int i2 = this.flag4 & 15;
            int i3 = i >> 1;
            if (i2 == 0) {
                int random = Util.random(i - i3, i + i3);
                this.offsetX = (short) Util.random(-i3, i3);
                if (this.nowFrameNum % 2 == 0) {
                    this.offsetY = (short) random;
                } else {
                    this.offsetY = (short) (-random);
                }
            } else if (i2 == 1) {
                int random2 = Util.random(i - i3, i + i3);
                this.offsetY = (short) Util.random(-i3, i3);
                if (this.nowFrameNum % 2 == 0) {
                    this.offsetX = (short) random2;
                } else {
                    this.offsetX = (short) (-random2);
                }
            } else if (i2 == 2) {
                int random3 = Util.random(i - i3, i + i3);
                int random4 = Util.random(i - i3, i + i3);
                if (this.nowFrameNum % 2 == 0) {
                    this.offsetX = (short) random3;
                    this.offsetY = (short) random4;
                } else {
                    this.offsetX = (short) (-random3);
                    this.offsetY = (short) (-random4);
                }
            } else if (i2 == 3) {
                int random5 = Util.random(i - i3, i + i3);
                int random6 = Util.random(i - i3, i + i3);
                if (this.nowFrameNum % 2 == 0) {
                    this.offsetX = (short) random5;
                    this.offsetY = (short) (-random6);
                } else {
                    this.offsetX = (short) (-random5);
                    this.offsetY = (short) random6;
                }
            }
        }
        return true;
    }
}
