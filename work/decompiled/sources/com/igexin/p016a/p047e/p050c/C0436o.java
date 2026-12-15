package com.igexin.p016a.p047e.p050c;

import com.alipay.sdk.sys.C0203a;
import com.igexin.p056b.p057a.p059b.C0475g;

/* renamed from: com.igexin.a.e.c.o */
/* loaded from: classes.dex */
public class C0436o extends AbstractC0426e {

    /* renamed from: a */
    public long f1117a;

    /* renamed from: b */
    public String f1118b = "";

    public C0436o() {
        this.f1077i = 9;
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: a */
    public void mo1250a(byte[] bArr) {
        this.f1117a = C0475g.m1403d(bArr, 0);
        int i = 0 + 8;
        if (bArr.length > i) {
            int i2 = bArr[i] & 255;
            try {
                this.f1118b = new String(bArr, i + 1, i2, C0203a.f443l);
            } catch (Exception e) {
                this.f1118b = "";
            }
            int i3 = i2 + 9;
        }
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: d */
    public byte[] mo1254d() {
        byte[] bArr = new byte[8];
        C0475g.m1389a(this.f1117a, bArr, 0);
        return bArr;
    }
}
