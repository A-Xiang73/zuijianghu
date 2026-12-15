package com.alipay.android.phone.mrpc.core;

import android.content.Context;
import java.lang.reflect.Proxy;

/* renamed from: com.alipay.android.phone.mrpc.core.o */
/* loaded from: classes.dex */
public final class C0095o extends AbstractC0078ad {

    /* renamed from: a */
    Context f67a;

    public C0095o(Context context) {
        this.f67a = context;
    }

    @Override // com.alipay.android.phone.mrpc.core.AbstractC0078ad
    /* renamed from: a */
    public final <T> T mo26a(Class<T> cls, C0085e c0085e) {
        C0079ae c0079ae = new C0079ae(new C0096p(this, c0085e));
        return (T) Proxy.newProxyInstance(cls.getClassLoader(), new Class[]{cls}, new C0080af(c0079ae.f28a, cls, c0079ae.f29b));
    }
}
