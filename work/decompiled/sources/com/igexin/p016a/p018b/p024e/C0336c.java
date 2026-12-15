package com.igexin.p016a.p018b.p024e;

import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p047e.p050c.C0422a;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import java.util.TimerTask;

/* renamed from: com.igexin.a.b.e.c */
/* loaded from: classes.dex */
class C0336c extends TimerTask {

    /* renamed from: a */
    final /* synthetic */ C0335b f788a;

    C0336c(C0335b c0335b) {
        this.f788a = c0335b;
    }

    @Override // java.util.TimerTask, java.lang.Runnable
    public void run() {
        String str;
        C0422a c0422a;
        C0300e c0300e;
        C0422a c0422a2;
        C0422a c0422a3;
        String str2;
        C0422a c0422a4;
        C0282f m743a = C0282f.m743a();
        str = this.f788a.f785g;
        c0422a = this.f788a.f786h;
        c0300e = this.f788a.f787i;
        m743a.m761a(str, c0422a, c0300e);
        c0422a2 = this.f788a.f786h;
        c0422a3 = this.f788a.f786h;
        c0422a2.m1249a(c0422a3.m1251b() + 1);
        StringBuilder append = new StringBuilder().append("------sdk retryHttpTask url:");
        str2 = this.f788a.f785g;
        StringBuilder append2 = append.append(str2).append(" ");
        c0422a4 = this.f788a.f786h;
        ActivityC0476a.m1406a("HttpPlugin", append2.append(c0422a4.m1251b()).append(" times").toString());
    }
}
