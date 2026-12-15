package com.alipay.p001a.p002a;

import java.lang.reflect.Array;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import org.json.alipay.C0576b;

/* renamed from: com.alipay.a.a.a */
/* loaded from: classes.dex */
public final class C0053a implements InterfaceC0061i, InterfaceC0062j {
    @Override // com.alipay.p001a.p002a.InterfaceC0062j
    /* renamed from: a */
    public final Object mo2a(Object obj) {
        ArrayList arrayList = new ArrayList();
        for (Object obj2 : (Object[]) obj) {
            arrayList.add(C0058f.m9b(obj2));
        }
        return arrayList;
    }

    @Override // com.alipay.p001a.p002a.InterfaceC0061i
    /* renamed from: a */
    public final Object mo3a(Object obj, Type type) {
        if (!obj.getClass().equals(C0576b.class)) {
            return null;
        }
        C0576b c0576b = (C0576b) obj;
        if (type instanceof GenericArrayType) {
            throw new IllegalArgumentException("Does not support generic array!");
        }
        Class<?> componentType = ((Class) type).getComponentType();
        int m1661a = c0576b.m1661a();
        Object newInstance = Array.newInstance(componentType, m1661a);
        for (int i = 0; i < m1661a; i++) {
            Array.set(newInstance, i, C0057e.m6a(c0576b.m1662a(i), componentType));
        }
        return newInstance;
    }

    @Override // com.alipay.p001a.p002a.InterfaceC0061i, com.alipay.p001a.p002a.InterfaceC0062j
    /* renamed from: a */
    public final boolean mo4a(Class<?> cls) {
        return cls.isArray();
    }
}
