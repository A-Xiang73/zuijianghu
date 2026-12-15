package com.alipay.android.phone.mrpc.core;

/* renamed from: com.alipay.android.phone.mrpc.core.p */
/* loaded from: classes.dex */
final class C0096p implements InterfaceC0094n {

    /* renamed from: a */
    final /* synthetic */ C0085e f68a;

    /* renamed from: b */
    final /* synthetic */ C0095o f69b;

    C0096p(C0095o c0095o, C0085e c0085e) {
        this.f69b = c0095o;
        this.f68a = c0085e;
    }

    @Override // com.alipay.android.phone.mrpc.core.InterfaceC0094n
    /* renamed from: a */
    public final String mo57a() {
        return this.f68a.f50a;
    }

    @Override // com.alipay.android.phone.mrpc.core.InterfaceC0094n
    /* renamed from: b */
    public final InterfaceC0086f mo58b() {
        return C0099s.m67a(this.f69b.f67a.getApplicationContext());
    }

    @Override // com.alipay.android.phone.mrpc.core.InterfaceC0094n
    /* renamed from: c */
    public final C0085e mo59c() {
        return this.f68a;
    }

    @Override // com.alipay.android.phone.mrpc.core.InterfaceC0094n
    /* renamed from: d */
    public final boolean mo60d() {
        return this.f68a.f52c;
    }
}
