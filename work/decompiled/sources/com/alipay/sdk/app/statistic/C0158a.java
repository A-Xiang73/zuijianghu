package com.alipay.sdk.app.statistic;

import android.content.Context;
import android.text.TextUtils;
import com.alipay.sdk.sys.C0203a;

/* renamed from: com.alipay.sdk.app.statistic.a */
/* loaded from: classes.dex */
public final class C0158a {

    /* renamed from: a */
    public static final String f231a = "alipay_cashier_statistic_record";

    /* renamed from: b */
    private static C0160c f232b;

    /* renamed from: a */
    public static void m240a(Context context) {
        if (f232b == null) {
            f232b = new C0160c(context);
        }
    }

    /* renamed from: b */
    private static void m245b(Context context, String str) {
        new Thread(new RunnableC0159b(context, str)).start();
    }

    /* renamed from: a */
    public static synchronized void m241a(Context context, String str) {
        String str2;
        String str3;
        String format;
        String str4 = null;
        synchronized (C0158a.class) {
            if (f232b != null) {
                C0160c c0160c = f232b;
                if (TextUtils.isEmpty(c0160c.f261z)) {
                    format = "";
                } else {
                    String[] split = str.split(C0203a.f433b);
                    if (split != null) {
                        String str5 = null;
                        for (String str6 : split) {
                            String[] split2 = str6.split("=");
                            if (split2 != null && split2.length == 2) {
                                if (split2[0].equalsIgnoreCase(C0160c.f249o)) {
                                    split2[1].replace(C0203a.f436e, "");
                                } else if (split2[0].equalsIgnoreCase(C0160c.f250p)) {
                                    str5 = split2[1].replace(C0203a.f436e, "");
                                } else if (split2[0].equalsIgnoreCase(C0160c.f251q)) {
                                    str4 = split2[1].replace(C0203a.f436e, "");
                                }
                            }
                        }
                        str2 = str4;
                        str3 = str5;
                    } else {
                        str2 = null;
                        str3 = null;
                    }
                    String m247a = C0160c.m247a(str2);
                    String m247a2 = C0160c.m247a(str3);
                    c0160c.f254s = String.format("%s,%s,-,%s,-,-,-", m247a, m247a2, C0160c.m247a(m247a2));
                    format = String.format("[(%s),(%s),(%s),(%s),(%s),(%s),(%s),(%s),(%s),(%s)]", c0160c.f253r, c0160c.f254s, c0160c.f255t, c0160c.f256u, c0160c.f257v, c0160c.f258w, c0160c.f259x, c0160c.f260y, c0160c.f261z, c0160c.f252A);
                }
                new Thread(new RunnableC0159b(context, format)).start();
                f232b = null;
            }
        }
    }

    /* renamed from: a */
    public static void m244a(String str, Throwable th) {
        if (f232b != null && th != null && th.getClass() != null) {
            f232b.m257a(str, th.getClass().getSimpleName(), th);
        }
    }

    /* renamed from: a */
    public static void m243a(String str, String str2, Throwable th) {
        if (f232b != null) {
            f232b.m257a(str, str2, th);
        }
    }

    /* renamed from: a */
    public static void m242a(String str, String str2, String str3) {
        if (f232b != null) {
            f232b.m256a(str, str2, str3);
        }
    }
}
