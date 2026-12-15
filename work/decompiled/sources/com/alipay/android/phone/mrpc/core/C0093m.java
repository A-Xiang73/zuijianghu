package com.alipay.android.phone.mrpc.core;

import org.apache.http.HttpResponse;
import org.apache.http.conn.ConnectionKeepAliveStrategy;
import org.apache.http.protocol.HttpContext;

/* renamed from: com.alipay.android.phone.mrpc.core.m */
/* loaded from: classes.dex */
final class C0093m implements ConnectionKeepAliveStrategy {

    /* renamed from: a */
    final /* synthetic */ C0091k f66a;

    C0093m(C0091k c0091k) {
        this.f66a = c0091k;
    }

    @Override // org.apache.http.conn.ConnectionKeepAliveStrategy
    public final long getKeepAliveDuration(HttpResponse httpResponse, HttpContext httpContext) {
        return 180000L;
    }
}
