package com.alipay.android.phone.mrpc.core;

import java.lang.reflect.Proxy;

/* renamed from: com.alipay.android.phone.mrpc.core.ae */
/* loaded from: classes.dex */
public final class C0079ae {

    /* renamed from: a */
    InterfaceC0094n f28a;

    /* renamed from: b */
    C0081ag f29b = new C0081ag(this);

    public C0079ae(InterfaceC0094n interfaceC0094n) {
        this.f28a = interfaceC0094n;
    }

    /* renamed from: a */
    private InterfaceC0094n m27a() {
        return this.f28a;
    }

    /* renamed from: a */
    private <T> T m28a(Class<T> cls) {
        return (T) Proxy.newProxyInstance(cls.getClassLoader(), new Class[]{cls}, new C0080af(this.f28a, cls, this.f29b));
    }
}
