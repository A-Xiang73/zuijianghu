package com.alipay.android.phone.mrpc.core;

import android.os.Looper;
import com.alipay.android.phone.mrpc.core.p004a.C0072d;
import com.alipay.android.phone.mrpc.core.p004a.C0073e;
import com.alipay.mobile.framework.service.annotation.InterfaceC0135a;
import com.alipay.mobile.framework.service.annotation.InterfaceC0136b;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/* renamed from: com.alipay.android.phone.mrpc.core.ag */
/* loaded from: classes.dex */
public final class C0081ag {

    /* renamed from: a */
    private static final ThreadLocal<Object> f33a = new ThreadLocal<>();

    /* renamed from: b */
    private static final ThreadLocal<Map<String, Object>> f34b = new ThreadLocal<>();

    /* renamed from: c */
    private byte f35c = 0;

    /* renamed from: d */
    private AtomicInteger f36d = new AtomicInteger();

    /* renamed from: e */
    private C0079ae f37e;

    public C0081ag(C0079ae c0079ae) {
        this.f37e = c0079ae;
    }

    /* renamed from: a */
    public final Object m29a(Method method, Object[] objArr) {
        if (Looper.myLooper() != null && Looper.myLooper() == Looper.getMainLooper()) {
            throw new IllegalThreadStateException("can't in main thread call rpc .");
        }
        InterfaceC0135a interfaceC0135a = (InterfaceC0135a) method.getAnnotation(InterfaceC0135a.class);
        boolean z = method.getAnnotation(InterfaceC0136b.class) != null;
        Type genericReturnType = method.getGenericReturnType();
        method.getAnnotations();
        f33a.set(null);
        f34b.set(null);
        if (interfaceC0135a == null) {
            throw new IllegalStateException("OperationType must be set.");
        }
        String m185a = interfaceC0135a.m185a();
        int incrementAndGet = this.f36d.incrementAndGet();
        try {
            if (this.f35c == 0) {
                C0073e c0073e = new C0073e(incrementAndGet, m185a, objArr);
                if (f34b.get() != null) {
                    c0073e.mo18a(f34b.get());
                }
                byte[] bArr = (byte[]) new C0097q(this.f37e.f28a, method, incrementAndGet, m185a, c0073e.mo19a(), z).mo25a();
                f34b.set(null);
                Object mo17a = new C0072d(genericReturnType, bArr).mo17a();
                if (genericReturnType != Void.TYPE) {
                    f33a.set(mo17a);
                }
            }
            return f33a.get();
        } catch (C0083c e) {
            e.m38a(m185a);
            throw e;
        }
    }
}
