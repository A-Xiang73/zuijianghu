package com.igexin.p016a.p018b.p019a;

import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.C0340f;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.p023d.C0321f;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.a.q */
/* loaded from: classes.dex */
public class C0293q extends AbstractC0278b {

    /* renamed from: a */
    private static final String f655a = C0266h.f589a;

    @Override // com.igexin.p016a.p018b.p019a.AbstractC0278b
    /* renamed from: a */
    public boolean mo740a(Object obj, JSONObject jSONObject) {
        try {
            if (!jSONObject.has("action") || !jSONObject.getString("action").equals("response_deviceid")) {
                return true;
            }
            C0343g.f810A = jSONObject.getString("deviceid");
            C0321f.m940a().m952b();
            if (C0343g.f810A == null) {
                return true;
            }
            C0340f.m977a().m994h().m790i();
            return true;
        } catch (JSONException e) {
            return true;
        }
    }
}
