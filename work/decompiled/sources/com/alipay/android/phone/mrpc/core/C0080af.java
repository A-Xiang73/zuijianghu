package com.alipay.android.phone.mrpc.core;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

/* renamed from: com.alipay.android.phone.mrpc.core.af */
/* loaded from: classes.dex */
public final class C0080af implements InvocationHandler {

    /* renamed from: a */
    protected InterfaceC0094n f30a;

    /* renamed from: b */
    protected Class<?> f31b;

    /* renamed from: c */
    protected C0081ag f32c;

    public C0080af(InterfaceC0094n interfaceC0094n, Class<?> cls, C0081ag c0081ag) {
        this.f30a = interfaceC0094n;
        this.f31b = cls;
        this.f32c = c0081ag;
    }

    @Override // java.lang.reflect.InvocationHandler
    public final Object invoke(Object obj, Method method, Object[] objArr) {
        C0081ag c0081ag = this.f32c;
        Class<?> cls = this.f31b;
        return c0081ag.m29a(method, objArr);
    }
}
