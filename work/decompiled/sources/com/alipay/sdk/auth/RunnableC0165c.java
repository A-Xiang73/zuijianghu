package com.alipay.sdk.auth;

import android.webkit.WebView;

/* renamed from: com.alipay.sdk.auth.c */
/* loaded from: classes.dex */
final class RunnableC0165c implements Runnable {

    /* renamed from: a */
    final /* synthetic */ String f279a;

    /* renamed from: b */
    final /* synthetic */ AuthActivity f280b;

    RunnableC0165c(AuthActivity authActivity, String str) {
        this.f280b = authActivity;
        this.f279a = str;
    }

    @Override // java.lang.Runnable
    public final void run() {
        WebView webView;
        try {
            webView = this.f280b.f268c;
            webView.loadUrl("javascript:" + this.f279a);
        } catch (Exception e) {
        }
    }
}
