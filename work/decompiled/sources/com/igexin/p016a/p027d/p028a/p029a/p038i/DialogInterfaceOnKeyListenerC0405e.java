package com.igexin.p016a.p027d.p028a.p029a.p038i;

import android.app.Activity;
import android.content.DialogInterface;
import android.view.KeyEvent;

/* renamed from: com.igexin.a.d.a.a.i.e */
/* loaded from: classes.dex */
class DialogInterfaceOnKeyListenerC0405e implements DialogInterface.OnKeyListener {

    /* renamed from: a */
    final /* synthetic */ C0401a f1019a;

    DialogInterfaceOnKeyListenerC0405e(C0401a c0401a) {
        this.f1019a = c0401a;
    }

    @Override // android.content.DialogInterface.OnKeyListener
    public boolean onKey(DialogInterface dialogInterface, int i, KeyEvent keyEvent) {
        Activity activity;
        switch (i) {
            case 4:
                dialogInterface.dismiss();
                activity = this.f1019a.f806b;
                activity.finish();
                break;
        }
        return true;
    }
}
