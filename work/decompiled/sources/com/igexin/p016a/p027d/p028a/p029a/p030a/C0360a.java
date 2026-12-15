package com.igexin.p016a.p027d.p028a.p029a.p030a;

import com.alipay.sdk.cons.C0180c;
import com.alipay.security.mobile.module.deviceinfo.constant.C0249a;
import com.igexin.p016a.p018b.EnumC0295b;
import com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0373a;
import com.igexin.p016a.p027d.p028a.p029a.p032c.C0384c;
import com.igexin.p016a.p027d.p028a.p029a.p035f.C0395a;
import com.igexin.p016a.p027d.p028a.p029a.p035f.C0396b;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import javax.microedition.midlet.MIDlet;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.d.a.a.a.a */
/* loaded from: classes.dex */
public class C0360a implements InterfaceC0272a {
    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public C0297b mo734a(JSONObject jSONObject) {
        if (jSONObject.has("url")) {
            try {
                String string = jSONObject.getString("url");
                if (string == null || !(string.startsWith(MIDlet.PROTOCOL_HTTP) || string.startsWith(MIDlet.PROTOCOL_HTTPS))) {
                    return null;
                }
                C0373a c0373a = new C0373a();
                c0373a.m813b("appdownload");
                c0373a.mo811a(jSONObject.getString("actionid"));
                c0373a.m815c(jSONObject.getString("do"));
                c0373a.m1074d(jSONObject.getString("url"));
                c0373a.m1083g(jSONObject.getString(C0180c.f349e));
                c0373a.m1086i(jSONObject.getJSONObject("appstartupid").getString(C0249a.f563a));
                if (jSONObject.has("logo")) {
                    c0373a.m1077e(jSONObject.getString("logo"));
                }
                if (jSONObject.has("appstartupid")) {
                    c0373a.m1085h(jSONObject.getString("appstartupid"));
                }
                c0373a.m1071b(jSONObject.getBoolean("is_autoinstall"));
                c0373a.m1070a(jSONObject.getBoolean("is_autostart"));
                if (jSONObject.has("is_wifi_autodownload")) {
                    c0373a.m1072c(jSONObject.getBoolean("is_wifi_autodownload"));
                }
                if (jSONObject.has("is_no_forcedownload")) {
                    c0373a.m1075d(jSONObject.getBoolean("is_no_forcedownload"));
                }
                if (!jSONObject.has("is_showprogress")) {
                    return c0373a;
                }
                c0373a.m1078e(jSONObject.getBoolean("is_showprogress"));
                return c0373a;
            } catch (JSONException e) {
            }
        }
        return null;
    }

    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public EnumC0295b mo735a(C0300e c0300e, C0297b c0297b) {
        C0373a c0373a = (C0373a) c0297b;
        String m1076e = c0373a.m1076e();
        if (m1076e != null && (m1076e.startsWith(MIDlet.PROTOCOL_HTTP) || m1076e.startsWith(MIDlet.PROTOCOL_HTTPS))) {
            String m1133a = C0384c.m1131a().m1133a(m1076e);
            if (m1133a.equals("")) {
                m1059a(m1076e, c0300e.m858d(), c0300e.m851b(), c0297b, 4);
                return EnumC0295b.wait;
            }
            c0373a.m1080f(m1133a);
        }
        return EnumC0295b.success;
    }

    /* renamed from: a */
    public void m1059a(String str, String str2, String str3, C0297b c0297b, int i) {
        C0395a c0395a = new C0395a(new C0396b(str, str2, c0297b, i, new C0361b(this, c0297b, str, str2, str3, i)));
        ((C0373a) c0297b).m1068a(((C0373a) c0297b).m1093o() + 1);
        C0472d.m1371c().m1445a((AbstractC0487d) c0395a, false, true);
    }

    /* JADX WARN: Removed duplicated region for block: B:41:0x0157  */
    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: b */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public boolean mo736b(com.igexin.p016a.p018b.p021b.C0300e r14, com.igexin.p016a.p018b.p021b.C0297b r15) {
        /*
            Method dump skipped, instructions count: 431
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.igexin.p016a.p027d.p028a.p029a.p030a.C0360a.mo736b(com.igexin.a.b.b.e, com.igexin.a.b.b.b):boolean");
    }
}
