package com.igexin.p016a.p052g.p054b;

import com.igexin.p016a.p018b.p019a.C0282f;
import java.util.concurrent.TimeUnit;

/* renamed from: com.igexin.a.g.b.b */
/* loaded from: classes.dex */
public class C0452b extends AbstractC0458h {

    /* renamed from: a */
    private static C0452b f1165a;

    public C0452b() {
        super(60000L);
        this.f1253A = true;
    }

    /* renamed from: g */
    public static C0452b m1336g() {
        if (f1165a == null) {
            f1165a = new C0452b();
        }
        return f1165a;
    }

    /* renamed from: h */
    private void m1337h() {
        m1421a(360000L, TimeUnit.MILLISECONDS);
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public int mo968a_() {
        return 0;
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: c */
    public void mo1047c() {
        super.mo1047c();
        if (this.f1277x) {
            return;
        }
        m1337h();
    }

    @Override // com.igexin.p016a.p052g.p054b.AbstractC0458h
    /* renamed from: i */
    protected void mo1198i() {
        C0282f.m743a().m802u();
    }
}
