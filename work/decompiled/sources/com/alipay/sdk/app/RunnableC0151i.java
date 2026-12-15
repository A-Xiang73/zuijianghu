package com.alipay.sdk.app;

import android.webkit.SslErrorHandler;
import com.alipay.sdk.app.H5PayActivity;
import com.alipay.sdk.widget.C0219d;

/* renamed from: com.alipay.sdk.app.i */
/* loaded from: classes.dex */
final class RunnableC0151i implements Runnable {

    /* renamed from: a */
    final /* synthetic */ SslErrorHandler f214a;

    /* renamed from: b */
    final /* synthetic */ H5PayActivity.C0141a f215b;

    RunnableC0151i(H5PayActivity.C0141a c0141a, SslErrorHandler sslErrorHandler) {
        this.f215b = c0141a;
        this.f214a = sslErrorHandler;
    }

    @Override // java.lang.Runnable
    public final void run() {
        C0219d.m523a(H5PayActivity.this, "安全警告", "由于您的设备缺少根证书，将无法校验该访问站点的安全性，可能存在风险，请选择是否继续？", "继续", new DialogInterfaceOnClickListenerC0152j(this), "退出", new DialogInterfaceOnClickListenerC0153k(this));
    }
}
