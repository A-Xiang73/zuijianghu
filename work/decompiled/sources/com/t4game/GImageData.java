package com.t4game;

import android.graphics.Canvas;
import com.t4game.mmorpg.dreamgame.Constants;
import java.io.InputStream;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/* loaded from: classes.dex */
public class GImageData extends GBaseData {
    public static final byte TYPE_CLIP = 1;
    public static final byte TYPE_CLIP_2 = 4;
    public static final byte TYPE_IMAGETILE = 2;
    public static final byte TYPE_TILE = 0;
    public byte[][] clipAnimDatas;
    public byte[] clipAnimIndex;
    public byte[][] clipConnectDatas;
    public byte[][] clipConnectEffect;
    public byte[] clips;
    public byte imageType;
    public Image img;
    public short xnum;
    public byte ynum;
    public short img_w = 0;
    public short img_h = 0;
    public Image[] tileImageList = null;
    public byte tileW = 20;
    public byte tileH = 20;

    public GImageData() {
        this.type = GDataManager.DATATYPE_IMAGE;
        this.poolId = (byte) 7;
    }

    private final void drawClip1(Graphics graphics, int i, int i2, int i3, boolean z, boolean z2, byte b) {
        int i4 = i * 6;
        int i5 = this.clips[i4 + 2] & Byte.MAX_VALUE;
        int i6 = this.clips[i4 + 3] & 255;
        if (i5 > 2 || i6 > 2) {
            int i7 = (z ? 2 : 0) + (z2 ? 1 : 0);
            int i8 = this.clips[i4] & 255;
            int i9 = this.clips[i4 + 1] & 255;
            int i10 = z ? (-(i5 - 1)) - this.clips[i4 + 4] : this.clips[i4 + 4];
            int i11 = z2 ? (-(i6 - 1)) - this.clips[i4 + 5] : this.clips[i4 + 5];
            if (graphics.canvas.quickReject(i2 + i10, i3 + i11, r2 + i5, r8 + i6, Canvas.EdgeType.AA)) {
                return;
            }
            if (b <= 0) {
                UtilGraphics.drawImageRegion(graphics, this.img, i8, i9, i5, i6, i7, i2 + i10, i3 + i11, 20);
            } else {
                UtilGraphics.drawAlphaRegion(1073741824, graphics, this.img, i2 + i10, i3 + i11, i8, i9, i5, i6, i7);
            }
        }
    }

    private void initTileImageList() {
        Image[] imageArr = new Image[this.ynum * this.xnum];
        for (byte b = 0; b < this.ynum; b = (byte) (b + 1)) {
            for (byte b2 = 0; b2 < this.xnum; b2 = (byte) (b2 + 1)) {
                imageArr[(this.xnum * b) + b2] = getTileImage(b2, b, null, 0);
            }
        }
        this.tileImageList = imageArr;
        this.img = null;
    }

    public final void drawClip(Graphics graphics, int i, int i2, int i3, byte b) {
        if (this.state == 3 && this.img != null) {
            if ((this.imageType == 1 || i < this.xnum) && this.clips != null) {
                int i4 = i * 6;
                int i5 = this.clips[i4 + 2] & Byte.MAX_VALUE;
                int i6 = this.clips[i4 + 3] & 255;
                if (i5 > 2 || i6 > 2) {
                    UtilGraphics.drawImageRegion(graphics, this.img, this.clips[i4] & 255, this.clips[i4 + 1] & 255, i5, i6, b, i2 + 0, i3 + 0, 20);
                }
            }
        }
    }

    public final void drawClip(Graphics graphics, int i, int i2, int i3, boolean z, boolean z2, byte b) {
        boolean z3 = false;
        if (this.state != 3 || this.img == null || this.clips == null) {
            return;
        }
        if ((this.imageType == 1 || this.imageType == 4) && i < this.xnum) {
            int i4 = i * 6;
            if ((this.clips[i4 + 2] & 255 & 128) == 0) {
                drawClip1(graphics, i, i2, i3, z, z2, b);
                return;
            }
            int i5 = this.clips[i4 + 4] & 255;
            boolean z4 = (this.clips[i4 + 5] & Constants.REWARD_TYPE_GOODCOIN) != 0;
            boolean z5 = (this.clips[i4 + 5] & 64) != 0;
            boolean z6 = z ? !z5 : z5;
            if (!z2) {
                z3 = z4;
            } else if (!z4) {
                z3 = true;
            }
            drawClip1(graphics, i5, i2, i3, z6, z3, b);
        }
    }

