package com.igexin.getuiext.view;

import android.view.View;
import com.igexin.getuiext.data.C0506b;
import com.igexin.getuiext.service.GetuiExtService;

/* renamed from: com.igexin.getuiext.view.c */
/* loaded from: classes.dex */
final class ViewOnClickListenerC0527c implements View.OnClickListener {

    /* renamed from: a */
    final /* synthetic */ C0506b f1443a;

    ViewOnClickListenerC0527c(C0506b c0506b) {
        this.f1443a = c0506b;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (this.f1443a != null) {
            GetuiExtService.uploadBIData(this.f1443a, 7, true);
        }
        GetuiExtDialogView.f1436c.finish();
    }
}
