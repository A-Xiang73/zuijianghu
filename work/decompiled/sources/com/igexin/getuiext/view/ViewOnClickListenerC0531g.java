package com.igexin.getuiext.view;

import android.view.View;
import com.igexin.getuiext.data.C0506b;
import com.igexin.getuiext.service.GetuiExtService;

/* renamed from: com.igexin.getuiext.view.g */
/* loaded from: classes.dex */
final class ViewOnClickListenerC0531g implements View.OnClickListener {

    /* renamed from: a */
    final /* synthetic */ C0506b f1446a;

    ViewOnClickListenerC0531g(C0506b c0506b) {
        this.f1446a = c0506b;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (this.f1446a != null) {
            GetuiExtService.uploadBIData(this.f1446a, 12, true);
        }
        GetuiExtDialogView.f1436c.finish();
    }
}
