package com.alipay.sdk.auth;

import android.webkit.SslErrorHandler;
import com.alipay.sdk.auth.AuthActivity;
import com.alipay.sdk.widget.C0219d;

/* renamed from: com.alipay.sdk.auth.e */
/* loaded from: classes.dex */
final class RunnableC0167e implements Runnable {

    /* renamed from: a */
    final /* synthetic */ SslErrorHandler f282a;

    /* renamed from: b */
    final /* synthetic */ AuthActivity.C0162b f283b;

    RunnableC0167e(AuthActivity.C0162b c0162b, SslErrorHandler sslErrorHandler) {
        this.f283b = c0162b;
        this.f282a = sslErrorHandler;
    }

    @Override // java.lang.Runnable
    public final void run() {
        C0219d.m523a(AuthActivity.this, "安全警告", "由于您的设备缺少根证书，将无法校验该访问站点的安全性，可能存在风险，请选择是否继续？", "继续", new DialogInterfaceOnClickListenerC0168f(this), "退出", new DialogInterfaceOnClickListenerC0169g(this));
    }
}
