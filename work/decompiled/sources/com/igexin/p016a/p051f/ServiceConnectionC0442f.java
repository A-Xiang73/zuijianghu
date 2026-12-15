package com.igexin.p016a.p051f;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;
import com.igexin.p016a.p018b.C0340f;
import com.igexin.p016a.p018b.EnumC0305c;
import com.igexin.p016a.p018b.EnumC0315d;
import com.igexin.sdk.aidl.AbstractBinderC0537c;

/* renamed from: com.igexin.a.f.f */
/* loaded from: classes.dex */
class ServiceConnectionC0442f implements ServiceConnection {

    /* renamed from: a */
    final /* synthetic */ C0439c f1136a;

    ServiceConnectionC0442f(C0439c c0439c) {
        this.f1136a = c0439c;
    }

    @Override // android.content.ServiceConnection
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        EnumC0315d enumC0315d;
        C0438b c0438b;
        enumC0315d = this.f1136a.f1126b;
        if (enumC0315d == EnumC0315d.prepare) {
            c0438b = this.f1136a.f1129e;
            c0438b.m1274a(AbstractBinderC0537c.m1658a(iBinder));
            C0437a c0437a = new C0437a();
            c0437a.m1271a(EnumC0305c.connectASNL);
            this.f1136a.m1303a(c0437a);
        }
    }

    @Override // android.content.ServiceConnection
    public void onServiceDisconnected(ComponentName componentName) {
        EnumC0315d enumC0315d;
        enumC0315d = this.f1136a.f1126b;
        if (enumC0315d == EnumC0315d.passive) {
            C0340f.m977a().m992f().m1326b(true);
            this.f1136a.m1292c();
        }
    }
}
