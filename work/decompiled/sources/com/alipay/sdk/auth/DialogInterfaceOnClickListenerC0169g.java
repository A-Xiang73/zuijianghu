package com.alipay.sdk.auth;

import android.content.DialogInterface;

/* renamed from: com.alipay.sdk.auth.g */
/* loaded from: classes.dex */
final class DialogInterfaceOnClickListenerC0169g implements DialogInterface.OnClickListener {

    /* renamed from: a */
    final /* synthetic */ RunnableC0167e f285a;

    DialogInterfaceOnClickListenerC0169g(RunnableC0167e runnableC0167e) {
        this.f285a = runnableC0167e;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public final void onClick(DialogInterface dialogInterface, int i) {
        String str;
        this.f285a.f282a.cancel();
        AuthActivity.this.f272g = false;
        StringBuilder sb = new StringBuilder();
        str = AuthActivity.this.f269d;
        C0170h.m279a(AuthActivity.this, sb.append(str).append("?resultCode=150").toString());
        AuthActivity.this.finish();
    }
}
