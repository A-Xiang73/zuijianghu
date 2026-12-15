package com.igexin.p016a.p027d.p028a.p039b.p040a;

import android.content.Context;
import android.location.GpsStatus;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import com.t4game.mmorpg.dreamgame.MessageCommands;

/* renamed from: com.igexin.a.d.a.b.a.c */
/* loaded from: classes.dex */
class C0408c implements GpsStatus.Listener {

    /* renamed from: a */
    final /* synthetic */ C0407b f1031a;

    C0408c(C0407b c0407b) {
        this.f1031a = c0407b;
    }

    @Override // android.location.GpsStatus.Listener
    public void onGpsStatusChanged(int i) {
        int i2;
        Context context;
        Context context2;
        switch (i) {
            case 1:
                ActivityC0476a.m1406a("GBD", "gpsStatusListener started");
                this.f1031a.f1028i = true;
                this.f1031a.f1029j = MessageCommands.QUEST_DETAILS_MESSAGE;
                break;
            case 2:
                ActivityC0476a.m1406a("GBD", "gpsStatusListener stopped");
                this.f1031a.f1028i = false;
                this.f1031a.f1029j = 0;
                break;
            case 3:
                ActivityC0476a.m1406a("GBD", "gpsStatusListener firstfix");
                break;
            case 4:
                ActivityC0476a.m1406a("GBD", "gpsStatusListener satellite");
                this.f1031a.f1028i = true;
                C0407b.m1215a(this.f1031a);
                i2 = this.f1031a.f1029j;
                if (i2 >= 120) {
                    this.f1031a.f1029j = 0;
                    C0407b c0407b = this.f1031a;
                    context = this.f1031a.f1020a;
                    c0407b.m1226d(context);
                    C0407b c0407b2 = this.f1031a;
                    context2 = this.f1031a.f1020a;
                    c0407b2.m1225c(context2);
                    this.f1031a.m1219a(true);
                    break;
                }
                break;
            default:
                ActivityC0476a.m1406a("GBD", "gpsStatusListener default");
                break;
        }
    }
}
