package com.alipay.sdk.app;

import android.content.DialogInterface;

/* renamed from: com.alipay.sdk.app.e */
/* loaded from: classes.dex */
final class DialogInterfaceOnClickListenerC0147e implements DialogInterface.OnClickListener {

    /* renamed from: a */
    final /* synthetic */ RunnableC0146d f210a;

    DialogInterfaceOnClickListenerC0147e(RunnableC0146d runnableC0146d) {
        this.f210a = runnableC0146d;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public final void onClick(DialogInterface dialogInterface, int i) {
        H5AuthActivity.this.f183d = true;
        this.f210a.f208a.proceed();
        dialogInterface.dismiss();
    }
}
