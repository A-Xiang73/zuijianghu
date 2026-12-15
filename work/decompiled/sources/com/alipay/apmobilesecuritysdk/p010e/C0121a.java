package com.alipay.apmobilesecuritysdk.p010e;

import android.content.Context;
import com.alipay.apmobilesecuritysdk.p011f.C0129c;
import com.alipay.security.mobile.module.commonutils.C0232a;
import com.alipay.security.mobile.module.commonutils.C0245d;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.alipay.apmobilesecuritysdk.e.a */
/* loaded from: classes.dex */
public final class C0121a {
    /* renamed from: a */
    public static synchronized C0122b m136a() {
        C0122b c0122b;
        synchronized (C0121a.class) {
            String m170a = C0129c.m170a("wxcasxx_v3", "wxcasxx");
            if (C0232a.m556a(m170a)) {
                c0122b = null;
            } else {
                try {
                    JSONObject jSONObject = new JSONObject(m170a);
                    c0122b = new C0122b(jSONObject.optString("apdid"), jSONObject.optString("deviceInfoHash"), jSONObject.optString("token"), jSONObject.optString("timestamp"));
                } catch (Exception e) {
                    C0245d.m610a(e);
                    c0122b = null;
                }
            }
        }
        return c0122b;
    }

    /* renamed from: a */
    public static synchronized C0122b m137a(Context context) {
        C0122b c0122b;
        synchronized (C0121a.class) {
            String m140c = m140c(context);
            if (C0232a.m556a(m140c)) {
                m140c = C0129c.m170a("wxcasxx_v3", "wxcasxx");
            }
            if (C0232a.m556a(m140c)) {
                c0122b = null;
            } else {
                try {
                    JSONObject jSONObject = new JSONObject(m140c);
                    c0122b = new C0122b(jSONObject.optString("apdid"), jSONObject.optString("deviceInfoHash"), jSONObject.optString("token"), jSONObject.optString("timestamp"));
                } catch (Exception e) {
                    C0245d.m610a(e);
                    c0122b = null;
                }
            }
        }
        return c0122b;
    }

    /* renamed from: a */
    public static synchronized void m138a(Context context, C0122b c0122b) {
        synchronized (C0121a.class) {
            try {
                JSONObject jSONObject = new JSONObject();
                jSONObject.put("apdid", c0122b.f140a);
                jSONObject.put("deviceInfoHash", c0122b.f141b);
                jSONObject.put("token", c0122b.f142c);
                jSONObject.put("timestamp", c0122b.f143d);
                String jSONObject2 = jSONObject.toString();
                C0129c.m171a(context, "vkeyid_profiles_v3", "deviceid", jSONObject2);
                C0129c.m172a("wxcasxx_v3", "wxcasxx", jSONObject2);
            } catch (JSONException e) {
                C0245d.m610a(e);
            }
        }
    }

    /* renamed from: b */
    public static synchronized C0122b m139b(Context context) {
        C0122b c0122b;
        synchronized (C0121a.class) {
            String m140c = m140c(context);
            if (C0232a.m556a(m140c)) {
                c0122b = null;
            } else {
                try {
                    JSONObject jSONObject = new JSONObject(m140c);
                    c0122b = new C0122b(jSONObject.optString("apdid"), jSONObject.optString("deviceInfoHash"), jSONObject.optString("token"), jSONObject.optString("timestamp"));
                } catch (Exception e) {
                    C0245d.m610a(e);
                    c0122b = null;
                }
            }
        }
        return c0122b;
    }

    /* renamed from: c */
    private static String m140c(Context context) {
        return C0129c.m169a(context, "vkeyid_profiles_v3", "deviceid");
    }
}
