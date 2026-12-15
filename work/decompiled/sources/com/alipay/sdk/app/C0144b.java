package com.alipay.sdk.app;

import android.content.Intent;
import android.net.Uri;
import android.webkit.DownloadListener;

/* renamed from: com.alipay.sdk.app.b */
/* loaded from: classes.dex */
final class C0144b implements DownloadListener {

    /* renamed from: a */
    final /* synthetic */ H5AuthActivity f206a;

    C0144b(H5AuthActivity h5AuthActivity) {
        this.f206a = h5AuthActivity;
    }

    @Override // android.webkit.DownloadListener
    public final void onDownloadStart(String str, String str2, String str3, String str4, long j) {
        this.f206a.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(str)));
    }
}
