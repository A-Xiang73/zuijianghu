package com.igexin.sdk;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.Message;
import android.os.Process;
import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.C0270a;
import com.igexin.p016a.p018b.C0340f;
import com.igexin.p016a.p018b.C0351o;
import com.igexin.sdk.aidl.AbstractBinderC0537c;

/* loaded from: classes.dex */
public class PushService extends Service {

    /* renamed from: a */
    private static String f1463a = C0266h.f589a;

    /* renamed from: b */
    private C0340f f1464b;

    /* renamed from: c */
    private AbstractBinderC0537c f1465c = C0351o.m1039a();

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return this.f1465c;
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        this.f1464b = C0340f.m977a();
        this.f1464b.m981a(this);
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.f1464b.m997k();
        Process.killProcess(Process.myPid());
        super.onDestroy();
    }

    @Override // android.app.Service, android.content.ComponentCallbacks
    public void onLowMemory() {
        super.onLowMemory();
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        super.onStartCommand(intent, i, i2);
        if (C0340f.m977a() == null) {
            return 1;
        }
        Message message = new Message();
        message.what = C0270a.f624h;
        message.obj = intent;
        C0340f.m977a().m983a(message);
        return 1;
    }
}
