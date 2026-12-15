package com.alipay.sdk.app;

import android.content.DialogInterface;

/* renamed from: com.alipay.sdk.app.j */
/* loaded from: classes.dex */
final class DialogInterfaceOnClickListenerC0152j implements DialogInterface.OnClickListener {

    /* renamed from: a */
    final /* synthetic */ RunnableC0151i f216a;

    DialogInterfaceOnClickListenerC0152j(RunnableC0151i runnableC0151i) {
        this.f216a = runnableC0151i;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public final void onClick(DialogInterface dialogInterface, int i) {
        H5PayActivity.this.f191e = true;
        this.f216a.f214a.proceed();
        dialogInterface.dismiss();
    }
}
