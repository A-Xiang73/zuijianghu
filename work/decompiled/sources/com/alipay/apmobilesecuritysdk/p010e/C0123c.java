package com.alipay.apmobilesecuritysdk.p010e;

import android.content.Context;
import com.alipay.apmobilesecuritysdk.p011f.C0129c;
import com.alipay.security.mobile.module.commonutils.C0232a;
import com.alipay.security.mobile.module.commonutils.C0245d;
import org.json.JSONObject;

/* renamed from: com.alipay.apmobilesecuritysdk.e.c */
/* loaded from: classes.dex */
public final class C0123c {
    /* renamed from: a */
    public static C0124d m145a(Context context) {
        if (context == null) {
            return null;
        }
        String m169a = C0129c.m169a(context, "device_feature_prefs_name", "device_feature_prefs_key");
        if (C0232a.m556a(m169a)) {
            m169a = C0129c.m170a("device_feature_file_name", "device_feature_file_key");
        }
        if (C0232a.m556a(m169a)) {
            return null;
        }
        try {
            JSONObject jSONObject = new JSONObject(m169a);
            C0124d c0124d = new C0124d();
            c0124d.f144a = jSONObject.getString("imei");
            c0124d.f145b = jSONObject.getString("imsi");
            c0124d.f146c = jSONObject.getString("mac");
            c0124d.f147d = jSONObject.getString("bluetoothmac");
            c0124d.f148e = jSONObject.getString("gsi");
            return c0124d;
        } catch (Exception e) {
            C0245d.m610a(e);
            return null;
        }
    }
}
