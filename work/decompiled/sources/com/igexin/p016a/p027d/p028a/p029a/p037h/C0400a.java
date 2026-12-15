package com.igexin.p016a.p027d.p028a.p029a.p037h;

import com.igexin.getuiext.data.Consts;
import com.igexin.p016a.p027d.p028a.p029a.p032c.C0384c;
import com.igexin.p016a.p052g.p054b.AbstractC0458h;
import java.util.concurrent.TimeUnit;

/* renamed from: com.igexin.a.d.a.a.h.a */
/* loaded from: classes.dex */
public class C0400a extends AbstractC0458h {

    /* renamed from: a */
    private static C0400a f1009a;

    public C0400a() {
        super(60000L);
        this.f1253A = true;
    }

    /* renamed from: g */
    public static C0400a m1196g() {
        if (f1009a == null) {
            f1009a = new C0400a();
        }
        return f1009a;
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
        m1197h();
    }

    /* renamed from: h */
    public void m1197h() {
        m1421a(Consts.TIME_24HOUR, TimeUnit.MILLISECONDS);
    }

    @Override // com.igexin.p016a.p052g.p054b.AbstractC0458h
    /* renamed from: i */
    protected void mo1198i() {
        C0384c.m1131a().m1142f();
        C0384c.m1131a().m1143g();
    }
}
