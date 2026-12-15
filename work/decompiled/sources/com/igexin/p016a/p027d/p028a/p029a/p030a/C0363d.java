package com.igexin.p016a.p027d.p028a.p029a.p030a;

import android.content.pm.PackageInfo;
import com.alipay.sdk.packet.AbstractC0194d;
import com.alipay.security.mobile.module.deviceinfo.constant.C0249a;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.EnumC0295b;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0375c;
import java.util.Iterator;
import org.json.JSONObject;

/* renamed from: com.igexin.a.d.a.a.a.d */
/* loaded from: classes.dex */
public class C0363d implements InterfaceC0272a {
    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public C0297b mo734a(JSONObject jSONObject) {
        try {
            if (jSONObject.has(AbstractC0194d.f416p) && jSONObject.has("actionid")) {
                C0375c c0375c = new C0375c();
                c0375c.m813b("checkapp");
                c0375c.mo811a(jSONObject.getString("actionid"));
                if (jSONObject.has("appstartupid")) {
                    JSONObject jSONObject2 = jSONObject.getJSONObject("appstartupid");
                    if (jSONObject2.has(C0249a.f563a)) {
                        c0375c.m1099d(jSONObject2.getString(C0249a.f563a));
                        if (jSONObject.has("do_installed") || jSONObject.has("do_uninstalled")) {
                            if (jSONObject.has("do_installed")) {
                                c0375c.m1101e(jSONObject.getString("do_installed"));
                            }
                            if (!jSONObject.has("do_uninstalled")) {
                                return c0375c;
                            }
                            c0375c.m1103f(jSONObject.getString("do_uninstalled"));
                            return c0375c;
                        }
                    }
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

    /* renamed from: a */
    public boolean m1062a(String str) {
        Iterator<PackageInfo> it = C0343g.f849i.getPackageManager().getInstalledPackages(4096).iterator();
        while (it.hasNext()) {
            if (it.next().packageName.equals(str)) {
                return true;
            }
        }
        return false;
    }

    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: b */
    public boolean mo736b(C0300e c0300e, C0297b c0297b) {
        C0375c c0375c = (C0375c) c0297b;
        String m858d = c0300e.m858d();
        String m851b = c0300e.m851b();
        if (m1062a(c0375c.m1098d())) {
            if (c0375c.m1100e() == null || c0375c.m1100e().equals("")) {
                return true;
            }
            C0282f.m743a().m769a(m858d, m851b, c0375c.m1100e());
            return true;
        }
        if (c0375c.m1102f() == null || c0375c.m1102f().equals("")) {
            return true;
        }
        C0282f.m743a().m769a(m858d, m851b, c0375c.m1102f());
        return true;
    }
}
