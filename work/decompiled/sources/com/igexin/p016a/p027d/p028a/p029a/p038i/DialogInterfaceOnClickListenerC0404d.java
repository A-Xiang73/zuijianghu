package com.igexin.p016a.p027d.p028a.p029a.p038i;

import android.app.Activity;
import android.content.DialogInterface;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0374b;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0377e;

/* renamed from: com.igexin.a.d.a.a.i.d */
/* loaded from: classes.dex */
class DialogInterfaceOnClickListenerC0404d implements DialogInterface.OnClickListener {

    /* renamed from: a */
    final /* synthetic */ C0401a f1018a;

    DialogInterfaceOnClickListenerC0404d(C0401a c0401a) {
        this.f1018a = c0401a;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        String str;
        String str2;
        C0377e c0377e;
        Activity activity;
        C0282f m743a = C0282f.m743a();
        str = this.f1018a.f1013g;
        str2 = this.f1018a.f1014h;
        c0377e = this.f1018a.f1012f;
        m743a.m769a(str, str2, ((C0374b) c0377e.m1112f().get(2)).m1096b());
        this.f1018a.f1015i = false;
        activity = this.f1018a.f806b;
        activity.finish();
    }
}
