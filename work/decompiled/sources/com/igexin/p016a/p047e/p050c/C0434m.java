package com.igexin.p016a.p047e.p050c;

import com.igexin.p056b.p057a.p059b.C0475g;
import com.t4game.mmorpg.dreamgame.Constants;

/* renamed from: com.igexin.a.e.c.m */
/* loaded from: classes.dex */
public class C0434m extends AbstractC0426e {

    /* renamed from: a */
    public boolean f1104a;

    /* renamed from: b */
    public boolean f1105b;

    /* renamed from: c */
    public String f1106c;

    /* renamed from: d */
    public String f1107d;

    /* renamed from: e */
    public long f1108e;

    public C0434m() {
        this.f1077i = 37;
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: a */
    public void mo1250a(byte[] bArr) {
        int i = 0 + 1;
        byte b = bArr[0];
        this.f1104a = (b & 64) != 0;
        this.f1105b = (b & Constants.REWARD_TYPE_GOODCOIN) != 0;
        if (this.f1105b) {
            this.f1106c = m1264a(b);
            int m1399b = C0475g.m1399b(bArr, i);
            int i2 = m1399b + 2 + 1;
            try {
                this.f1107d = new String(bArr, 3, m1399b, this.f1106c);
                i = i2;
            } catch (Exception e) {
                i = i2;
            }
        }
        if (bArr.length > i) {
            this.f1108e = C0475g.m1403d(bArr, i);
            int i3 = i + 8;
        }
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: d */
    public byte[] mo1254d() {
        int i;
        byte[] bArr;
        int i2;
        int i3;
        byte[] bArr2 = null;
        byte b = this.f1104a ? (byte) (0 | 64) : (byte) 0;
        if (this.f1105b) {
            byte b2 = (byte) (b | Constants.REWARD_TYPE_GOODCOIN);
            int i4 = 1 + 2;
            try {
                bArr2 = this.f1107d.getBytes(this.f1106c);
                int length = bArr2.length;
                i = length + 3;
                i2 = length;
                bArr = bArr2;
            } catch (Exception e) {
                i = i4;
                bArr = bArr2;
                i2 = 0;
            }
            b = (byte) (b2 | m1263a(this.f1106c));
        } else {
            i = 1;
            bArr = null;
            i2 = 0;
        }
        byte[] bArr3 = new byte[i + 8];
        int m1401c = C0475g.m1401c(b, bArr3, 0);
        if (this.f1105b) {
            m1401c = C0475g.m1398b(i2, bArr3, m1401c);
            if (bArr != null) {
                i3 = C0475g.m1391a(bArr, 0, bArr3, m1401c, i2) + m1401c;
                int m1389a = i3 + C0475g.m1389a(this.f1108e, bArr3, i3);
                return bArr3;
            }
        }
        i3 = m1401c;
        int m1389a2 = i3 + C0475g.m1389a(this.f1108e, bArr3, i3);
        return bArr3;
    }
}
