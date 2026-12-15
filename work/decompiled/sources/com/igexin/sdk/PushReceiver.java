package com.igexin.sdk;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p017a.C0267i;
import com.igexin.p016a.p017a.C0269k;
import com.igexin.p016a.p018b.C0353q;

/* loaded from: classes.dex */
public class PushReceiver extends BroadcastReceiver {

    /* renamed from: a */
    private static String f1462a = C0266h.f589a;

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (!C0269k.f616d.equals("1") || new C0353q(context).m1042c()) {
            String action = intent.getAction();
            if ("com.igexin.sdk.action.refreshls".equals(action)) {
                if (C0267i.f607r) {
                    String stringExtra = intent.getStringExtra("callback_pkgname");
                    String stringExtra2 = intent.getStringExtra("callback_classname");
                    Intent intent2 = new Intent(context.getApplicationContext(), (Class<?>) PushService.class);
                    intent2.putExtra("action", "com.igexin.sdk.action.refreshls");
                    intent2.putExtra("callback_pkgname", stringExtra);
                    intent2.putExtra("callback_classname", stringExtra2);
                    context.getApplicationContext().startService(intent2);
                }
            } else if ("com.igexin.sdk.action.pushmanager".equals(action)) {
                Intent intent3 = new Intent(context.getApplicationContext(), (Class<?>) PushService.class);
                intent3.putExtra("action", "com.igexin.sdk.action.pushmanager");
                intent3.putExtra("bundle", intent.getExtras());
                context.getApplicationContext().startService(intent3);
            }
            if (new C0353q(context).m1042c()) {
                if ("android.intent.action.BOOT_COMPLETED".equals(action)) {
                    context.startService(new Intent(context.getApplicationContext(), (Class<?>) PushService.class));
                    return;
                }
                if ("android.net.conn.CONNECTIVITY_CHANGE".equals(action)) {
                    Intent intent4 = new Intent(context.getApplicationContext(), (Class<?>) PushService.class);
                    intent4.putExtra("action", "android.net.conn.CONNECTIVITY_CHANGE");
                    context.startService(intent4);
                } else if ("android.intent.action.USER_PRESENT".equals(action)) {
                    Intent intent5 = new Intent(context.getApplicationContext(), (Class<?>) PushService.class);
                    intent5.putExtra("action", "android.intent.action.USER_PRESENT");
                    context.startService(intent5);
                }
            }
        }
    }
}
