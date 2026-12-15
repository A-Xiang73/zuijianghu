package com.igexin.p016a.p047e.p050c;

import com.alipay.sdk.sys.C0203a;
import com.igexin.p056b.p057a.p059b.C0475g;
import com.t4game.mmorpg.dreamgame.Constants;

/* renamed from: com.igexin.a.e.c.d */
/* loaded from: classes.dex */
public class C0425d extends AbstractC0426e {

    /* renamed from: a */
    public int f1069a;

    /* renamed from: b */
    public int f1070b;

    /* renamed from: c */
    public long f1071c;

    /* renamed from: d */
    public String f1072d;

    /* renamed from: e */
    public Object f1073e;

    /* renamed from: f */
    public Object f1074f;

    /* renamed from: g */
    public String f1075g = "";

    /* renamed from: h */
    public String f1076h = C0203a.f443l;

    public C0425d() {
        this.f1077i = 25;
        this.f1078j = (byte) 52;
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: a */
    public void mo1250a(byte[] bArr) {
        int i;
        int i2;
        this.f1069a = C0475g.m1399b(bArr, 0);
        int i3 = 0 + 2;
        this.f1070b = bArr[i3] & 192;
        this.f1076h = m1264a(bArr[i3]);
        int i4 = i3 + 1;
        this.f1071c = C0475g.m1403d(bArr, i4);
        int i5 = i4 + 8;
        int i6 = i5 + 1;
        int i7 = bArr[i5] & 255;
        try {
            this.f1072d = new String(bArr, i6, i7, this.f1076h);
        } catch (Exception e) {
        }
        int i8 = i7 + 12;
        int i9 = 0;
        while (true) {
            i = i9 | (bArr[i8] & 127);
            if ((bArr[i8] & Constants.REWARD_TYPE_GOODCOIN) == 0) {
                break;
            }
            i9 = i << 7;
            i8++;
        }
        int i10 = i8 + 1;
        if (i > 0) {
            if (this.f1070b == 192) {
                this.f1073e = new byte[i];
                System.arraycopy(bArr, i10, this.f1073e, 0, i);
            } else {
                try {
                    this.f1073e = new String(bArr, i10, i, this.f1076h);
                } catch (Exception e2) {
                }
            }
        }
        int i11 = i + i10;
        int i12 = 0;
        while (true) {
            i2 = i12 | (bArr[i11] & 127);
            if ((bArr[i11] & Constants.REWARD_TYPE_GOODCOIN) == 0) {
                break;
            }
            i12 = i2 << 7;
            i11++;
        }
        int i13 = i11 + 1;
        if (i2 > 0) {
            this.f1074f = new byte[i2];
            System.arraycopy(bArr, i13, this.f1074f, 0, i2);
        }
        int i14 = i2 + i13;
        if (bArr.length > i14) {
            int i15 = i14 + 1;
            int i16 = bArr[i14] & 255;
            try {
                this.f1075g = new String(bArr, i15, i16, this.f1076h);
            } catch (Exception e3) {
            }
            int i17 = i16 + i15;
        }
    }

    /* renamed from: b */
    public final void m1262b() {
        this.f1070b = 128;
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: d */
    public byte[] mo1254d() {
        byte[] bArr;
        try {
            byte[] bytes = this.f1072d.getBytes(this.f1076h);
            byte[] bytes2 = !"".equals(this.f1073e) ? this.f1070b == 192 ? (byte[]) this.f1073e : ((String) this.f1073e).getBytes(this.f1076h) : null;
            byte[] bArr2 = this.f1074f != null ? (byte[]) this.f1074f : null;
            byte[] bytes3 = this.f1075g.getBytes(this.f1076h);
            int length = bytes2 == null ? 0 : bytes2.length;
            int length2 = bArr2 != null ? bArr2.length : 0;
            byte[] m1395a = C0475g.m1395a(length);
            byte[] m1395a2 = C0475g.m1395a(length2);
            byte[] bArr3 = new byte[13 + bytes.length + m1395a.length + length + m1395a2.length + length2 + bytes3.length];
            try {
                int m1398b = C0475g.m1398b(this.f1069a, bArr3, 0);
                int m1401c = m1398b + C0475g.m1401c(this.f1070b | m1263a(this.f1076h), bArr3, m1398b);
                int m1389a = m1401c + C0475g.m1389a(this.f1071c, bArr3, m1401c);
                int m1401c2 = m1389a + C0475g.m1401c(bytes.length, bArr3, m1389a);
                int m1391a = C0475g.m1391a(bytes, 0, bArr3, m1401c2, bytes.length) + m1401c2;
                int m1391a2 = m1391a + C0475g.m1391a(m1395a, 0, bArr3, m1391a, m1395a.length);
                if (length > 0) {
                    m1391a2 += C0475g.m1391a(bytes2, 0, bArr3, m1391a2, length);
                }
                int m1391a3 = m1391a2 + C0475g.m1391a(m1395a2, 0, bArr3, m1391a2, m1395a2.length);
                int m1391a4 = length2 > 0 ? C0475g.m1391a(bArr2, 0, bArr3, m1391a3, length2) + m1391a3 : m1391a3;
                int m1401c3 = m1391a4 + C0475g.m1401c(bytes3.length, bArr3, m1391a4);
                int m1391a5 = m1401c3 + C0475g.m1391a(bytes3, 0, bArr3, m1401c3, bytes3.length);
                bArr = bArr3;
            } catch (Exception e) {
                bArr = bArr3;
            }
        } catch (Exception e2) {
            bArr = null;
        }
        if (bArr != null && bArr.length >= 512) {
            this.f1078j = (byte) (this.f1078j | Constants.REWARD_TYPE_GOODCOIN);
        }
        return bArr;
    }
}
