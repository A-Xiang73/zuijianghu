package com.igexin.p016a.p027d.p028a.p029a.p036g;

import android.content.Context;
import android.content.Intent;
import com.alipay.sdk.packet.AbstractC0194d;
import com.igexin.download.DownloadService;
import com.igexin.download.SdkDownLoader;
import com.igexin.p016a.p018b.EnumC0295b;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p027d.p028a.p029a.p030a.C0360a;
import com.igexin.p016a.p027d.p028a.p029a.p030a.C0362c;
import com.igexin.p016a.p027d.p028a.p029a.p030a.C0363d;
import com.igexin.p016a.p027d.p028a.p029a.p030a.C0364e;
import com.igexin.p016a.p027d.p028a.p029a.p030a.C0365f;
import com.igexin.p016a.p027d.p028a.p029a.p030a.C0367h;
import com.igexin.p016a.p027d.p028a.p029a.p030a.C0369j;
import com.igexin.p016a.p027d.p028a.p029a.p030a.C0370k;
import com.igexin.p016a.p027d.p028a.p029a.p030a.C0371l;
import com.igexin.p016a.p027d.p028a.p029a.p030a.C0372m;
import com.igexin.p016a.p027d.p028a.p029a.p032c.C0384c;
import com.igexin.p016a.p027d.p028a.p029a.p032c.C0387f;
import com.igexin.p016a.p027d.p028a.p029a.p034e.C0390a;
import com.igexin.p016a.p027d.p028a.p029a.p037h.C0400a;
import com.igexin.p016a.p027d.p046b.InterfaceC0414a;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.d.a.a.g.a */
/* loaded from: classes.dex */
public class C0399a implements InterfaceC0414a {

    /* renamed from: a */
    private static Map f1008a;

    public C0399a() {
        f1008a = new HashMap();
        f1008a.put("notification", new C0365f());
        f1008a.put("startweb", new C0370k());
        f1008a.put("popup", new C0367h());
        f1008a.put("checkapp", new C0363d());
        f1008a.put("dial", new C0364e());
        f1008a.put("reportbindapp", new C0362c());
        f1008a.put("reportaddphoneinfo", new C0362c());
        f1008a.put("enablelog", new C0362c());
        f1008a.put("disablelog", new C0362c());
        f1008a.put("reportapplist", new C0362c());
        f1008a.put("reportapp", new C0369j());
        f1008a.put("appdownload", new C0360a());
        f1008a.put("terminatetask", new C0371l());
        f1008a.put("uploadlog", new C0372m());
    }

    @Override // com.igexin.p016a.p027d.p046b.InterfaceC0414a
    /* renamed from: a */
    public C0297b mo1190a(JSONObject jSONObject) {
        if (jSONObject != null && jSONObject.has(AbstractC0194d.f416p)) {
            try {
                InterfaceC0272a interfaceC0272a = (InterfaceC0272a) f1008a.get(jSONObject.getString(AbstractC0194d.f416p));
                if (interfaceC0272a != null) {
                    return interfaceC0272a.mo734a(jSONObject);
                }
            } catch (JSONException e) {
            }
        }
        return null;
    }

    @Override // com.igexin.p016a.p027d.p046b.InterfaceC0414a
    /* renamed from: a */
    public EnumC0295b mo1191a(C0300e c0300e, C0297b c0297b) {
        InterfaceC0272a interfaceC0272a;
        return (c0300e == null || c0297b == null || (interfaceC0272a = (InterfaceC0272a) f1008a.get(c0297b.m812b())) == null) ? EnumC0295b.stop : interfaceC0272a.mo735a(c0300e, c0297b);
    }

    @Override // com.igexin.p016a.p027d.p046b.InterfaceC0414a
    /* renamed from: a */
    public void mo1192a() {
        C0384c.m1131a().m1145i();
    }

    @Override // com.igexin.p016a.p027d.p046b.InterfaceC0414a
    /* renamed from: a */
    public boolean mo1193a(Context context) {
        C0387f.f971a = context;
        C0472d.m1371c().m1445a((AbstractC0487d) C0400a.m1196g(), false, true);
        if (C0282f.m743a().m799r()) {
            SdkDownLoader instantiate = SdkDownLoader.getInstantiate(context);
            if (instantiate.queryTask("GETUI_SDK")) {
                C0390a c0390a = (C0390a) instantiate.getCallback("GETUI_SDK");
                instantiate.registerDownloadCallback(c0390a == null ? new C0390a(C0387f.f971a, "GETUI_SDK") : c0390a);
                C0387f.f971a.startService(new Intent(context, (Class<?>) DownloadService.class));
            }
        }
        C0384c.m1131a().m1137b();
        return true;
    }

    @Override // com.igexin.p016a.p027d.p046b.InterfaceC0414a
    /* renamed from: a */
    public boolean mo1194a(String str) {
        return (str == null || f1008a.get(str) == null) ? false : true;
    }

    @Override // com.igexin.p016a.p027d.p046b.InterfaceC0414a
    /* renamed from: b */
    public boolean mo1195b(C0300e c0300e, C0297b c0297b) {
        InterfaceC0272a interfaceC0272a;
        if (c0300e == null || c0297b == null || (interfaceC0272a = (InterfaceC0272a) f1008a.get(c0297b.m812b())) == null || c0300e.m870l()) {
            return false;
        }
        return interfaceC0272a.mo736b(c0300e, c0297b);
    }
}
