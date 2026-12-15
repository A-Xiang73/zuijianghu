package com.igexin.p016a.p047e.p050c;

import com.igexin.p056b.p057a.p059b.C0475g;

/* renamed from: com.igexin.a.e.c.l */
/* loaded from: classes.dex */
public class C0433l extends AbstractC0426e {

    /* renamed from: a */
    public long f1103a;

    public C0433l() {
        this.f1077i = 36;
        this.f1078j = (byte) 52;
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: a */
    public void mo1250a(byte[] bArr) {
        this.f1103a = C0475g.m1403d(bArr, 0);
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: d */
    public byte[] mo1254d() {
        byte[] bArr = new byte[8];
        C0475g.m1389a(this.f1103a, bArr, 0);
        return bArr;
    }
}
