package com.alipay.sdk.encrypt;

import com.t4game.mmorpg.dreamgame.Constants;
import com.t4game.mmorpg.dreamgame.MessageCommands;

/* renamed from: com.alipay.sdk.encrypt.a */
/* loaded from: classes.dex */
public final class C0184a {

    /* renamed from: a */
    private static final int f379a = 128;

    /* renamed from: b */
    private static final int f380b = 64;

    /* renamed from: c */
    private static final int f381c = 24;

    /* renamed from: d */
    private static final int f382d = 8;

    /* renamed from: e */
    private static final int f383e = 16;

    /* renamed from: f */
    private static final int f384f = 4;

    /* renamed from: g */
    private static final int f385g = -128;

    /* renamed from: h */
    private static final char f386h = '=';

    /* renamed from: i */
    private static final byte[] f387i = new byte[128];

    /* renamed from: j */
    private static final char[] f388j = new char[64];

    static {
        for (int i = 0; i < 128; i++) {
            f387i[i] = -1;
        }
        for (int i2 = 90; i2 >= 65; i2--) {
            f387i[i2] = (byte) (i2 - 65);
        }
        for (int i3 = MessageCommands.ACCEPT_QUEST_MESSAGE; i3 >= 97; i3--) {
            f387i[i3] = (byte) ((i3 - 97) + 26);
        }
        for (int i4 = 57; i4 >= 48; i4--) {
            f387i[i4] = (byte) ((i4 - 48) + 52);
        }
        f387i[43] = 62;
        f387i[47] = 63;
        for (int i5 = 0; i5 <= 25; i5++) {
            f388j[i5] = (char) (i5 + 65);
        }
        int i6 = 26;
        int i7 = 0;
        while (i6 <= 51) {
            f388j[i6] = (char) (i7 + 97);
            i6++;
            i7++;
        }
        int i8 = 52;
        int i9 = 0;
        while (i8 <= 61) {
            f388j[i8] = (char) (i9 + 48);
            i8++;
            i9++;
        }
        f388j[62] = '+';
        f388j[63] = '/';
    }

    /* renamed from: a */
    private static boolean m332a(char c) {
        return c == ' ' || c == '\r' || c == '\n' || c == '\t';
    }

    /* renamed from: b */
    private static boolean m334b(char c) {
        return c == '=';
    }

    /* renamed from: c */
    private static boolean m335c(char c) {
        return c < 128 && f387i[c] != -1;
    }

    /* renamed from: a */
    public static String m331a(byte[] bArr) {
        int i = 0;
        if (bArr == null) {
            return null;
        }
        int length = bArr.length * 8;
        if (length == 0) {
            return "";
        }
        int i2 = length % 24;
        int i3 = length / 24;
        char[] cArr = new char[(i2 != 0 ? i3 + 1 : i3) * 4];
        int i4 = 0;
        int i5 = 0;
        while (i < i3) {
            int i6 = i4 + 1;
            byte b = bArr[i4];
            int i7 = i6 + 1;
            byte b2 = bArr[i6];
            int i8 = i7 + 1;
            byte b3 = bArr[i7];
            byte b4 = (byte) (b2 & 15);
            byte b5 = (byte) (b & 3);
            byte b6 = (b & Constants.REWARD_TYPE_GOODCOIN) == 0 ? (byte) (b >> 2) : (byte) ((b >> 2) ^ 192);
            byte b7 = (b2 & Constants.REWARD_TYPE_GOODCOIN) == 0 ? (byte) (b2 >> 4) : (byte) ((b2 >> 4) ^ MessageCommands.HONOUR_CHANGE_MESSAGE);
            int i9 = (b3 & Constants.REWARD_TYPE_GOODCOIN) == 0 ? b3 >> 6 : (b3 >> 6) ^ MessageCommands.GANG_INFO_MESSAGE;
            int i10 = i5 + 1;
            cArr[i5] = f388j[b6];
            int i11 = i10 + 1;
            cArr[i10] = f388j[b7 | (b5 << 4)];
            int i12 = i11 + 1;
            cArr[i11] = f388j[(b4 << 2) | ((byte) i9)];
            cArr[i12] = f388j[b3 & 63];
            i++;
            i5 = i12 + 1;
            i4 = i8;
        }
        if (i2 == 8) {
            byte b8 = bArr[i4];
            byte b9 = (byte) (b8 & 3);
            int i13 = i5 + 1;
            cArr[i5] = f388j[(b8 & Constants.REWARD_TYPE_GOODCOIN) == 0 ? (byte) (b8 >> 2) : (byte) ((b8 >> 2) ^ 192)];
            int i14 = i13 + 1;
            cArr[i13] = f388j[b9 << 4];
            cArr[i14] = f386h;
            cArr[i14 + 1] = f386h;
        } else if (i2 == 16) {
            byte b10 = bArr[i4];
            byte b11 = bArr[i4 + 1];
            byte b12 = (byte) (b11 & 15);
            byte b13 = (byte) (b10 & 3);
            byte b14 = (b10 & Constants.REWARD_TYPE_GOODCOIN) == 0 ? (byte) (b10 >> 2) : (byte) ((b10 >> 2) ^ 192);
            byte b15 = (b11 & Constants.REWARD_TYPE_GOODCOIN) == 0 ? (byte) (b11 >> 4) : (byte) ((b11 >> 4) ^ MessageCommands.HONOUR_CHANGE_MESSAGE);
            int i15 = i5 + 1;
            cArr[i5] = f388j[b14];
            int i16 = i15 + 1;
            cArr[i15] = f388j[b15 | (b13 << 4)];
            cArr[i16] = f388j[b12 << 2];
            cArr[i16 + 1] = f386h;
        }
        return new String(cArr);
    }