    public final void drawTile(Graphics graphics, int i, int i2, int i3, int i4, boolean z, boolean z2) {
        Image image;
        if (this.state == 3 && this.imageType != 1) {
            if (this.tileImageList == null) {
                if (this.img != null) {
                    UtilGraphics.drawImageRegion(graphics, this.img, i * this.tileW, i2 * this.tileH, this.tileW, this.tileH, (z ? 2 : 0) + (z2 ? 1 : 0), i3, i4, Defaults.TOP_LEFT);
                }
            } else {
                if ((this.xnum * i2) + i >= this.tileImageList.length || (image = this.tileImageList[(this.xnum * i2) + i]) == null) {
                    return;
                }
                UtilGraphics.drawImage(graphics, image, i3, i4, z, z2);
            }
        }
    }

    public final Image getTileImage(int i, int i2) {
        int[] iArr = new int[this.tileW * this.tileH];
        this.img.getRGB(iArr, 0, this.tileW, this.tileW * i, this.tileH * i2, this.tileW, this.tileH);
        return Image.createRGBImage(iArr, this.tileW, this.tileH, true);
    }

    public final Image getTileImage(int i, int i2, int[] iArr, int i3) {
        if (this.tileImageList != null) {
            if (iArr != null) {
                int[] iArr2 = new int[this.tileImageList[(this.xnum * i2) + i].getWidth() * this.tileImageList[(this.xnum * i2) + i].getHeight()];
                this.tileImageList[(this.xnum * i2) + i].getRGB(iArr2, 0, this.tileImageList[(this.xnum * i2) + i].getWidth(), 0, 0, this.tileImageList[(this.xnum * i2) + i].getWidth(), this.tileImageList[(this.xnum * i2) + i].getHeight());
                iArr[i3] = iArr2[iArr2.length >> 1];
            }
            return this.tileImageList[(this.xnum * i2) + i];
        }
        int i4 = this.tileW * this.tileH;
        int[] iArr3 = new int[i4];
        Image createImage = Image.createImage(this.tileW, this.tileH);
        UtilGraphics.drawImageRegion(createImage.getGraphics(), this.img, this.tileW * i, this.tileH * i2, this.tileW, this.tileH, 0, 0, 0, 20);
        createImage.getRGB(iArr3, 0, this.tileW, 0, 0, this.tileW, this.tileH);
        for (int i5 = 0; i5 < i4; i5++) {
            if (iArr3[i5] == -1) {
                iArr3[i5] = 0;
            }
        }
        if (iArr != null) {
            iArr[i3] = iArr3[iArr3.length >> 1];
        }
        return Image.createRGBImage(iArr3, this.tileW, this.tileH, true);
    }

    public void init(int i, int i2, byte b, byte b2) {
        this.imageType = (byte) 0;
        this.xnum = (byte) i;
        this.ynum = (byte) i2;
        this.tileW = b;
        this.tileH = b2;
        this.img_w = (short) (i * b);
        this.img_h = (short) (i2 * b2);
        this.state = (byte) 3;
        this.tileImageList = new Image[this.ynum * this.xnum];
    }

