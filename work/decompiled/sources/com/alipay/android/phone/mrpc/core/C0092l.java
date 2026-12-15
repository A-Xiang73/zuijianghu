package com.alipay.android.phone.mrpc.core;

import org.apache.http.HttpResponse;
import org.apache.http.impl.client.DefaultRedirectHandler;
import org.apache.http.protocol.HttpContext;

/* renamed from: com.alipay.android.phone.mrpc.core.l */
/* loaded from: classes.dex */
final class C0092l extends DefaultRedirectHandler {

    /* renamed from: a */
    int f64a;

    /* renamed from: b */
    final /* synthetic */ C0091k f65b;

    C0092l(C0091k c0091k) {
        this.f65b = c0091k;
    }

    @Override // org.apache.http.impl.client.DefaultRedirectHandler, org.apache.http.client.RedirectHandler
    public final boolean isRedirectRequested(HttpResponse httpResponse, HttpContext httpContext) {
        this.f64a++;
        boolean isRedirectRequested = super.isRedirectRequested(httpResponse, httpContext);
        if (isRedirectRequested || this.f64a >= 5) {
            return isRedirectRequested;
        }
        int statusCode = httpResponse.getStatusLine().getStatusCode();
        if (statusCode == 301 || statusCode == 302) {
            return true;
        }
        return isRedirectRequested;
    }
}
