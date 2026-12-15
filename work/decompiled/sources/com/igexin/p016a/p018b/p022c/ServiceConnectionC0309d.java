package com.igexin.p016a.p018b.p022c;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.Message;
import com.igexin.p016a.p018b.C0270a;
import com.igexin.p016a.p018b.C0340f;
import com.igexin.sdk.aidl.AbstractBinderC0535a;
import com.igexin.sdk.aidl.ICACallback;

/* renamed from: com.igexin.a.b.c.d */
/* loaded from: classes.dex */
class ServiceConnectionC0309d implements ServiceConnection {

    /* renamed from: a */
    final /* synthetic */ C0308c f732a;

    ServiceConnectionC0309d(C0308c c0308c) {
        this.f732a = c0308c;
    }

    @Override // android.content.ServiceConnection
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        C0307b.m899a().m900a(componentName.getPackageName()).m896a(AbstractBinderC0535a.m1657a(iBinder));
        Message message = new Message();
        Intent intent = new Intent();
        intent.putExtra("pkgname", componentName.getPackageName());
        String m904a = this.f732a.m904a(componentName.getPackageName());
        if (m904a == null) {
            intent.putExtra("action", "disconnected");
        } else if (C0310e.m908a().m918a(componentName.getPackageName(), m904a)) {
            intent.putExtra("action", "connected");
        } else {
            intent.putExtra("action", "disconnected");
        }
        message.what = C0270a.f625i;
        message.obj = intent;
        C0340f.m977a().m983a(message);
    }

    @Override // android.content.ServiceConnection
    public void onServiceDisconnected(ComponentName componentName) {
        C0307b.m899a().m900a(componentName.getPackageName()).m896a((ICACallback) null);
    }
}
