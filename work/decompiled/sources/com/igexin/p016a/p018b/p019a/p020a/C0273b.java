package com.igexin.p016a.p018b.p019a.p020a;

import com.igexin.p016a.p018b.EnumC0295b;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0300e;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.a.a.b */
/* loaded from: classes.dex */
public class C0273b implements InterfaceC0272a {
    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public C0297b mo734a(JSONObject jSONObject) {
        try {
            C0297b c0297b = new C0297b();
            c0297b.m813b("null");
            c0297b.mo811a(jSONObject.getString("actionid"));
            return c0297b;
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
        return true;
    }
}
