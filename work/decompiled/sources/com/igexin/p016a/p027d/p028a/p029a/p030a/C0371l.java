package com.igexin.p016a.p027d.p028a.p029a.p030a;

import com.igexin.p016a.p018b.EnumC0295b;
import com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0380h;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.d.a.a.a.l */
/* loaded from: classes.dex */
public class C0371l implements InterfaceC0272a {
    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public C0297b mo734a(JSONObject jSONObject) {
        try {
            if (jSONObject.has("do") && jSONObject.has("actionid") && jSONObject.has("taskid")) {
                C0380h c0380h = new C0380h();
                c0380h.m813b("terminatetask");
                c0380h.mo811a(jSONObject.getString("actionid"));
                c0380h.m815c(jSONObject.getString("do"));
                c0380h.m1128d(jSONObject.getString("taskid"));
                return c0380h;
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

    /* JADX WARN: Removed duplicated region for block: B:10:0x0198  */
    /* JADX WARN: Removed duplicated region for block: B:12:0x019d  */
    /* JADX WARN: Removed duplicated region for block: B:87:0x01ac  */
    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: b */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public boolean mo736b(com.igexin.p016a.p018b.p021b.C0300e r15, com.igexin.p016a.p018b.p021b.C0297b r16) {
        /*
            Method dump skipped, instructions count: 506
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.igexin.p016a.p027d.p028a.p029a.p030a.C0371l.mo736b(com.igexin.a.b.b.e, com.igexin.a.b.b.b):boolean");
    }
}
