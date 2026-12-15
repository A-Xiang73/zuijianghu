package com.igexin.p016a.p018b.p019a;

import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.a.r */
/* loaded from: classes.dex */
public class C0294r extends AbstractC0278b {
    @Override // com.igexin.p016a.p018b.p019a.AbstractC0278b
    /* renamed from: a */
    public boolean mo740a(Object obj, JSONObject jSONObject) {
        try {
            if (!jSONObject.has("action") || !jSONObject.getString("action").equals("sendmessage_feedback")) {
                return true;
            }
            C0282f.m743a().m763a(jSONObject.getString("appid"), jSONObject.getString("taskid"), jSONObject.getString("actionid"), jSONObject.getString("result"), jSONObject.getLong("timestamp"));
            return true;
        } catch (JSONException e) {
            return true;
        }
    }
}
