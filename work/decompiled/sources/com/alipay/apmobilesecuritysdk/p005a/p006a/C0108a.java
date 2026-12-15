package com.alipay.apmobilesecuritysdk.p005a.p006a;

import android.content.Context;
import com.alipay.apmobilesecuritysdk.p010e.C0122b;
import com.alipay.sdk.packet.AbstractC0194d;
import com.alipay.security.mobile.module.commonutils.C0232a;
import com.alipay.security.mobile.module.commonutils.crypto.C0244i;
import com.alipay.security.mobile.module.localstorage.C0254a;
import com.alipay.security.mobile.module.localstorage.C0256c;
import java.util.Map;
import org.json.JSONObject;

/* renamed from: com.alipay.apmobilesecuritysdk.a.a.a */
/* loaded from: classes.dex */
public final class C0108a {
    /* renamed from: a */
    public static synchronized String m112a() {
        String str;
        synchronized (C0108a.class) {
            String m115b = m115b();
            if (C0232a.m556a(m115b)) {
                str = null;
            } else {
                String[] split = m115b.split("`");
                str = (split == null || split.length < 2) ? null : split[0];
            }
        }
        return str;
    }

    /* renamed from: a */
    public static synchronized String m113a(Context context) {
        String m112a;
        synchronized (C0108a.class) {
            m112a = m112a();
            if (C0232a.m556a(m112a)) {
                m112a = m116b(context);
            }
        }
        return m112a;
    }

    /* renamed from: a */
    public static synchronized void m114a(C0122b c0122b) {
        String str;
        synchronized (C0108a.class) {
            if (!C0232a.m556a(c0122b.f140a) && !c0122b.f140a.equals(m112a()) && (str = c0122b.f140a + "`" + c0122b.f143d) != null) {
                try {
                    String m602a = C0244i.m602a(C0244i.m600a(), str);
                    JSONObject jSONObject = new JSONObject();
                    jSONObject.put(AbstractC0194d.f414n, m602a);
                    C0254a.m704a("deviceid_v2", jSONObject.toString());
                } catch (Exception e) {
                }
            }
        }
    }

    /* renamed from: b */
    private static String m115b() {
        try {
            return C0244i.m605b(C0244i.m600a(), new JSONObject(C0254a.m703a("deviceid_v2")).getString(AbstractC0194d.f414n));
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: b */
    public static synchronized String m116b(Context context) {
        String str;
        String m605b;
        synchronized (C0108a.class) {
            try {
                String m708a = C0256c.m708a(context, "profiles", "deviceid", "");
                m605b = C0232a.m556a(m708a) ? null : C0244i.m605b(C0244i.m600a(), m708a);
            } catch (Throwable th) {
            }
            if (C0232a.m556a(m605b)) {
                str = null;
            } else {
                new C0109b();
                Map<String, String> m117a = C0109b.m117a(m605b);
                if (m117a != null) {
                    str = m117a.get("deviceId");
                }
                str = "";
            }
        }
        return str;
    }
}
