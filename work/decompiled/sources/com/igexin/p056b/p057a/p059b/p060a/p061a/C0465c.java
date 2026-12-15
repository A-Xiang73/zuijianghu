package com.igexin.p056b.p057a.p059b.p060a.p061a;

import com.igexin.p056b.p057a.p059b.AbstractC0474f;

/* renamed from: com.igexin.b.a.b.a.a.c */
/* loaded from: classes.dex */
public class C0465c extends AbstractC0474f {

    /* renamed from: e */
    C0467e f1185e;

    public C0465c(String str) {
        super(str, null);
        this.f1228a = this.f1228a.replaceFirst("disConnect", "socket");
        this.f1256D = true;
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public final int mo968a_() {
        return -2045;
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: b */
    public void mo1046b() {
        super.mo1046b();
        if (this.f1185e.f1195g.get()) {
            return;
        }
        int i = 0;
        while (!this.f1185e.f1195g.compareAndSet(false, true)) {
            int i2 = i + 1;
            if (i > 10) {
                break;
            } else {
                i = i2;
            }
        }
        if (this.f1185e.f1195g.get()) {
            this.f1185e.m1366i();
        }
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: d */
    public void mo1048d() {
        super.mo1048d();
        this.f1185e = C0467e.m1361a(this.f1228a, this.f1229b);
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: e */
    protected void mo1049e() {
    }
}
