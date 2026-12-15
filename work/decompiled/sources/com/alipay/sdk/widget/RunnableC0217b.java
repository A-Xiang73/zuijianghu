package com.alipay.sdk.widget;

import com.alipay.sdk.widget.C0216a;
import com.alipay.sdk.widget.C0216a.a;

/* renamed from: com.alipay.sdk.widget.b */
/* loaded from: classes.dex */
final class RunnableC0217b implements Runnable {

    /* renamed from: a */
    final /* synthetic */ C0216a f502a;

    RunnableC0217b(C0216a c0216a) {
        this.f502a = c0216a;
    }

    @Override // java.lang.Runnable
    public final void run() {
        C0216a.a aVar;
        C0216a.a aVar2;
        C0216a.a aVar3;
        aVar = this.f502a.f498e;
        if (aVar == null) {
            this.f502a.f498e = this.f502a.new a(this.f502a.f499f);
        }
        try {
            aVar2 = this.f502a.f498e;
            if (!aVar2.isShowing()) {
                aVar3 = this.f502a.f498e;
                aVar3.show();
            }
        } catch (Exception e) {
        }
    }
}
