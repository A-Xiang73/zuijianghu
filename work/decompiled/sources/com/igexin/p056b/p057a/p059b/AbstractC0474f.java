package com.igexin.p056b.p057a.p059b;

import com.igexin.p056b.p057a.p063d.AbstractC0487d;

/* renamed from: com.igexin.b.a.b.f */
/* loaded from: classes.dex */
public abstract class AbstractC0474f extends AbstractC0487d {

    /* renamed from: a */
    public String f1228a;

    /* renamed from: b */
    public AbstractC0471c f1229b;

    /* renamed from: c */
    public Object f1230c;

    /* renamed from: d */
    public C0473e f1231d;

    public AbstractC0474f(int i, String str, AbstractC0471c abstractC0471c) {
        super(i);
        if (str != null) {
            this.f1228a = m1387a(str);
        }
        this.f1229b = abstractC0471c;
    }

    public AbstractC0474f(String str, AbstractC0471c abstractC0471c) {
        this(0, str, abstractC0471c);
    }

    /* renamed from: a */
    private final String m1387a(String str) {
        return C0475g.m1392a(C0475g.m1397a(str));
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: f */
    public void mo1187f() {
        if (this.f1229b != null) {
            this.f1229b.m1369a(false);
        }
        this.f1229b = null;
        this.f1231d = null;
        this.f1230c = null;
        this.f1228a = null;
        super.mo1187f();
    }
}
