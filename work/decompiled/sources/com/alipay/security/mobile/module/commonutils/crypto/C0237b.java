package com.alipay.security.mobile.module.commonutils.crypto;

/* renamed from: com.alipay.security.mobile.module.commonutils.crypto.b */
/* loaded from: classes.dex */
public final class C0237b {
    private C0237b() {
    }

    /* renamed from: a */
    public static boolean m575a(byte[] bArr) {
        if (bArr != null && bArr.length >= 20) {
            for (int i = 0; i < 20; i++) {
                bArr[i + 0] = 0;
            }
            return true;
        }
        return false;
    }

    /* renamed from: a */
    private static boolean m576a(byte[] bArr, int i, byte[] bArr2, int i2, int i3) {
        if (bArr == null || bArr2 == null || i3 <= 0) {
            return false;
        }
        if (bArr.length >= i + i3 && bArr2.length >= i2 + i3) {
            for (int i4 = 0; i4 < i3; i4++) {
                if (bArr[i + i4] != bArr2[i2 + i4]) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    /* renamed from: a */
    private static boolean m577a(byte[] bArr, byte[] bArr2, int i) {
        if (bArr == null || bArr2 == null) {
            return false;
        }
        if (i >= bArr.length) {
            return true;
        }
        for (int i2 = 0; i2 < bArr2.length && i2 + i + 1 <= bArr.length; i2++) {
            bArr[i2 + i] = bArr2[i2];
        }
        return true;
    }
}
