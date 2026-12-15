package com.igexin.p016a.p047e.p050c;

import com.alipay.sdk.sys.C0203a;
import com.igexin.p056b.p057a.p059b.C0475g;
import com.t4game.mmorpg.dreamgame.Constants;

/* renamed from: com.igexin.a.e.c.a */
/* loaded from: classes.dex */
public class C0422a extends AbstractC0426e {

    /* renamed from: a */
    public int f1051a;

    /* renamed from: b */
    public int f1052b;

    /* renamed from: c */
    public Object f1053c;

    /* renamed from: d */
    public String f1054d;

    /* renamed from: f */
    private int f1056f = 0;

    /* renamed from: g */
    private int f1057g = 0;

    /* renamed from: e */
    public String f1055e = C0203a.f443l;

    public C0422a() {
        this.f1077i = 28;
    }

    /* renamed from: a */
    public void m1249a(int i) {
        this.f1056f = i;
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: a */
    public void mo1250a(byte[] bArr) {
        int i;
        this.f1051a = C0475g.m1399b(bArr, 0);
        int i2 = 0 + 2;
        this.f1052b = bArr[i2] & 192;
        this.f1055e = m1264a(bArr[i2]);
        int i3 = i2 + 1;
        int i4 = 0;
        while (true) {
            i = i4 | (bArr[i3] & 127);
            if ((bArr[i3] & Constants.REWARD_TYPE_GOODCOIN) == 0) {
                break;
            }
            i4 = i << 7;
            i3++;
        }
        int i5 = i3 + 1;
        if (i > 0) {
            if (this.f1052b == 192) {
                this.f1053c = new byte[i];
                System.arraycopy(bArr, i5, this.f1053c, 0, i);
            } else {
                try {
                    this.f1053c = new String(bArr, i5, i, this.f1055e);
                } catch (Exception e) {
                }
            }
        }
        int i6 = i + i5;
        int i7 = bArr[i6] & 255;
        int i8 = i6 + 1;
        if (bArr.length > i8) {
            try {
                this.f1054d = new String(bArr, i8, i7, this.f1055e);
            } catch (Exception e2) {
            }
            int i9 = i8 + i7;
        }
    }

    /* renamed from: b */
    public int m1251b() {
        return this.f1056f;
    }

    /* renamed from: b */
    public void m1252b(int i) {
        this.f1057g = i;
    }

    /* renamed from: c */
    public int m1253c() {
        return this.f1057g;
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: d */
    public byte[] mo1254d() {
        try {
            byte[] bytes = this.f1054d.getBytes(this.f1055e);
            byte[] bytes2 = !"".equals(this.f1053c) ? this.f1052b == 192 ? (byte[]) this.f1053c : ((String) this.f1053c).getBytes(this.f1055e) : null;
            int length = bytes2 != null ? bytes2.length : 0;
            byte[] m1395a = C0475g.m1395a(length);
            byte[] bArr = new byte[4 + m1395a.length + length + bytes.length];
            try {
                int m1398b = C0475g.m1398b(this.f1051a, bArr, 0);
                int m1401c = m1398b + C0475g.m1401c(this.f1052b | m1263a(this.f1055e), bArr, m1398b);
                int m1391a = C0475g.m1391a(m1395a, 0, bArr, m1401c, m1395a.length) + m1401c;
                int m1391a2 = length > 0 ? C0475g.m1391a(bytes2, 0, bArr, m1391a, length) + m1391a : m1391a;
                int m1401c2 = m1391a2 + C0475g.m1401c(bytes.length, bArr, m1391a2);
                int m1391a3 = m1401c2 + C0475g.m1391a(bytes, 0, bArr, m1401c2, bytes.length);
                return bArr;
            } catch (Exception e) {
                return bArr;
            }
        } catch (Exception e2) {
            return null;
        }
    }
}
