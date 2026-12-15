package com.igexin.getuiext.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.igexin.getuiext.data.C0506b;
import com.igexin.getuiext.view.GetuiExtDialogView;

/* renamed from: com.igexin.getuiext.service.h */
/* loaded from: classes.dex */
class C0516h extends BroadcastReceiver {

    /* renamed from: a */
    final /* synthetic */ GetuiExtService f1426a;

    C0516h(GetuiExtService getuiExtService) {
        this.f1426a = getuiExtService;
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction().equals("android.intent.action.PACKAGE_ADDED")) {
            String substring = intent.getDataString().substring(8);
            C0506b c0506b = (C0506b) GetuiExtService.appInfoMap.get(substring);
            if (substring != null) {
                GetuiExtDialogView.changeInstallStatus(substring);
            }
            if (c0506b != null) {
                if (c0506b.m1572l() == null) {
                    GetuiExtService.uploadBIData(c0506b, 4, false);
                } else {
                    GetuiExtService.uploadBIData(c0506b, 5, true);
                }
                GetuiExtService.appInfoMap.remove(substring);
            }
        }
    }
}
