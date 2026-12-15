package com.alipay.security.mobile.module.commonutils.crypto;

import com.t4game.mmorpg.dreamgame.MessageCommands;

/* renamed from: com.alipay.security.mobile.module.commonutils.crypto.a */
/* loaded from: classes.dex */
public final class C0236a {

    /* renamed from: a */
    public static final String f539a = "iso8859-1";

    /* renamed from: b */
    public static final String f540b = "US-ASCII";

    /* renamed from: c */
    private static char[] f541c = {'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z', 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '+', '/'};

    /* renamed from: d */
    private static byte[] f542d = {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 62, -1, -1, -1, 63, 52, 53, 54, 55, 56, 57, 58, 59, 60, 61, -1, -1, -1, -1, -1, -1, -1, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, -1, -1, -1, -1, -1, -1, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, -1, -1, -1, -1, -1};

    private C0236a() {
    }

    /* renamed from: a */
    public static String m573a(byte[] bArr) {
        StringBuffer stringBuffer = new StringBuffer();
        int length = bArr.length;
        int i = 0;
        while (true) {
            if (i >= length) {
                break;
            }
            int i2 = i + 1;
            int i3 = bArr[i] & 255;
            if (i2 == length) {
                stringBuffer.append(f541c[i3 >>> 2]);
                stringBuffer.append(f541c[(i3 & 3) << 4]);
                stringBuffer.append("==");
                break;
            }
            int i4 = i2 + 1;
            int i5 = bArr[i2] & 255;
            if (i4 == length) {
                stringBuffer.append(f541c[i3 >>> 2]);
                stringBuffer.append(f541c[((i3 & 3) << 4) | ((i5 & MessageCommands.HONOUR_CHANGE_MESSAGE) >>> 4)]);
                stringBuffer.append(f541c[(i5 & 15) << 2]);
                stringBuffer.append("=");
                break;
            }
            int i6 = i4 + 1;
            int i7 = bArr[i4] & 255;
            stringBuffer.append(f541c[i3 >>> 2]);
            stringBuffer.append(f541c[((i3 & 3) << 4) | ((i5 & MessageCommands.HONOUR_CHANGE_MESSAGE) >>> 4)]);
            stringBuffer.append(f541c[((i5 & 15) << 2) | ((i7 & 192) >>> 6)]);
            stringBuffer.append(f541c[i7 & 63]);
            i = i6;
        }
        return stringBuffer.toString();
    }

    /* renamed from: a */
    public static byte[] m574a(String str) {
        int i;
        byte b;
        int i2;
        byte b2;
        int i3;
        byte b3;
        byte b4;
        StringBuffer stringBuffer = new StringBuffer();
        byte[] bytes = str.getBytes(f540b);
        int length = bytes.length;
        int i4 = 0;
        while (i4 < length) {
            while (true) {
                i = i4 + 1;
                b = f542d[bytes[i4]];
                if (i >= length || b != -1) {
                    break;
                }
                i4 = i;
            }
            if (b == -1) {
                break;
            }
            int i5 = i;
            while (true) {
                i2 = i5 + 1;
                b2 = f542d[bytes[i5]];
                if (i2 >= length || b2 != -1) {
                    break;
                }
                i5 = i2;
            }
            if (b2 == -1) {
                break;
            }
            stringBuffer.append((char) ((b << 2) | ((b2 & 48) >>> 4)));
            int i6 = i2;
            while (true) {
                i3 = i6 + 1;
                byte b5 = bytes[i6];
                if (b5 == 61) {
                    return stringBuffer.toString().getBytes(f539a);
                }
                b3 = f542d[b5];
                if (i3 >= length || b3 != -1) {
                    break;
                }
                i6 = i3;
            }
            if (b3 == -1) {
                break;
            }
            stringBuffer.append((char) (((b2 & 15) << 4) | ((b3 & 60) >>> 2)));
            do {
                int i7 = i3;
                i3 = i7 + 1;
                byte b6 = bytes[i7];
                if (b6 != 61) {
                    b4 = f542d[b6];
                    if (i3 >= length) {
                        break;
                    }
                } else {
                    return stringBuffer.toString().getBytes(f539a);
                }
            } while (b4 == -1);
            if (b4 == -1) {
                break;
            }
            stringBuffer.append((char) (((b3 & 3) << 6) | b4));
            i4 = i3;
        }
        return stringBuffer.toString().getBytes(f539a);
    }
}