    /* renamed from: a */
    public static byte[] m333a(String str) {
        int i;
        if (str == null) {
            return null;
        }
        char[] charArray = str.toCharArray();
        if (charArray == null) {
            i = 0;
        } else {
            int length = charArray.length;
            int i2 = 0;
            for (int i3 = 0; i3 < length; i3++) {
                char c = charArray[i3];
                if (!(c == ' ' || c == '\r' || c == '\n' || c == '\t')) {
                    charArray[i2] = charArray[i3];
                    i2++;
                }
            }
            i = i2;
        }
        if (i % 4 != 0) {
            return null;
        }
        int i4 = i / 4;
        if (i4 == 0) {
            return new byte[0];
        }
        byte[] bArr = new byte[i4 * 3];
        int i5 = 0;
        int i6 = 0;
        int i7 = 0;
        while (i7 < i4 - 1) {
            int i8 = i5 + 1;
            char c2 = charArray[i5];
            if (m335c(c2)) {
                int i9 = i8 + 1;
                char c3 = charArray[i8];
                if (m335c(c3)) {
                    int i10 = i9 + 1;
                    char c4 = charArray[i9];
                    if (m335c(c4)) {
                        int i11 = i10 + 1;
                        char c5 = charArray[i10];
                        if (m335c(c5)) {
                            byte b = f387i[c2];
                            byte b2 = f387i[c3];
                            byte b3 = f387i[c4];
                            byte b4 = f387i[c5];
                            int i12 = i6 + 1;
                            bArr[i6] = (byte) ((b << 2) | (b2 >> 4));
                            int i13 = i12 + 1;
                            bArr[i12] = (byte) (((b2 & 15) << 4) | ((b3 >> 2) & 15));
                            i6 = i13 + 1;
                            bArr[i13] = (byte) ((b3 << 6) | b4);
                            i7++;
                            i5 = i11;
                        }
                    }
                }
            }
            return null;
        }
        int i14 = i5 + 1;
        char c6 = charArray[i5];
        if (m335c(c6)) {
            int i15 = i14 + 1;
            char c7 = charArray[i14];
            if (m335c(c7)) {
                byte b5 = f387i[c6];
                byte b6 = f387i[c7];
                int i16 = i15 + 1;
                char c8 = charArray[i15];
                char c9 = charArray[i16];
                if (!m335c(c8) || !m335c(c9)) {
                    if (m334b(c8) && m334b(c9)) {
                        if ((b6 & 15) != 0) {
                            return null;
                        }
                        byte[] bArr2 = new byte[(i7 * 3) + 1];
                        System.arraycopy(bArr, 0, bArr2, 0, i7 * 3);
                        bArr2[i6] = (byte) ((b6 >> 4) | (b5 << 2));
                        return bArr2;
                    }
                    if (m334b(c8) || !m334b(c9)) {
                        return null;
                    }
                    byte b7 = f387i[c8];
                    if ((b7 & 3) != 0) {
                        return null;
                    }
                    byte[] bArr3 = new byte[(i7 * 3) + 2];
                    System.arraycopy(bArr, 0, bArr3, 0, i7 * 3);
                    bArr3[i6] = (byte) ((b5 << 2) | (b6 >> 4));
                    bArr3[i6 + 1] = (byte) (((b7 >> 2) & 15) | ((b6 & 15) << 4));
                    return bArr3;
                }
                byte b8 = f387i[c8];
                byte b9 = f387i[c9];
                int i17 = i6 + 1;
                bArr[i6] = (byte) ((b5 << 2) | (b6 >> 4));
                bArr[i17] = (byte) (((b6 & 15) << 4) | ((b8 >> 2) & 15));
                bArr[i17 + 1] = (byte) (b9 | (b8 << 6));
                return bArr;
            }
        }
        return null;
    }

    /* renamed from: a */
    private static int m330a(char[] cArr) {
        if (cArr == null) {
            return 0;
        }
        int length = cArr.length;
        int i = 0;
        for (int i2 = 0; i2 < length; i2++) {
            char c = cArr[i2];
            if (!(c == ' ' || c == '\r' || c == '\n' || c == '\t')) {
                cArr[i] = cArr[i2];
                i++;
            }
        }
        return i;
    }
}
