package com.igexin.p016a.p018b.p019a;

import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.p022c.C0310e;
import com.igexin.p016a.p018b.p022c.C0313h;
import com.igexin.p016a.p018b.p023d.C0321f;
import java.util.HashMap;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.a.p */
/* loaded from: classes.dex */
public class C0292p extends AbstractC0278b {

    /* renamed from: a */
    private static final String f654a = C0266h.f589a;

    @Override // com.igexin.p016a.p018b.p019a.AbstractC0278b
    /* renamed from: a */
    public boolean mo740a(Object obj, JSONObject jSONObject) {
        try {
            if (!jSONObject.has("action") || !jSONObject.getString("action").equals("response_ca_list")) {
                return true;
            }
            JSONArray jSONArray = jSONObject.getJSONArray("ca_list");
            HashMap hashMap = new HashMap();
            for (int i = 0; i < jSONArray.length(); i++) {
                JSONObject jSONObject2 = jSONArray.getJSONObject(i);
                C0313h c0313h = new C0313h();
                c0313h.m923a(jSONObject2.getString("pkgname"));
                c0313h.m928c(jSONObject2.getString("signature"));
                c0313h.m924a(C0310e.m908a().m920c(jSONObject2.getString("permissions")));
                hashMap.put(c0313h.m921a(), c0313h);
            }
            C0321f.m940a().m957e(System.currentTimeMillis());
            if (hashMap.size() <= 0) {
                return true;
            }
            C0310e.m908a().m917a(hashMap);
            return true;
        } catch (JSONException e) {
            return true;
        }
    }
}
