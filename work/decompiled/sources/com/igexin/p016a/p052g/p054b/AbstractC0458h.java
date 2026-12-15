package com.igexin.p016a.p052g.p054b;

import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import java.util.concurrent.TimeUnit;

/* renamed from: com.igexin.a.g.b.h */
/* loaded from: classes.dex */
public abstract class AbstractC0458h extends AbstractC0487d {

    /* renamed from: b */
    long f1174b;

    public AbstractC0458h(long j) {
        this(0L, j);
    }

    public AbstractC0458h(long j, long j2) {
        super(5);
        this.f1174b = j <= 0 ? j2 : (j - System.currentTimeMillis()) + j2;
        m1421a(this.f1174b, TimeUnit.MILLISECONDS);
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: b */
    public final void mo1046b() {
        super.mo1046b();
        mo1198i();
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: e */
    protected void mo1049e() {
    }

    /* renamed from: i */
    protected abstract void mo1198i();
}
