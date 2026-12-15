package com.alipay.p001a.p002a;

import java.lang.reflect.Type;

/* renamed from: com.alipay.a.a.d */
/* loaded from: classes.dex */
public final class C0056d implements InterfaceC0061i, InterfaceC0062j {
    @Override // com.alipay.p001a.p002a.InterfaceC0062j
    /* renamed from: a */
    public final Object mo2a(Object obj) {
        return ((Enum) obj).name();
    }

    @Override // com.alipay.p001a.p002a.InterfaceC0061i
    /* renamed from: a */
    public final Object mo3a(Object obj, Type type) {
        return Enum.valueOf((Class) type, obj.toString());
    }

    @Override // com.alipay.p001a.p002a.InterfaceC0061i, com.alipay.p001a.p002a.InterfaceC0062j
    /* renamed from: a */
    public final boolean mo4a(Class<?> cls) {
        return Enum.class.isAssignableFrom(cls);
    }
}
