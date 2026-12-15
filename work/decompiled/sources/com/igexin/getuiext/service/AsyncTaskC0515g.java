package com.igexin.getuiext.service;

import android.os.AsyncTask;
import com.igexin.getuiext.data.Consts;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.getuiext.service.g */
/* loaded from: classes.dex */
class AsyncTaskC0515g extends AsyncTask {

    /* renamed from: a */
    final /* synthetic */ String f1421a;

    /* renamed from: b */
    final /* synthetic */ String f1422b;

    /* renamed from: c */
    final /* synthetic */ String f1423c;

    /* renamed from: d */
    final /* synthetic */ boolean f1424d;

    /* renamed from: e */
    final /* synthetic */ HandlerC0514f f1425e;

    AsyncTaskC0515g(HandlerC0514f handlerC0514f, String str, String str2, String str3, boolean z) {
        this.f1425e = handlerC0514f;
        this.f1421a = str;
        this.f1422b = str2;
        this.f1423c = str3;
        this.f1424d = z;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    /* renamed from: a, reason: merged with bridge method [inline-methods] */
    public Void doInBackground(JSONObject... jSONObjectArr) {
        JSONObject jSONObject = jSONObjectArr[0];
        try {
            String string = jSONObject.getString("packageName");
            String string2 = jSONObject.getString("versionCode");
            String string3 = jSONObject.getString("checksum");
            JSONObject jSONObject2 = new JSONObject();
            jSONObject2.put("action", "queryUpdate");
            jSONObject2.put("cid", Consts.CID);
            jSONObject2.put("app_id", Consts.APPID);
            jSONObject2.put("selfpkg", GetuiExtService.context.getPackageName());
            jSONObject2.put("pkgname", string);
            jSONObject2.put("versionCode", string2);
            jSONObject2.put("checksum", string3);
            jSONObject2.put("sendId", this.f1421a);
            jSONObject2.put("context", this.f1422b);
            String sendData = GetuiExtService.sendData(Consts.DELIVER_URL, jSONObject2.toString(), GetuiExtService.DEFAULT_RETRY_TIMES);
            if (sendData == null) {
                return null;
            }
            GetuiExtService.m1598a(sendData, string, this.f1423c, this.f1421a, this.f1424d);
            return null;
        } catch (JSONException e) {
            return null;
        }
    }
}
