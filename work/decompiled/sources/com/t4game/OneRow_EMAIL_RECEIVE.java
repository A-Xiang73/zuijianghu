package com.t4game;

import com.t4game.mmorpg.dreamgame.MessageCommands;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/* loaded from: classes.dex */
class OneRow_EMAIL_RECEIVE {
    Image lock;
    Image read;
    static Image email_img_lock = Defaults.email_img_lock;
    static Image email_img_readed = Defaults.email_img_readed;
    static Image email_img_readno = Defaults.email_img_readno;
    static Image email_img_time = Defaults.email_img_time;
    static int color_system = 16776960;
    static int color_strange = -1;
    static int color_friend = 16777215;
    int bg_color = ClientPalette.FBFontSelectBackColor;

    /* renamed from: wS */
    int f1597wS = 400;

    /* renamed from: id */
    int f1596id = 0;
    int text_color = -1;
    String text = "[系] 无信息";
    String time = "00/00";
    boolean isLock = true;
    boolean isReaded = false;
    boolean isMarked = false;
    int color_text = 0;

    OneRow_EMAIL_RECEIVE() {
    }

    private void paintrow(Graphics graphics, int i, int i2) {
        if (this.isReaded) {
            this.read = email_img_readed;
        } else {
            this.read = email_img_readno;
        }
        graphics.drawImage(this.read, (this.f1597wS - this.read.getWidth()) - 7, i2, 0);
        if (this.isLock) {
            this.lock = email_img_lock;
            graphics.drawImage(this.lock, this.f1597wS - 2, i2 + 5, Defaults.RIGHT_TOP);
        }
        if (this.text_color == 4) {
            this.color_text = color_system;
        } else if (this.text_color == 5) {
            this.color_text = color_strange;
        } else {
            this.color_text = color_friend;
        }
        graphics.setClip(i, i2, MessageCommands.OUTFIT_REPAIR_MESSAGE, 23);
        if (this.text.length() > 7) {
            UtilGraphics.drawString(this.text.substring(0, 7) + "..", i + 3, i2, 0, -1, this.color_text, graphics);
        } else {
            UtilGraphics.drawString(this.text, i + 3, i2, 0, -1, this.color_text, graphics);
        }
        graphics.setClip(0, 0, Defaults.CANVAS_W, Defaults.CANVAS_H);
        UtilGraphics.drawString(this.time, (this.f1597wS - this.read.getWidth()) - 10, i2, Defaults.RIGHT_TOP, -1, this.color_text, graphics);
    }

    void paint(Graphics graphics, int i, int i2, boolean z) {
        if (z) {
            UtilGraphics.drawFocuseBar(graphics, i, i2 + 2, (Defaults.FLOATING_DIALOG_WIDTH - Defaults.DIALOG_LEFTX) + 5, Defaults.sfh);
        }
        paintrow(graphics, i, i2);
    }
}
