package com.alipay.security.mobile.module.commonutils.crypto;

import com.alipay.security.mobile.module.commonutils.C0232a;
import java.lang.reflect.Method;

/* renamed from: com.alipay.security.mobile.module.commonutils.crypto.h */
/* loaded from: classes.dex */
public final class C0243h {
    /* renamed from: a */
    public static Object m598a(Object obj, Method method, Object[] objArr) {
        if (obj == null || method == null || objArr == null) {
            return null;
        }
        try {
            method.setAccessible(true);
            return method.invoke(obj, objArr);
        } catch (Exception e) {
            new StringBuilder("[-] can't invoke method ").append(method.getName()).append(" on target ").append(obj).append(", ").append(e);
            return null;
        }
    }

    /* renamed from: a */
    public static Method m599a(String str, Class<?> cls, Class<?> cls2) {
        String str2;
        if (C0232a.m556a(str) || cls == null || cls2 == null) {
            return null;
        }
        try {
            str2 = "set" + Character.toTitleCase(str.charAt(0)) + str.substring(1, str.length());
            try {
                return cls.getMethod(str2, cls2);
            } catch (NoSuchMethodException e) {
                new StringBuilder("[-] Not Found Method ").append(str2).append(" in class ").append(cls.getName());
                return null;
            }
        } catch (NoSuchMethodException e2) {
            str2 = null;
        }
    }
}
