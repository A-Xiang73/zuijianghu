package com.alipay.sdk.app;

import android.content.DialogInterface;

/* renamed from: com.alipay.sdk.app.k */
/* loaded from: classes.dex */
final class DialogInterfaceOnClickListenerC0153k implements DialogInterface.OnClickListener {

    /* renamed from: a */
    final /* synthetic */ RunnableC0151i f217a;

    DialogInterfaceOnClickListenerC0153k(RunnableC0151i runnableC0151i) {
        this.f217a = runnableC0151i;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public final void onClick(DialogInterface dialogInterface, int i) {
        this.f217a.f214a.cancel();
        H5PayActivity.this.f191e = false;
        C0156n.f220a = C0156n.m229a();
        H5PayActivity.this.finish();
    }
}
