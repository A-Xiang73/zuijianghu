package com.alipay.p001a.p002a;

import java.lang.reflect.Type;
import java.util.Date;

/* renamed from: com.alipay.a.a.c */
/* loaded from: classes.dex */
public final class C0055c implements InterfaceC0061i, InterfaceC0062j {
    @Override // com.alipay.p001a.p002a.InterfaceC0062j
    /* renamed from: a */
    public final Object mo2a(Object obj) {
        return Long.valueOf(((Date) obj).getTime());
    }

    @Override // com.alipay.p001a.p002a.InterfaceC0061i
    /* renamed from: a */
    public final Object mo3a(Object obj, Type type) {
        return new Date(((Long) obj).longValue());
    }

    @Override // com.alipay.p001a.p002a.InterfaceC0061i, com.alipay.p001a.p002a.InterfaceC0062j
    /* renamed from: a */
    public final boolean mo4a(Class<?> cls) {
        return Date.class.isAssignableFrom(cls);
    }
}
