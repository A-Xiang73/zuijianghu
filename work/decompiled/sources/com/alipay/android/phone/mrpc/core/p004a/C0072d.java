package com.alipay.android.phone.mrpc.core.p004a;

import com.alipay.android.phone.mrpc.core.C0083c;
import com.alipay.p001a.p002a.C0057e;
import java.lang.reflect.Type;
import org.json.JSONObject;

/* renamed from: com.alipay.android.phone.mrpc.core.a.d */
/* loaded from: classes.dex */
public final class C0072d extends AbstractC0069a {
    public C0072d(Type type, byte[] bArr) {
        super(type, bArr);
    }

    @Override // com.alipay.android.phone.mrpc.core.p004a.InterfaceC0071c
    /* renamed from: a */
    public final Object mo17a() {
        try {
            String str = new String(this.f19b);
            new StringBuilder("threadid = ").append(Thread.currentThread().getId()).append("; rpc response:  ").append(str);
            JSONObject jSONObject = new JSONObject(str);
            int i = jSONObject.getInt("resultStatus");
            if (i != 1000) {
                throw new C0083c(Integer.valueOf(i), jSONObject.optString("tips"));
            }
            return this.f18a == String.class ? jSONObject.optString("result") : C0057e.m7a(jSONObject.optString("result"), this.f18a);
        } catch (Exception e) {
            throw new C0083c((Integer) 10, new StringBuilder("response  =").append(new String(this.f19b)).append(":").append(e).toString() == null ? "" : e.getMessage());
        }
    }
}
