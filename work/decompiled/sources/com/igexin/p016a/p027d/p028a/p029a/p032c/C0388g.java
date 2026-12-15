package com.igexin.p016a.p027d.p028a.p029a.p032c;

import android.os.Looper;

/* renamed from: com.igexin.a.d.a.a.c.g */
/* loaded from: classes.dex */
public class C0388g extends Thread {
    @Override // java.lang.Thread, java.lang.Runnable
    public void run() {
        Looper.prepare();
        if (C0384c.m1131a() != null) {
            C0384c.m1131a().m1134a(new HandlerC0383b());
        }
        C0384c.m1131a().m1138c();
        Looper.loop();
    }
}
