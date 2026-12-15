package com.igexin.p016a.p027d.p028a.p029a.p030a;

import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0299d;
import com.igexin.p016a.p027d.p028a.p029a.p035f.C0396b;
import com.igexin.p016a.p027d.p028a.p029a.p035f.InterfaceC0397c;

/* renamed from: com.igexin.a.d.a.a.a.g */
/* loaded from: classes.dex */
class C0366g implements InterfaceC0397c {

    /* renamed from: a */
    final /* synthetic */ C0297b f912a;

    /* renamed from: b */
    final /* synthetic */ String f913b;

    /* renamed from: c */
    final /* synthetic */ String f914c;

    /* renamed from: d */
    final /* synthetic */ String f915d;

    /* renamed from: e */
    final /* synthetic */ int f916e;

    /* renamed from: f */
    final /* synthetic */ C0365f f917f;

    C0366g(C0365f c0365f, C0297b c0297b, String str, String str2, String str3, int i) {
        this.f917f = c0365f;
        this.f912a = c0297b;
        this.f913b = str;
        this.f914c = str2;
        this.f915d = str3;
        this.f916e = i;
    }

    @Override // com.igexin.p016a.p027d.p028a.p029a.p035f.InterfaceC0397c
    /* renamed from: a */
    public void mo1060a(C0297b c0297b) {
        if (C0396b.f1003a) {
            if (this.f916e == 2) {
                ((C0299d) this.f912a).m823d(true);
            } else if (this.f916e == 3) {
                ((C0299d) this.f912a).m826e(true);
            }
            if (((C0299d) c0297b).m840n() && ((C0299d) c0297b).m841o() && C0343g.m1022a(this.f913b, true) == 0) {
                C0282f.m743a().m769a(this.f913b, this.f914c, "1");
            }
        }
    }

    @Override // com.igexin.p016a.p027d.p028a.p029a.p035f.InterfaceC0397c
    /* renamed from: a */
    public void mo1061a(Exception exc) {
        if (((C0299d) this.f912a).m842p() >= 3) {
            ((C0299d) this.f912a).m823d(true);
        }
        if (((C0299d) this.f912a).m843q() >= 3) {
            ((C0299d) this.f912a).m826e(true);
        }
        if (!((C0299d) this.f912a).m840n() || !((C0299d) this.f912a).m841o()) {
            this.f917f.m1065a(this.f915d, this.f913b, this.f914c, this.f912a, this.f916e);
        } else if (C0343g.m1022a(this.f913b, true) == 0) {
            C0282f.m743a().m769a(this.f913b, this.f914c, "1");
        }
    }
}
