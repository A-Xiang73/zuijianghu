package javax.microedition.lcdui.game;

import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/* loaded from: classes.dex */
public class Sprite extends Layer {
    public static final int TRANS_MIRROR = 2;
    public static final int TRANS_MIRROR_ROT180 = 1;
    public static final int TRANS_MIRROR_ROT270 = 4;
    public static final int TRANS_MIRROR_ROT90 = 7;
    public static final int TRANS_NONE = 0;
    public static final int TRANS_ROT180 = 3;
    public static final int TRANS_ROT270 = 6;
    public static final int TRANS_ROT90 = 5;
    private int collHeight;
    private int collWidth;
    private int collX;
    private int collY;
    private int cols;
    private int frame;
    private Image img;
    private int refX;
    private int refY;
    private int[] rgbData;
    private int[] rgbDataAux;
    private int rows;
    private int[] sequence;
    private int transform;

    public Sprite(Image image) {
        this(image, image.getWidth(), image.getHeight());
    }

    public Sprite(Image image, int i, int i2) {
        super(0, 0, i, i2, true);
        if (image.getWidth() % i != 0 || image.getHeight() % i2 != 0) {
            throw new IllegalArgumentException();
        }
        this.img = image;
        this.cols = image.getWidth() / i;
        this.rows = image.getHeight() / i2;
        this.collY = 0;
        this.collX = 0;
        this.collWidth = i;
        this.collHeight = i2;
    }

    public Sprite(Sprite sprite) {
        super(sprite.getX(), sprite.getY(), sprite.getWidth(), sprite.getHeight(), sprite.isVisible());
        this.frame = sprite.frame;
        this.sequence = sprite.sequence;
        this.refX = sprite.refX;
        this.refY = sprite.refY;
        this.cols = sprite.cols;
        this.rows = sprite.rows;
        this.transform = sprite.transform;
        this.img = sprite.img;
        this.collX = sprite.collX;
        this.collY = sprite.collY;
        this.collWidth = sprite.collWidth;
        this.collHeight = sprite.collHeight;
    }

