package com.alipay.apmobilesecuritysdk.p008c;

import android.content.Context;
import com.alipay.apmobilesecuritysdk.p010e.C0123c;
import com.alipay.apmobilesecuritysdk.p010e.C0124d;
import com.alipay.apmobilesecuritysdk.p011f.C0129c;
import com.alipay.security.mobile.module.commonutils.C0232a;
import com.alipay.security.mobile.module.commonutils.C0245d;
import com.alipay.security.mobile.module.deviceinfo.C0247b;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONObject;

/* renamed from: com.alipay.apmobilesecuritysdk.c.c */
/* loaded from: classes.dex */
public final class C0116c {
    /* renamed from: a */
    public static Map<String, String> m125a(Context context) {
        C0247b m616a = C0247b.m616a();
        HashMap hashMap = new HashMap();
        C0124d m145a = C0123c.m145a(context);
        String m617a = C0247b.m617a(context);
        String m620b = C0247b.m620b(context);
        String m631h = C0247b.m631h(context);
        String m630h = C0247b.m630h();
        String m635j = C0247b.m635j(context);
        if (m145a != null) {
            if (C0232a.m556a(m617a)) {
                m617a = C0232a.m560c(m145a.f144a);
            }
            if (C0232a.m556a(m620b)) {
                m620b = C0232a.m560c(m145a.f145b);
            }
            if (C0232a.m556a(m631h)) {
                m631h = C0232a.m560c(m145a.f146c);
            }
            if (C0232a.m556a(m630h)) {
                m630h = C0232a.m560c(m145a.f147d);
            }
            m635j = C0232a.m556a(m635j) ? C0232a.m560c(m145a.f148e) : m635j;
        }
        C0124d c0124d = new C0124d(m617a, m620b, m631h, m630h, m635j);
        if (context != null) {
            try {
                JSONObject jSONObject = new JSONObject();
                jSONObject.put("imei", C0232a.m560c(c0124d.f144a));
                jSONObject.put("imsi", C0232a.m560c(c0124d.f145b));
                jSONObject.put("mac", C0232a.m560c(c0124d.f146c));
                jSONObject.put("bluetoothmac", C0232a.m560c(c0124d.f147d));
                jSONObject.put("gsi", C0232a.m560c(c0124d.f148e));
                String jSONObject2 = jSONObject.toString();
                C0129c.m172a("device_feature_file_name", "device_feature_file_key", jSONObject2);
                C0129c.m171a(context, "device_feature_prefs_name", "device_feature_prefs_key", jSONObject2);
            } catch (Exception e) {
                C0245d.m610a(e);
            }
        }
        hashMap.put("AD1", m617a);
        hashMap.put("AD2", m620b);
        hashMap.put("AD3", C0247b.m623d(context));
        hashMap.put("AD5", C0247b.m625e(context));
        hashMap.put("AD6", C0247b.m627f(context));
        hashMap.put("AD7", C0247b.m629g(context));
        hashMap.put("AD8", m631h);
        hashMap.put("AD9", C0247b.m633i(context));
        hashMap.put("AD10", m635j);
        hashMap.put("AD11", C0247b.m619b());
        hashMap.put("AD12", m616a.m652c());
        hashMap.put("AD13", C0247b.m622d());
        hashMap.put("AD14", C0247b.m624e());
        hashMap.put("AD15", C0247b.m626f());
        hashMap.put("AD16", C0247b.m628g());
        hashMap.put("AD17", "");
        hashMap.put("AD18", m630h);
        hashMap.put("AD19", C0247b.m637k(context));
        hashMap.put("AD20", C0247b.m632i());
        hashMap.put("AD21", C0247b.m621c(context));
        hashMap.put("AD22", "");
        hashMap.put("AD23", C0247b.m634j());
        hashMap.put("AL3", C0247b.m639l(context));
        return hashMap;
    }
}
