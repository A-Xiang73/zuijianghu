package com.igexin.getuiext.view;

import android.view.View;
import com.igexin.getuiext.data.C0506b;
import com.igexin.getuiext.service.GetuiExtService;

/* renamed from: com.igexin.getuiext.view.i */
/* loaded from: classes.dex */
final class ViewOnClickListenerC0533i implements View.OnClickListener {
    ViewOnClickListenerC0533i() {
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        for (C0534j c0534j : GetuiExtDialogView.f1438e) {
            if (c0534j.f1451c == view) {
                C0506b c0506b = (C0506b) GetuiExtService.appInfoMap.get(c0534j.f1450b.m1570k());
                if (c0534j.f1449a == 0) {
                    c0534j.f1452d.setVisibility(8);
                    c0534j.f1454f.setVisibility(0);
                    c0534j.f1453e.setVisibility(0);
                    c0534j.f1449a = 1;
                    GetuiExtDialogView.startDownloadService(c0534j.f1450b, false);
                    c0534j.f1453e.setText("正在下载");
                    if (c0506b != null) {
                        GetuiExtService.uploadBIData(c0506b, 2, false);
                        return;
                    }
                    return;
                }
                if (c0534j.f1449a == 1) {
                    c0534j.f1449a = 2;
                    GetuiExtDialogView.pauseDownloadService(c0534j.f1455g, c0506b, false);
                    c0534j.f1453e.setText("暂停");
                    return;
                } else if (c0534j.f1449a == 2) {
                    c0534j.f1449a = 1;
                    GetuiExtDialogView.continueDownloadService(c0534j.f1455g, c0506b, false);
                    c0534j.f1453e.setText("正在下载");
                    return;
                } else if (c0534j.f1449a == 3) {
                    GetuiExtDialogView.m1653b(GetuiExtDialogView.context, c0534j.f1455g, c0534j.f1456h, c0506b, false);
                    return;
                } else {
                    GetuiExtDialogView.startOpenApp(c0534j.f1450b.m1570k());
                    return;
                }
            }
        }
    }
}
