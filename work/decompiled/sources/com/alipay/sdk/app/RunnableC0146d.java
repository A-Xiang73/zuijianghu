package com.alipay.sdk.app;

import android.webkit.SslErrorHandler;
import com.alipay.sdk.app.H5AuthActivity;
import com.alipay.sdk.widget.C0219d;

/* renamed from: com.alipay.sdk.app.d */
/* loaded from: classes.dex */
final class RunnableC0146d implements Runnable {

    /* renamed from: a */
    final /* synthetic */ SslErrorHandler f208a;

    /* renamed from: b */
    final /* synthetic */ H5AuthActivity.C0140a f209b;

    RunnableC0146d(H5AuthActivity.C0140a c0140a, SslErrorHandler sslErrorHandler) {
        this.f209b = c0140a;
        this.f208a = sslErrorHandler;
    }

    @Override // java.lang.Runnable
    public final void run() {
        C0219d.m523a(H5AuthActivity.this, "安全警告", "由于您的设备缺少根证书，将无法校验该访问站点的安全性，可能存在风险，请选择是否继续？", "继续", new DialogInterfaceOnClickListenerC0147e(this), "退出", new DialogInterfaceOnClickListenerC0148f(this));
    }
}
