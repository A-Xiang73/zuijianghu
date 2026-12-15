package com.alipay.security.mobile.module.localstorage;

import com.alipay.security.mobile.module.localstorage.util.C0258a;

/* renamed from: com.alipay.security.mobile.module.localstorage.d */
/* loaded from: classes.dex */
public final class C0257d {
    /* renamed from: a */
    private static String m711a(String str) {
        return System.getProperty(str);
    }

    /* renamed from: a */
    private static void m712a(String str, String str2) {
        if (C0258a.m714a(str2)) {
            return;
        }
        System.setProperty(str, str2);
    }
}
