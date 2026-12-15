package com.t4game;

import android.graphics.Canvas;
import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public final class LocalMotion {
    private static final int STEP_MS = 100;
    private static final Axis cameraX;
    private static final Axis cameraY;
    private static long changed;
    private static boolean drawing;
    private static GUser hero;
    private static final Axis heroX;
    private static final Axis heroY;
    private static long lastDraw;
    private static GScene scene;
    private static int sceneId;

    static {
        cameraX = new Axis();
        cameraY = new Axis();
        heroX = new Axis();
        heroY = new Axis();
    }

    private static final class Axis {
        int end;
        float shown;
        float start;

        private Axis() {
        }

        void reset(int i) {
            this.end = i;
            float f = i;
            this.shown = f;
            this.start = f;
        }

        void retarget(int i) {
            this.start = this.shown;
            this.end = i;
        }

        void sample(float f) {
            this.shown = this.start + ((this.end - this.start) * f);
        }
    }

    public static int offsetX(GMapObject gMapObject) {
        if (drawing && gMapObject == hero) {
            return Math.round(heroX.shown) - heroX.end;
        }
        return 0;
    }

    public static int offsetY(GMapObject gMapObject) {
        if (drawing && gMapObject == hero) {
            return Math.round(heroY.shown) - heroY.end;
        }
        return 0;
    }

    public static void drawObject(GMapObject gMapObject, Graphics graphics) {
        drawPart(gMapObject, graphics, 0);
    }

    public static void drawNameObject(GMapObject gMapObject, Graphics graphics) {
        drawPart(gMapObject, graphics, 1);
    }

    public static void drawButtomObject(GMapObject gMapObject, Graphics graphics) {
        drawPart(gMapObject, graphics, 2);
    }

    public static void drawPart(GMapObject gMapObject, Graphics graphics, int i) {
        int i2 = 0;
        boolean z = drawing && gMapObject == hero;
        if (z) {
            i2 = graphics.canvas.save();
            graphics.canvas.translate(heroX.shown - Math.round(heroX.shown), heroY.shown - Math.round(heroY.shown));
            graphics.canvas.save();
        }
        try {
            switch (i) {
                case 0:
                    gMapObject.draw(graphics);
                    break;
                case 1:
                    gMapObject.drawName(graphics);
                    break;
                case 2:
                    gMapObject.drawButtom(graphics);
                    break;
                default:
                    throw new IllegalArgumentException();
            }
        } finally {
            if (z) {
                graphics.canvas.restoreToCount(i2);
            }
        }
    }

    public static void draw(GameWorld gameWorld, Graphics graphics) {
        GScene gScene = gameWorld.scene;
        GUser gUser = gScene.user;
        if (gUser == null || !gScene.ready || !gUser.isMainHero) {
            hero = null;
            gScene.draw(graphics);
            return;
        }
        long now = FrameClock.now();
        short s = gUser.mapX;
        short s2 = gUser.mapY;
        int i = gScene.win_x;
        int i2 = gScene.win_y;
        if (scene != gScene || hero != gUser || sceneId != gameWorld.sceneId || now - lastDraw > 200 || Math.abs(s - heroX.end) > 20 || Math.abs(s2 - heroY.end) > 20 || Math.abs(i - cameraX.end) > 20 || Math.abs(i2 - cameraY.end) > 20) {
            heroX.reset(s);
            heroY.reset(s2);
            cameraX.reset(i);
            cameraY.reset(i2);
            scene = gScene;
            hero = gUser;
            sceneId = gameWorld.sceneId;
            changed = now;
        } else {
            float min = Math.min(1.0f, Math.max(0.0f, (now - changed) / 100.0f));
            cameraX.sample(min);
            cameraY.sample(min);
            heroX.sample(min);
            heroY.sample(min);
            if (s != heroX.end || s2 != heroY.end || i != cameraX.end || i2 != cameraY.end) {
                cameraX.retarget(i);
                cameraY.retarget(i2);
                heroX.retarget(s);
                heroY.retarget(s2);
                changed = now;
            }
        }
        lastDraw = now;
        Canvas canvas = graphics.canvas;
        int save = canvas.save();
        float f = i;
        try {
            int i3 = gScene.backColor;
            if (i3 != -1) {
                graphics.setColor(i3);
                graphics.fillRect(gScene.f1550WX, gScene.f1551WY, gScene.f1549WW, gScene.f1548WH);
            }
            canvas.translate(i - cameraX.shown, i2 - cameraY.shown);
            canvas.save();
            drawing = true;
            gScene.draw(graphics);
        } finally {
            drawing = false;
            canvas.restoreToCount(save);
        }
    }
}
