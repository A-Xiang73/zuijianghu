package com.alipay.sdk.authjs;

import android.widget.Toast;
import com.alipay.sdk.authjs.C0172a;
import java.util.Timer;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.alipay.sdk.authjs.e */
/* loaded from: classes.dex */
final class RunnableC0176e implements Runnable {

    /* renamed from: a */
    final /* synthetic */ C0172a f316a;

    /* renamed from: b */
    final /* synthetic */ C0175d f317b;

    RunnableC0176e(C0175d c0175d, C0172a c0172a) {
        this.f317b = c0175d;
        this.f316a = c0172a;
    }

    @Override // java.lang.Runnable
    public final void run() {
        C0175d c0175d = this.f317b;
        C0172a c0172a = this.f316a;
        if (c0172a != null && "toast".equals(c0172a.f303k)) {
            JSONObject jSONObject = c0172a.f305m;
            String optString = jSONObject.optString("content");
            int i = jSONObject.optInt("duration") < 2500 ? 0 : 1;
            Toast.makeText(c0175d.f315b, optString, i).show();
            new Timer().schedule(new C0177f(c0175d, c0172a), i);
        }
        C0172a.a aVar = C0172a.a.NONE_ERROR;
        if (aVar != C0172a.a.NONE_ERROR) {
            try {
                this.f317b.m307a(this.f316a.f301i, aVar);
            } catch (JSONException e) {
            }
        }
    }
}
