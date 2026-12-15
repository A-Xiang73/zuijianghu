package com.alipay.security.mobile.module.commonutils.crypto;

/* renamed from: com.alipay.security.mobile.module.commonutils.crypto.g */
/* loaded from: classes.dex */
public final class C0242g {

    /* renamed from: a */
    public static final byte[] f550a = C0240e.m587a("7B726A5DDD72CBF8D1700FB6EB278AFD7559C40A3761E5A71614D0AC9461ED8EE9F6AAEB443CD648");

    /* renamed from: b */
    public static final byte[] f551b = C0240e.m587a("C9582A82777392CAA65AD7F5228150E3F966C09D6A00288B5C6E0CFB441E111B713B4E0822A8C830");

    /* renamed from: c */
    public static final int f552c = 8;

    /* renamed from: d */
    public static final int f553d = 20;

    private C0242g() {
    }

    /* renamed from: a */
    private static byte[] m596a(byte[] bArr) {
        byte[] bArr2 = new byte[20];
        if (!C0237b.m575a(bArr2)) {
            throw new IllegalStateException("failed to init hash1.");
        }
        byte[] bArr3 = new byte[20];
        if (!C0237b.m575a(bArr3)) {
            throw new IllegalStateException("failed to init hash2.");
        }
        byte[] m579a = C0238c.m579a(bArr, f550a);
        System.arraycopy(m579a, 0, bArr2, 0, m579a.length);
        byte[] m579a2 = C0238c.m579a(bArr, f551b);
        System.arraycopy(m579a2, 0, bArr3, 0, m579a2.length);
        int i = bArr2[19] & 15;
        int i2 = bArr3[19] & 15;
        return new byte[]{(byte) (bArr2[i + 3] & 255), (byte) (bArr2[i + 2] & 255), (byte) (bArr2[i + 1] & 255), (byte) (bArr2[i] & Byte.MAX_VALUE), (byte) (bArr3[i2] & Byte.MAX_VALUE), (byte) (bArr3[i2 + 1] & 255), (byte) (bArr3[i2 + 2] & 255), (byte) (bArr3[i2 + 3] & 255)};
    }

    /* renamed from: a */
    private static byte[] m597a(byte[] bArr, int i) {
        byte[] bArr2 = new byte[20];
        if (!C0237b.m575a(bArr2)) {
            throw new IllegalStateException("failed to init hash1.");
        }
        byte[] bArr3 = new byte[20];
        if (!C0237b.m575a(bArr3)) {
            throw new IllegalStateException("failed to init hash2.");
        }
        byte[] m579a = C0238c.m579a(bArr, f550a);
        System.arraycopy(m579a, 0, bArr2, 0, m579a.length);
        byte[] m579a2 = C0238c.m579a(bArr, f551b);
        System.arraycopy(m579a2, 0, bArr3, 0, m579a2.length);
        int i2 = bArr2[19] & 15;
        int i3 = bArr3[19] & 15;
        byte[] bArr4 = {(byte) (bArr2[i2 + 3] & 255), (byte) (bArr2[i2 + 2] & 255), (byte) (bArr2[i2 + 1] & 255), (byte) (bArr2[i2] & Byte.MAX_VALUE), (byte) (bArr3[i3] & Byte.MAX_VALUE), (byte) (bArr3[i3 + 1] & 255), (byte) (bArr3[i3 + 2] & 255), (byte) (bArr3[i3 + 3] & 255)};
        if (i <= 0) {
            return null;
        }
        if (i >= 8) {
            return bArr4;
        }
        byte[] bArr5 = new byte[i];
        for (int i4 = 0; i4 < i; i4++) {
            bArr5[i4] = bArr4[i4];
        }
        return bArr5;
    }
}
