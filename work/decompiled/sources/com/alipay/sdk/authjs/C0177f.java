package com.alipay.sdk.authjs;

import java.util.TimerTask;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.alipay.sdk.authjs.f */
/* loaded from: classes.dex */
final class C0177f extends TimerTask {

    /* renamed from: a */
    final /* synthetic */ C0172a f318a;

    /* renamed from: b */
    final /* synthetic */ C0175d f319b;

    C0177f(C0175d c0175d, C0172a c0172a) {
        this.f319b = c0175d;
        this.f318a = c0172a;
    }

    @Override // java.util.TimerTask, java.lang.Runnable
    public final void run() {
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put("toastCallBack", "true");
        } catch (JSONException e) {
        }
        C0172a c0172a = new C0172a(C0172a.f295c);
        c0172a.f301i = this.f318a.f301i;
        c0172a.f305m = jSONObject;
        this.f319b.f314a.mo275a(c0172a);
    }
}
