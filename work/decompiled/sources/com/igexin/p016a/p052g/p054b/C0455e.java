package com.igexin.p016a.p052g.p054b;

import com.igexin.p016a.p018b.p019a.C0282f;
import java.util.concurrent.TimeUnit;

/* renamed from: com.igexin.a.g.b.e */
/* loaded from: classes.dex */
public class C0455e extends AbstractC0458h {

    /* renamed from: a */
    private static C0455e f1169a;

    public C0455e() {
        super(3600000L);
        this.f1253A = true;
    }

    /* renamed from: g */
    public static C0455e m1341g() {
        if (f1169a == null) {
            f1169a = new C0455e();
        }
        return f1169a;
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
        m1342h();
    }

    /* renamed from: h */
    public void m1342h() {
        m1421a(3600000L, TimeUnit.MILLISECONDS);
    }

    @Override // com.igexin.p016a.p052g.p054b.AbstractC0458h
    /* renamed from: i */
    protected void mo1198i() {
        C0282f.m743a().m800s();
        C0282f.m743a().m801t();
    }
}
