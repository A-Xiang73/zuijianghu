package com.t4game;

import android.graphics.Bitmap;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/* loaded from: classes.dex */
public final class HomeMenuImage extends Image {
    public HomeMenuImage(Bitmap bitmap) {
        super(bitmap);
    }

    public static void draw(Graphics graphics, Image image, int i, int i2, int i3) {
        if (HomeFrame.separate(graphics.canvas, i, i2, i3)) {
            return;
        }
        graphics.drawImage(image, i, i2, i3);
    }
}
