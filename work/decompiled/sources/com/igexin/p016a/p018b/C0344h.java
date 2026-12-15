package com.igexin.p016a.p018b;

import android.os.Looper;

/* renamed from: com.igexin.a.b.h */
/* loaded from: classes.dex */
public class C0344h extends Thread {
    @Override // java.lang.Thread, java.lang.Runnable
    public void run() {
        Looper.prepare();
        if (C0340f.m977a() != null) {
            C0340f.m977a().m980a(new HandlerC0333e());
        }
        C0340f.m977a().m988b();
        Looper.loop();
    }
}
