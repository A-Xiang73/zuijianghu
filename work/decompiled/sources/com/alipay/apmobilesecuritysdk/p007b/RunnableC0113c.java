package com.alipay.apmobilesecuritysdk.p007b;

import com.alipay.security.mobile.module.commonutils.C0245d;

/* renamed from: com.alipay.apmobilesecuritysdk.b.c */
/* loaded from: classes.dex */
public final class RunnableC0113c implements Runnable {

    /* renamed from: a */
    final /* synthetic */ C0112b f133a;

    public RunnableC0113c(C0112b c0112b) {
        this.f133a = c0112b;
    }

    @Override // java.lang.Runnable
    public final void run() {
        try {
            this.f133a.m121a();
        } catch (Throwable th) {
            C0245d.m610a(th);
        }
    }
}
