package com.igexin.p016a.p052g.p054b;

import com.igexin.p016a.p018b.C0340f;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.C0345i;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import java.util.concurrent.TimeUnit;

/* renamed from: com.igexin.a.g.b.d */
/* loaded from: classes.dex */
public class C0454d extends AbstractC0458h {

    /* renamed from: a */
    private static C0454d f1168a;

    public C0454d() {
        super(C0345i.m1028a().m1033b());
        this.f1253A = true;
    }

    /* renamed from: g */
    public static C0454d m1338g() {
        if (f1168a == null) {
            f1168a = new C0454d();
        }
        return f1168a;
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public final int mo968a_() {
        return -2147483642;
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: c */
    public void mo1047c() {
        super.mo1047c();
        if (this.f1277x) {
            return;
        }
        m1339h();
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: d */
    public void mo1048d() {
    }

    /* renamed from: h */
    public void m1339h() {
        m1421a(C0345i.m1028a().m1033b(), TimeUnit.MILLISECONDS);
    }

    @Override // com.igexin.p016a.p052g.p054b.AbstractC0458h
    /* renamed from: i */
    protected void mo1198i() {
        C0343g.f815F = System.currentTimeMillis();
        if (!C0343g.f854n) {
            m1339h();
        } else {
            ActivityC0476a.m1405a("heartbeatReq");
            C0340f.m977a().m994h().m787f();
        }
    }

    /* renamed from: j */
    public void m1340j() {
    }
}