    @Override // com.t4game.GBaseData
    public boolean init(InputStream inputStream) throws Exception {
        this.imageType = (byte) inputStream.read();
        if (this.imageType == 0) {
            this.xnum = (short) inputStream.read();
            this.ynum = (byte) inputStream.read();
            this.clips = null;
            this.clips = new byte[this.ynum * this.xnum];
            Util.read(inputStream, this.clips, this.ynum * this.xnum);
        } else if (this.imageType == 1) {
            int read = inputStream.read();
            if (read > 0) {
                this.clipAnimDatas = new byte[read][];
                for (int i = 0; i < read; i++) {
                    byte read2 = (byte) inputStream.read();
                    byte read3 = (byte) inputStream.read();
                    byte read4 = (byte) inputStream.read();
                    byte read5 = (byte) inputStream.read();
                    byte[] bArr = new byte[(read5 * 2) + 5];
                    Util.read(inputStream, bArr, 5, read5 * 2);
                    bArr[1] = read2;
                    bArr[2] = read3;
                    bArr[3] = read4;
                    bArr[4] = read5;
                    this.clipAnimDatas[i] = bArr;
                }
            }
            int read6 = inputStream.read();
            this.xnum = (short) read6;
            if (read6 > 0) {
                this.clips = new byte[read6 * 6];
                Util.read(inputStream, this.clips, read6 * 6);
                this.clipAnimIndex = new byte[read6];
                Util.read(inputStream, this.clipAnimIndex, read6);
            }
        } else if (this.imageType == 4) {
            int read7 = inputStream.read();
            if (read7 > 0) {
                this.clipAnimDatas = new byte[read7][];
                for (int i2 = 0; i2 < read7; i2++) {
                    byte read8 = (byte) inputStream.read();
                    byte read9 = (byte) inputStream.read();
                    byte read10 = (byte) inputStream.read();
                    byte read11 = (byte) inputStream.read();
                    byte[] bArr2 = new byte[(read11 * 2) + 5];
                    Util.read(inputStream, bArr2, 5, read11 * 2);
                    bArr2[1] = read8;
                    bArr2[2] = read9;
                    bArr2[3] = read10;
                    bArr2[4] = read11;
                    this.clipAnimDatas[i2] = bArr2;
                }
            }
            int read12 = inputStream.read();
            this.xnum = (short) read12;
            if (read12 > 0) {
                this.clips = new byte[read12 * 6];
                Util.read(inputStream, this.clips, read12 * 6);
                this.clipAnimIndex = new byte[read12];
                Util.read(inputStream, this.clipAnimIndex, read12);
            }
        } else {
            this.xnum = (short) inputStream.read();
            this.ynum = (byte) inputStream.read();
        }
        int readInt = GUtil.readInt(inputStream);
        byte[] bArr3 = new byte[readInt];
        Util.read(inputStream, bArr3, readInt);
        this.img = null;
        this.img = Image.createImage(bArr3, 0, readInt);
        this.img_w = (short) this.img.getWidth();
        this.img_h = (short) this.img.getHeight();
        if (this.imageType != 1 && this.imageType != 4) {
            this.tileW = (byte) (this.img_w / this.xnum);
            this.tileH = (byte) (this.img_h / this.ynum);
            if (this.imageType == 2) {
                initTileImageList();
            }
        }
        if (this.imageType == 4) {
            int read13 = inputStream.read();
            if (read13 > 0) {
                this.clipConnectDatas = new byte[read13][];
                for (int i3 = 0; i3 < read13; i3++) {
                    byte[] bArr4 = new byte[3];
                    Util.read(inputStream, bArr4, 3);
                    this.clipConnectDatas[i3] = bArr4;
                }
            }
            int read14 = inputStream.read();
            if (read14 > 0) {
                this.clipConnectEffect = new byte[read14][];
                for (int i4 = 0; i4 < read14; i4++) {
                    byte[] bArr5 = new byte[5];
                    Util.read(inputStream, bArr5, 5);
                    this.clipConnectEffect[i4] = bArr5;
                }
            }
        }
        inputStream.close();
        return true;
    }

    @Override // com.t4game.GBaseData, com.t4game.AbstractPoolObject
    public void release() {
        super.release();
        this.img = null;
        this.clips = null;
        if (this.tileImageList != null) {
            for (int i = 0; i < this.tileImageList.length; i++) {
                this.tileImageList[i] = null;
            }
        }
        this.tileImageList = null;
        this.clipAnimIndex = null;
        this.clipAnimDatas = (byte[][]) null;
        this.clipConnectDatas = (byte[][]) null;
        this.clipConnectEffect = (byte[][]) null;
    }

    public boolean setImage(Image image, byte b, byte b2) {
        this.img = image;
        this.img_w = (short) this.img.getWidth();
        this.img_h = (short) this.img.getHeight();
        this.xnum = (byte) (this.img_w / b);
        this.ynum = (byte) (this.img_h / b2);
        this.tileW = b;
        this.tileH = b2;
        return true;
    }
}
