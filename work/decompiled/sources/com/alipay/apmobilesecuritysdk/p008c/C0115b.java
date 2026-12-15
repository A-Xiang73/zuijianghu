package com.alipay.apmobilesecuritysdk.p008c;

import android.content.Context;
import com.alipay.apmobilesecuritysdk.p011f.C0128b;
import com.alipay.sdk.cons.C0179b;
import com.alipay.security.mobile.module.commonutils.C0232a;
import java.util.HashMap;
import java.util.Map;

/* renamed from: com.alipay.apmobilesecuritysdk.c.b */
/* loaded from: classes.dex */
public final class C0115b {
    /* renamed from: a */
    public static synchronized Map<String, String> m124a(Context context, Map<String, String> map) {
        HashMap hashMap;
        synchronized (C0115b.class) {
            hashMap = new HashMap();
            String m555a = C0232a.m555a(map, C0179b.f337c, "");
            String m555a2 = C0232a.m555a(map, C0179b.f341g, "");
            String m168a = C0128b.m168a(context);
            String m555a3 = C0232a.m555a(map, "userId", "");
            hashMap.put("AC1", m555a);
            hashMap.put("AC2", m555a2);
            hashMap.put("AC3", "");
            hashMap.put("AC4", m168a);
            hashMap.put("AC5", m555a3);
        }
        return hashMap;
    }
}
