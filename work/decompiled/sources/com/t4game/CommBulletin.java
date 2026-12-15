package com.t4game;

import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public class CommBulletin {
    public String bulletin_title;
    byte[] cmdlist;
    GameWorld gameworld;

    /* renamed from: h */
    int f1511h;
    int lineOfScreen;
    int numFlag;
    TagString tag;
    int tagActionIndex;
    int tagLineIndex;
    int tickTime;
    byte type;

    /* renamed from: w */
    int f1512w;

    /* renamed from: x */
    int f1513x;

    /* renamed from: y */
    int f1514y;
    int timeOn = -1;
    String left = "确定";
    String right = "返回";
    byte loadState = 0;
    int cmd = 0;

    public CommBulletin(String str, String str2, int i, GameWorld gameWorld, byte b) {
        this.tagActionIndex = 0;
        this.tagLineIndex = 5;
        this.f1511h = 260;
        this.f1512w = Defaults.FLOATING_DIALOG_WIDTH;
        this.f1513x = Defaults.DIALOG_LEFTX + 5;
        this.lineOfScreen = (((this.f1511h - 28) - 32) - 10) / Defaults.sfh;
        this.type = (byte) 0;
        this.f1514y = ((Defaults.CANVAS_H - 36) - this.f1511h) >> 1;
        this.type = b;
        if (b == 1) {
            this.f1512w = Defaults.FLOATING_DIALOG_WIDTH;
            this.f1511h = 200;
            this.f1513x = Defaults.DIALOG_LEFTX + 5;
            this.f1514y = 32;
            this.lineOfScreen = this.f1511h / Defaults.sfh;
        }
        this.bulletin_title = str;
        this.gameworld = gameWorld;
        this.tag = new TagString(str2, i, (short) ((this.f1512w - 14) - 20));
        if (this.tag.actionA.length == 0) {
            this.tagActionIndex = -1;
        }
        this.tagLineIndex = this.lineOfScreen - 1;
    }

    /* JADX WARN: Removed duplicated region for block: B:15:0x002b  */
    /* JADX WARN: Removed duplicated region for block: B:29:0x00b6  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private boolean sendActionMessage(int r6, java.lang.String[] r7, boolean r8) {
        /*
            r5 = this;
            r4 = 0
            r3 = 1
            if (r7 == 0) goto Lb8
            r0 = r7[r4]
            byte r0 = java.lang.Byte.parseByte(r0)
            if (r8 == 0) goto L5a
            int r1 = r0 >> 4
            r1 = r1 & 1
            if (r1 != r3) goto L16
            com.t4game.GameWorld r1 = r5.gameworld
            r1.commBulletinOn = r4
        L16:
            int r1 = r0 >> 2
            r1 = r1 & 1
            if (r1 != r3) goto Lbc
            r1 = r3
        L1d:
            r0 = r0 & 1
            if (r0 != r3) goto L78
            com.t4game.GameWorld r0 = r5.gameworld
            byte r2 = com.t4game.GameWorld.ONLOADING
            r0.setLoadingState(r2)
            r0 = r1
        L29:
            if (r0 == 0) goto Lb6
            com.t4game.GameWorld r0 = r5.gameworld
            com.t4game.IoBuffer r0 = r0.sendBuffer
            r0.clearSend()
            r0 = 711(0x2c7, float:9.96E-43)
            if (r6 != r0) goto L7a
            com.t4game.GameWorld r0 = r5.gameworld
            com.t4game.IoBuffer r0 = r0.sendBuffer
            r1 = r7[r3]
            r0.putString(r1)
            com.t4game.GameWorld r0 = r5.gameworld
            com.t4game.IoBuffer r0 = r0.sendBuffer
            r1 = 2
            r1 = r7[r1]
            r0.putString(r1)
        L49:
            com.t4game.GameWorld r0 = r5.gameworld
            com.t4game.TcpNetwork r0 = r0.network
            com.t4game.GameWorld r1 = r5.gameworld
            com.t4game.IoBuffer r1 = r1.sendBuffer
            byte[] r1 = r1.toBuffer()
            boolean r0 = r0.SendData(r6, r1)
        L59:
            return r0
        L5a:
            int r1 = r0 >> 5
            r1 = r1 & 1
            if (r1 != r3) goto L64
            com.t4game.GameWorld r1 = r5.gameworld
            r1.commBulletinOn = r4
        L64:
            int r1 = r0 >> 3
            r1 = r1 & 1
            if (r1 != r3) goto Lba
            r1 = r3
        L6b:
            int r0 = r0 >> 1
            r0 = r0 & 1
            if (r0 != r3) goto L78
            com.t4game.GameWorld r0 = r5.gameworld
            byte r2 = com.t4game.GameWorld.ONLOADING
            r0.setLoadingState(r2)
        L78:
            r0 = r1
            goto L29
        L7a:
            com.t4game.GameWorld r0 = r5.gameworld
            com.t4game.IoBuffer r0 = r0.sendBuffer
            r0.putBoolean(r8)
            com.t4game.GameWorld r0 = r5.gameworld
            com.t4game.IoBuffer r0 = r0.sendBuffer
            r1 = r7[r3]
            r0.putString(r1)
            byte[] r0 = r5.cmdlist
            if (r0 != 0) goto L96
            com.t4game.GameWorld r0 = r5.gameworld
            com.t4game.IoBuffer r0 = r0.sendBuffer
            r0.putByte(r4)
            goto L49
        L96:
            com.t4game.GameWorld r0 = r5.gameworld
            com.t4game.IoBuffer r0 = r0.sendBuffer
            byte[] r1 = r5.cmdlist
            int r1 = r1.length
            byte r1 = (byte) r1
            r0.putByte(r1)
            r0 = r4
        La2:
            byte[] r1 = r5.cmdlist
            int r1 = r1.length
            if (r0 >= r1) goto L49
            com.t4game.GameWorld r1 = r5.gameworld
            com.t4game.IoBuffer r1 = r1.sendBuffer
            byte[] r2 = r5.cmdlist
            r2 = r2[r0]
            r1.putByte(r2)
            int r0 = r0 + 1
            byte r0 = (byte) r0
            goto La2
        Lb6:
            r0 = r4
            goto L59
        Lb8:
            r0 = r4
            goto L59
        Lba:
            r1 = r4
            goto L6b
        Lbc:
            r1 = r4
            goto L1d
        */
        throw new UnsupportedOperationException("Method not decompiled: com.t4game.CommBulletin.sendActionMessage(int, java.lang.String[], boolean):boolean");
    }

    private boolean sendMessage(boolean z, boolean z2) {
        if (z2) {
            this.gameworld.setLoadingState(GameWorld.ONLOADING);
        }
        this.gameworld.sendBuffer.clearSend();
        this.gameworld.sendBuffer.putBoolean(z);
        this.gameworld.sendBuffer.putByte((byte) this.cmdlist.length);
        for (byte b = 0; b < this.cmdlist.length; b = (byte) (b + 1)) {
            this.gameworld.sendBuffer.putByte(this.cmdlist[b]);
        }
        return this.gameworld.network.SendData(this.cmd, this.gameworld.sendBuffer.toBuffer());
    }

    public void commButtetinCloseDeal(int i) {
        boolean z = false;
        if (this.tagActionIndex == -1) {
            if (i == -6 || i == -5 || i == -7) {
                z = true;
            }
        } else if (i == -7) {
            z = true;
        }
        if (z) {
            this.gameworld.closeCurCommButtetin();
        }
    }

    public void draw(Graphics graphics) {
        if (this.type == 0 || this.type == 3) {
            UtilGraphics.paintDialog_Transparent(graphics, this.bulletin_title, this.f1513x, this.f1514y, Defaults.CANVAS_W - (this.f1513x << 1), this.f1511h);
            int i = this.tagLineIndex - (this.lineOfScreen - 1) < 0 ? 0 : this.tagLineIndex - (this.lineOfScreen - 1);
            int i2 = this.tagLineIndex < this.lineOfScreen ? this.lineOfScreen - 1 : this.tagLineIndex;
            this.tag.paint(this.f1513x + 5, this.f1514y + 28 + 5, i, i2, graphics, this.tagActionIndex, false);
            UtilGraphics.drawScrolBar(this.tag.getTotalLine() - (i2 - i), 1, i, (this.f1513x + this.f1512w) - 28, this.f1514y + 28 + 5, ((i2 - i) + 1) * Defaults.sfh, graphics);
            return;
        }
        if (this.type == 1) {
            UtilGraphics.paintFloatingDailog(this.bulletin_title, graphics);
            int i3 = this.tagLineIndex - (this.lineOfScreen - 1) < 0 ? 0 : this.tagLineIndex - (this.lineOfScreen - 1);
            int i4 = this.tagLineIndex < this.lineOfScreen ? this.lineOfScreen - 1 : this.tagLineIndex;
            this.tag.paint(this.f1513x, this.f1514y + 5, i3, i4, graphics, this.tagActionIndex, false);
            UtilGraphics.drawScrolBar(this.tag.getTotalLine() - (i4 - i3), 1, i3, (this.f1513x + this.f1512w) - 28, this.f1514y + 5, ((i4 - i3) + 1) * Defaults.sfh, graphics);
            return;
        }
        if (this.type == 2) {
            int i5 = this.tagLineIndex - (this.lineOfScreen - 1) < 0 ? 0 : this.tagLineIndex - (this.lineOfScreen - 1);
            int i6 = this.tagLineIndex < this.lineOfScreen ? this.lineOfScreen - 1 : this.tagLineIndex;
            this.tag.paint(this.f1513x + 5, this.f1514y + 3, i5, i6, graphics, this.tagActionIndex, false);
            UtilGraphics.drawScrolBar(this.tag.getTotalLine() - (i6 - i5), 1, i5, (this.f1513x + this.f1512w) - 28, this.f1514y + 3, ((i6 - i5) + 1) * Defaults.sfh, graphics);
        }
    }

    public void keyEvent(int i) {
        if (i == -1 || i == -3) {
            if (this.tagLineIndex <= this.lineOfScreen - 1) {
                if (this.tagActionIndex == -1 || this.tagActionIndex <= 0) {
                    return;
                }
                this.tagActionIndex--;
                return;
            }
            if (this.tagActionIndex == -1) {
                this.tagLineIndex--;
                return;
            }
            if (this.tagActionIndex <= 0) {
                this.tagLineIndex--;
                return;
            }
            int i2 = ((int[]) this.tag.xyV.elementAt(((Integer) this.tag.actionA[this.tagActionIndex - 1].lastElement()).intValue()))[3];
            if (this.tagLineIndex <= this.lineOfScreen - 1) {
                this.tagActionIndex--;
                if (i2 <= 5) {
                    i2 = this.lineOfScreen - 1;
                }
                this.tagLineIndex = i2;
                return;
            }
            if (i2 < this.tagLineIndex - this.lineOfScreen) {
                this.tagLineIndex--;
                return;
            }
            this.tagActionIndex--;
            if (i2 <= 5) {
                i2 = this.lineOfScreen - 1;
            }
            this.tagLineIndex = i2;
            return;
        }
        if (i == -2 || i == -4) {
            if (this.tagLineIndex >= this.tag.getTotalLine() - 1) {
                if (this.tagActionIndex == -1 || this.tagActionIndex >= this.tag.actionA.length - 1) {
                    return;
                }
                this.tagActionIndex++;
                return;
            }
            if (this.tagActionIndex == -1) {
                this.tagLineIndex++;
                return;
            }
            if (this.tagActionIndex >= this.tag.actionA.length - 1) {
                this.tagLineIndex++;
                return;
            }
            int i3 = ((int[]) this.tag.xyV.elementAt(((Integer) this.tag.actionA[this.tagActionIndex + 1].firstElement()).intValue()))[3];
            if (this.tagLineIndex > this.lineOfScreen - 1) {
                if (i3 > this.tagLineIndex + 1) {
                    this.tagLineIndex++;
                    return;
                } else {
                    this.tagActionIndex++;
                    this.tagLineIndex = ((int[]) this.tag.xyV.elementAt(((Integer) this.tag.actionA[this.tagActionIndex].lastElement()).intValue()))[3];
                    return;
                }
            }
            if (i3 > this.tagLineIndex) {
                this.tagLineIndex++;
                return;
            }
            this.tagActionIndex++;
            if (i3 >= this.lineOfScreen - 1) {
                this.tagLineIndex = ((int[]) this.tag.xyV.elementAt(((Integer) this.tag.actionA[this.tagActionIndex].lastElement()).intValue()))[3];
                return;
            }
            return;
        }
        if (i == -6 || i == -5) {
            if (this.tagActionIndex != -1) {
                sendActionMessage(((short[]) this.tag.actionStor.elementAt(this.tagActionIndex))[1], (String[]) this.tag.actionParam.elementAt(this.tagActionIndex), true);
                return;
            }
            if (this.type == 3 || this.left == null) {
                return;
            }
            if (((this.loadState >> 4) & 1) == 1) {
                this.gameworld.commBulletinOn = false;
            }
            if (((this.loadState >> 2) & 1) == 1) {
                sendMessage(true, (this.loadState & 1) == 1);
                return;
            }
            return;
        }
        if (i == -7) {
            if (this.tagActionIndex != -1) {
                sendActionMessage(((short[]) this.tag.actionStor.elementAt(this.tagActionIndex))[1], (String[]) this.tag.actionParam.elementAt(this.tagActionIndex), false);
                return;
            }
            if (this.type == 3 || this.right == null) {
                return;
            }
            if (((this.loadState >> 5) & 1) == 1) {
                this.gameworld.commBulletinOn = false;
            }
            if (((this.loadState >> 3) & 1) == 1) {
                sendMessage(false, ((this.loadState >> 1) & 1) == 1);
            }
        }
    }
}
