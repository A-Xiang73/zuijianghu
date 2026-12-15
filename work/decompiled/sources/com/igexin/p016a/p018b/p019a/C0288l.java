package com.igexin.p016a.p018b.p019a;

import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p047e.p050c.C0435n;
import java.util.Timer;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.a.l */
/* loaded from: classes.dex */
public class C0288l extends AbstractC0278b {

    /* renamed from: a */
    private static final String f650a = C0266h.f589a;

    @Override // com.igexin.p016a.p018b.p019a.AbstractC0278b
    /* renamed from: a */
    public boolean mo740a(Object obj, JSONObject jSONObject) {
        try {
            C0435n c0435n = (C0435n) obj;
            if (!jSONObject.has("action") || !jSONObject.getString("action").equals("pushmessage")) {
                return true;
            }
            byte[] bArr = null;
            if (c0435n.f1114f != null && (c0435n.f1114f instanceof byte[])) {
                bArr = (byte[]) c0435n.f1114f;
            }
            String string = jSONObject.getString("taskid");
            if (C0343g.f835Z.containsKey(string)) {
                ((Timer) C0343g.f835Z.get(string)).cancel();
                C0343g.f835Z.remove(string);
            }
            C0282f.m743a().m771a(jSONObject, bArr);
            return true;
        } catch (JSONException e) {
            e.printStackTrace();
            return true;
        }
    }
}
