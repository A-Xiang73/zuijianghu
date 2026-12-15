package com.alipay.apmobilesecuritysdk.p005a;

/* renamed from: com.alipay.apmobilesecuritysdk.a.b */
/* loaded from: classes.dex */
final class C0110b extends Thread {

    /* renamed from: a */
    final /* synthetic */ String f120a;

    /* renamed from: b */
    final /* synthetic */ String f121b;

    /* renamed from: c */
    final /* synthetic */ String f122c;

    /* renamed from: d */
    final /* synthetic */ C0107a f123d;

    C0110b(C0107a c0107a, String str, String str2, String str3) {
        this.f123d = c0107a;
        this.f120a = str;
        this.f121b = str2;
        this.f122c = str3;
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public final void run() {
        C0107a.m106a(this.f123d, this.f120a, this.f121b, this.f122c);
    }
}
