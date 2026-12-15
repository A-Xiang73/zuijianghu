package com.igexin.p016a.p018b.p019a.p020a;

import com.igexin.p016a.p018b.EnumC0295b;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0298c;
import com.igexin.p016a.p018b.p021b.C0300e;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.a.a.c */
/* loaded from: classes.dex */
public class C0274c implements InterfaceC0272a {
    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public C0297b mo734a(JSONObject jSONObject) {
        try {
            C0298c c0298c = new C0298c();
            c0298c.m813b("goto");
            c0298c.mo811a(jSONObject.getString("actionid"));
            c0298c.m815c(jSONObject.getString("do"));
            return c0298c;
        } catch (JSONException e) {
            return null;
        }
    }

    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public EnumC0295b mo735a(C0300e c0300e, C0297b c0297b) {
        return EnumC0295b.success;
    }

    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: b */
    public boolean mo736b(C0300e c0300e, C0297b c0297b) {
        if (c0300e == null || c0297b == null || c0297b.m814c() == null || c0297b.m814c().equals("")) {
            return true;
        }
        C0282f.m743a().m769a(c0300e.m858d(), c0300e.m851b(), c0297b.m814c());
        return true;
    }
}
