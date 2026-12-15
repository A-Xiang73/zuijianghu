package com.t4game;

import android.graphics.Canvas;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/* loaded from: classes.dex */
public class MapBuffer {
    private static final int MOVE_DOWN = 2;
    private static final int MOVE_LEFT = 4;
    private static final int MOVE_NO = 0;
    private static final int MOVE_RIGHT = 8;
    private static final int MOVE_UP = 1;
    private static Canvas displayCanvas;
    private static int displayGeneration;
    private static Image displayImage;
    private static int displayRefX;
    private static int displayRefY;
    private static Image imgMapBuf;

    /* renamed from: GH */
    private int f1581GH;

    /* renamed from: GW */
    private int f1582GW;
    private Graphics mapBuf_g;
    private GScene scene;
    private int sceneId;
    private static int bufW = 0;
    private static int bufH = 0;
    private static int bufx = -1;
    private static int bufy = -1;
    private static int refX = 0;
    private static int refY = 0;
    private static int oldRefX = 0;
    private static int oldRefY = 0;
    private static int bufDx = 0;
    private static int bufDy = 0;

    public MapBuffer(GScene gScene) {
        this.sceneId = -1;
        this.f1582GW = 16;
        this.f1581GH = 16;
        this.scene = gScene;
        this.sceneId = -1;
        this.f1582GW = gScene.f1547GW;
        this.f1581GH = gScene.f1546GH;
    }

    private void bufXYUpdata(int i, int i2) {
        if (getFlogX(i) != 0) {
            bufx = i;
        }
        if (getFlogY(i2) != 0) {
            bufy = i2;
        }
    }

    private void copyAreaToMapBuffer(int i, int i2, int i3, int i4, int i5, int i6, int i7) {
        if (i4 == 0 || i5 == 0) {
            return;
        }
        boolean z = (i3 & 2) != 0;
        boolean z2 = (i3 & 8) != 0;
        int leftW = getLeftW(z2, i6, i4);
        int upH = getUpH(z, i7, i5);
        int destLeftX = getDestLeftX(z2, i6, i4, leftW);
        int destUpY = getDestUpY(z, i7, i5, upH);
        this.scene.drawArea(this.mapBuf_g, destLeftX, destUpY, i, i2, leftW, upH);
        if (i4 > leftW) {
            this.scene.drawArea(this.mapBuf_g, 0, destUpY, i + leftW, i2, i4 - leftW, upH);
        }
        if (i5 > upH) {
            this.scene.drawArea(this.mapBuf_g, destLeftX, 0, i, i2 + upH, leftW, i5 - upH);
        }
        if (i4 <= leftW || i5 <= upH) {
            return;
        }
        this.scene.drawArea(this.mapBuf_g, 0, 0, i + leftW, i2 + upH, i4 - leftW, i5 - upH);
    }

    private int getDestLeftX(boolean z, int i, int i2, int i3) {
        return z ? i3 == i2 ? i - i3 : bufW - i3 : i;
    }

    private int getDestUpY(boolean z, int i, int i2, int i3) {
        return z ? i3 == i2 ? i - i3 : bufH - i3 : i;
    }

