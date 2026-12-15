package com.igexin.p016a.p018b.p022c;

import android.content.ServiceConnection;
import com.igexin.sdk.aidl.ICACallback;

/* renamed from: com.igexin.a.b.c.a */
/* loaded from: classes.dex */
public class C0306a {

    /* renamed from: a */
    private String f726a;

    /* renamed from: b */
    private ServiceConnection f727b;

    /* renamed from: c */
    private ICACallback f728c;

    /* renamed from: a */
    public ServiceConnection m894a() {
        return this.f727b;
    }

    /* renamed from: a */
    public void m895a(ServiceConnection serviceConnection) {
        this.f727b = serviceConnection;
    }

    /* renamed from: a */
    public void m896a(ICACallback iCACallback) {
        this.f728c = iCACallback;
    }

    /* renamed from: a */
    public void m897a(String str) {
        this.f726a = str;
    }

    /* renamed from: b */
    public ICACallback m898b() {
        return this.f728c;
    }
}
