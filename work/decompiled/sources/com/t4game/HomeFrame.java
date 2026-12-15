package com.t4game;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.io.IOException;
import java.io.InputStream;

/* loaded from: classes.dex */
public final class HomeFrame {
    private static volatile Bitmap image;
    private static volatile boolean visible;
    private static final Rect viewport = new Rect(0, 0, MessageCommands.ROLE_BAG_MESSAGE, Defaults.FLOATING_DIALOG_WIDTH);
    private static final Rect output = new Rect();
    private static final Paint filter = new Paint(2);

    private HomeFrame() {
    }

    public static synchronized Bitmap load() throws IOException {
        Bitmap createScaledBitmap;
        synchronized (HomeFrame.class) {
            if (image == null) {
                InputStream resourceAsStream = HomeFrame.class.getResourceAsStream("/gameImage.png");
                try {
                    if (resourceAsStream == null) {
                        throw new IOException("Homepage image missing");
                    }
                    Bitmap decodeStream = BitmapFactory.decodeStream(resourceAsStream);
                    if (decodeStream == null) {
                        throw new IOException("Homepage image decode failed");
                    }
                    image = decodeStream;
                    if (resourceAsStream != null) {
                        resourceAsStream.close();
                    }
                } finally {
                }
            }
            createScaledBitmap = Bitmap.createScaledBitmap(image, viewport.width(), viewport.height(), true);
        }
        return createScaledBitmap;
    }

    public static void beginFrame() {
        visible = false;
    }

    public static boolean separate(Canvas canvas, int i, int i2, int i3) {
        int i4 = i - ((i3 & 1) != 0 ? MessageCommands.TEAM_SHARE_QUEST_REQUEST_MESSAGE : (i3 & 8) != 0 ? MessageCommands.ROLE_BAG_MESSAGE : 0);
        int i5 = i2 - ((i3 & 2) != 0 ? 180 : (i3 & 32) != 0 ? Defaults.FLOATING_DIALOG_WIDTH : 0);
        if (i4 != 0 || i5 != 0 || image == null || canvas.getWidth() != 640 || canvas.getHeight() != 360 || !viewport.equals(canvas.getClipBounds())) {
            return false;
        }
        canvas.drawColor(0, PorterDuff.Mode.CLEAR);
        visible = true;
        return true;
    }

    public static void present(Canvas canvas) {
        if (visible) {
            output.set(0, 0, canvas.getWidth(), canvas.getHeight());
            canvas.drawBitmap(image, (Rect) null, output, filter);
        }
    }
}
