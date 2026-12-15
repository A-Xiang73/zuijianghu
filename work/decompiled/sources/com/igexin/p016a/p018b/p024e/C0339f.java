package com.igexin.p016a.p018b.p024e;

import android.content.ContentValues;
import com.alipay.sdk.packet.AbstractC0194d;
import com.alipay.sdk.sys.C0203a;
import com.igexin.getuiext.data.Consts;
import com.igexin.p016a.p018b.C0340f;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.p023d.C0321f;
import com.igexin.p016a.p052g.p053a.AbstractC0449b;
import com.igexin.p056b.p057a.p059b.C0475g;
import com.igexin.p056b.p065b.C0493a;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.e.f */
/* loaded from: classes.dex */
public class C0339f extends AbstractC0449b {

    /* renamed from: a */
    private boolean f792a;

    public C0339f(String str, byte[] bArr, int i, boolean z) {
        super(str);
        this.f792a = false;
        this.f792a = z;
        m976a(bArr, i);
    }

    /* renamed from: a */
    private void m976a(byte[] bArr, int i) {
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put("action", "upload_BI");
            jSONObject.put("BIType", String.valueOf(i));
            jSONObject.put("cid", C0343g.f860t);
            jSONObject.put("BIData", new String(C0475g.m1404e(bArr, 0), C0203a.f443l));
            m1329b(C0493a.m1465b(jSONObject.toString().getBytes()));
        } catch (Exception e) {
        }
    }

    @Override // com.igexin.p016a.p052g.p053a.AbstractC0449b
    /* renamed from: a */
    public void mo974a(byte[] bArr) {
        JSONObject jSONObject = new JSONObject(new String(bArr));
        if (this.f792a && jSONObject.has("result") && jSONObject.getString("result").equals("ok")) {
            ContentValues contentValues = new ContentValues();
            contentValues.put(AbstractC0194d.f416p, "0");
            C0340f.m977a().m996j().m1053a("bi", contentValues, new String[]{AbstractC0194d.f416p}, new String[]{Consts.BITYPE_UPDATE});
            C0321f.m940a().m955c(System.currentTimeMillis());
        }
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public int mo968a_() {
        return 0;
    }
}
