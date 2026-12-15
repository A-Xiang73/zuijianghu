package com.igexin.p016a.p027d.p028a.p029a.p032c;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Message;

/* renamed from: com.igexin.a.d.a.a.c.e */
/* loaded from: classes.dex */
public class C0386e extends BroadcastReceiver {

    /* renamed from: a */
    private static C0386e f970a;

    /* renamed from: a */
    public static C0386e m1146a() {
        if (f970a == null) {
            f970a = new C0386e();
        }
        return f970a;
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (C0384c.m1131a() != null) {
            Message message = new Message();
            message.what = C0382a.f958a;
            message.obj = intent;
            C0384c.m1131a().m1135a(message);
        }
    }
}
