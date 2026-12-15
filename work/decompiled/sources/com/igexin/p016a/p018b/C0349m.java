package com.igexin.p016a.p018b;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Message;

/* renamed from: com.igexin.a.b.m */
/* loaded from: classes.dex */
public class C0349m extends BroadcastReceiver {

    /* renamed from: a */
    private static C0349m f883a;

    private C0349m() {
    }

    /* renamed from: a */
    public static C0349m m1037a() {
        if (f883a == null) {
            f883a = new C0349m();
        }
        return f883a;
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
