package org.json.alipay;

/* renamed from: org.json.alipay.a */
/* loaded from: classes.dex */
public final class C0575a extends Exception {

    /* renamed from: a */
    private Throwable f1717a;

    public C0575a(String str) {
        super(str);
    }

    public C0575a(Throwable th) {
        super(th.getMessage());
        this.f1717a = th;
    }

    @Override // java.lang.Throwable
    public final Throwable getCause() {
        return this.f1717a;
    }
}