    /* JADX WARN: Code restructure failed: missing block: B:20:0x0025, code lost:
    
        if (r2 == null) goto L18;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static javax.microedition.lcdui.Image getDisplayImage(javax.microedition.lcdui.Image r13, int r14, int r15) {
        /*
            r0 = r14 | r15
            if (r0 != 0) goto L5
            return r13
        L5:
            android.graphics.Bitmap r0 = r13.getBitmap()
            javax.microedition.lcdui.Image r2 = com.t4game.MapBuffer.displayImage
            int r3 = android.os.Build.VERSION.SDK_INT
            r1 = 12
            if (r3 < r1) goto L24
            int r1 = r0.getGenerationId()
            if (r2 == 0) goto L27
            int r3 = com.t4game.MapBuffer.displayGeneration
            if (r1 != r3) goto L47
            int r3 = com.t4game.MapBuffer.displayRefX
            if (r14 != r3) goto L47
            int r3 = com.t4game.MapBuffer.displayRefY
            if (r15 != r3) goto L47
            return r2
        L24:
            r1 = -1
            if (r2 != 0) goto L47
        L27:
            int r5 = r0.getWidth()
            int r6 = r0.getHeight()
            javax.microedition.lcdui.Image r2 = javax.microedition.lcdui.Image.createImage(r5, r6)
            android.graphics.Bitmap r3 = r2.getBitmap()
            int r5 = r0.getDensity()
            r3.setDensity(r5)
            android.graphics.Canvas r4 = new android.graphics.Canvas
            r4.<init>(r3)
            com.t4game.MapBuffer.displayCanvas = r4
            com.t4game.MapBuffer.displayImage = r2
        L47:
            r3 = -1
            com.t4game.MapBuffer.displayRefX = r3
            android.graphics.Bitmap r3 = r2.getBitmap()
            r12 = 0
            r3.eraseColor(r12)
            android.graphics.Canvas r4 = com.t4game.MapBuffer.displayCanvas
            int r5 = r0.getWidth()
            int r6 = r0.getHeight()
            int r7 = -r14
            float r7 = (float) r7
            int r8 = -r15
            float r8 = (float) r8
            int r9 = r5 - r14
            float r9 = (float) r9
            int r10 = r6 - r15
            float r10 = (float) r10
            r11 = 0
            r4.drawBitmap(r0, r7, r8, r11)
            r4.drawBitmap(r0, r9, r8, r11)
            r4.drawBitmap(r0, r7, r10, r11)
            r4.drawBitmap(r0, r9, r10, r11)
            com.t4game.MapBuffer.displayGeneration = r1
            com.t4game.MapBuffer.displayRefX = r14
            com.t4game.MapBuffer.displayRefY = r15
            return r2
        */
        throw new UnsupportedOperationException("Method not decompiled: com.t4game.MapBuffer.getDisplayImage(javax.microedition.lcdui.Image, int, int):javax.microedition.lcdui.Image");
    }

    private int getFlogX(int i) {
        int winDx = getWinDx(i);
        if (winDx < 0) {
            return 4;
        }
        return winDx > 0 ? 8 : 0;
    }

    private int getFlogY(int i) {
        int winDy = getWinDy(i);
        if (winDy < 0) {
            return 1;
        }
        return winDy > 0 ? 2 : 0;
    }

    private int getLeftW(boolean z, int i, int i2) {
        int i3 = z ? i : bufW - i;
        return i2 <= i3 ? i2 : z ? i2 - i3 : i3;
    }

    private int getUpH(boolean z, int i, int i2) {
        int i3 = z ? i : bufH - i;
        return i2 <= i3 ? i2 : z ? i2 - i3 : i3;
    }

    private int getWinDx(int i) {
        return i - bufx;
    }

    private int getWinDy(int i) {
        return i - bufy;
    }

    private void horizontalUpdata(int i, int i2) {
        int flogX = getFlogX(i);
        if (flogX == 0) {
            return;
        }
        int flogY = getFlogY(i2);
        int abs = Math.abs(getWinDx(i));
        int abs2 = Math.abs(getWinDy(i2));
        copyAreaToMapBuffer(4 == flogX ? i : (bufW + i) - abs, 1 == flogY ? i2 + abs2 : i2, flogX | 0, abs, flogY == 0 ? bufH : bufH - abs2, (8 == flogX && refX == 0) ? bufW : refX, 1 == flogY ? (refY + abs2) % bufH : refY);
    }

    private boolean isAllBufupdata(int i, int i2) {
        return (bufx == -1 && bufy == -1) || Math.abs(i - bufx) > bufW || Math.abs(i2 - bufy) > bufH;
    }

    private void mapDxDyUpdata(int i, int i2) {
        bufDx = (-i) % this.f1582GW;
        bufDy = (-i2) % this.f1581GH;
    }

    private void obliqueUpdata(int i, int i2) {
        int flogX = getFlogX(i);
        int flogY = getFlogY(i2);
        if (flogX == 0 || flogY == 0) {
            return;
        }
        int abs = Math.abs(getWinDx(i));
        int abs2 = Math.abs(getWinDy(i2));
        copyAreaToMapBuffer(4 == flogX ? i : (bufW + i) - abs, 1 == flogY ? i2 : (bufH + i2) - abs2, flogY | flogX, abs, abs2, (8 == flogX && refX == 0) ? bufW : refX, (2 == flogY && refY == 0) ? bufH : refY);
    }

    private void refXYUpdata(int i, int i2) {
        int winDx = getWinDx(i);
        if (winDx < 0 || winDx > 0) {
            oldRefX = refX;
            refX = ((winDx + oldRefX) + bufW) % bufW;
        }
        int winDy = getWinDy(i2);
        if (winDy < 0 || winDy > 0) {
            oldRefY = refY;
            refY = ((winDy + oldRefY) + bufH) % bufH;
        }
    }

    private void setClipImage(Graphics graphics, Image image, int i, int i2, int i3, int i4, int i5, int i6) {
        if (i3 == 0 || i4 == 0) {
            return;
        }
        UtilGraphics.drawImageRegion(graphics, image, i, i2, i3, i4, 0, i5, i6, Defaults.TOP_LEFT);
    }

    private void updataAllBuffer(int i, int i2) {
        refX = 0;
        refY = 0;
        oldRefX = 0;
        oldRefY = 0;
        bufx = (i / this.f1582GW) * this.f1582GW;
        bufy = (i2 / this.f1581GH) * this.f1581GH;
        mapDxDyUpdata(i, i2);
        this.scene.drawArea(this.mapBuf_g, 0, 0, i, i2, bufW, bufH);
    }

    private void verticalUpdata(int i, int i2) {
        int flogY = getFlogY(i2);
        if (flogY == 0) {
            return;
        }
        int flogX = getFlogX(i);
        int abs = Math.abs(getWinDx(i));
        int abs2 = Math.abs(getWinDy(i2));
        copyAreaToMapBuffer(4 == flogX ? i + abs : i, 1 == flogY ? i2 : (bufH + i2) - abs2, flogY | 0, flogY == 0 ? bufW : bufW - abs, abs2, 4 == flogX ? refX + abs : refX, (2 == flogY && refY == 0) ? bufH : refY);
    }

    public void drawScreen(Graphics graphics) {
        Image image = imgMapBuf;
        if (image == null) {
            return;
        }
        Image displayImage2 = getDisplayImage(image, refX, refY);
        GScene gScene = this.scene;
        setClipImage(graphics, displayImage2, 0, 0, bufW, bufH, (bufDx + gScene.win_x) - gScene.screen_mapx, (bufDy + gScene.win_y) - gScene.screen_mapy);
    }

    public void initBuf(int i, int i2) {
        if (imgMapBuf == null) {
            if (Defaults.CANVAS_W % this.f1582GW == 0) {
                bufW = Defaults.CANVAS_W + this.f1582GW;
            } else {
                bufW = Defaults.CANVAS_W / this.f1582GW;
                bufW = (bufW + 2) * this.f1582GW;
            }
            int i3 = Defaults.CANVAS_H;
            if (i3 % this.f1581GH == 0) {
                bufH = i3 + this.f1581GH;
            } else {
                bufH = i3 / this.f1581GH;
                bufH = (bufH + 2) * this.f1581GH;
            }
            bufW = (this.f1582GW * 4) + bufW;
            bufH = (this.f1581GH * 4) + bufH;
            imgMapBuf = Image.createImage(bufW, bufH);
            this.mapBuf_g = imgMapBuf.getGraphics();
        }
        this.sceneId = -1;
        updataMapBuffer(i, i2);
    }

    public void releaseImgBuffer() {
        this.mapBuf_g = null;
        imgMapBuf = null;
        displayImage = null;
        displayCanvas = null;
    }

    public void updataMapBuffer(int i, int i2) {
        int max = Math.max(0, i - 40);
        int max2 = Math.max(0, i2 - 40);
        if (this.sceneId != this.scene.intId) {
            updataAllBuffer(max, max2);
            this.sceneId = this.scene.intId;
        } else {
            if (isAllBufupdata(max, max2)) {
                updataAllBuffer(max, max2);
            } else {
                int i3 = (max / this.f1582GW) * this.f1582GW;
                int i4 = (max2 / this.f1581GH) * this.f1581GH;
                refXYUpdata(i3, i4);
                horizontalUpdata(i3, i4);
                verticalUpdata(i3, i4);
                obliqueUpdata(i3, i4);
                bufXYUpdata(i3, i4);
            }
            mapDxDyUpdata(max, max2);
        }
        bufDx = bufx - i;
        bufDy = bufy - i2;
    }
}
