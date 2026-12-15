package com.t4game;

import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public final class ShopPageButtons {
    private static final int HEIGHT = 22;
    private static final int WIDTH = 32;

    private ShopPageButtons() {
    }

    public static int target(int i, int i2, int i3) {
        int i4;
        if (i2 <= 0 || i < 0 || i >= i2 || (!(i3 == -1 || i3 == 1) || (i4 = i + i3) < 0 || i4 >= i2)) {
            return -1;
        }
        return i4;
    }

    public static int hit(int i, int i2, int i3, int i4, int i5) {
        if (i5 < 64 || i2 < i4 || i2 >= i4 + 22) {
            return 0;
        }
        if (i >= i3 && i < i3 + 32) {
            return -1;
        }
        int i6 = (i3 + i5) - 32;
        return (i < i6 || i >= i6 + 32) ? 0 : 1;
    }

    public static void draw(Graphics graphics, int i, int i2, int i3, int i4, int i5, boolean z) {
        if (i3 < 64 || i5 <= 0) {
            return;
        }
        int color = graphics.getColor();
        int clipX = graphics.getClipX();
        int clipY = graphics.getClipY();
        int clipWidth = graphics.getClipWidth();
        int clipHeight = graphics.getClipHeight();
        try {
            graphics.setClip(i, i2, i3, 22);
            boolean z2 = false;
            arrow(graphics, i, i2, -1, z && target(i4, i5, -1) >= 0);
            int i6 = (i + i3) - 32;
            if (z && target(i4, i5, 1) >= 0) {
                z2 = true;
            }
            arrow(graphics, i6, i2, 1, z2);
            graphics.setColor(16777215);
            graphics.drawString((i4 + 1) + "/" + i5, i + (i3 / 2), i2 + 3, 17);
        } finally {
            graphics.setClip(clipX, clipY, clipWidth, clipHeight);
            graphics.setColor(color);
        }
    }

    private static void arrow(Graphics graphics, int i, int i2, int i3, boolean z) {
        graphics.setColor(z ? 2379609 : 2502967);
        graphics.fillRect(i, i2, 32, 22);
        graphics.setColor(z ? ClientPalette.FBBodyFontColor : 5661802);
        graphics.drawRect(i, i2, 31, 21);
        int i4 = i + 16;
        int i5 = i2 + 11;
        int i6 = (i3 * 5) + i4;
        int i7 = i4 - (i3 * 4);
        graphics.drawLine(i7, i5 - 5, i6, i5);
        graphics.drawLine(i6, i5, i7, i5 + 5);
    }
}
