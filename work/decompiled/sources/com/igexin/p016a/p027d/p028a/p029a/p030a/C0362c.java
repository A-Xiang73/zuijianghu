package com.igexin.p016a.p027d.p028a.p029a.p030a;

import com.alipay.sdk.packet.AbstractC0194d;
import com.igexin.p016a.p017a.C0267i;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.EnumC0295b;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.d.a.a.a.c */
/* loaded from: classes.dex */
public class C0362c implements InterfaceC0272a {
    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public C0297b mo734a(JSONObject jSONObject) {
        try {
            if (jSONObject.has("do") && jSONObject.has("actionid")) {
                C0297b c0297b = new C0297b();
                c0297b.m813b(jSONObject.getString(AbstractC0194d.f416p));
                c0297b.mo811a(jSONObject.getString("actionid"));
                c0297b.m815c(jSONObject.getString("do"));
                return c0297b;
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
        String m812b = c0297b.m812b();
        if (m812b.equals("reportbindapp")) {
            C0282f.m743a().m777b(C0343g.f843c);
        } else if (m812b.equals("reportaddphoneinfo")) {
            C0282f.m743a().m790i();
        } else if (m812b.equals("reportapplist")) {
            if (C0267i.f601l) {
                C0282f.m743a().m797p();
            }
        } else if (m812b.equals("enablelog")) {
            ActivityC0476a.f1232a = true;
        } else if (m812b.equals("disablelog")) {
            ActivityC0476a.f1232a = false;
        }
        if (!c0297b.m814c().equals("")) {
            C0282f.m743a().m769a(c0300e.m858d(), c0300e.m851b(), c0297b.m814c());
        }
        return true;
    }
}
