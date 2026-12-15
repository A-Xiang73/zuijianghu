package com.t4game;

import com.alipay.sdk.sys.C0203a;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Random;
import java.util.Vector;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Image;
import javax.microedition.midlet.MIDlet;
import javax.microedition.p070io.ConnectionNotFoundException;

/* loaded from: classes.dex */
public final class Util {
    static Random rand = new Random();
    public static final boolean isKEmulator = GameScreen.isABB();

    public static final int ByteToInt(byte[] bArr) {
        return ((bArr[0] & 255) << 24) | ((bArr[1] & 255) << 16) | ((bArr[2] & 255) << 8) | (bArr[3] & 255);
    }

    public static Vector[] InitHighColor(int i, int i2, int i3, int i4, String str, String[] strArr, int[] iArr) {
        String[] strArr2;
        int i5;
        if (str == null) {
            return null;
        }
        Vector vector = new Vector();
        Vector vector2 = new Vector();
        if (strArr != null) {
            for (byte b = 0; b < strArr.length; b = (byte) (b + 1)) {
                if (strArr[b] != "" && str.indexOf(strArr[b]) != -1) {
                    vector.addElement(strArr[b]);
                }
            }
        }
        if (vector.size() != 0) {
            strArr2 = new String[vector.size()];
            byte b2 = 0;
            while (true) {
                byte b3 = b2;
                if (b3 >= vector.size()) {
                    break;
                }
                strArr2[b3] = (String) vector.elementAt(b3);
                b2 = (byte) (b3 + 1);
            }
        } else {
            strArr2 = null;
        }
        Vector vector3 = new Vector();
        Vector vector4 = new Vector();
        Vector vector5 = new Vector();
        Vector vector6 = new Vector();
        String[] splitStringOneScreen = splitStringOneScreen(str, i3, Defaults.f1521sf);
        int length = splitStringOneScreen.length;
        if (strArr2 == null) {
            for (int i6 = 0; i6 < length; i6++) {
                vector5.addElement(splitStringOneScreen[i6]);
                vector6.addElement(new short[]{(short) i, (short) ((i6 * i4) + i2)});
            }
            return new Vector[]{vector3, vector4, vector5, vector6, vector2};
        }
        int i7 = 0;
        int i8 = 0;
        int i9 = 0;
        while (i9 < strArr2.length) {
            int i10 = i8;
            while (true) {
                int indexOf = str.indexOf(strArr2[i9], i7);
                if (indexOf != -1) {
                    i7 = indexOf + strArr2[i9].length();
                    i10++;
                }
            }
            i7 = 0;
            i9++;
            i8 = i10;
        }
        int[][] iArr2 = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, i8, 2);
        int i11 = 0;
        int i12 = 0;
        for (int i13 = 0; i13 < strArr2.length; i13++) {
            while (true) {
                int indexOf2 = str.indexOf(strArr2[i13], i12);
                if (indexOf2 != -1) {
                    iArr2[i11][0] = indexOf2;
                    iArr2[i11][1] = iArr2[i11][0] + strArr2[i13].length();
                    i11++;
                    i12 = indexOf2 + strArr2[i13].length();
                }
            }
            i12 = 0;
        }
        for (int i14 = 0; i14 < iArr2.length - 1; i14++) {
            for (int i15 = i14 + 1; i15 < iArr2.length; i15++) {
                if (iArr2[i14][0] > iArr2[i15][0]) {
                    int i16 = iArr2[i14][0];
                    iArr2[i14][0] = iArr2[i15][0];
                    iArr2[i15][0] = i16;
                    int i17 = iArr2[i14][1];
                    iArr2[i14][1] = iArr2[i15][1];
                    iArr2[i15][1] = i17;
                }
            }
        }
        int i18 = iArr2[0][0] == 0 ? iArr2[iArr2.length - 1][1] == str.length() ? i8 - 1 : i8 : iArr2[iArr2.length - 1][1] == str.length() ? i8 : i8 + 1;
        short[][] sArr = (short[][]) Array.newInstance((Class<?>) Short.TYPE, i18, 2);
        int i19 = 0;
        for (int i20 = 0; i20 < i18 && i19 < i8; i20++) {
            if (i20 == 0 && i19 == 0) {
                if (iArr2[0][0] == 0) {
                    sArr[i20][0] = (short) iArr2[i19][1];
                    i19++;
                    sArr[i20][1] = (short) iArr2[i19][0];
                } else {
                    sArr[i20][0] = 0;
                    sArr[i20][1] = (short) iArr2[i19][0];
                }
            } else if (i19 != i8 - 1) {
                sArr[i20][0] = (short) iArr2[i19][1];
                i19++;
                sArr[i20][1] = (short) iArr2[i19][0];
                if (sArr[i20][1] < sArr[i20][0]) {
                    sArr[i20][1] = sArr[i20][0];
                }
            } else if (iArr2[i19][1] != str.length()) {
                sArr[i20][0] = (short) iArr2[i19][1];
                sArr[i20][1] = (short) str.length();
            }
        }
        short[][] sArr2 = (short[][]) Array.newInstance((Class<?>) Short.TYPE, length, 2);
        for (int i21 = 0; i21 < length; i21++) {
            if (i21 == 0) {
                sArr2[i21][0] = 0;
                sArr2[i21][1] = (short) splitStringOneScreen[i21].length();
            } else {
                sArr2[i21][0] = sArr2[i21 - 1][1];
                sArr2[i21][1] = (short) (sArr2[i21][0] + splitStringOneScreen[i21].length());
            }
        }
        for (int i22 = 0; i22 < i18; i22++) {
            if (sArr[i22][0] != -1) {
                short s = getlineNum(sArr2, sArr[i22][0]);
                short s2 = (short) (sArr[i22][0] - sArr2[s][0]);
                short s3 = getlineNum(sArr2, sArr[i22][1]);
                if (s == s3) {
                    vector5.addElement(str.substring(sArr[i22][0], sArr[i22][1]));
                    short[] sArr3 = new short[2];
                    if (s2 == 0) {
                        sArr3[0] = (short) i;
                        sArr3[1] = (short) ((s * i4) + i2);
                    } else {
                        sArr3[0] = (short) (Defaults.f1521sf.stringWidth(str.substring(sArr2[s][0], sArr[i22][0])) + i);
                        sArr3[1] = (short) ((s * i4) + i2);
                    }
                    vector6.addElement(sArr3);
                } else {
                    int i23 = s3 - s;
                    for (int i24 = 0; i24 <= i23; i24++) {
                        short[] sArr4 = new short[2];
                        if (i24 == 0) {
                            vector5.addElement(str.substring(sArr[i22][0], sArr2[s][1]));
                            if (s2 == 0) {
                                sArr4[0] = (short) i;
                                sArr4[1] = (short) ((s * i4) + i2);
                            } else {
                                sArr4[0] = (short) (Defaults.f1521sf.stringWidth(str.substring(sArr2[s][0], sArr[i22][0])) + i);
                                sArr4[1] = (short) ((s * i4) + i2);
                            }
                            vector6.addElement(sArr4);
                        } else if (i24 == i23) {
                            vector5.addElement(str.substring(sArr2[s3][0], sArr[i22][1]));
                            sArr4[0] = (short) i;
                            sArr4[1] = (short) ((s3 * i4) + i2);
                            vector6.addElement(sArr4);
                        } else {
                            vector5.addElement(str.substring(sArr2[s + i24][0], sArr2[s + i24][1]));
                            sArr4[0] = (short) i;
                            sArr4[1] = (short) (((s + i24) * i4) + i2);
                            vector6.addElement(sArr4);
                        }
                    }
                }
            }
        }
        for (int i25 = 0; i25 < i8; i25++) {
            if (iArr2[i25][0] != -1) {
                short s4 = getlineNum(sArr2, (short) iArr2[i25][0]);
                short s5 = (short) (iArr2[i25][0] - sArr2[s4][0]);
                short s6 = getlineNum(sArr2, (short) iArr2[i25][1]);
                if (s4 == s6) {
                    vector3.addElement(str.substring(iArr2[i25][0], iArr2[i25][1]));
                    short[] sArr5 = new short[2];
                    if (s5 == 0) {
                        sArr5[0] = (short) i;
                        sArr5[1] = (short) ((s4 * i4) + i2);
                    } else {
                        sArr5[0] = (short) (Defaults.f1521sf.stringWidth(str.substring(sArr2[s4][0], iArr2[i25][0])) + i);
                        sArr5[1] = (short) ((s4 * i4) + i2);
                    }
                    vector4.addElement(sArr5);
                } else {
                    int i26 = s6 - s4;
                    for (int i27 = 0; i27 <= i26; i27++) {
                        short[] sArr6 = new short[2];
                        if (i27 == 0) {
                            vector3.addElement(str.substring(iArr2[i25][0], sArr2[s4][1]));
                            if (s5 == 0) {
                                sArr6[0] = (short) i;
                                sArr6[1] = (short) ((s4 * i4) + i2);
                            } else {
                                sArr6[0] = (short) (Defaults.f1521sf.stringWidth(str.substring(sArr2[s4][0], iArr2[i25][0])) + i);
                                sArr6[1] = (short) ((s4 * i4) + i2);
                            }
                            vector4.addElement(sArr6);
                        } else if (i27 == i26) {
                            vector3.addElement(str.substring(sArr2[s6][0], iArr2[i25][1]));
                            sArr6[0] = (short) i;
                            sArr6[1] = (short) ((s6 * i4) + i2);
                            vector4.addElement(sArr6);
                        } else {
                            vector3.addElement(str.substring(sArr2[s4 + i27][0], sArr2[s4 + i27][1]));
                            sArr6[0] = (short) i;
                            sArr6[1] = (short) (((s4 + i27) * i4) + i2);
                            vector4.addElement(sArr6);
                        }
                    }
                }
            }
        }
        int i28 = 0;
        while (true) {
            int i29 = i28;
            if (i29 >= vector3.size()) {
                break;
            }
            if (((String) vector3.elementAt(i29)).equals("")) {
                vector3.removeElementAt(i29);
                vector4.removeElementAt(i29);
            }
            i28 = i29 + 1;
        }
        int i30 = 0;
        while (i30 < vector3.size()) {
            int i31 = 0;
            while (true) {
                i5 = i30;
                if (i31 >= strArr2.length) {
                    break;
                }
                if (((String) vector3.elementAt(i5)).equals(strArr2[i31])) {
                    vector2.addElement(iArr[i31] + "");
                    i30 = i5;
                } else {
                    String str2 = (String) vector3.elementAt(i5);
                    if (strArr2[i31].indexOf(str2) != -1) {
                        vector2.addElement(iArr[i31] + "");
                        if (i5 < vector3.size() - 1) {
                            if (strArr2[i31].equals(str2 + ((String) vector3.elementAt(i5 + 1)))) {
                                vector2.addElement(iArr[i31] + "");
                                i30 = i5 + 1;
                            }
                        }
                    }
                    i30 = i5;
                }
                i31++;
            }
            i30 = i5 + 1;
        }
        return new Vector[]{vector3, vector4, vector5, vector6, vector2};
    }

    public static final byte[] IntToByte(int i) {
        return new byte[]{(byte) (((-16777216) & i) >> 24), (byte) ((16711680 & i) >> 16), (byte) ((65280 & i) >> 8), (byte) (i & 255)};
    }

    public static final byte Num_R2(int i) {
        return (byte) ((i >> 2) & 255);
    }

    /* JADX WARN: Type inference failed for: r0v0, types: [com.t4game.Util$1] */
    public static void OpenIE(final MIDlet mIDlet, final String str) {
        if (mIDlet == null) {
            return;
        }
        new Thread() { // from class: com.t4game.Util.1
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                try {
                    MIDlet.this.platformRequest(str);
                } catch (ConnectionNotFoundException e) {
                }
            }
        }.start();
    }

    public static int String2Int(String str) {
        try {
            return Integer.parseInt(str);
        } catch (Exception e) {
            return 0;
        }
    }

    public static int abs(int i) {
        return i >= 0 ? i : -i;
    }

    public static String[] add2StrArray(String[] strArr, String str, int i) {
        if (str == null) {
            return strArr;
        }
        if (strArr == null) {
            return new String[]{str};
        }
        Vector vector = new Vector();
        for (int i2 = 0; i2 < strArr.length; i2++) {
            if (i2 == i) {
                vector.addElement(str);
            }
            vector.addElement(strArr[i2]);
        }
        if (strArr.length == i) {
            vector.addElement(str);
        }
        String[] strArr2 = new String[vector.size()];
        vector.copyInto(strArr2);
        return strArr2;
    }

    public static void addIcon2(Hashtable hashtable, short s) {
        GPNGGroupData gPNGGroupData;
        if (s >= 0 && (gPNGGroupData = (GPNGGroupData) GDataManager.getObjectData(GDataManager.DATATYPE_PNGGROUP, String.valueOf(s / 1000), false)) != null) {
            gPNGGroupData.getImageMap(getTaxisId(new short[]{s}), hashtable);
        }
    }

    public static boolean bInRect(int i, int i2, int i3, int i4, int i5, int i6) {
        return i >= i3 && i <= i3 + i5 && i2 >= i4 && i2 <= i4 + i6;
    }

    public static String byte2string(byte[] bArr, int i, int i2) {
        try {
            return new String(bArr, i, i2, C0203a.f443l);
        } catch (IOException e) {
            return null;
        }
    }

    public static Image createImage(String str) {
        try {
            return "/gameImage.png".equals(str) ? new HomeMenuImage(HomeFrame.load()) : Image.createImage(str);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Image createImage(byte[] bArr) {
        try {
            return Image.createImage(bArr, 0, bArr.length);
        } catch (Exception e) {
            return null;
        }
    }

    public static int[] delInts(int[] iArr, int i) {
        int i2 = 0;
        int[] iArr2 = null;
        int length = iArr.length;
        if ((i >= 0 || i < length) && length - 1 > 0) {
            iArr2 = new int[iArr.length - 1];
            for (int i3 = 0; i3 < iArr.length; i3++) {
                if (i != i3) {
                    iArr2[i2] = iArr[i3];
                    i2++;
                }
            }
        }
        return iArr2;
    }

    public static Image effect_resizeImage(Image image, int i, int i2) {
        int width = image.getWidth();
        int height = image.getHeight();
        int[] iArr = new int[width * height];
        image.getRGB(iArr, 0, width, 0, 0, width, height);
        int i3 = width * height;
        for (int i4 = 0; i4 < i3; i4++) {
            if (iArr[i4] == -1) {
                iArr[i4] = 16777215;
            }
        }
        int[] iArr2 = new int[i * i2];
        for (int i5 = 0; i5 < i2; i5++) {
            for (int i6 = 0; i6 < i; i6++) {
                iArr2[(i5 * i) + i6] = iArr[((i6 * width) / i) + (((i5 * height) / i2) * width)];
            }
        }
        return Image.createRGBImage(iArr2, i, i2, true);
    }

    public static String getBufTime(int i) {
        return i >= 86400 ? (i / 86400) + "天" : i >= 3600 ? (i / 3600) + "小时" : i >= 60 ? (i / 60) + "分钟" : i + "秒钟";
    }

    public static int getCurrentIndexUPDN(int i, int i2, int i3) {
        if (i3 == -1) {
            return i == 0 ? i2 - 1 : i - 1;
        }
        if (i3 != -2) {
            return i;
        }
        if (i == i2 - 1) {
            return 0;
        }
        return i + 1;
    }

    public static int getDistance2(short s, short s2, short s3, short s4) {
        int i = s - s3;
        int i2 = s2 - s4;
        return (i * i) + (i2 * i2);
    }

    public static byte getFaceDirection(int i, int i2) {
        return Math.abs(i2) > Math.abs(i) ? i2 > 0 ? (byte) 2 : (byte) 0 : i > 0 ? (byte) 1 : (byte) 3;
    }

    public static byte getFaceDirection(GBaseSprite gBaseSprite, GBaseSprite gBaseSprite2) {
        return gBaseSprite2 == null ? gBaseSprite.dir : (gBaseSprite2.mapX == gBaseSprite.mapX || gBaseSprite2.mapY == gBaseSprite.mapY) ? gBaseSprite.dir : getFaceDirection(gBaseSprite2.mapX - gBaseSprite.mapX, gBaseSprite2.mapY - gBaseSprite.mapY);
    }

    public static long getFeeMemory() {
        return Runtime.getRuntime().freeMemory();
    }

    public static byte getHigh4Bits(byte b) {
        return (byte) ((b >> 4) & 15);
    }

    public static Image getImage(Image image, int i, int i2, int i3) {
        if (image == null) {
            return null;
        }
        int[] iArr = new int[i * i2];
        image.getRGB(iArr, 0, i, i3 * i, 0, i, i2);
        return Image.createRGBImage(iArr, i, i2, true);
    }

    public static Image getImageFromPngGroup(short s) {
        Image[] imageFromPngGroup = getImageFromPngGroup(new short[]{s});
        if (imageFromPngGroup == null || imageFromPngGroup.length <= 0) {
            return null;
        }
        return imageFromPngGroup[0];
    }

    public static Image[] getImageFromPngGroup(short[] sArr) {
        byte b = 0;
        if (sArr != null) {
            GPNGGroupData gPNGGroupData = (GPNGGroupData) GDataManager.getObjectData(GDataManager.DATATYPE_PNGGROUP, String.valueOf(sArr[0] / 1000), false);
            if (gPNGGroupData != null) {
                Hashtable imageMap = gPNGGroupData.getImageMap(getTaxisId(sArr), new Hashtable());
                Image[] imageArr = new Image[imageMap.size()];
                Enumeration elements = imageMap.elements();
                while (true) {
                    byte b2 = b;
                    if (!elements.hasMoreElements()) {
                        return imageArr;
                    }
                    b = (byte) (b2 + 1);
                    imageArr[b2] = (Image) elements.nextElement();
                }
            }
        }
        return null;
    }

    public static int getLineNumInt(int i, byte b) {
        if (i % b == 0) {
            return i / b;
        }
        if (i / b == 0) {
            return 1;
        }
        return (i / b) + 1;
    }

    public static byte getLow4Bits(byte b) {
        return (byte) (b & 15);
    }

    public static String getMoney(long j) {
        StringBuffer stringBuffer = new StringBuffer();
        long j2 = j / 100;
        long j3 = j % 100;
        if (j2 > 0) {
            stringBuffer.append(j2 + "金");
        }
        if (j3 > 0) {
            stringBuffer.append(j3 + "银");
        }
        return stringBuffer.toString();
    }

    public static byte getRoleFreeAction(byte b) {
        if (b == 0) {
        }
        return (byte) 1;
    }

    public static String getString(byte[] bArr) {
        if (bArr == null) {
            return null;
        }
        StringBuffer stringBuffer = new StringBuffer();
        for (byte b : bArr) {
            stringBuffer.append((char) b);
        }
        return stringBuffer.toString();
    }

    public static short[] getTaxisId(short[] sArr) {
        boolean z;
        int length = sArr.length;
        short[] sArr2 = new short[length];
        int i = 0;
        for (int i2 = 0; i2 < length; i2++) {
            if (sArr[i2] >= 0) {
                int i3 = 0;
                while (true) {
                    if (i3 >= i) {
                        z = true;
                        break;
                    }
                    if (sArr2[i3] == sArr[i2]) {
                        z = false;
                        break;
                    }
                    i3++;
                }
                if (z) {
                    sArr2[i] = sArr[i2];
                    i = (short) (i + 1);
                }
            }
        }
        short[] sArr3 = new short[i];
        System.arraycopy(sArr2, 0, sArr3, 0, i);
        for (int i4 = 1; i4 < i; i4++) {
            short s = sArr3[i4];
            int i5 = i4;
            while (sArr3[i5 - 1] > s) {
                sArr3[i5] = sArr3[i5 - 1];
                i5--;
                if (i5 <= 0) {
                    break;
                }
            }
            sArr3[i5] = s;
        }
        return sArr3;
    }

    public static final long getTime() {
        return System.currentTimeMillis();
    }

    public static final String getTimeCountDown(int i) {
        int i2 = i / 3600;
        int i3 = (i % 3600) / 60;
        int i4 = i % 60;
        return "" + (i2 < 10 ? "0" + i2 : "" + i2) + ":" + (i3 < 10 ? "0" + i3 : "" + i3) + ":" + (i4 < 10 ? "0" + i4 : "" + i4);
    }

    public static long getTotalMemory() {
        return Runtime.getRuntime().totalMemory();
    }

    public static final byte getTransFlag(boolean z, boolean z2) {
        byte b = z ? (byte) (0 | 2) : (byte) 0;
        return z2 ? (byte) (b | 1) : b;
    }

    public static String getYuanBao(int i, int i2) {
        String str;
        String str2;
        int i3 = i / 100;
        int i4 = i % 100;
        if (i2 == 1) {
            str = "金叶子";
            str2 = "银叶子";
        } else {
            str = "金元宝";
            str2 = "银元宝";
        }
        String str3 = i3 > 0 ? "" + i3 + str : "";
        if (i4 > 0) {
            str3 = str3 + i4 + str2;
        }
        return i == 0 ? 0 + str + 0 + str2 : str3;
    }

    public static short getlineNum(short[][] sArr, short s) {
        for (short s2 = 0; s2 < sArr.length; s2 = (short) (s2 + 1)) {
            if (s >= sArr[s2][0] && s <= sArr[s2][1]) {
                return s2;
            }
        }
        return (short) 0;
    }

    public static void initLongPress() {
        Defaults.longPressKeyCode = Device.KEY_NULL;
        Defaults.longPressTick = 0;
    }

    public static boolean isTrueOnBit(byte b, int i) {
        return ((b >>> i) & 1) != 0;
    }

    public static boolean isTrueOnBit(int i, byte b) {
        return ((i >>> b) & 1) == 1;
    }

    public static boolean isTrueOnBit(long j, int i) {
        return ((j >>> i) & 1) != 0;
    }

    public static int onLongKeyPressed(int i, boolean z) {
        return i;
    }

    static void println(String str) {
        System.out.println(str);
    }

    public static int random(int i) {
        return (rand.nextInt() & MathFP.MAX_VALUE) % i;
    }

    public static final int random(int i, int i2) {
        return i >= i2 ? i : ((rand.nextInt() & MathFP.MAX_VALUE) % (i2 - i)) + i;
    }

    public static void read(InputStream inputStream, byte[] bArr, int i) throws IOException {
        read(inputStream, bArr, 0, i);
    }

    public static void read(InputStream inputStream, byte[] bArr, int i, int i2) throws IOException {
        int i3 = i2;
        int i4 = i;
        while (i3 > 0) {
            int read = inputStream.read(bArr, i4, i3);
            if (read <= 0) {
                return;
            }
            i3 -= read;
            i4 += read;
        }
    }

    public static byte setBitOff(byte b, int i) {
        return (byte) (((1 << i) ^ (-1)) & 255 & b);
    }

    public static int setBitOff(int i, int i2) {
        return ((1 << i2) ^ (-1)) & (-1) & i;
    }

    public static long setBitOff(long j, int i) {
        return ((1 << i) ^ (-1)) & j;
    }

    public static byte setBitOn(byte b, int i) {
        return (byte) (((1 << i) & 255) | b);
    }

    public static int setBitOn(int i, int i2) {
        return ((1 << i2) & (-1)) | i;
    }

    public static long setBitOn(long j, int i) {
        return (1 << i) | j;
    }

    public static int setFlagAt(int i, byte b, boolean z) {
        return z ? setBitOn(i, (int) b) : setBitOff(i, (int) b);
    }

    public static void setLongPressKeyCode(int i) {
        Defaults.longPressKeyCode = i;
    }

    public static String[] split(String str, String str2) {
        if (str.equals("")) {
            return null;
        }
        Vector vector = new Vector();
        int indexOf = str.indexOf(str2);
        int length = str2.length();
        int i = indexOf;
        String str3 = str;
        while (i != -1) {
            vector.addElement(str3.substring(0, i));
            str3 = str3.substring(i + length);
            i = str3.indexOf(str2);
        }
        vector.addElement(str3);
        int size = vector.size();
        String[] strArr = new String[size];
        for (int i2 = 0; i2 < size; i2++) {
            strArr[i2] = (String) vector.elementAt(i2);
        }
        return strArr;
    }

    public static String[] splitStringOneScreen(String str, int i, Font font) {
        Vector vector = new Vector(2, 1);
        String[] strArr = new String[1];
        if (str == null) {
            strArr[0] = " ";
            return strArr;
        }
        int length = str.length();
        if (font.stringWidth(str) <= i) {
            return new String[]{str.substring(0)};
        }
        int i2 = 0;
        while (i2 < length) {
            if (font.stringWidth(str.substring(i2, length)) <= i) {
                vector.addElement(str.substring(i2, length));
                i2 = length;
            } else {
                int i3 = i2;
                while (true) {
                    if (i3 >= length) {
                        break;
                    }
                    if (font.stringWidth(str.substring(i2, i3 + 1)) > i) {
                        vector.addElement(str.substring(i2, i3));
                        i2 = i3;
                        break;
                    }
                    i3++;
                }
            }
        }
        String[] strArr2 = new String[vector.size()];
        for (int i4 = 0; i4 < vector.size(); i4++) {
            strArr2[i4] = (String) vector.elementAt(i4);
        }
        return strArr2;
    }

    public static boolean testInterRect(int i, int i2, int i3, int i4, int i5, int i6) {
        return abs(i - i3) < i5 && abs(i2 - i4) < i6;
    }

    public static boolean testInterRound(int i, int i2, int i3, int i4, int i5) {
        int i6 = i - i3;
        int i7 = i2 - i4;
        return (i6 * i6) + (i7 * i7) <= i5 * i5;
    }

    public static boolean testNpcFlag(byte[] bArr, byte b) {
        for (byte b2 = 0; b2 < bArr.length; b2 = (byte) (b2 + 1)) {
            if (bArr[b2] == b) {
                return true;
            }
        }
        return false;
    }
}
