package com.igexin.p016a.p018b.p019a;

import com.alipay.sdk.packet.AbstractC0194d;
import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.p023d.C0318c;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.a.c */
/* loaded from: classes.dex */
public class C0279c extends AbstractC0278b {

    /* renamed from: a */
    private static final String f639a = C0266h.f589a;

    @Override // com.igexin.p016a.p018b.p019a.AbstractC0278b
    /* renamed from: a */
    public boolean mo740a(Object obj, JSONObject jSONObject) {
        try {
            if (!jSONObject.has("action") || !jSONObject.getString("action").equals("bindappid_result")) {
                return true;
            }
            String string = jSONObject.getString(AbstractC0194d.f416p);
            if (string == null || !"bind".equals(string)) {
                if (string == null || "unbind".equals(string)) {
                }
                return true;
            }
            String string2 = jSONObject.getString("result");
            String string3 = jSONObject.getString("appid");
            String string4 = jSONObject.getString("id");
            ActivityC0476a.m1405a("bindappRsp|" + string3 + "|success");
            try {
                if (C0318c.m934a().m938a(Long.parseLong(string4))) {
                }
            } catch (NumberFormatException e) {
            }
            if (string2 != null && string2.equals("ok")) {
                return true;
            }
            ActivityC0476a.m1405a("bindappRsp|" + string3 + "|failed");
            return true;
        } catch (JSONException e2) {
            return true;
        }
    }
}
