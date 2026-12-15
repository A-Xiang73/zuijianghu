package com.igexin.p056b.p057a.p059b;

/* renamed from: com.igexin.b.a.b.c */
/* loaded from: classes.dex */
public abstract class AbstractC0471c {

    /* renamed from: a */
    protected String f1213a;

    /* renamed from: b */
    protected AbstractC0471c f1214b;

    /* renamed from: c */
    protected AbstractC0471c f1215c;

    /* renamed from: d */
    protected boolean f1216d;

    public AbstractC0471c(String str, boolean z) {
        this.f1213a = str;
        this.f1216d = z;
    }

    /* renamed from: a */
    public abstract Object mo1238a(AbstractC0474f abstractC0474f, C0473e c0473e, Object obj);

    /* renamed from: a */
    protected final void m1368a(AbstractC0471c abstractC0471c) {
        if (abstractC0471c == null) {
            return;
        }
        AbstractC0471c abstractC0471c2 = abstractC0471c.f1214b;
        abstractC0471c.f1214b = this;
        this.f1215c = abstractC0471c;
        this.f1214b = abstractC0471c2;
    }

    /* renamed from: a */
    public void m1369a(boolean z) {
        if (!this.f1216d || z) {
            while (this.f1214b != null) {
                AbstractC0471c abstractC0471c = this.f1214b.f1214b;
                this.f1214b.f1214b = null;
                this.f1214b = abstractC0471c;
            }
        }
    }

    /* renamed from: c */
    public abstract Object mo1240c(AbstractC0474f abstractC0474f, C0473e c0473e, Object obj);

    /* renamed from: d */
    public final Object m1370d(AbstractC0474f abstractC0474f, C0473e c0473e, Object obj) {
        if (obj == null) {
            throw new NullPointerException("Nothing to encode!");
        }
        return mo1238a(abstractC0474f, c0473e, this.f1214b != null ? this.f1214b.m1370d(abstractC0474f, c0473e, obj) : obj);
    }
}
