package com.igexin.getuiext.util;

import android.graphics.Bitmap;
import android.os.AsyncTask;
import com.igexin.getuiext.service.GetuiExtService;

/* renamed from: com.igexin.getuiext.util.c */
/* loaded from: classes.dex */
final class AsyncTaskC0519c extends AsyncTask {
    AsyncTaskC0519c() {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    /* renamed from: a, reason: merged with bridge method [inline-methods] */
    public Void doInBackground(String... strArr) {
        Bitmap m1624a = C0518b.m1624a(strArr[0]);
        if (m1624a == null) {
            return null;
        }
        GetuiExtService.logoMaps.put(strArr[1], m1624a);
        return null;
    }
}
