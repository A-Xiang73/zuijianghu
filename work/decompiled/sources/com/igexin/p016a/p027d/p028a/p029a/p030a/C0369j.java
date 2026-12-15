package com.igexin.p016a.p027d.p028a.p029a.p030a;

import com.alipay.sdk.packet.AbstractC0194d;
import com.alipay.security.mobile.module.deviceinfo.constant.C0249a;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.EnumC0295b;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p018b.p024e.C0339f;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0378f;
import com.igexin.p016a.p027d.p028a.p029a.p032c.C0384c;
import com.igexin.p016a.p052g.p053a.C0450c;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import org.json.JSONObject;

/* renamed from: com.igexin.a.d.a.a.a.j */
/* loaded from: classes.dex */
public class C0369j implements InterfaceC0272a {
    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public C0297b mo734a(JSONObject jSONObject) {
        try {
            if (jSONObject.has("do") && jSONObject.has("actionid") && jSONObject.has("appstartupid")) {
                C0378f c0378f = new C0378f();
                c0378f.m813b(jSONObject.getString(AbstractC0194d.f416p));
                c0378f.mo811a(jSONObject.getString("actionid"));
                c0378f.m815c(jSONObject.getString("do"));
                JSONObject jSONObject2 = jSONObject.getJSONObject("appstartupid");
                if (jSONObject2.has(C0249a.f563a)) {
                    c0378f.m1119d(jSONObject2.getString(C0249a.f563a));
                    return c0378f;
                }
            }
        } catch (Exception e) {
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
        boolean z;
        boolean z2;
        String m1118d = ((C0378f) c0297b).m1118d();
        if (m1118d.equals("99999")) {
            String m1136b = C0384c.m1131a().m1136b(c0300e.m858d());
            if (m1136b != null && !m1136b.equals("")) {
                C0472d.m1371c().m1445a((AbstractC0487d) new C0450c(new C0339f(C0343g.m1023a(), m1136b.getBytes(), 4, false)), false, true);
            }
        } else if (m1118d.equals("99998")) {
            String m1144h = C0384c.m1131a().m1144h();
            if (m1144h != null && !m1144h.equals("")) {
                C0472d.m1371c().m1445a((AbstractC0487d) new C0450c(new C0339f(C0343g.m1023a(), m1144h.getBytes(), 5, false)), false, true);
            }
        } else {
            if (!C0282f.m743a().m798q().contains(m1118d)) {
                z = false;
                z2 = false;
            } else if (C0282f.m743a().m786e(m1118d)) {
                z = true;
                z2 = true;
            } else {
                z = false;
                z2 = true;
            }
            C0282f.m743a().m759a(c0300e, c0297b.m814c(), z2 + "," + z);
        }
        if (!c0297b.m814c().equals("")) {
            C0282f.m743a().m769a(c0300e.m858d(), c0300e.m851b(), c0297b.m814c());
        }
        return true;
    }
}
