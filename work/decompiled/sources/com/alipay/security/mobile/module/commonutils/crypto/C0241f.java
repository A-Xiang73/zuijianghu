package com.alipay.security.mobile.module.commonutils.crypto;

import com.t4game.mmorpg.dreamgame.Constants;
import java.io.OutputStream;

/* renamed from: com.alipay.security.mobile.module.commonutils.crypto.f */
/* loaded from: classes.dex */
public final class C0241f {

    /* renamed from: a */
    protected final byte[] f548a = {48, 49, 50, 51, 52, 53, 54, 55, 56, 57, Constants.FUNCTION_FATE_PACKAGE, Constants.FUNCTION_SHOW_SKILL_FATE, 99, 100, 101, Constants.FUNCTION_HORSE_CHANGE};

    /* renamed from: b */
    protected final byte[] f549b = new byte[128];

    public C0241f() {
        m591a();
    }

    /* renamed from: a */
    private void m591a() {
        for (int i = 0; i < this.f548a.length; i++) {
            this.f549b[this.f548a[i]] = (byte) i;
        }
        this.f549b[65] = this.f549b[97];
        this.f549b[66] = this.f549b[98];
        this.f549b[67] = this.f549b[99];
        this.f549b[68] = this.f549b[100];
        this.f549b[69] = this.f549b[101];
        this.f549b[70] = this.f549b[102];
    }

    /* renamed from: a */
    private static boolean m592a(char c) {
        return c == '\n' || c == '\r' || c == '\t' || c == ' ';
    }

    /* renamed from: a */
    public final int m593a(String str, OutputStream outputStream) {
        int i = 0;
        int length = str.length();
        while (length > 0 && m592a(str.charAt(length - 1))) {
            length--;
        }
        int i2 = 0;
        while (i2 < length) {
            while (i2 < length && m592a(str.charAt(i2))) {
                i2++;
            }
            int i3 = i2 + 1;
            byte b = this.f549b[str.charAt(i2)];
            int i4 = i3;
            while (i4 < length && m592a(str.charAt(i4))) {
                i4++;
            }
            outputStream.write((b << 4) | this.f549b[str.charAt(i4)]);
            i++;
            i2 = i4 + 1;
        }
        return i;
    }

    /* renamed from: a */
    public final int m594a(byte[] bArr, int i, int i2, OutputStream outputStream) {
        for (int i3 = i; i3 < i + i2; i3++) {
            int i4 = bArr[i3] & 255;
            outputStream.write(this.f548a[i4 >>> 4]);
            outputStream.write(this.f548a[i4 & 15]);
        }
        return i2 * 2;
    }

    /* renamed from: a */
    public final int m595a(byte[] bArr, int i, OutputStream outputStream) {
        int i2 = 0;
        int i3 = i + 0;
        while (i3 > 0 && m592a((char) bArr[i3 - 1])) {
            i3--;
        }
        int i4 = 0;
        while (i4 < i3) {
            while (i4 < i3 && m592a((char) bArr[i4])) {
                i4++;
            }
            int i5 = i4 + 1;
            byte b = this.f549b[bArr[i4]];
            int i6 = i5;
            while (i6 < i3 && m592a((char) bArr[i6])) {
                i6++;
            }
            outputStream.write((b << 4) | this.f549b[bArr[i6]]);
            i2++;
            i4 = i6 + 1;
        }
        return i2;
    }
}
