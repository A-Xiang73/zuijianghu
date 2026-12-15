package com.igexin.p016a.p018b.p024e;

import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p047e.p050c.C0422a;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import java.util.Timer;
import java.util.TimerTask;

/* renamed from: com.igexin.a.b.e.d */
/* loaded from: classes.dex */
class C0337d extends TimerTask {

    /* renamed from: a */
    final /* synthetic */ C0300e f789a;

    /* renamed from: b */
    final /* synthetic */ C0422a f790b;

    /* renamed from: c */
    final /* synthetic */ C0335b f791c;

    C0337d(C0335b c0335b, C0300e c0300e, C0422a c0422a) {
        this.f791c = c0335b;
        this.f789a = c0300e;
        this.f790b = c0422a;
    }

    @Override // java.util.TimerTask, java.lang.Runnable
    public void run() {
        if (C0343g.f835Z.containsKey(this.f789a.m858d())) {
            ((Timer) C0343g.f835Z.get(this.f789a.m858d())).cancel();
            C0343g.f835Z.remove(this.f789a.m858d());
        }
        this.f791c.m972a(this.f789a, this.f790b);
        this.f790b.m1252b(this.f790b.m1253c() + 1);
        ActivityC0476a.m1406a("HttpPlugin", "------sdk retry sendRetrieveCDNMessage to CM....." + this.f790b.m1253c() + " times  messageID: " + this.f789a.m851b());
    }
}
