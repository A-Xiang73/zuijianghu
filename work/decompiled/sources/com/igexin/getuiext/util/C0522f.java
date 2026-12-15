package com.igexin.getuiext.util;

/* renamed from: com.igexin.getuiext.util.f */
/* loaded from: classes.dex */
public class C0522f {
    /* renamed from: a */
    public static void m1636a(int[] iArr, int i, int i2) {
        int i3 = iArr[i];
        iArr[i] = iArr[i2];
        iArr[i2] = i3;
    }

    /* renamed from: a */
    public static boolean m1637a(byte[] bArr) {
        int length = bArr.length;
        if (length <= 0 || length > 256) {
            return false;
        }
        int i = 0;
        for (byte b : bArr) {
            if ((b & 255) == 14 && (i = i + 1) > 3) {
                return false;
            }
        }
        return true;
    }

    /* renamed from: a */
    public static byte[] m1638a(byte[] bArr, byte[] bArr2) {
        int i = 0;
        if (!m1637a(bArr2)) {
            throw new IllegalArgumentException("key is fail!");
        }
        if (bArr.length < 1) {
            throw new IllegalArgumentException("data is fail!");
        }
        int[] iArr = new int[256];
        for (int i2 = 0; i2 < iArr.length; i2++) {
            iArr[i2] = i2;
        }
        int i3 = 0;
        for (int i4 = 0; i4 < iArr.length; i4++) {
            i3 = ((i3 + iArr[i4]) + (bArr2[i4 % bArr2.length] & 255)) % 256;
            m1636a(iArr, i4, i3);
        }
        byte[] bArr3 = new byte[bArr.length];
        int i5 = 0;
        for (int i6 = 0; i6 < bArr3.length; i6++) {
            i5 = (i5 + 1) % 256;
            i = (i + iArr[i5]) % 256;
            m1636a(iArr, i5, i);
            bArr3[i6] = (byte) (iArr[(iArr[i5] + iArr[i]) % 256] ^ bArr[i6]);
        }
        return bArr3;
    }
}
