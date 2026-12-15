package com.alipay.android.phone.mrpc.core;

/* renamed from: com.alipay.android.phone.mrpc.core.a */
/* loaded from: classes.dex */
public final class C0068a extends Exception {

    /* renamed from: a */
    public static final int f5a = 0;

    /* renamed from: b */
    public static final int f6b = 1;

    /* renamed from: c */
    public static final int f7c = 2;

    /* renamed from: d */
    public static final int f8d = 3;

    /* renamed from: e */
    public static final int f9e = 4;

    /* renamed from: f */
    public static final int f10f = 5;

    /* renamed from: g */
    public static final int f11g = 6;

    /* renamed from: h */
    public static final int f12h = 7;

    /* renamed from: i */
    public static final int f13i = 8;

    /* renamed from: j */
    public static final int f14j = 9;

    /* renamed from: k */
    private static final long f15k = -6320569206365033676L;

    /* renamed from: l */
    private int f16l;

    /* renamed from: m */
    private String f17m;

    /* JADX WARN: Illegal instructions before constructor call */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public C0068a(java.lang.Integer r4, java.lang.String r5) {
        /*
            r3 = this;
            java.lang.StringBuilder r0 = new java.lang.StringBuilder
            r0.<init>()
            java.lang.String r1 = "Http Transport error"
            r0.append(r1)
            if (r4 == 0) goto L1b
            java.lang.String r1 = "["
            java.lang.StringBuilder r1 = r0.append(r1)
            java.lang.StringBuilder r1 = r1.append(r4)
            java.lang.String r2 = "]"
            r1.append(r2)
        L1b:
            java.lang.String r1 = " : "
            r0.append(r1)
            if (r5 == 0) goto L25
            r0.append(r5)
        L25:
            java.lang.String r0 = r0.toString()
            r3.<init>(r0)
            int r0 = r4.intValue()
            r3.f16l = r0
            r3.f17m = r5
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.alipay.android.phone.mrpc.core.C0068a.<init>(java.lang.Integer, java.lang.String):void");
    }

    private C0068a(String str) {
        super(str);
        this.f16l = 0;
        this.f17m = str;
    }

    /* renamed from: a */
    public final int m15a() {
        return this.f16l;
    }

    /* renamed from: b */
    public final String m16b() {
        return this.f17m;
    }
}
