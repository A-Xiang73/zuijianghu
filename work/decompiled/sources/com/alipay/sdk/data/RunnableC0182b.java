package com.alipay.sdk.data;

import android.content.Context;
import com.alipay.sdk.packet.C0192b;
import com.alipay.sdk.packet.impl.C0197b;
import com.alipay.sdk.sys.C0204b;
import com.alipay.sdk.util.C0214h;
import org.json.JSONObject;

/* renamed from: com.alipay.sdk.data.b */
/* loaded from: classes.dex */
final class RunnableC0182b implements Runnable {

    /* renamed from: a */
    final /* synthetic */ Context f370a;

    /* renamed from: b */
    final /* synthetic */ C0181a f371b;

    RunnableC0182b(C0181a c0181a, Context context) {
        this.f371b = c0181a;
        this.f370a = context;
    }

    @Override // java.lang.Runnable
    public final void run() {
        try {
            C0192b a = new C0197b().m394a(this.f370a);
            if (a != null) {
                this.f371b.m316a(a.f398b);
                C0181a c0181a = this.f371b;
                try {
                    JSONObject jSONObject = new JSONObject();
                    jSONObject.put(C0181a.f364f, c0181a.m314a());
                    jSONObject.put(C0181a.f366h, c0181a.f368i);
                    C0214h.m486a(C0204b.m426a().f447a, C0181a.f363e, jSONObject.toString());
                } catch (Exception e) {
                }
            }
        } catch (Throwable th) {
        }
    }
}
