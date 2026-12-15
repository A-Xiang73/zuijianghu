package com.igexin.download;

import android.database.ContentObserver;
import android.os.Handler;

/* renamed from: com.igexin.download.d */
/* loaded from: classes.dex */
class C0497d extends ContentObserver {

    /* renamed from: a */
    final /* synthetic */ DownloadService f1353a;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public C0497d(DownloadService downloadService) {
        super(new Handler());
        this.f1353a = downloadService;
    }

    @Override // android.database.ContentObserver
    public void onChange(boolean z) {
        this.f1353a.m1482a();
    }
}
