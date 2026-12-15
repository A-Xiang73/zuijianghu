package com.igexin.p016a.p018b.p025f;

import android.app.Activity;
import android.content.res.Configuration;
import android.view.KeyEvent;
import android.view.Menu;

/* renamed from: com.igexin.a.b.f.a */
/* loaded from: classes.dex */
public abstract class AbstractC0341a {

    /* renamed from: a */
    protected Long f805a = Long.valueOf(System.currentTimeMillis());

    /* renamed from: b */
    protected Activity f806b;

    /* renamed from: c */
    protected String f807c;

    /* renamed from: a */
    public Long m1001a() {
        return this.f805a;
    }

    /* renamed from: a */
    public void m1002a(Activity activity) {
        this.f806b = activity;
    }

    /* renamed from: a */
    public abstract void mo1003a(Configuration configuration);

    /* renamed from: a */
    public void m1004a(Long l) {
        this.f805a = l;
    }

    /* renamed from: a */
    public void m1005a(String str) {
        this.f807c = str;
    }

    /* renamed from: a */
    public abstract boolean mo1006a(int i, KeyEvent keyEvent);

    /* renamed from: a */
    public abstract boolean mo1007a(Menu menu);

    /* renamed from: b */
    public String m1008b() {
        return this.f807c;
    }

    /* renamed from: c */
    public abstract void mo1009c();

    /* renamed from: d */
    public abstract void mo1010d();

    /* renamed from: e */
    public abstract void mo1011e();

    /* renamed from: f */
    public abstract void mo1012f();

    /* renamed from: g */
    public abstract void mo1013g();

    /* renamed from: h */
    public abstract void mo1014h();

    /* renamed from: i */
    public abstract void mo1015i();
}
