package com.alipay.sdk.auth;

import android.content.Intent;
import android.net.Uri;
import android.webkit.DownloadListener;

/* renamed from: com.alipay.sdk.auth.a */
/* loaded from: classes.dex */
final class C0163a implements DownloadListener {

    /* renamed from: a */
    final /* synthetic */ AuthActivity f277a;

    C0163a(AuthActivity authActivity) {
        this.f277a = authActivity;
    }

    @Override // android.webkit.DownloadListener
    public final void onDownloadStart(String str, String str2, String str3, String str4, long j) {
        this.f277a.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(str)));
    }
}
