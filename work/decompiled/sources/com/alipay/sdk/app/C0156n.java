package com.alipay.sdk.app;

/* renamed from: com.alipay.sdk.app.n */
/* loaded from: classes.dex */
public final class C0156n {

    /* renamed from: a */
    static String f220a;

    /* renamed from: a */
    private static void m231a(String str) {
        f220a = str;
    }

    /* renamed from: c */
    private static String m233c() {
        return f220a;
    }

    /* renamed from: a */
    public static String m229a() {
        EnumC0157o m235a = EnumC0157o.m235a(EnumC0157o.CANCELED.m238a());
        return m230a(m235a.m238a(), m235a.m239b(), "");
    }

    /* renamed from: d */
    private static String m234d() {
        EnumC0157o m235a = EnumC0157o.m235a(EnumC0157o.DOUBLE_REQUEST.m238a());
        return m230a(m235a.m238a(), m235a.m239b(), "");
    }

    /* renamed from: b */
    public static String m232b() {
        EnumC0157o m235a = EnumC0157o.m235a(EnumC0157o.PARAMS_ERROR.m238a());
        return m230a(m235a.m238a(), m235a.m239b(), "");
    }

    /* renamed from: a */
    public static String m230a(int i, String str, String str2) {
        StringBuilder sb = new StringBuilder();
        sb.append("resultStatus={").append(i).append("};memo={").append(str).append("};result={").append(str2).append("}");
        return sb.toString();
    }
}
