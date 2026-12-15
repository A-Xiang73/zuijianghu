package com.igexin.p016a.p018b.p019a;

import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p047e.p050c.C0435n;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.a.h */
/* loaded from: classes.dex */
public class C0284h extends AbstractC0271a {

    /* renamed from: a */
    private static final String f646a = C0266h.f589a;

    /* renamed from: b */
    private static Map f647b;

    public C0284h() {
        f647b = new HashMap();
        f647b.put("redirect_server", new C0290n());
        f647b.put("response_deviceid", new C0293q());
        f647b.put("pushmessage", new C0288l());
        f647b.put("response_ca_list", new C0292p());
        f647b.put("bindappid_result", new C0279c());
        f647b.put("received", new C0289m());
        f647b.put("sendmessage_feedback", new C0294r());
        f647b.put("block_client", new C0280d());
    }

    @Override // com.igexin.p016a.p018b.p019a.AbstractC0271a
    /* renamed from: a */
    public boolean mo732a(AbstractC0487d abstractC0487d) {
        return false;
    }

    @Override // com.igexin.p016a.p018b.p019a.AbstractC0271a
    /* renamed from: a */
    public boolean mo733a(Object obj) {
        if (obj instanceof C0435n) {
            C0435n c0435n = (C0435n) obj;
            if (c0435n.m1270b() && c0435n.f1113e != null) {
                try {
                    JSONObject jSONObject = new JSONObject((String) c0435n.f1113e);
                    if (jSONObject.has("id")) {
                        C0282f.m743a().m760a(jSONObject.getString("id"));
                    }
                    if (jSONObject != null && jSONObject.has("action")) {
                        AbstractC0278b abstractC0278b = (AbstractC0278b) f647b.get(jSONObject.getString("action"));
                        if (abstractC0278b != null) {
                            return abstractC0278b.mo740a(obj, jSONObject);
                        }
                    }
                } catch (Exception e) {
                }
            }
        }
        return false;
    }
}
