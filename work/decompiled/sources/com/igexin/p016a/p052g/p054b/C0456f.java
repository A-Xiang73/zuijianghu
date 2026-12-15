package com.igexin.p016a.p052g.p054b;

import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.C0340f;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p047e.p049b.C0420a;
import com.igexin.p056b.p057a.p059b.C0472d;
import java.util.concurrent.TimeUnit;

/* renamed from: com.igexin.a.g.b.f */
/* loaded from: classes.dex */
public class C0456f extends AbstractC0458h {

    /* renamed from: a */
    private static final String f1170a = C0266h.f589a;

    /* renamed from: c */
    private static C0456f f1171c;

    private C0456f() {
        super(3600000L);
        this.f1253A = true;
    }

    /* renamed from: g */
    public static C0456f m1343g() {
        if (f1171c == null) {
            f1171c = new C0456f();
        }
        return f1171c;
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public final int mo968a_() {
        return -2147483641;
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: c */
    public void mo1047c() {
        super.mo1047c();
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: d */
    public void mo1048d() {
    }

    /* renamed from: h */
    public void m1344h() {
        m1421a(C0340f.m977a().m992f().m1327c(), TimeUnit.MILLISECONDS);
    }

    @Override // com.igexin.p016a.p052g.p054b.AbstractC0458h
    /* renamed from: i */
    protected void mo1198i() {
        boolean m767a = C0282f.m743a().m767a(System.currentTimeMillis());
        boolean m795n = C0282f.m743a().m795n();
        if (!C0343g.f851k || !C0343g.f852l || C0343g.f854n || m767a || !m795n || C0343g.f854n) {
            m1421a(3600000L, TimeUnit.MILLISECONDS);
            return;
        }
        int m783d = C0340f.m977a().m994h().m783d();
        if (m783d != 1 && m783d == 0) {
            C0472d.m1371c().m1446a(new C0420a());
            C0472d.m1371c().m1383d();
        }
        m1421a(1800000L, TimeUnit.MILLISECONDS);
    }
}
