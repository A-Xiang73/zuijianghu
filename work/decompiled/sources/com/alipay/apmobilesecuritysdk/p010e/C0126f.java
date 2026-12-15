package com.alipay.apmobilesecuritysdk.p010e;

import android.content.Context;
import com.alipay.security.mobile.module.commonutils.C0245d;
import com.igexin.getuiext.data.Consts;

/* renamed from: com.alipay.apmobilesecuritysdk.e.f */
/* loaded from: classes.dex */
public final class C0126f {

    /* renamed from: a */
    private static String f149a = "";

    /* renamed from: b */
    private static String f150b = "";

    /* renamed from: a */
    public static synchronized String m163a() {
        String str;
        synchronized (C0126f.class) {
            str = f149a;
        }
        return str;
    }

    /* renamed from: a */
    public static synchronized void m164a(C0122b c0122b) {
        synchronized (C0126f.class) {
            if (c0122b != null) {
                f149a = c0122b.f140a;
                f150b = c0122b.f142c;
                String str = "Update Token Storage. apdid = " + f149a + ", token = " + f150b;
            }
        }
    }

    /* renamed from: a */
    public static synchronized boolean m165a(Context context) {
        boolean z;
        long currentTimeMillis;
        long m158b;
        synchronized (C0126f.class) {
            try {
                currentTimeMillis = System.currentTimeMillis();
                m158b = C0125e.m158b(context);
                String str = "[*]validTime=" + m158b;
                String str2 = "[*]Now      =" + currentTimeMillis;
            } catch (Throwable th) {
                C0245d.m610a(th);
            }
            z = Math.abs(currentTimeMillis - m158b) < Consts.TIME_24HOUR;
        }
        return z;
    }

    /* renamed from: b */
    public static synchronized String m166b() {
        String str;
        synchronized (C0126f.class) {
            str = f150b;
        }
        return str;
    }
}
