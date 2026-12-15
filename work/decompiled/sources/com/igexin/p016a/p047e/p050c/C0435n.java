package com.igexin.p016a.p047e.p050c;

import com.alipay.sdk.sys.C0203a;
import com.igexin.p056b.p057a.p059b.C0475g;
import com.t4game.mmorpg.dreamgame.Constants;

/* renamed from: com.igexin.a.e.c.n */
/* loaded from: classes.dex */
public class C0435n extends AbstractC0426e {

    /* renamed from: a */
    public int f1109a;

    /* renamed from: b */
    public int f1110b;

    /* renamed from: c */
    public long f1111c;

    /* renamed from: d */
    public String f1112d;

    /* renamed from: e */
    public Object f1113e;

    /* renamed from: f */
    public Object f1114f;

    /* renamed from: g */
    public String f1115g;

    /* renamed from: h */
    public String f1116h = C0203a.f443l;

    public C0435n() {
        this.f1077i = 26;
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: a */
    public void mo1250a(byte[] bArr) {
        int i;
        int i2;
        this.f1109a = C0475g.m1399b(bArr, 0);
        int i3 = 0 + 2;
        this.f1110b = bArr[i3] & 192;
        this.f1116h = m1264a(bArr[i3]);
        int i4 = i3 + 1;
        this.f1111c = C0475g.m1403d(bArr, i4);
        int i5 = i4 + 8;
        int i6 = bArr[i5] & 255;
        try {
            this.f1112d = new String(bArr, i5 + 1, i6, this.f1116h);
        } catch (Exception e) {
            this.f1112d = "";
        }
        int i7 = i6 + 12;
        int i8 = 0;
        while (true) {
            i = i8 | (bArr[i7] & 127);
            if ((bArr[i7] & Constants.REWARD_TYPE_GOODCOIN) == 0) {
                break;
            }
            i8 = i << 7;
            i7++;
        }
        int i9 = i7 + 1;
        if (i > 0) {
            if (this.f1110b == 192) {
                this.f1113e = new byte[i];
                System.arraycopy(bArr, i9, this.f1113e, 0, i);
            } else {
                try {
                    this.f1113e = new String(bArr, i9, i, this.f1116h);
                } catch (Exception e2) {
                }
            }
        }
        int i10 = i + i9;
        int i11 = 0;
        while (true) {
            i2 = i11 | (bArr[i10] & 127);
            if ((bArr[i10] & Constants.REWARD_TYPE_GOODCOIN) == 0) {
                break;
            }
            i11 = i2 << 7;
            i10++;
        }
        int i12 = i10 + 1;
        if (i2 > 0) {
            this.f1114f = new byte[i2];
            System.arraycopy(bArr, i12, this.f1114f, 0, i2);
        }
        int i13 = i2 + i12;
        if (bArr.length > i13) {
            int i14 = i13 + 1;
            int i15 = bArr[i13] & 255;
            try {
                this.f1115g = new String(bArr, i14, i15, this.f1116h);
            } catch (Exception e3) {
            }
            int i16 = i15 + i14;
        }
    }

    /* renamed from: b */
    public final boolean m1270b() {
        return this.f1110b == 128;
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: d */
    public byte[] mo1254d() {
        try {
            byte[] bytes = this.f1112d.getBytes(this.f1116h);
            byte[] bytes2 = this.f1115g.getBytes(this.f1116h);
            byte[] bytes3 = !"".equals(this.f1113e) ? this.f1110b == 192 ? (byte[]) this.f1113e : ((String) this.f1113e).getBytes(this.f1116h) : null;
            byte[] bArr = this.f1114f != null ? (byte[]) this.f1114f : null;
            int length = bytes3 == null ? 0 : bytes3.length;
            int length2 = bArr != null ? bArr.length : 0;
            byte[] m1395a = C0475g.m1395a(length);
            byte[] m1395a2 = C0475g.m1395a(length2);
            byte[] bArr2 = new byte[13 + bytes.length + m1395a.length + length + m1395a2.length + length2 + bytes2.length];
            try {
                int m1398b = C0475g.m1398b(this.f1109a, bArr2, 0);
                int m1401c = m1398b + C0475g.m1401c(this.f1110b | m1263a(this.f1116h), bArr2, m1398b);
                int m1389a = m1401c + C0475g.m1389a(this.f1111c, bArr2, m1401c);
                int m1401c2 = m1389a + C0475g.m1401c(bytes.length, bArr2, m1389a);
                int m1391a = C0475g.m1391a(bytes, 0, bArr2, m1401c2, bytes.length) + m1401c2;
                int m1391a2 = m1391a + C0475g.m1391a(m1395a, 0, bArr2, m1391a, m1395a.length);
                if (length > 0) {
                    m1391a2 += C0475g.m1391a(bytes3, 0, bArr2, m1391a2, length);
                }
                int m1391a3 = m1391a2 + C0475g.m1391a(m1395a2, 0, bArr2, m1391a2, m1395a2.length);
                int m1391a4 = length2 > 0 ? C0475g.m1391a(bArr, 0, bArr2, m1391a3, length2) + m1391a3 : m1391a3;
                int m1401c3 = m1391a4 + C0475g.m1401c(bytes2.length, bArr2, m1391a4);
                int m1391a5 = m1401c3 + C0475g.m1391a(bytes2, 0, bArr2, m1401c3, bytes2.length);
                return bArr2;
            } catch (Exception e) {
                return bArr2;
            }
        } catch (Exception e2) {
            return null;
        }
    }
}
