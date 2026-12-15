package com.alipay.mobilesecuritysdk.face;

import android.content.Context;
import com.alipay.apmobilesecuritysdk.face.C0130a;
import com.alipay.apmobilesecuritysdk.p005a.p006a.C0108a;
import com.alipay.apmobilesecuritysdk.p010e.C0121a;
import com.alipay.apmobilesecuritysdk.p010e.C0122b;
import com.alipay.apmobilesecuritysdk.p010e.C0126f;
import com.alipay.apmobilesecuritysdk.p011f.C0128b;
import com.alipay.sdk.cons.C0179b;
import com.alipay.security.mobile.module.commonutils.C0232a;
import java.util.HashMap;
import java.util.Map;

/* renamed from: com.alipay.mobilesecuritysdk.face.a */
/* loaded from: classes.dex */
public final class C0138a {
    /* renamed from: a */
    public static synchronized String m186a(Context context, Map<String, String> map) {
        String m163a;
        synchronized (C0138a.class) {
            HashMap hashMap = new HashMap();
            hashMap.put(C0179b.f341g, C0232a.m555a(map, C0179b.f341g, ""));
            hashMap.put(C0179b.f337c, C0232a.m555a(map, C0179b.f337c, ""));
            hashMap.put("userId", C0232a.m555a(map, "userId", ""));
            C0130a.m173a(context).m181a(hashMap);
            m163a = C0126f.m163a();
            if (C0232a.m556a(m163a)) {
                C0122b m137a = C0121a.m137a(context);
                if (m137a == null || C0232a.m556a(m137a.f140a)) {
                    m163a = C0108a.m113a(context);
                    if (C0232a.m556a(m163a)) {
                        m163a = C0128b.m168a(context);
                    }
                } else {
                    m163a = m137a.f140a;
                }
            }
        }
        return m163a;
    }
}
