package com.alipay.sdk.util;

import android.util.Log;
import java.io.PrintWriter;
import java.io.StringWriter;

/* renamed from: com.alipay.sdk.util.c */
/* loaded from: classes.dex */
public final class C0209c {

    /* renamed from: a */
    public static final String f459a = "mspstd";

    /* renamed from: b */
    private static final boolean f460b = false;

    /* renamed from: a */
    private static void m466a() {
    }

    /* renamed from: b */
    private static void m469b() {
    }

    /* renamed from: a */
    private static void m468a(String str) {
        Log.d(f459a, str);
    }

    /* renamed from: c */
    private static void m470c() {
    }

    /* renamed from: d */
    private static void m471d() {
    }

    /* renamed from: e */
    private static void m472e() {
    }

    /* renamed from: f */
    private static void m473f() {
    }

    /* renamed from: a */
    private static void m467a(Object obj) {
        if (!(obj instanceof Exception)) {
        }
    }

    /* renamed from: g */
    private static void m474g() {
    }

    /* renamed from: a */
    private static String m465a(Throwable th) {
        StringWriter stringWriter = new StringWriter();
        th.printStackTrace(new PrintWriter(stringWriter));
        return stringWriter.toString();
    }
}
