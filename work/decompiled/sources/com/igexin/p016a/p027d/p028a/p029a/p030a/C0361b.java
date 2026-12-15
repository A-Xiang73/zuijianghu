package com.igexin.p016a.p027d.p028a.p029a.p030a;

import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0373a;
import com.igexin.p016a.p027d.p028a.p029a.p035f.C0396b;
import com.igexin.p016a.p027d.p028a.p029a.p035f.InterfaceC0397c;

/* renamed from: com.igexin.a.d.a.a.a.b */
/* loaded from: classes.dex */
class C0361b implements InterfaceC0397c {

    /* renamed from: a */
    final /* synthetic */ C0297b f904a;

    /* renamed from: b */
    final /* synthetic */ String f905b;

    /* renamed from: c */
    final /* synthetic */ String f906c;

    /* renamed from: d */
    final /* synthetic */ String f907d;

    /* renamed from: e */
    final /* synthetic */ int f908e;

    /* renamed from: f */
    final /* synthetic */ C0360a f909f;

    C0361b(C0360a c0360a, C0297b c0297b, String str, String str2, String str3, int i) {
        this.f909f = c0360a;
        this.f904a = c0297b;
        this.f905b = str;
        this.f906c = str2;
        this.f907d = str3;
        this.f908e = i;
    }

    @Override // com.igexin.p016a.p027d.p028a.p029a.p035f.InterfaceC0397c
    /* renamed from: a */
    public void mo1060a(C0297b c0297b) {
        if (C0396b.f1003a && C0343g.m1022a(this.f906c, true) == 0) {
            C0282f.m743a().m769a(this.f906c, this.f907d, "1");
        }
    }

    @Override // com.igexin.p016a.p027d.p028a.p029a.p035f.InterfaceC0397c
    /* renamed from: a */
    public void mo1061a(Exception exc) {
        if (((C0373a) this.f904a).m1093o() < 3) {
            this.f909f.m1059a(this.f905b, this.f906c, this.f907d, this.f904a, this.f908e);
        } else if (C0343g.m1022a(this.f906c, true) == 0) {
            C0282f.m743a().m769a(this.f906c, this.f907d, "1");
        }
    }
}
