package com.igexin.getuiext.service;

import android.content.Intent;
import android.os.Looper;

/* renamed from: com.igexin.getuiext.service.e */
/* loaded from: classes.dex */
class C0513e extends Thread {

    /* renamed from: a */
    private Intent f1420a;

    public C0513e(Intent intent) {
        this.f1420a = intent;
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public void run() {
        Looper.prepare();
        GetuiExtService.msgLooperHandler = new HandlerC0514f();
        byte unused = GetuiExtService.f1405c = (byte) 1;
        Looper.loop();
    }
}
