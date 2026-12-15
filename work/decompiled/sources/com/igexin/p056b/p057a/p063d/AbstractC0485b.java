package com.igexin.p056b.p057a.p063d;

import com.igexin.p056b.p057a.p063d.p064a.InterfaceC0484g;
import java.util.concurrent.TimeUnit;

/* renamed from: com.igexin.b.a.d.b */
/* loaded from: classes.dex */
public abstract class AbstractC0485b implements InterfaceC0484g {

    /* renamed from: a */
    protected boolean f1243a = true;

    /* renamed from: a */
    public void mo1246a() {
        this.f1243a = false;
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0484g
    /* renamed from: a */
    public boolean mo1411a(long j, AbstractC0487d abstractC0487d) {
        return TimeUnit.SECONDS.toMillis((long) abstractC0487d.f1263K) < j - abstractC0487d.f1261I;
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0484g
    /* renamed from: b */
    public long mo1412b(long j, AbstractC0487d abstractC0487d) {
        return (TimeUnit.SECONDS.toMillis(abstractC0487d.f1263K) + abstractC0487d.f1261I) - j;
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0484g
    /* renamed from: b */
    public boolean mo1413b() {
        return this.f1243a;
    }
}
