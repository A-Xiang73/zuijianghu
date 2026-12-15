package com.igexin.p016a.p052g.p054b;

import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;

/* renamed from: com.igexin.a.g.b.c */
/* loaded from: classes.dex */
public class C0453c extends AbstractC0458h {

    /* renamed from: a */
    private C0300e f1166a;

    /* renamed from: c */
    private String f1167c;

    public C0453c(C0300e c0300e, String str, long j) {
        super(j);
        this.f1253A = false;
        this.f1166a = c0300e;
        this.f1167c = str;
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public int mo968a_() {
        return 0;
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: c */
    public void mo1047c() {
        super.mo1047c();
    }

    @Override // com.igexin.p016a.p052g.p054b.AbstractC0458h
    /* renamed from: i */
    protected void mo1198i() {
        ActivityC0476a.m1406a("FeedbackRetryTimerTask", "------sdk createRetrySendTimer feedbackCDNMessageAction begin... ");
        C0282f.m743a().m776b(this.f1166a, this.f1167c);
    }
}
