package com.alipay.sdk.auth;

import android.content.DialogInterface;

/* renamed from: com.alipay.sdk.auth.f */
/* loaded from: classes.dex */
final class DialogInterfaceOnClickListenerC0168f implements DialogInterface.OnClickListener {

    /* renamed from: a */
    final /* synthetic */ RunnableC0167e f284a;

    DialogInterfaceOnClickListenerC0168f(RunnableC0167e runnableC0167e) {
        this.f284a = runnableC0167e;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public final void onClick(DialogInterface dialogInterface, int i) {
        AuthActivity.this.f272g = true;
        this.f284a.f282a.proceed();
        dialogInterface.dismiss();
    }
}
