package com.igexin.getuiext.view;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.view.View;
import com.igexin.getuiext.data.C0506b;
import com.igexin.getuiext.service.GetuiExtService;

/* renamed from: com.igexin.getuiext.view.d */
/* loaded from: classes.dex */
final class ViewOnClickListenerC0528d implements View.OnClickListener {

    /* renamed from: a */
    final /* synthetic */ C0506b f1444a;

    ViewOnClickListenerC0528d(C0506b c0506b) {
        this.f1444a = c0506b;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Intent intent = new Intent();
        int i = Build.VERSION.SDK_INT;
        if (i >= 9) {
            intent.setAction("android.settings.APPLICATION_DETAILS_SETTINGS");
            intent.setData(Uri.fromParts("package", GetuiExtDialogView.f1435b, null));
        } else {
            String str = i == 8 ? "pkg" : "com.android.settings.ApplicationPkgName";
            intent.setAction("android.intent.action.VIEW");
            intent.setClassName("com.android.settings", "com.android.settings.InstalledAppDetails");
            intent.putExtra(str, GetuiExtDialogView.f1435b);
        }
        GetuiExtDialogView.context.startActivity(intent);
        if (this.f1444a != null) {
            GetuiExtService.uploadBIData(this.f1444a, 10, true);
        }
    }
}
