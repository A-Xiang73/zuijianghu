package com.igexin.p016a.p018b;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p022c.C0308c;

/* renamed from: com.igexin.a.b.e */
/* loaded from: classes.dex */
public class HandlerC0333e extends Handler {

    /* renamed from: a */
    private static String f783a = C0266h.f589a;

    @Override // android.os.Handler
    public void handleMessage(Message message) {
        if (message.what != C0270a.f624h) {
            if (message.what == C0270a.f625i) {
                C0308c.m902a().m905a((Intent) message.obj);
                return;
            }
            if (message.what == C0270a.f626j) {
                C0282f.m743a().m781c((Intent) message.obj);
                return;
            }
            if (message.what == C0270a.f627k) {
                C0282f.m743a().m781c((Intent) message.obj);
                return;
            } else {
                if (message.what == C0270a.f628l || message.what != C0270a.f629m) {
                    return;
                }
                Bundle bundle = (Bundle) message.obj;
                C0282f.m743a().m779b(bundle.getString("taskid"), bundle.getString("messageid"), bundle.getString("actionid"));
                return;
            }
        }
        Intent intent = (Intent) message.obj;
        if (intent == null || !intent.hasExtra("action")) {
            return;
        }
        String stringExtra = intent.getStringExtra("action");
        if (stringExtra.equals(C0270a.f621e)) {
            C0282f.m743a().m755a(intent);
            return;
        }
        if (stringExtra.equals("com.igexin.action.initialize.slave")) {
            C0282f.m743a().m775b(intent);
            return;
        }
        if (stringExtra.equals("com.igexin.sdk.action.refreshls")) {
            C0308c.m902a().m906b(intent);
            return;
        }
        if (stringExtra.equals("com.igexin.sdk.action.pushmanager")) {
            C0282f.m743a().m756a(intent.getBundleExtra("bundle"));
        } else if (stringExtra.equals("android.intent.action.USER_PRESENT")) {
            C0282f.m743a().m807z();
        }
    }
}
