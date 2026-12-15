package com.alipay.p001a.p002a;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.TreeMap;
import org.json.alipay.C0577c;

/* renamed from: com.alipay.a.a.g */
/* loaded from: classes.dex */
public final class C0059g implements InterfaceC0061i, InterfaceC0062j {
    @Override // com.alipay.p001a.p002a.InterfaceC0062j
    /* renamed from: a */
    public final Object mo2a(Object obj) {
        Object obj2;
        TreeMap treeMap = new TreeMap();
        Class<?> cls = obj.getClass();
        Field[] declaredFields = cls.getDeclaredFields();
        while (true) {
            Field[] fieldArr = declaredFields;
            Class<?> cls2 = cls;
            if (cls2.equals(Object.class)) {
                return treeMap;
            }
            if (fieldArr != null && fieldArr.length > 0) {
                for (Field field : fieldArr) {
                    if (field == null || obj == null) {
                        obj2 = null;
                    } else if ("this$0".equals(field.getName())) {
                        obj2 = null;
                    } else {
                        boolean isAccessible = field.isAccessible();
                        field.setAccessible(true);
                        Object obj3 = field.get(obj);
                        if (obj3 == null) {
                            obj2 = null;
                        } else {
                            field.setAccessible(isAccessible);
                            obj2 = C0058f.m9b(obj3);
                        }
                    }
                    if (obj2 != null) {
                        treeMap.put(field.getName(), obj2);
                    }
                }
            }
            cls = cls2.getSuperclass();
            declaredFields = cls.getDeclaredFields();
        }
    }

    @Override // com.alipay.p001a.p002a.InterfaceC0061i
    /* renamed from: a */
    public final Object mo3a(Object obj, Type type) {
        if (!obj.getClass().equals(C0577c.class)) {
            return null;
        }
        C0577c c0577c = (C0577c) obj;
        Object newInstance = ((Class) type).newInstance();
        for (Class cls = r11; !cls.equals(Object.class); cls = cls.getSuperclass()) {
            Field[] declaredFields = cls.getDeclaredFields();
            if (declaredFields != null && declaredFields.length > 0) {
                for (Field field : declaredFields) {
                    String name = field.getName();
                    Type genericType = field.getGenericType();
                    if (c0577c.m1668b(name)) {
                        field.setAccessible(true);
                        field.set(newInstance, C0057e.m6a(c0577c.m1666a(name), genericType));
                    }
                }
            }
        }
        return newInstance;
    }

    @Override // com.alipay.p001a.p002a.InterfaceC0061i, com.alipay.p001a.p002a.InterfaceC0062j
    /* renamed from: a */
    public final boolean mo4a(Class<?> cls) {
        return true;
    }
}
