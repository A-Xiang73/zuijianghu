package com.alipay.sdk.util;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;
import com.alipay.android.app.IAlixPay;

/* renamed from: com.alipay.sdk.util.f */
/* loaded from: classes.dex */
final class ServiceConnectionC0212f implements ServiceConnection {

    /* renamed from: a */
    final /* synthetic */ C0211e f487a;

    ServiceConnectionC0212f(C0211e c0211e) {
        this.f487a = c0211e;
    }

    @Override // android.content.ServiceConnection
    public final void onServiceDisconnected(ComponentName componentName) {
        this.f487a.f481c = null;
    }

    @Override // android.content.ServiceConnection
    public final void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        Object obj;
        Object obj2;
        obj = this.f487a.f482d;
        synchronized (obj) {
            this.f487a.f481c = IAlixPay.Stub.asInterface(iBinder);
            obj2 = this.f487a.f482d;
            obj2.notify();
        }
    }
}
