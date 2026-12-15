package com.igexin.p016a.p018b.p019a.p020a;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.ServiceInfo;
import com.alipay.sdk.packet.AbstractC0194d;
import com.igexin.p016a.p017a.C0267i;
import com.igexin.p016a.p018b.C0270a;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.EnumC0295b;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p018b.p021b.C0304i;
import java.util.List;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.a.a.f */
/* loaded from: classes.dex */
public class C0277f implements InterfaceC0272a {
    /* renamed from: a */
    private String m739a(String str) {
        List<PackageInfo> installedPackages = C0343g.f849i.getPackageManager().getInstalledPackages(4);
        if (installedPackages != null) {
            for (PackageInfo packageInfo : installedPackages) {
                if (str.equals(packageInfo.packageName)) {
                    for (ServiceInfo serviceInfo : packageInfo.services) {
                        if (C0270a.f633q.equals(serviceInfo.name)) {
                            return C0270a.f633q;
                        }
                        if (C0270a.f634r.equals(serviceInfo.name)) {
                            return C0270a.f634r;
                        }
                        if (C0270a.f635s.equals(serviceInfo.name)) {
                            return C0270a.f635s;
                        }
                    }
                }
            }
        }
        return null;
    }

    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public C0297b mo734a(JSONObject jSONObject) {
        try {
            if (C0267i.f611v && jSONObject.has("do") && jSONObject.has("actionid") && jSONObject.has(AbstractC0194d.f416p) && jSONObject.has("pkgname")) {
                C0304i c0304i = new C0304i();
                c0304i.m813b("wakeupsdk");
                c0304i.mo811a(jSONObject.getString("actionid"));
                c0304i.m815c(jSONObject.getString("do"));
                c0304i.m890d(jSONObject.getString("pkgname"));
                if (!jSONObject.has("is_forcestart")) {
                    return c0304i;
                }
                c0304i.m889a(jSONObject.getBoolean("is_forcestart"));
                return c0304i;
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
        if (c0300e != null && c0297b != null) {
            C0304i c0304i = (C0304i) c0297b;
            String m892e = c0304i.m892e();
            String m739a = m739a(m892e);
            if (m739a != null) {
                if (m739a.equals(C0270a.f633q)) {
                    if (c0304i.m891d()) {
                        Intent intent = new Intent();
                        intent.setClassName(m892e, m739a);
                        intent.putExtra("action", "com.igexin.action.initialize.slave");
                        intent.putExtra("op_app", C0343g.f847g);
                        intent.putExtra("isSlave", true);
                        C0343g.f849i.startService(intent);
                    } else {
                        Intent intent2 = new Intent();
                        intent2.setClassName(m892e, m739a);
                        C0343g.f849i.startService(intent2);
                    }
                } else if (m739a.equals(C0270a.f634r) || m739a.equals(C0270a.f635s)) {
                    Intent intent3 = new Intent();
                    intent3.setClassName(m892e, m739a);
                    C0343g.f849i.startService(intent3);
                }
            }
            if (!c0297b.m814c().equals("")) {
                C0282f.m743a().m769a(c0300e.m858d(), c0300e.m851b(), c0297b.m814c());
            }
        }
        return true;
    }
}
