package com.alipay.p001a.p002a;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;
import org.json.alipay.C0576b;

/* renamed from: com.alipay.a.a.k */
/* loaded from: classes.dex */
public final class C0063k implements InterfaceC0061i {
    @Override // com.alipay.p001a.p002a.InterfaceC0061i
    /* renamed from: a */
    public final Object mo3a(Object obj, Type type) {
        if (!obj.getClass().equals(C0576b.class)) {
            return null;
        }
        C0576b c0576b = (C0576b) obj;
        HashSet hashSet = new HashSet();
        Class cls = type instanceof ParameterizedType ? ((ParameterizedType) type).getActualTypeArguments()[0] : Object.class;
        for (int i = 0; i < c0576b.m1661a(); i++) {
            hashSet.add(C0057e.m6a(c0576b.m1662a(i), cls));
        }
        return hashSet;
    }

    @Override // com.alipay.p001a.p002a.InterfaceC0061i, com.alipay.p001a.p002a.InterfaceC0062j
    /* renamed from: a */
    public final boolean mo4a(Class<?> cls) {
        return Set.class.isAssignableFrom(cls);
    }
}
