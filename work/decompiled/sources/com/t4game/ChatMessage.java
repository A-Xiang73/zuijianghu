package com.t4game;

import com.t4game.mmorpg.dreamgame.ClientConstants;
import java.lang.reflect.Array;
import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public class ChatMessage {
    int logtick;
    private int pointerLineStart;
    int privateOutgoingAuthorId;
    byte type;
    public static byte TimeStateInChat = 0;
    public static long ChatTime = 0;
    public static final int COLOR_POS = ClientConstants.CHAT_CHANNELCOLOR[7];
    int stringColor = -1;
    boolean isGM = false;
    byte goodsSize = 0;
    byte posSize = 0;
    short sceneId = -1;

    /* renamed from: gx */
    int f1504gx = 0;

    /* renamed from: gy */
    int f1505gy = 0;
    String name = "";
    byte spriteType = 3;
    int spriteId = 0;
    String finalMessage = null;
    String[] message = null;
    String[] HString = null;
    RoleGoods[] goods = null;
    int[] color = null;
    int[] goodsId = null;
    byte paintStart = 0;
    byte paintEnd = 0;
    byte scrollType = 2;
    byte specialType = 0;

    /* renamed from: f */
    Font f1503f = Defaults.f1521sf;
    private int pointerX = 0;
    private int pointerY = 0;
    private int pointerW = 0;
    private int pointerH = 0;
    Vector xyV = new Vector();
    Vector StringV = new Vector();
    Vector colorV = new Vector();

    public ChatMessage() {
        this.logtick = 0;
        this.logtick = 0;
    }

    public void drawHightColor(int i, int i2, Graphics graphics, int i3, int i4) {
        for (int i5 = 0; i5 < this.StringV.size(); i5++) {
            int[] iArr = (int[]) this.colorV.elementAt(i5);
            if (iArr[2] >= i3 && iArr[2] < i4) {
                int i6 = ((short[]) this.xyV.elementAt(i5))[0] + i;
                int height = (((short[]) this.xyV.elementAt(i5))[1] + i2) - (this.f1503f.getHeight() * i3);
                String str = (String) this.StringV.elementAt(i5);
                UtilGraphics.drawString(str, i6, height, 20, -1, PetEggDisplay.segmentColor(this, iArr), graphics);
                graphics.setColor(16776960);
                graphics.drawLine(i6, this.f1503f.getHeight() + height, this.f1503f.stringWidth(str) + i6, height + this.f1503f.getHeight());
            }
        }
    }

    public int[] getGoodColors() {
        if (this.goods == null || this.goods.length <= 0) {
            return null;
        }
        int[] iArr = new int[this.goods.length];
        for (int i = 0; i < this.goods.length; i++) {
            int[] iArr2 = ClientConstants.QUALITYCOLOR;
            iArr[i] = PetEggDisplay.linkColor(this.goods[i], null);
        }
        return iArr;
    }

    public String[] getGoodNames() {
        if (this.goods == null || this.goods.length <= 0) {
            return null;
        }
        String[] strArr = new String[this.goods.length];
        for (int i = 0; i < this.goods.length; i++) {
            strArr[i] = this.goods[i].getName();
        }
        return strArr;
    }

    public void initGoods(int i) {
        if (i <= 0) {
            this.goods = null;
            this.goodsId = null;
        } else {
            this.goods = new RoleGoods[i];
            this.goodsId = new int[i];
        }
    }

    public void initHString(int i) {
        if (i <= 0) {
            this.HString = null;
            this.color = null;
        } else {
            this.HString = new String[i];
            this.color = new int[i];
        }
    }

    public void initHightColorGoods(int i) {
        if (i <= 0) {
            this.goods = null;
            this.goodsId = null;
            this.HString = null;
            this.color = null;
            return;
        }
        this.goods = new RoleGoods[i];
        this.goodsId = new int[i];
        this.HString = new String[i];
        this.color = new int[i];
    }

    public void initMessage(String str) {
        this.pointerW = Defaults.CANVAS_W - 10;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("[" + ClientConstants.chatType[this.type] + "]");
        if (!UtilString.empty(this.name)) {
            stringBuffer.append(this.name + ":");
        }
        stringBuffer.append(str);
        this.finalMessage = stringBuffer.toString();
        initMessage(UtilString.replaceChatFaceWithFlog(this.finalMessage), this.pointerW, Defaults.f1521sf);
    }

    public boolean isPointed() {
        return PointerUtil.isPointerInArea(this.pointerX, this.pointerY, this.pointerW, this.pointerH);
    }

    public ChatMessage copy() {
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.type = this.type;
        chatMessage.stringColor = this.stringColor;
        TimeStateInChat = TimeStateInChat;
        chatMessage.isGM = this.isGM;
        chatMessage.name = this.name;
        chatMessage.spriteType = this.spriteType;
        chatMessage.spriteId = this.spriteId;
        chatMessage.privateOutgoingAuthorId = this.privateOutgoingAuthorId;
        chatMessage.finalMessage = this.finalMessage;
        chatMessage.HString = this.HString;
        chatMessage.goods = this.goods;
        chatMessage.goodsSize = this.goodsSize;
        chatMessage.posSize = this.posSize;
        chatMessage.sceneId = this.sceneId;
        chatMessage.f1504gx = this.f1504gx;
        chatMessage.f1505gy = this.f1505gy;
        chatMessage.color = this.color;
        chatMessage.goodsId = this.goodsId;
        ChatTime = ChatTime;
        return chatMessage;
    }

    public void draw(int i, int i2, Graphics graphics, int i3, int i4) {
        graphics.setFont(this.f1503f);
        if (FrameClock.isLogicFrame()) {
            this.logtick++;
        }
        if (this.stringColor == -1) {
            if (this.isGM) {
                graphics.setColor(16711935);
            } else {
                graphics.setColor(ClientConstants.CHAT_CHANNELCOLOR[this.type]);
            }
        } else {
            graphics.setColor(this.stringColor);
        }
        for (int i5 = i3; i5 < i4; i5++) {
            UtilGraphics.drawStringWithImage(graphics, this.message[i5], i, ((i5 - i3) * this.f1503f.getHeight()) + i2);
        }
        if (this.HString != null) {
            drawHightColor(i, i2, graphics, i3, i4);
        }
        this.pointerLineStart = i3;
        this.pointerX = i;
        this.pointerY = i2;
        this.pointerH = (i4 - i3) * graphics.getFont().getHeight();
        graphics.setFont(Defaults.f1521sf);
    }

    public void initMessage(String str, int i, Font font) {
        int i2;
        String str2 = str;
        Font font2 = font;
        this.f1503f = font2;
        short s = 0;
        this.pointerH = 0;
        this.StringV.removeAllElements();
        this.xyV.removeAllElements();
        this.colorV.removeAllElements();
        this.message = UtilString.refreashChatFaceFlog(UtilString.split(str, i, font));
        if (this.HString != null) {
            int length = this.HString.length;
            Hashtable hashtable = new Hashtable();
            int i3 = 2;
            int i4 = 1;
            int[][] iArr = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, length, 2);
            int i5 = 0;
            while (i5 < length) {
                String str3 = this.HString[i5];
                if (hashtable.containsKey(str3)) {
                    i2 = Integer.parseInt((String) hashtable.get(str3));
                } else {
                    i2 = 0;
                }
                int indexOf = str2.indexOf("[" + str3 + "]", i2);
                boolean z = indexOf >= 0 && this.goods != null && i5 < this.goods.length;
                if (indexOf >= 0) {
                    if (!z) {
                        indexOf++;
                    }
                } else {
                    indexOf = str2.indexOf(str3, i2);
                }
                iArr[i5][0] = indexOf;
                iArr[i5][1] = ((str3.length() + indexOf) - 1) + (z ? 2 : 0);
                if (indexOf >= 0) {
                    hashtable.put(str3, String.valueOf(iArr[i5][1] + 1));
                }
                i5++;
            }
            int length2 = this.message.length;
            short[][] sArr = (short[][]) Array.newInstance((Class<?>) Short.TYPE, length2, 2);
            for (int i6 = 0; i6 < length2; i6++) {
                if (i6 == 0) {
                    sArr[i6][0] = 0;
                    sArr[i6][1] = (short) (this.message[i6].length() - 1);
                } else {
                    sArr[i6][0] = (short) (sArr[i6 - 1][1] + 1);
                    sArr[i6][1] = (short) ((sArr[i6][0] + this.message[i6].length()) - 1);
                }
            }
            int i7 = 0;
            while (i7 < length) {
                if (iArr[i7][s] != -1) {
                    short s2 = Util.getlineNum(sArr, (short) iArr[i7][s]);
                    short s3 = (short) (iArr[i7][s] - sArr[s2][s]);
                    short s4 = Util.getlineNum(sArr, (short) iArr[i7][i4]);
                    if (s2 == s4) {
                        this.StringV.addElement(str2.substring(iArr[i7][s], iArr[i7][i4] + i4));
                        short[] sArr2 = new short[i3];
                        if (s3 == 0) {
                            sArr2[s] = s;
                            sArr2[i4] = (short) (font.getHeight() * s2);
                        } else {
                            sArr2[s] = (short) font2.stringWidth(str2.substring(sArr[s2][s], iArr[i7][s]));
                            sArr2[i4] = (short) (font.getHeight() * s2);
                        }
                        this.xyV.addElement(sArr2);
                        this.colorV.addElement(new int[]{this.color[i7], (byte) i7, (byte) s2});
                    } else {
                        int i8 = s4 - s2;
                        int i9 = 0;
                        while (i9 <= i8) {
                            if (i9 == 0) {
                                this.StringV.addElement(str2.substring(iArr[i7][s], sArr[s2][i4] + 1));
                                short[] sArr3 = new short[2];
                                if (s3 == 0) {
                                    sArr3[0] = 0;
                                    sArr3[i4] = (short) (font.getHeight() * s2);
                                } else {
                                    sArr3[0] = (short) font2.stringWidth(str2.substring(sArr[s2][0], iArr[i7][0]));
                                    sArr3[1] = (short) (font.getHeight() * s2);
                                }
                                this.xyV.addElement(sArr3);
                                this.colorV.addElement(new int[]{this.color[i7], (byte) i7, (byte) s2});
                            } else if (i9 == i8) {
                                this.StringV.addElement(str2.substring(sArr[s4][0], iArr[i7][1] + 1));
                                this.xyV.addElement(new short[]{0, (short) (font.getHeight() * s4)});
                                this.colorV.addElement(new int[]{this.color[i7], (byte) i7, (byte) s4});
                            } else {
                                int i10 = s2 + i9;
                                this.StringV.addElement(str2.substring(sArr[i10][0], sArr[i10][1] + 1));
                                this.xyV.addElement(new short[]{0, (short) (font.getHeight() * i10)});
                                this.colorV.addElement(new int[]{this.color[i7], (byte) i7, (byte) i10});
                            }
                            i9++;
                            str2 = str;
                            font2 = font;
                            s = 0;
                            i4 = 1;
                        }
                    }
                }
                i7++;
                str2 = str;
                font2 = font;
                s = 0;
                i3 = 2;
                i4 = 1;
            }
        }
        this.paintEnd = (byte) this.message.length;
    }

    public int pointedGoodsIndex() {
        if (this.goods == null || !isPointed()) {
            return -1;
        }
        int i = PointerUtil.releaseX - this.pointerX;
        int i2 = PointerUtil.releaseY - this.pointerY;
        if (i2 < 0 || i2 >= this.pointerH) {
            return -1;
        }
        int height = i2 + (this.pointerLineStart * this.f1503f.getHeight());
        for (int i3 = 0; i3 < this.StringV.size(); i3++) {
            int i4 = ((int[]) this.colorV.elementAt(i3))[1];
            if (i4 >= 0 && i4 < this.goods.length) {
                short[] sArr = (short[]) this.xyV.elementAt(i3);
                int stringWidth = this.f1503f.stringWidth((String) this.StringV.elementAt(i3));
                if (i >= sArr[0] && i < sArr[0] + stringWidth && height >= sArr[1] && height < sArr[1] + this.f1503f.getHeight()) {
                    return i4;
                }
            }
        }
        return -1;
    }
}
