package com.igexin.download;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import java.util.List;

/* renamed from: com.igexin.download.j */
/* loaded from: classes.dex */
class HandlerC0503j extends Handler {

    /* renamed from: a */
    final /* synthetic */ SdkDownLoader f1365a;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    HandlerC0503j(SdkDownLoader sdkDownLoader, Looper looper) {
        super(looper);
        this.f1365a = sdkDownLoader;
    }

    @Override // android.os.Handler
    public void handleMessage(Message message) {
        Object obj;
        List list;
        switch (message.what) {
            case 2:
                obj = this.f1365a.f1346h;
                synchronized (obj) {
                    list = this.f1365a.f1345g;
                    if (list.size() > 0 && this.f1365a.updateData.size() > 0) {
                        for (DownloadInfo downloadInfo : this.f1365a.updateData.values()) {
                            IDownloadCallback m1513a = this.f1365a.m1513a(downloadInfo.mData8);
                            if (m1513a != null) {
                                m1513a.update(downloadInfo);
                            }
                        }
                    }
                }
                return;
            default:
                return;
        }
    }
}
