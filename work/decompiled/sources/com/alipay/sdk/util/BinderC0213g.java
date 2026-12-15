package com.alipay.sdk.util;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.RemoteException;
import com.alipay.android.app.IRemoteServiceCallback;

/* renamed from: com.alipay.sdk.util.g */
/* loaded from: classes.dex */
final class BinderC0213g extends IRemoteServiceCallback.Stub {

    /* renamed from: a */
    final /* synthetic */ C0211e f488a;

    BinderC0213g(C0211e c0211e) {
        this.f488a = c0211e;
    }

    @Override // com.alipay.android.app.IRemoteServiceCallback
    public final boolean isHideLoadingScreen() throws RemoteException {
        return false;
    }

    @Override // com.alipay.android.app.IRemoteServiceCallback
    public final void payEnd(boolean z, String str) throws RemoteException {
    }

    @Override // com.alipay.android.app.IRemoteServiceCallback
    public final void startActivity(String str, String str2, int i, Bundle bundle) throws RemoteException {
        Activity activity;
        Activity activity2;
        Intent intent = new Intent("android.intent.action.MAIN", (Uri) null);
        Bundle bundle2 = bundle == null ? new Bundle() : bundle;
        try {
            bundle2.putInt("CallingPid", i);
            intent.putExtras(bundle2);
        } catch (Exception e) {
        }
        intent.setClassName(str, str2);
        activity = this.f488a.f480b;
        if (activity != null) {
            activity2 = this.f488a.f480b;
            activity2.startActivity(intent);
        }
    }
}
