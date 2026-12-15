package com.igexin.p056b.p057a.p059b.p060a.p061a;

import com.igexin.p056b.p057a.p059b.AbstractC0471c;
import com.igexin.p056b.p057a.p059b.AbstractC0474f;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import java.nio.ByteBuffer;

/* renamed from: com.igexin.b.a.b.a.a.g */
/* loaded from: classes.dex */
public final class C0469g extends AbstractC0474f {

    /* renamed from: e */
    C0467e f1211e;

    /* renamed from: f */
    ByteBuffer f1212f;

    public C0469g(String str, AbstractC0471c abstractC0471c) {
        super(str, abstractC0471c);
        this.f1256D = true;
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public final int mo968a_() {
        return -2046;
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: b */
    public void mo1046b() {
        super.mo1046b();
        this.f1211e.f1203p.offer(this);
        if (!this.f1211e.m1434s() && !C0472d.m1371c().m1444a((AbstractC0487d) this.f1211e, true)) {
            throw new IllegalStateException("NioSocketTask is invalid");
        }
        if (this.f1211e.f1197i) {
            this.f1211e.m1366i();
        }
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: d */
    public final void mo1048d() {
        super.mo1048d();
        this.f1211e = C0467e.m1361a(this.f1228a, this.f1229b);
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: e */
    protected void mo1049e() {
    }

    @Override // com.igexin.p056b.p057a.p059b.AbstractC0474f, com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: f */
    public void mo1187f() {
        this.f1211e = null;
        super.mo1187f();
    }
}
