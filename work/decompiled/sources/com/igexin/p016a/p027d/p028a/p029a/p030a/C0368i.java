package com.igexin.p016a.p027d.p028a.p029a.p030a;

import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0377e;
import com.igexin.p016a.p027d.p028a.p029a.p035f.C0396b;
import com.igexin.p016a.p027d.p028a.p029a.p035f.InterfaceC0397c;

/* renamed from: com.igexin.a.d.a.a.a.i */
/* loaded from: classes.dex */
class C0368i implements InterfaceC0397c {

    /* renamed from: a */
    final /* synthetic */ C0297b f918a;

    /* renamed from: b */
    final /* synthetic */ String f919b;

    /* renamed from: c */
    final /* synthetic */ String f920c;

    /* renamed from: d */
    final /* synthetic */ String f921d;

    /* renamed from: e */
    final /* synthetic */ int f922e;

    /* renamed from: f */
    final /* synthetic */ C0367h f923f;

    C0368i(C0367h c0367h, C0297b c0297b, String str, String str2, String str3, int i) {
        this.f923f = c0367h;
        this.f918a = c0297b;
        this.f919b = str;
        this.f920c = str2;
        this.f921d = str3;
        this.f922e = i;
    }

    @Override // com.igexin.p016a.p027d.p028a.p029a.p035f.InterfaceC0397c
    /* renamed from: a */
    public void mo1060a(C0297b c0297b) {
        if (C0396b.f1003a && C0343g.m1022a(this.f920c, true) == 0) {
            C0282f.m743a().m769a(this.f920c, this.f921d, "1");
        }
    }

    @Override // com.igexin.p016a.p027d.p028a.p029a.p035f.InterfaceC0397c
    /* renamed from: a */
    public void mo1061a(Exception exc) {
        if (((C0377e) this.f918a).m1117i() < 3) {
            this.f923f.m1066a(this.f919b, this.f920c, this.f921d, this.f918a, this.f922e);
        } else if (C0343g.m1022a(this.f920c, true) == 0) {
            C0282f.m743a().m769a(this.f920c, this.f921d, "1");
        }
    }
}
