package com.igexin.getuiext.view;

import android.graphics.Bitmap;
import android.os.AsyncTask;
import android.os.Message;

/* renamed from: com.igexin.getuiext.view.h */
/* loaded from: classes.dex */
final class AsyncTaskC0532h extends AsyncTask {

    /* renamed from: a */
    final /* synthetic */ String f1447a;

    /* renamed from: b */
    final /* synthetic */ int f1448b;

    AsyncTaskC0532h(String str, int i) {
        this.f1447a = str;
        this.f1448b = i;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    /* renamed from: a, reason: merged with bridge method [inline-methods] */
    public Void doInBackground(Void... voidArr) {
        Bitmap httpBitmap = GetuiExtDialogView.getHttpBitmap(this.f1447a);
        Message message = new Message();
        message.what = this.f1448b;
        message.obj = httpBitmap;
        GetuiExtDialogView.handler.sendMessage(message);
        return null;
    }
}
