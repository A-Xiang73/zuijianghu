package com.igexin.p016a.p018b.p019a.p020a;

import android.content.pm.PackageManager;
import com.alipay.security.mobile.module.deviceinfo.constant.C0249a;
import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.EnumC0295b;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p018b.p021b.C0302g;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.a.a.e */
/* loaded from: classes.dex */
public class C0276e implements InterfaceC0272a {

    /* renamed from: a */
    private static final String f638a = C0266h.f589a;

    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public C0297b mo734a(JSONObject jSONObject) {
        try {
            C0302g c0302g = new C0302g();
            c0302g.m813b("startapp");
            c0302g.mo811a(jSONObject.getString("actionid"));
            c0302g.m815c(jSONObject.getString("do"));
            if (jSONObject.has("appstartupid")) {
                c0302g.m876d(jSONObject.getJSONObject("appstartupid").getString(C0249a.f563a));
            }
            if (jSONObject.has("is_autostart")) {
                c0302g.m882g(jSONObject.getString("is_autostart"));
            }
            if (jSONObject.has("appid")) {
                c0302g.m878e(jSONObject.getString("appid"));
            }
            if (!jSONObject.has("noinstall_action")) {
                return c0302g;
            }
            c0302g.m880f(jSONObject.getString("noinstall_action"));
            return c0302g;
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
        boolean z;
        boolean z2;
        if (c0300e != null && c0297b != null) {
            C0302g c0302g = (C0302g) c0297b;
            PackageManager packageManager = C0343g.f849i.getPackageManager();
            String m877e = c0302g.m877e();
            if (m877e.equals("")) {
                m877e = C0343g.f843c;
                z = true;
            } else {
                z = C0343g.f843c.equals(c0302g.m877e());
            }
            if (z) {
                C0282f.m743a().m778b(c0300e.m858d(), c0300e.m851b(), m877e, null);
                if (((C0302g) c0297b).m881g().equals("true")) {
                    C0343g.f849i.startActivity(packageManager.getLaunchIntentForPackage(C0343g.f847g));
                }
                if (c0302g.m814c() != null) {
                    C0282f.m743a().m769a(c0300e.m858d(), c0300e.m851b(), c0302g.m814c());
                }
            } else {
                C0282f.m743a().m778b(c0300e.m858d(), c0300e.m851b(), m877e, null);
                if (!c0302g.m881g().equals("true")) {
                    z2 = true;
                } else if (C0282f.m743a().m784d(c0302g.m875d())) {
                    C0343g.f849i.startActivity(packageManager.getLaunchIntentForPackage(((C0302g) c0297b).m875d()));
                    z2 = true;
                } else {
                    z2 = false;
                }
                if (z2) {
                    if (c0302g.m814c() != null) {
                        C0282f.m743a().m769a(c0300e.m858d(), c0300e.m851b(), c0302g.m814c());
                    }
                } else if (c0302g.m879f() != null) {
                    C0282f.m743a().m769a(c0300e.m858d(), c0300e.m851b(), c0302g.m879f());
                }
            }
        }
        return true;
    }
}
