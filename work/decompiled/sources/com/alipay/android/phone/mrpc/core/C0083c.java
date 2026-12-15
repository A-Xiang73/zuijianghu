package com.alipay.android.phone.mrpc.core;

/* renamed from: com.alipay.android.phone.mrpc.core.c */
/* loaded from: classes.dex */
public final class C0083c extends RuntimeException {

    /* renamed from: a */
    private static final long f40a = -2875437994101380406L;

    /* renamed from: b */
    private String f41b;

    /* renamed from: c */
    private int f42c;

    /* renamed from: d */
    private String f43d;

    public C0083c(Integer num, String str) {
        super(m35a(num, str));
        this.f42c = num.intValue();
        this.f43d = str;
    }

    public C0083c(Integer num, String str, Throwable th) {
        super(m35a(num, str), th);
        this.f42c = num.intValue();
        this.f43d = str;
    }

    private C0083c(Integer num, Throwable th) {
        super(th);
        this.f42c = num.intValue();
    }

    private C0083c(String str) {
        super(str);
        this.f42c = 0;
        this.f43d = str;
    }

    /* renamed from: a */
    private String m34a() {
        return this.f41b;
    }

    /* renamed from: a */
    private static String m35a(Integer num, String str) {
        StringBuilder sb = new StringBuilder();
        sb.append("RPCException: ");
        if (num != null) {
            sb.append("[").append(num).append("]");
        }
        sb.append(" : ");
        if (str != null) {
            sb.append(str);
        }
        return sb.toString();
    }

    /* renamed from: b */
    private int m36b() {
        return this.f42c;
    }

    /* renamed from: c */
    private String m37c() {
        return this.f43d;
    }

    /* renamed from: a */
    public final void m38a(String str) {
        this.f41b = str;
    }
}
