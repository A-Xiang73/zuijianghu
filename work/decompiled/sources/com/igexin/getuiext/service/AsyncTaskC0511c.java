package com.igexin.getuiext.service;

import android.os.AsyncTask;
import com.igexin.getuiext.data.C0506b;

/* renamed from: com.igexin.getuiext.service.c */
/* loaded from: classes.dex */
final class AsyncTaskC0511c extends AsyncTask {

    /* renamed from: a */
    final /* synthetic */ C0506b f1419a;

    AsyncTaskC0511c(C0506b c0506b) {
        this.f1419a = c0506b;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    /* renamed from: a, reason: merged with bridge method [inline-methods] */
    public String doInBackground(Void... voidArr) {
        String sendData;
        String m1576o = this.f1419a.m1576o();
        if (m1576o == null || !m1576o.startsWith("http") || (sendData = GetuiExtService.sendData(m1576o, GetuiExtService.DEFAULT_RETRY_TIMES)) == null || sendData.contains("data_error")) {
            return null;
        }
        return sendData;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    /* renamed from: a, reason: merged with bridge method [inline-methods] */
    public void onPostExecute(String str) {
        super.onPostExecute(str);
        if (str != null) {
            GetuiExtService.uploadBIData(this.f1419a, 13, true);
        }
    }
}