    /* JADX WARN: Code restructure failed: missing block: B:45:0x002c, code lost:
    
        r3 = false;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private synchronized boolean collidesWith(java.lang.Object r22, int r23, int r24) {
        /*
            Method dump skipped, instructions count: 642
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: javax.microedition.lcdui.game.Sprite.collidesWith(java.lang.Object, int, int):boolean");
    }

    private synchronized boolean collidesWithPixelLevel(Object obj, int i, int i2) {
        int i3;
        int i4;
        int i5;
        int i6;
        boolean z;
        int i7;
        int i8;
        int i9;
        int i10;
        int i11;
        int i12;
        int i13;
        int i14;
        int i15;
        Sprite sprite;
        boolean z2;
        int i16;
        int i17;
        int[] iArr;
        int i18;
        int i19;
        int width;
        int i20;
        int i21;
        int i22;
        int i23;
        int i24;
        int i25 = 0;
        boolean z3 = true;
        int i26 = i2;
        int i27 = i;
        int i28 = 0;
        Sprite sprite2 = this;
        int i29 = 0;
        int i30 = 0;
        int i31 = 0;
        int i32 = 0;
        while (true) {
            if (z3) {
                if (sprite2.collX < sprite2.getWidth() && sprite2.collX + sprite2.collWidth > 0 && sprite2.collY < sprite2.getHeight() && sprite2.collY + sprite2.collHeight > 0) {
                    int i33 = sprite2.collX >= 0 ? sprite2.collX : 0;
                    int i34 = sprite2.collY >= 0 ? sprite2.collY : 0;
                    int width2 = sprite2.collX + sprite2.collWidth < sprite2.getWidth() ? (sprite2.collX + sprite2.collWidth) - i33 : sprite2.getWidth() - i33;
                    int height = sprite2.collY + sprite2.collHeight < sprite2.getHeight() ? (sprite2.collY + sprite2.collHeight) - i34 : sprite2.getHeight() - i34;
                    switch (sprite2.transform) {
                        case 0:
                            int x = i33 + sprite2.getX();
                            int y = i34 + sprite2.getY();
                            int i35 = height;
                            i21 = x;
                            i20 = i35;
                            i22 = width2;
                            width = y;
                            break;
                        case 1:
                            int x2 = i33 + sprite2.getX();
                            int height2 = (((sprite2.getHeight() - i34) - 1) + sprite2.getY()) - height;
                            int i36 = height;
                            i21 = x2;
                            i20 = i36;
                            i22 = width2;
                            width = height2;
                            break;
                        case 2:
                            int width3 = (((sprite2.getWidth() - i33) - 1) + sprite2.getX()) - width2;
                            int y2 = i34 + sprite2.getY();
                            int i37 = height;
                            i21 = width3;
                            i20 = i37;
                            i22 = width2;
                            width = y2;
                            break;
                        case 3:
                            int width4 = (((sprite2.getWidth() - i33) - 1) + sprite2.getX()) - width2;
                            int height3 = (((sprite2.getHeight() - i34) - 1) + sprite2.getY()) - height;
                            int i38 = height;
                            i21 = width4;
                            i20 = i38;
                            i22 = width2;
                            width = height3;
                            break;
                        case 4:
                            int x3 = i34 + sprite2.getX();
                            int i39 = width2;
                            width = i33 + sprite2.getY();
                            i20 = i39;
                            int i40 = height;
                            i21 = x3;
                            i22 = i40;
                            break;
                        case 5:
                            int height4 = ((sprite2.getHeight() - i34) + sprite2.getX()) - height;
                            int i41 = width2;
                            width = i33 + sprite2.getY();
                            i20 = i41;
                            int i42 = height;
                            i21 = height4;
                            i22 = i42;
                            break;
                        case 6:
                            int x4 = i34 + sprite2.getX();
                            int i43 = width2;
                            width = ((sprite2.getWidth() - i33) + sprite2.getY()) - width2;
                            i20 = i43;
                            int i44 = height;
                            i21 = x4;
                            i22 = i44;
                            break;
                        case 7:
                            int height5 = ((sprite2.getHeight() - i34) + sprite2.getX()) - height;
                            int i45 = width2;
                            width = ((sprite2.getWidth() - i33) + sprite2.getY()) - width2;
                            i20 = i45;
                            int i46 = height;
                            i21 = height5;
                            i22 = i46;
                            break;
                        default:
                            z = false;
                            break;
                    }
                    if (obj == sprite2) {
                        i29 = i22;
                        z3 = false;
                        i28 = i20;
                        i23 = i21;
                        i24 = width;
                    } else if (obj instanceof Sprite) {
                        i31 = i20;
                        i25 = i22;
                        i32 = width;
                        i30 = i21;
                        sprite2 = (Sprite) obj;
                        i24 = i26;
                        i23 = i27;
                    } else if (obj instanceof TiledLayer) {
                        TiledLayer tiledLayer = (TiledLayer) obj;
                        int x5 = tiledLayer.getX();
                        int y3 = tiledLayer.getY();
                        int width5 = tiledLayer.getWidth();
                        i30 = i21;
                        z3 = false;
                        i28 = tiledLayer.getHeight();
                        i32 = width;
                        int i47 = i22;
                        i23 = x5;
                        i29 = width5;
                        i25 = i47;
                        i31 = i20;
                        i24 = y3;
                    } else {
                        Image image = (Image) obj;
                        i29 = image.getWidth();
                        i25 = i22;
                        i32 = width;
                        i30 = i21;
                        z3 = false;
                        i28 = image.getHeight();
                        i23 = i27;
                        i31 = i20;
                        i24 = i26;
                    }
                    i26 = i24;
                    i27 = i23;
                }
            } else if (i30 > i27 && i30 >= i27 + i29) {
                z = false;
            } else if (i30 < i27 && i30 + i25 <= i27) {
                z = false;
            } else if (i32 > i26 && i32 >= i26 + i28) {
                z = false;
            } else if (i32 >= i26 || i32 + i31 > i26) {
                if (i27 > i30) {
                    i3 = (i27 + i29 < i30 + i25 ? i29 + i27 : i30 + i25) - i27;
                    i4 = i27;
                } else {
                    i3 = (i30 + i25 < i27 + i29 ? i30 + i25 : i29 + i27) - i30;
                    i4 = i30;
                }
                if (i26 > i32) {
                    i5 = (i26 + i28 < i32 + i31 ? i28 + i26 : i32 + i31) - i26;
                    i6 = i26;
                } else {
                    i5 = (i32 + i31 < i26 + i28 ? i32 + i31 : i28 + i26) - i32;
                    i6 = i32;
                }
                int i48 = this.sequence == null ? this.frame : this.sequence[this.frame];
                int width6 = getWidth();
                int height6 = getHeight();
                int i49 = (i48 % this.rows) * width6;
                int i50 = (i48 / this.rows) * height6;
                if (this.rgbData == null) {
                    this.rgbData = new int[width6 * height6];
                    this.rgbDataAux = new int[width6 * height6];
                }
                int i51 = i50;
                int i52 = i49;
                int i53 = height6;
                int i54 = width6;
                int i55 = 0;
                int i56 = 0;
                int i57 = 0;
                int i58 = 0;
                Sprite sprite3 = this;
                boolean z4 = true;
                int[] iArr2 = this.rgbData;
                int i59 = 0;
                int i60 = 0;
                while (true) {
                    if (z4) {
                        switch (sprite3.transform) {
                            case 0:
                                sprite3.img.getRGB(iArr2, 0, i3, (i52 + i4) - sprite3.getX(), (i51 + i6) - sprite3.getY(), i3, i5);
                                i9 = 1;
                                i7 = 0;
                                i8 = 0;
                                break;
                            case 1:
                                sprite3.img.getRGB(iArr2, 0, i3, (i52 + i4) - sprite3.getX(), (((i51 + i53) - (i6 - sprite3.getY())) - i5) - 1, i3, i5);
                                i9 = 1;
                                i7 = (i5 - 1) * i3;
                                i8 = -(i3 << 1);
                                break;
                            case 2:
                                sprite3.img.getRGB(iArr2, 0, i3, (((i52 + i54) - (i4 - sprite3.getX())) - i3) - 1, (i51 + i6) - sprite3.getY(), i3, i5);
                                i9 = -1;
                                i7 = i3 - 1;
                                i8 = i3 << 1;
                                break;
                            case 3:
                                sprite3.img.getRGB(iArr2, 0, i3, (((i52 + i54) - (i4 - sprite3.getX())) - i3) - 1, (((i51 + i53) - (i6 - sprite3.getY())) - i5) - 1, i3, i5);
                                i9 = -1;
                                i7 = (i5 * i3) - 1;
                                i8 = 0;
                                break;
                            case 4:
                                sprite3.img.getRGB(iArr2, 0, i5, (i52 + i6) - sprite3.getY(), (i51 + i4) - sprite3.getX(), i5, i3);
                                i7 = 0;
                                i8 = (-(i5 * i3)) + 1;
                                i9 = i5;
                                break;
                            case 5:
                                sprite3.img.getRGB(iArr2, 0, i5, (i52 + i6) - sprite3.getY(), ((i51 + i53) - (i4 - sprite3.getX())) - i3, i5, i3);
                                i9 = -i5;
                                i7 = (i3 - 1) * i5;
                                i8 = (i5 * i3) + 1;
                                break;
                            case 6:
                                sprite3.img.getRGB(iArr2, 0, i5, ((i52 + i54) - (i6 - sprite3.getY())) - i5, (i51 + i4) - sprite3.getX(), i5, i3);
                                i7 = i5 - 1;
                                i8 = (-(i5 * i3)) - 1;
                                i9 = i5;
                                break;
                            case 7:
                                sprite3.img.getRGB(iArr2, 0, i5, ((i52 + i54) - (i6 - sprite3.getY())) - i5, ((i51 + i53) - (i4 - sprite3.getX())) - i3, i5, i3);
                                i9 = -i5;
                                i7 = (i5 * i3) - 1;
                                i8 = (i5 * i3) - 1;
                                break;
                            default:
                                z = false;
                                break;
                        }
                        if (obj == sprite3) {
                            i10 = i7;
                            i11 = i8;
                            i12 = i9;
                            i13 = i56;
                            i14 = i57;
                            i15 = i58;
                            sprite = sprite3;
                            z2 = false;
                            i16 = i53;
                            i17 = i54;
                            iArr = iArr2;
                            i18 = i52;
                            i19 = i51;
                        } else if (obj instanceof Sprite) {
                            Sprite sprite4 = (Sprite) obj;
                            int[] iArr3 = this.rgbDataAux;
                            int i61 = sprite4.sequence == null ? sprite4.frame : sprite4.sequence[sprite4.frame];
                            int width7 = sprite4.getWidth();
                            int height7 = sprite4.getHeight();
                            int i62 = (i61 % sprite4.rows) * width7;
                            int i63 = (i61 / sprite4.rows) * height7;
                            i13 = i7;
                            i14 = i8;
                            i16 = height7;
                            iArr = iArr3;
                            i11 = i60;
                            i19 = i63;
                            i17 = width7;
                            sprite = sprite4;
                            i10 = i59;
                            i15 = i9;
                            i18 = i62;
                            i12 = i55;
                            z2 = z4;
                        } else if (obj instanceof TiledLayer) {
                            TiledLayer tiledLayer2 = (TiledLayer) obj;
                            Image image2 = tiledLayer2.img;
                            i10 = 0;
                            int cellWidth = tiledLayer2.getCellWidth();
                            int cellHeight = tiledLayer2.getCellHeight();
                            int i64 = (i4 - i27) / cellWidth;
                            int i65 = (i6 - i26) / cellHeight;
                            int i66 = (((i4 - i27) + i3) - 1) / cellWidth;
                            int i67 = (((i6 - i26) + i5) - 1) / cellHeight;
                            int i68 = i65;
                            while (i68 <= i67) {
                                int i69 = i64;
                                while (i69 <= i66) {
                                    int cell = tiledLayer2.getCell(i69, i68);
                                    if (cell < 0) {
                                        cell = tiledLayer2.getAnimatedTile(cell);
                                    }
                                    int i70 = i69 == i64 ? (i4 - i27) % cellWidth : 0;
                                    int i71 = i68 == i65 ? (i6 - i26) % cellHeight : 0;
                                    int i72 = i69 == i66 ? (((i4 + i3) - i27) - 1) % cellWidth : cellWidth - 1;
                                    int i73 = i68 == i67 ? (((i6 + i5) - i26) - 1) % cellHeight : cellHeight - 1;
                                    int i74 = (((((i68 - i65) * cellHeight) * i3) + ((i69 - i64) * cellWidth)) - (i69 == i64 ? 0 : (i4 - i27) % cellWidth)) - ((i68 == i65 ? 0 : (i6 - i26) % cellHeight) * i3);
                                    if (cell == 0) {
                                        int i75 = i71;
                                        while (i75 <= i73) {
                                            int i76 = i74;
                                            int i77 = i70;
                                            while (i77 <= i72) {
                                                this.rgbDataAux[i76] = 0;
                                                i77++;
                                                i76++;
                                            }
                                            i75++;
                                            i74 = (i3 - ((i72 - i70) + 1)) + i76;
                                        }
                                    } else {
                                        int i78 = cell - 1;
                                        int width8 = image2.getWidth() / tiledLayer2.getCellWidth();
                                        image2.getRGB(this.rgbDataAux, i74, i3, ((i78 % width8) * cellWidth) + i70, ((i78 / width8) * cellHeight) + i71, (i72 - i70) + 1, (i73 - i71) + 1);
                                    }
                                    i69++;
                                }
                                i68++;
                            }
                            i11 = 0;
                            i12 = 1;
                            i13 = i7;
                            i14 = i8;
                            i15 = i9;
                            sprite = sprite3;
                            z2 = false;
                            i18 = i52;
                            i16 = i53;
                            i17 = i54;
                            iArr = iArr2;
                            i19 = i51;
                        } else {
                            ((Image) obj).getRGB(this.rgbDataAux, 0, i3, i4 - i27, i6 - i26, i3, i5);
                            i10 = 0;
                            i13 = i7;
                            i14 = i8;
                            i15 = i9;
                            sprite = sprite3;
                            z2 = false;
                            iArr = iArr2;
                            i18 = i52;
                            i16 = i53;
                            i17 = i54;
                            i19 = i51;
                            i12 = 1;
                            i11 = 0;
                        }
                        i51 = i19;
                        i52 = i18;
                        i53 = i16;
                        i54 = i17;
                        i56 = i13;
                        i57 = i14;
                        i58 = i15;
                        sprite3 = sprite;
                        z4 = z2;
                        i59 = i10;
                        i60 = i11;
                        i55 = i12;
                        iArr2 = iArr;
                    } else {
                        int i79 = 0;
                        int i80 = i59;
                        int i81 = i56;
                        while (true) {
                            if (i79 < i5) {
                                int i82 = i81;
                                int i83 = i80;
                                int i84 = 0;
                                while (i84 < i3) {
                                    if (((this.rgbData[i82] & this.rgbDataAux[i83]) >> 24) == -1) {
                                        z = true;
                                    } else {
                                        i84++;
                                        i82 += i58;
                                        i83 += i55;
                                    }
                                }
                                i79++;
                                int i85 = i83 + i60;
                                i81 = i82 + i57;
                                i80 = i85;
                            } else {
                                z = false;
                            }
                        }
                    }
                }
            } else {
                z = false;
            }
        }
        return z;
    }

    public final boolean collidesWith(Image image, int i, int i2, boolean z) {
        if (image == null) {
            throw new IllegalArgumentException();
        }
        if (isVisible()) {
            return z ? collidesWithPixelLevel(image, i, i2) : collidesWith(image, i, i2);
        }
        return false;
    }

    public final boolean collidesWith(Sprite sprite, boolean z) {
        if (sprite == null) {
            throw new NullPointerException();
        }
        if (sprite.isVisible() && isVisible()) {
            return z ? collidesWithPixelLevel(sprite, 0, 0) : collidesWith(sprite, 0, 0);
        }
        return false;
    }

    public final boolean collidesWith(TiledLayer tiledLayer, boolean z) {
        if (tiledLayer == null) {
            throw new NullPointerException();
        }
        if (!isVisible()) {
            return false;
        }
        if (tiledLayer.isVisible() && isVisible()) {
            return z ? collidesWithPixelLevel(tiledLayer, 0, 0) : collidesWith(tiledLayer, 0, 0);
        }
        return false;
    }

    public void defineCollisionRectangle(int i, int i2, int i3, int i4) {
        if (i3 < 0 || i4 < 0) {
            throw new IllegalArgumentException();
        }
        this.collX = i;
        this.collY = i2;
        this.collWidth = i3;
        this.collHeight = i4;
    }

    public void defineReferencePixel(int i, int i2) {
        this.refX = i;
        this.refY = i2;
    }

    public final int getFrame() {
        return this.frame;
    }

    public int getFrameSequenceLength() {
        return this.sequence == null ? this.rows * this.cols : this.sequence.length;
    }

    public int getRawFrameCount() {
        return this.cols * this.rows;
    }

    public int getRefPixelX() {
        return getX() + this.refX;
    }

    public int getRefPixelY() {
        return getY() + this.refY;
    }

    public void nextFrame() {
        if (this.frame == (this.sequence == null ? this.rows * this.cols : this.sequence.length) - 1) {
            this.frame = 0;
        } else {
            this.frame++;
        }
    }

    @Override // javax.microedition.lcdui.game.Layer
    public final void paint(Graphics graphics) {
        if (isVisible()) {
            int i = this.sequence == null ? this.frame : this.sequence[this.frame];
            int width = getWidth();
            int height = getHeight();
            graphics.drawRegion(this.img, width * (i % this.cols), height * (i / this.cols), width, height, this.transform, getX(), getY(), 20);
        }
    }

    public void prevFrame() {
        if (this.frame == 0) {
            this.frame = (this.sequence == null ? this.rows * this.cols : this.sequence.length) - 1;
        } else {
            this.frame--;
        }
    }

    public void setFrame(int i) {
        int length = this.sequence == null ? this.rows * this.cols : this.sequence.length;
        if (i < 0 || i >= length) {
            throw new IndexOutOfBoundsException();
        }
        this.frame = i;
    }

    public void setFrameSequence(int[] iArr) {
        if (iArr == null) {
            this.sequence = null;
            return;
        }
        int i = (this.rows * this.cols) - 1;
        if (iArr.length == 0) {
            throw new IllegalArgumentException();
        }
        for (int i2 : iArr) {
            if (i2 > i || i2 < 0) {
                throw new ArrayIndexOutOfBoundsException();
            }
        }
        this.sequence = iArr;
        this.frame = 0;
    }

    public void setImage(Image image, int i, int i2) {
        int i3;
        int i4;
        synchronized (this) {
            int width = getWidth();
            int height = getHeight();
            int width2 = image.getWidth();
            int height2 = image.getHeight();
            setSize(i, i2);
            if (image.getWidth() % i != 0 || image.getHeight() % i2 != 0) {
                throw new IllegalArgumentException();
            }
            this.img = image;
            int i5 = this.cols * this.rows;
            this.cols = image.getWidth() / i;
            this.rows = image.getHeight() / i2;
            if (this.rows * this.cols < i5) {
                this.sequence = null;
                this.frame = 0;
            }
            if (i != getWidth() || i2 != getHeight()) {
                defineCollisionRectangle(0, 0, i, i2);
                this.rgbDataAux = null;
                this.rgbData = null;
                if (this.transform != 0) {
                    switch (this.transform) {
                        case 1:
                            int i6 = height2 - height;
                            i4 = width2 - width;
                            i3 = i6;
                            break;
                        case 2:
                            i4 = width2 - width;
                            i3 = 0;
                            break;
                        case 3:
                            i3 = height2 - height;
                            i4 = 0;
                            break;
                        case 4:
                            i4 = height2 - height;
                            i3 = 0;
                            break;
                        case 5:
                            i4 = height2 - height;
                            i3 = width2 - width;
                            break;
                        case 6:
                            i3 = 0;
                            i4 = 0;
                            break;
                        case 7:
                            i3 = width2 - width;
                            i4 = 0;
                            break;
                        default:
                            return;
                    }
                    move(i4, i3);
                }
            }
        }
    }

    public void setRefPixelPosition(int i, int i2) {
        int i3;
        int i4;
        int width = getWidth();
        int height = getHeight();
        switch (this.transform) {
            case 0:
                i3 = this.refX;
                i4 = this.refY;
                break;
            case 1:
                int i5 = width - this.refX;
                int i6 = height - this.refY;
                i3 = i5;
                i4 = i6;
                break;
            case 2:
                i3 = width - this.refX;
                i4 = this.refY;
                break;
            case 3:
                int i7 = this.refX;
                int i8 = height - this.refY;
                i3 = i7;
                i4 = i8;
                break;
            case 4:
                i3 = height - this.refY;
                i4 = this.refX;
                break;
            case 5:
                i3 = height - this.refY;
                i4 = width - this.refX;
                break;
            case 6:
                i3 = this.refY;
                i4 = this.refX;
                break;
            case 7:
                i3 = this.refY;
                i4 = width - this.refX;
                break;
            default:
                return;
        }
        setPosition(i - i3, i2 - i4);
    }

    public void setTransform(int i) {
        int i2;
        int i3;
        int i4;
        int i5;
        if (this.transform == i) {
            return;
        }
        int width = getWidth();
        int height = getHeight();
        int i6 = this.transform;
        switch (i) {
            case 0:
                i2 = this.refX;
                i3 = this.refY;
                break;
            case 1:
                int i7 = width - this.refX;
                i2 = i7;
                i3 = height - this.refY;
                break;
            case 2:
                i2 = width - this.refX;
                i3 = this.refY;
                break;
            case 3:
                int i8 = this.refX;
                i2 = i8;
                i3 = height - this.refY;
                break;
            case 4:
                i2 = height - this.refY;
                i3 = this.refX;
                break;
            case 5:
                int i9 = height - this.refY;
                i2 = i9;
                i3 = width - this.refX;
                break;
            case 6:
                i2 = this.refY;
                i3 = this.refX;
                break;
            case 7:
                int i10 = this.refY;
                i2 = i10;
                i3 = width - this.refX;
                break;
            default:
                throw new IllegalArgumentException();
        }
        switch (i6) {
            case 0:
                i4 = this.refX;
                i5 = this.refY;
                break;
            case 1:
                int i11 = width - this.refX;
                int i12 = height - this.refY;
                i4 = i11;
                i5 = i12;
                break;
            case 2:
                i4 = width - this.refX;
                i5 = this.refY;
                break;
            case 3:
                int i13 = this.refX;
                int i14 = height - this.refY;
                i4 = i13;
                i5 = i14;
                break;
            case 4:
                i4 = height - this.refY;
                i5 = this.refX;
                break;
            case 5:
                i4 = height - this.refY;
                i5 = width - this.refX;
                break;
            case 6:
                i4 = this.refY;
                i5 = this.refX;
                break;
            case 7:
                i4 = this.refY;
                i5 = width - this.refX;
                break;
            default:
                return;
        }
        move(i4 - i2, i5 - i3);
        this.transform = i;
    }
}
