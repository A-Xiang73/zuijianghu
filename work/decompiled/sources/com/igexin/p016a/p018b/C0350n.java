package com.igexin.p016a.p018b;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Message;

/* renamed from: com.igexin.a.b.n */
/* loaded from: classes.dex */
public class C0350n extends BroadcastReceiver {

    /* renamed from: a */
    private static C0350n f884a;

    private C0350n() {
    }

    /* renamed from: a */
    public static C0350n m1038a() {
        if (f884a == null) {
            f884a = new C0350n();
        }
        return f884a;
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (C0340f.m977a() != null) {
            Message message = new Message();
            message.what = C0270a.f626j;
            message.obj = intent;
            C0340f.m977a().m983a(message);
        }
    }
}
