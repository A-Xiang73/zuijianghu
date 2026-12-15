package com.t4game;

import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public class AlertScroll extends AlertObj {
    public static final byte BACK_HEIGHT = (byte) (Defaults.sfh + 2);
    private int backColor;
    private byte boldSize;

    /* renamed from: dx */
    private int f1482dx;
    private byte step;

    public AlertScroll(byte b, String str, byte b2, byte b3) {
        super(b, str, (byte) 0, b2, (short) 1, ClientPalette.WHITE);
        this.f1482dx = 0;
        this.step = (byte) 8;
        this.boldSize = (byte) 0;
        this.backColor = ClientPalette.BLACK;
        initBounds(b);
        initStyle(b3);
        this.f1482dx = this.f1480x + this.width;
    }

    public AlertScroll(byte b, String str, byte b2, short s, byte b3) {
        super(b, str, (byte) 0, b2, s, ClientPalette.WHITE);
        this.f1482dx = 0;
        this.step = (byte) 8;
        this.boldSize = (byte) 0;
        this.backColor = ClientPalette.BLACK;
        initBounds(b);
        initStyle(b3);
        this.f1482dx = Defaults.CANVAS_W;
    }

    private void initBounds(byte b) {
        this.f1480x = 0;
        this.width = Defaults.CANVAS_W;
        this.height = BACK_HEIGHT;
        switch (b) {
            case 2:
                this.f1481y = 0;
                break;
            case 3:
                this.f1481y = (Defaults.CANVAS_H - 42) + 1;
                this.width = GameWorld.CROSSCHAT_WIDTH;
                this.f1480x = ((Defaults.CANVAS_W - this.width) / 2) - 5;
                break;
            case 4:
                this.f1481y = Defaults.CANVAS_H / 6;
                break;
        }
    }

    private void initStyle(byte b) {
        switch (b) {
            case 0:
                this.step = (byte) 8;
                this.boldSize = (byte) 0;
                this.frontColor = ClientPalette.WHITE;
                break;
            case 1:
                this.step = (byte) 8;
                this.boldSize = (byte) 0;
                this.frontColor = 15870042;
                break;
            default:
                this.step = (byte) 8;
                this.boldSize = (byte) 0;
                this.frontColor = ClientPalette.WHITE;
                break;
        }
    }

    @Override // com.t4game.AlertObj
    public void draw(Graphics graphics) {
        graphics.setClip(this.f1480x, this.f1481y, this.width, this.height);
        if (this.alertType == 2) {
            if (this.width < Defaults.CANVAS_W) {
                graphics.setColor(2309948);
                graphics.fillRect(this.f1480x + this.f1482dx, this.f1481y + 1, Defaults.f1521sf.stringWidth(this.content), this.height - 3);
            } else {
                UtilGraphics.drawAlphaImageByImage(0, this.f1481y, this.width, this.height, graphics);
            }
            UtilGraphics.drawString(graphics, this.content, this.f1482dx + this.f1480x, this.f1481y + 1, 20, this.backColor, this.frontColor, this.boldSize);
        } else {
            UtilGraphics.drawAlphaImageByImage(this.f1480x, this.f1481y, this.width, this.height, graphics);
            UtilGraphics.drawString(graphics, this.content, this.f1482dx + this.f1480x, this.f1481y + 1, 20, this.backColor, this.frontColor, this.boldSize);
        }
        graphics.setClip(0, 0, Defaults.CANVAS_W, Defaults.CANVAS_H);
    }

    @Override // com.t4game.AlertObj
    public boolean update() {
        int stringWidth = Defaults.f1521sf.stringWidth(this.content);
        this.f1482dx -= this.step;
        if (this.f1482dx > (-stringWidth)) {
            return false;
        }
        this.showCycle = (short) (this.showCycle - 1);
        if (this.showCycle < 1) {
            return true;
        }
        this.f1482dx = Defaults.CANVAS_W;
        return false;
    }
}
