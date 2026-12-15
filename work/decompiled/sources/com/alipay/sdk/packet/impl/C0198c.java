package com.alipay.sdk.packet.impl;

import android.text.TextUtils;
import com.alipay.sdk.cons.C0178a;
import com.alipay.sdk.cons.C0179b;
import com.alipay.sdk.packet.AbstractC0194d;
import com.alipay.sdk.sys.C0204b;
import com.alipay.sdk.tid.C0206b;
import com.alipay.sdk.util.C0207a;
import com.alipay.sdk.util.C0208b;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.alipay.sdk.packet.impl.c */
/* loaded from: classes.dex */
public final class C0198c extends AbstractC0194d {
    @Override // com.alipay.sdk.packet.AbstractC0194d
    /* renamed from: a */
    protected final JSONObject mo399a() throws JSONException {
        return AbstractC0194d.m389a(AbstractC0194d.f414n, "findAccount");
    }

    @Override // com.alipay.sdk.packet.AbstractC0194d
    /* renamed from: a */
    protected final String mo397a(String str, JSONObject jSONObject) {
        C0204b m426a = C0204b.m426a();
        JSONObject m464a = C0208b.m464a(new JSONObject(), jSONObject);
        C0206b m445a = C0206b.m445a();
        try {
            if (!TextUtils.isEmpty(m445a.f452a)) {
                m464a.put(C0179b.f337c, m445a.f452a);
            }
            m464a.put(C0179b.f341g, m426a.m432c());
            m464a.put(C0179b.f342h, C0178a.f322c);
            m464a.put(C0179b.f344j, m445a.f453b);
            m464a.put("imei", C0207a.m454a(m426a.f447a).m462b());
            m464a.put("imsi", C0207a.m454a(m426a.f447a).m461a());
        } catch (JSONException e) {
        }
        return m464a.toString();
    }
}
