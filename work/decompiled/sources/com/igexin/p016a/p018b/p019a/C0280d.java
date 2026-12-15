package com.igexin.p016a.p018b.p019a;

import com.igexin.p016a.p017a.C0259a;
import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p017a.C0267i;
import com.igexin.p016a.p052g.p054b.C0457g;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.a.d */
/* loaded from: classes.dex */
public class C0280d extends AbstractC0278b {

    /* renamed from: a */
    private static final String f640a = C0266h.f589a;

    @Override // com.igexin.p016a.p018b.p019a.AbstractC0278b
    /* renamed from: a */
    public boolean mo740a(Object obj, JSONObject jSONObject) {
        try {
            if (!jSONObject.has("action") || !jSONObject.getString("action").equals("block_client") || !jSONObject.has("duration")) {
                return true;
            }
            long j = jSONObject.getLong("duration") * 1000;
            long currentTimeMillis = System.currentTimeMillis();
            if (j == 0) {
                return true;
            }
            C0267i.f596g = j + currentTimeMillis;
            C0259a.m716a().m725e();
            C0457g.m1345g().m1346h();
            return true;
        } catch (Exception e) {
            return true;
        }
    }
}
