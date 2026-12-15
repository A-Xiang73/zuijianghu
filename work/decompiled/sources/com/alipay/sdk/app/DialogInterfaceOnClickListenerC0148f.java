package com.alipay.sdk.app;

import android.content.DialogInterface;

/* renamed from: com.alipay.sdk.app.f */
/* loaded from: classes.dex */
final class DialogInterfaceOnClickListenerC0148f implements DialogInterface.OnClickListener {

    /* renamed from: a */
    final /* synthetic */ RunnableC0146d f211a;

    DialogInterfaceOnClickListenerC0148f(RunnableC0146d runnableC0146d) {
        this.f211a = runnableC0146d;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public final void onClick(DialogInterface dialogInterface, int i) {
        this.f211a.f208a.cancel();
        H5AuthActivity.this.f183d = false;
        C0156n.f220a = C0156n.m229a();
        H5AuthActivity.this.finish();
    }
}
