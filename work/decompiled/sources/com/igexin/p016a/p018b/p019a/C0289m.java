package com.igexin.p016a.p018b.p019a;

import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.p023d.C0318c;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.a.m */
/* loaded from: classes.dex */
public class C0289m extends AbstractC0278b {

    /* renamed from: a */
    private static final String f651a = C0266h.f589a;

    @Override // com.igexin.p016a.p018b.p019a.AbstractC0278b
    /* renamed from: a */
    public boolean mo740a(Object obj, JSONObject jSONObject) {
        try {
            if (!jSONObject.has("action") || !jSONObject.getString("action").equals("received")) {
                return true;
            }
            try {
                if (!C0318c.m934a().m938a(Long.parseLong(jSONObject.getString("id")))) {
                    return true;
                }
                C0282f.m743a().m788g();
                return true;
            } catch (NumberFormatException e) {
                return true;
            }
        } catch (JSONException e2) {
            return true;
        }
    }
}
