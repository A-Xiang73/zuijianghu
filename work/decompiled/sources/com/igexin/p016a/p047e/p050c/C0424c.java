package com.igexin.p016a.p047e.p050c;

import com.alipay.sdk.sys.C0203a;
import com.igexin.p016a.p052g.p054b.C0453c;
import com.igexin.p056b.p057a.p059b.C0475g;
import com.t4game.mmorpg.dreamgame.Constants;

/* renamed from: com.igexin.a.e.c.c */
/* loaded from: classes.dex */
public class C0424c extends AbstractC0426e {

    /* renamed from: a */
    public int f1062a;

    /* renamed from: b */
    public int f1063b;

    /* renamed from: c */
    public Object f1064c;

    /* renamed from: d */
    public String f1065d;

    /* renamed from: e */
    public String f1066e = C0203a.f443l;

    /* renamed from: f */
    public int f1067f = 1;

    /* renamed from: g */
    public C0453c f1068g;

    public C0424c() {
        this.f1077i = 27;
        this.f1078j = (byte) 52;
    }

    /* renamed from: a */
    public void m1257a(int i) {
        this.f1067f = i;
    }

    /* renamed from: a */
    public void m1258a(C0453c c0453c) {
        this.f1068g = c0453c;
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: a */
    public void mo1250a(byte[] bArr) {
        int i;
        this.f1062a = C0475g.m1399b(bArr, 0);
        int i2 = 0 + 2;
        this.f1063b = bArr[i2] & 192;
        this.f1066e = m1264a(bArr[i2]);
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
            if (this.f1063b == 192) {
                this.f1064c = new byte[i];
                System.arraycopy(bArr, i5, this.f1064c, 0, i);
            } else {
                try {
                    this.f1064c = new String(bArr, i5, i, this.f1066e);
                } catch (Exception e) {
                }
            }
        }
        int i6 = i + i5;
        int i7 = bArr[i6] & 255;
        int i8 = i6 + 1;
        if (bArr.length > i8) {
            try {
                this.f1065d = new String(bArr, i8, i7, this.f1066e);
            } catch (Exception e2) {
            }
            int i9 = i8 + i7;
        }
    }

    /* renamed from: b */
    public final void m1259b() {
        this.f1063b = 64;
    }

    /* renamed from: c */
    public int m1260c() {
        return this.f1067f;
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: d */
    public byte[] mo1254d() {
        byte[] bArr;
        try {
            byte[] bytes = this.f1065d.getBytes(this.f1066e);
            byte[] bytes2 = !"".equals(this.f1064c) ? this.f1063b == 192 ? (byte[]) this.f1064c : ((String) this.f1064c).getBytes(this.f1066e) : null;
            int length = bytes2 != null ? bytes2.length : 0;
            byte[] m1395a = C0475g.m1395a(length);
            byte[] bArr2 = new byte[4 + m1395a.length + length + bytes.length];
            try {
                int m1398b = C0475g.m1398b(this.f1062a, bArr2, 0);
                int m1401c = m1398b + C0475g.m1401c(this.f1063b | m1263a(this.f1066e), bArr2, m1398b);
                int m1391a = C0475g.m1391a(m1395a, 0, bArr2, m1401c, m1395a.length) + m1401c;
                int m1391a2 = length > 0 ? C0475g.m1391a(bytes2, 0, bArr2, m1391a, length) + m1391a : m1391a;
                int m1401c2 = m1391a2 + C0475g.m1401c(bytes.length, bArr2, m1391a2);
                int m1391a3 = m1401c2 + C0475g.m1391a(bytes, 0, bArr2, m1401c2, bytes.length);
                bArr = bArr2;
            } catch (Exception e) {
                bArr = bArr2;
            }
        } catch (Exception e2) {
            bArr = null;
        }
        if (bArr != null && bArr.length >= 512) {
            this.f1078j = (byte) (this.f1078j | Constants.REWARD_TYPE_GOODCOIN);
        }
        return bArr;
    }

    /* renamed from: e */
    public C0453c m1261e() {
        return this.f1068g;
    }
}
