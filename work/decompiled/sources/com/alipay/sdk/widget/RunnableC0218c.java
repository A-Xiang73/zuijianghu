package com.alipay.sdk.widget;

import com.alipay.sdk.widget.C0216a;

/* renamed from: com.alipay.sdk.widget.c */
/* loaded from: classes.dex */
final class RunnableC0218c implements Runnable {

    /* renamed from: a */
    final /* synthetic */ C0216a f503a;

    RunnableC0218c(C0216a c0216a) {
        this.f503a = c0216a;
    }

    @Override // java.lang.Runnable
    public final void run() {
        C0216a.a aVar;
        C0216a.a aVar2;
        aVar = this.f503a.f498e;
        if (aVar != null) {
            try {
                aVar2 = this.f503a.f498e;
                aVar2.dismiss();
            } catch (Exception e) {
            }
        }
    }
}
