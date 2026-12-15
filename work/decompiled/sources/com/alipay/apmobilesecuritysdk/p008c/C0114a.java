package com.alipay.apmobilesecuritysdk.p008c;

import android.content.Context;
import com.alipay.apmobilesecuritysdk.p010e.C0125e;
import com.alipay.apmobilesecuritysdk.p011f.C0127a;
import com.alipay.security.mobile.module.commonutils.C0232a;
import com.alipay.security.mobile.module.deviceinfo.C0247b;
import com.alipay.security.mobile.module.p012a.p014b.C0224a;
import java.util.HashMap;
import java.util.Map;

/* renamed from: com.alipay.apmobilesecuritysdk.c.a */
/* loaded from: classes.dex */
public final class C0114a {
    /* renamed from: a */
    public static synchronized Map<String, String> m122a(Context context) {
        HashMap hashMap;
        String str;
        synchronized (C0114a.class) {
            hashMap = new HashMap();
            hashMap.put("AA1", context.getPackageName());
            hashMap.put("AA2", m123b(context));
            hashMap.put("AA3", "security-sdk-token");
            hashMap.put("AA4", "3.0.2.20151027");
            C0224a m160d = C0125e.m160d(context);
            String str2 = m160d.f514b;
            String str3 = m160d.f513a;
            if (C0232a.m556a(str2) || C0232a.m556a(str3)) {
                str = "";
            } else {
                C0247b.m616a();
                str = C0127a.m167a(C0247b.m641m(context), str3, str2);
            }
            hashMap.put("AA5", str);
        }
        return hashMap;
    }

    /* renamed from: b */
    private static String m123b(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 16).versionName;
        } catch (Exception e) {
            return "0.0.0";
        }
    }
}
