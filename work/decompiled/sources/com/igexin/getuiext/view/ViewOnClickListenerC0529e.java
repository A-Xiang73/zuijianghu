package com.igexin.getuiext.view;

import android.view.View;
import com.igexin.getuiext.data.C0506b;
import com.igexin.getuiext.service.GetuiExtService;
import com.igexin.getuiext.util.C0518b;

/* renamed from: com.igexin.getuiext.view.e */
/* loaded from: classes.dex */
final class ViewOnClickListenerC0529e implements View.OnClickListener {

    /* renamed from: a */
    final /* synthetic */ C0506b f1445a;

    ViewOnClickListenerC0529e(C0506b c0506b) {
        this.f1445a = c0506b;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (GetuiExtDialogView.downloadId == -1 && !C0518b.m1627a(GetuiExtDialogView.context)) {
            GetuiExtDialogView.startDownloadService((C0506b) GetuiExtService.appInfoMap.get(GetuiExtDialogView.f1435b), true);
        }
        if (this.f1445a != null) {
            GetuiExtService.uploadBIData(this.f1445a, 11, true);
        }
        GetuiExtDialogView.f1436c.finish();
    }
}
