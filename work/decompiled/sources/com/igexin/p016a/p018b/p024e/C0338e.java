package com.igexin.p016a.p018b.p024e;

import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p052g.p053a.AbstractC0449b;
import com.igexin.p056b.p065b.C0493a;
import com.igexin.sdk.PushConfig;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.e.e */
/* loaded from: classes.dex */
public class C0338e extends AbstractC0449b {
    public C0338e(String str) {
        super(str);
        m975b();
    }

    @Override // com.igexin.p016a.p052g.p053a.AbstractC0449b
    /* renamed from: a */
    public void mo974a(byte[] bArr) {
        C0282f.m743a().m766a(bArr);
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public int mo968a_() {
        return 0;
    }

    /* renamed from: b */
    public void m975b() {
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put("action", "sdkconfig");
            jSONObject.put("cid", C0343g.f860t);
            jSONObject.put("appid", C0343g.f843c);
            jSONObject.put("sdk_version", PushConfig.sdk_conf_version);
            m1329b(C0493a.m1465b(jSONObject.toString().getBytes()));
        } catch (Exception e) {
        }
    }
}
