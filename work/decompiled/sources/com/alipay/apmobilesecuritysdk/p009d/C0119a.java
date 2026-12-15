package com.alipay.apmobilesecuritysdk.p009d;

import android.content.Context;
import com.alipay.security.mobile.module.commonutils.C0232a;

/* renamed from: com.alipay.apmobilesecuritysdk.d.a */
/* loaded from: classes.dex */
public class C0119a {

    /* renamed from: a */
    private static String f136a = "";

    /* renamed from: b */
    private static volatile boolean f137b = false;

    /* renamed from: c */
    private static Context f138c = null;

    /* renamed from: d */
    private static C0119a f139d = null;

    private C0119a() {
    }

    /* renamed from: a */
    public static C0119a m132a(Context context) {
        if (f139d == null) {
            synchronized (C0119a.class) {
                if (f139d == null) {
                    f139d = new C0119a();
                    f138c = context;
                }
            }
        }
        return f139d;
    }

    /* renamed from: a */
    public static String m133a() {
        C0232a.m556a(f136a);
        return f136a;
    }

    /* renamed from: b */
    public static String m134b() {
        return f136a;
    }
}
