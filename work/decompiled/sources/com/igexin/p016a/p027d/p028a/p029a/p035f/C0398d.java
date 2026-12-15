package com.igexin.p016a.p027d.p028a.p029a.p035f;

import com.alipay.sdk.sys.C0203a;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p052g.p053a.AbstractC0449b;
import com.igexin.p056b.p057a.p059b.C0475g;
import com.igexin.p056b.p065b.C0493a;
import org.json.JSONObject;

/* renamed from: com.igexin.a.d.a.a.f.d */
/* loaded from: classes.dex */
public class C0398d extends AbstractC0449b {
    public C0398d(String str, byte[] bArr) {
        super(str);
        m1189c(bArr);
    }

    /* renamed from: c */
    private void m1189c(byte[] bArr) {
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put("action", "upload_log");
            jSONObject.put("cid", C0343g.f860t);
            jSONObject.put("logData", new String(C0475g.m1404e(bArr, 0), C0203a.f443l));
            m1329b(C0493a.m1465b(jSONObject.toString().getBytes()));
        } catch (Exception e) {
        }
    }

    @Override // com.igexin.p016a.p052g.p053a.AbstractC0449b
    /* renamed from: a */
    public void mo974a(byte[] bArr) {
        super.mo974a(bArr);
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public int mo968a_() {
        return 0;
    }
}
