package com.igexin.p016a.p027d.p028a.p029a.p038i;

import android.app.Activity;
import android.content.DialogInterface;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0374b;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0377e;

/* renamed from: com.igexin.a.d.a.a.i.b */
/* loaded from: classes.dex */
class DialogInterfaceOnClickListenerC0402b implements DialogInterface.OnClickListener {

    /* renamed from: a */
    final /* synthetic */ C0401a f1016a;

    DialogInterfaceOnClickListenerC0402b(C0401a c0401a) {
        this.f1016a = c0401a;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        String str;
        String str2;
        C0377e c0377e;
        Activity activity;
        C0282f m743a = C0282f.m743a();
        str = this.f1016a.f1013g;
        str2 = this.f1016a.f1014h;
        c0377e = this.f1016a.f1012f;
        m743a.m769a(str, str2, ((C0374b) c0377e.m1112f().get(0)).m1096b());
        this.f1016a.f1015i = false;
        activity = this.f1016a.f806b;
        activity.finish();
    }
}
