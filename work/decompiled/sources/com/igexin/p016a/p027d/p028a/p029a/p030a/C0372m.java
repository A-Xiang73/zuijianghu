package com.igexin.p016a.p027d.p028a.p029a.p030a;

import com.igexin.p016a.p018b.EnumC0295b;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0381i;
import com.igexin.p016a.p027d.p028a.p029a.p032c.C0384c;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.d.a.a.a.m */
/* loaded from: classes.dex */
public class C0372m implements InterfaceC0272a {
    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public C0297b mo734a(JSONObject jSONObject) {
        String string;
        try {
            if (jSONObject.has("do") && jSONObject.has("actionid") && jSONObject.has("date") && (string = jSONObject.getString("date")) != null && !string.equals("")) {
                C0381i c0381i = new C0381i();
                c0381i.m813b("uploadlog");
                c0381i.mo811a(jSONObject.getString("actionid"));
                c0381i.m815c(jSONObject.getString("do"));
                c0381i.m1130d(string);
                return c0381i;
            }
        } catch (JSONException e) {
        }
        return null;
    }

    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public EnumC0295b mo735a(C0300e c0300e, C0297b c0297b) {
        return EnumC0295b.success;
    }

    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: b */
    public boolean mo736b(C0300e c0300e, C0297b c0297b) {
        String m1129d = ((C0381i) c0297b).m1129d();
        C0384c.m1131a().m1139c(m1129d.substring(0, 4) + "-" + m1129d.substring(4, 6) + "-" + m1129d.substring(6, 8));
        if (c0297b.m814c().equals("")) {
            return true;
        }
        C0282f.m743a().m769a(c0300e.m858d(), c0300e.m851b(), c0297b.m814c());
        return true;
    }
}
