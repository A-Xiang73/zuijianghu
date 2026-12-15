package com.igexin.p016a.p047e.p050c;

import com.igexin.p056b.p057a.p059b.C0475g;

/* renamed from: com.igexin.a.e.c.b */
/* loaded from: classes.dex */
public class C0423b {

    /* renamed from: a */
    public int f1058a;

    /* renamed from: b */
    public byte f1059b;

    /* renamed from: c */
    public byte f1060c;

    /* renamed from: d */
    public byte[] f1061d;

    /* renamed from: a */
    public void m1255a(byte[] bArr) {
        if (bArr == null) {
            this.f1058a = 0;
        } else {
            this.f1061d = bArr;
            this.f1058a = bArr.length;
        }
    }

    /* renamed from: a */
    public byte[] m1256a() {
        if (this.f1061d == null) {
            return null;
        }
        byte[] bArr = new byte[this.f1058a + 3];
        C0475g.m1398b(this.f1058a, bArr, 0);
        C0475g.m1401c(this.f1059b, bArr, 2);
        C0475g.m1391a(this.f1061d, 0, bArr, 3, this.f1061d.length);
        return bArr;
    }
}
