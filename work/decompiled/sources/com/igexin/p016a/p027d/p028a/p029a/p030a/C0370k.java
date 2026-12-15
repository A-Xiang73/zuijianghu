package com.igexin.p016a.p027d.p028a.p029a.p030a;

import android.content.Intent;
import android.net.Uri;
import com.alipay.sdk.sys.C0203a;
import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.EnumC0295b;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0379g;
import com.igexin.p016a.p027d.p028a.p029a.p032c.C0387f;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.d.a.a.a.k */
/* loaded from: classes.dex */
public class C0370k implements InterfaceC0272a {

    /* renamed from: a */
    private static final String f924a = C0266h.f589a;

    /* renamed from: a */
    private void m1067a(C0379g c0379g, String str) {
        int indexOf;
        String str2;
        String str3;
        String substring;
        String str4;
        String m1122d = c0379g.m1122d();
        if (m1122d == null || (indexOf = m1122d.indexOf(str)) == -1) {
            return;
        }
        int indexOf2 = m1122d.indexOf(C0203a.f433b);
        if (indexOf2 == -1) {
            String substring2 = m1122d.substring(0, indexOf - 1);
            String substring3 = m1122d.substring(indexOf);
            str2 = substring3.indexOf("=") != -1 ? substring3.substring(substring3.indexOf("=") + 1) : null;
            str3 = substring2;
        } else if (m1122d.charAt(indexOf - 1) == '?') {
            String str5 = m1122d.substring(0, indexOf) + m1122d.substring(indexOf2 + 1);
            String substring4 = m1122d.substring(indexOf, indexOf2);
            str2 = substring4.indexOf("=") != -1 ? substring4.substring(substring4.indexOf("=") + 1) : null;
            str3 = str5;
        } else if (m1122d.charAt(indexOf - 1) == '&') {
            String substring5 = m1122d.substring(0, indexOf - 1);
            String substring6 = m1122d.substring(indexOf);
            int indexOf3 = substring6.indexOf(C0203a.f433b);
            if (indexOf3 != -1) {
                String substring7 = substring6.substring(indexOf3);
                String substring8 = substring6.substring(0, indexOf3);
                substring = substring8.substring(substring8.indexOf("=") + 1);
                str4 = substring7;
            } else {
                substring = substring6.substring(substring6.indexOf("=") + 1);
                str4 = "";
            }
            String str6 = substring;
            str3 = substring5 + str4;
            str2 = str6;
        } else {
            str2 = null;
            str3 = "";
        }
        c0379g.m1123d(str3);
        c0379g.m1125e(str2);
    }

    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public C0297b mo734a(JSONObject jSONObject) {
        try {
            if (jSONObject.has("url") && jSONObject.has("do") && jSONObject.has("actionid")) {
                String string = jSONObject.getString("url");
                if (!string.equals("")) {
                    C0379g c0379g = new C0379g();
                    c0379g.m813b("startweb");
                    c0379g.mo811a(jSONObject.getString("actionid"));
                    c0379g.m815c(jSONObject.getString("do"));
                    c0379g.m1123d(string);
                    if (jSONObject.has("is_withcid") && jSONObject.getString("is_withcid").equals("true")) {
                        c0379g.m1120a(true);
                    }
                    if (jSONObject.has("is_withnettype") && jSONObject.getString("is_withnettype").equals("true")) {
                        c0379g.m1121b(true);
                    }
                    return c0379g;
                }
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
        C0379g c0379g = (C0379g) c0297b;
        m1067a(c0379g, "targetpkgname");
        Intent intent = new Intent();
        intent.setAction("android.intent.action.VIEW");
        intent.setFlags(268435456);
        intent.setPackage(c0379g.m1124e());
        intent.setData(Uri.parse(c0379g.m1126f()));
        try {
            C0387f.f971a.startActivity(intent);
        } catch (Exception e) {
        }
        if (c0297b.m814c().equals("")) {
            return true;
        }
        C0282f.m743a().m769a(c0300e.m858d(), c0300e.m851b(), c0297b.m814c());
        return true;
    }
}
