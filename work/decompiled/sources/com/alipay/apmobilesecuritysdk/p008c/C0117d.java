package com.alipay.apmobilesecuritysdk.p008c;

import android.content.Context;
import com.alipay.security.mobile.module.deviceinfo.C0250d;
import java.util.HashMap;
import java.util.Map;

/* renamed from: com.alipay.apmobilesecuritysdk.c.d */
/* loaded from: classes.dex */
public final class C0117d {
    /* renamed from: a */
    public static synchronized Map<String, String> m126a(Context context) {
        HashMap hashMap;
        synchronized (C0117d.class) {
            C0250d.m654a();
            hashMap = new HashMap();
            hashMap.put("AE1", C0250d.m657b());
            hashMap.put("AE2", (C0250d.m659c() ? "1" : "0"));
            hashMap.put("AE3", (C0250d.m656a(context) ? "1" : "0"));
            hashMap.put("AE4", C0250d.m660d());
            hashMap.put("AE5", C0250d.m661e());
            hashMap.put("AE6", C0250d.m662f());
            hashMap.put("AE7", C0250d.m663g());
            hashMap.put("AE8", C0250d.m664h());
            hashMap.put("AE9", C0250d.m665i());
            hashMap.put("AE10", C0250d.m666j());
            hashMap.put("AE11", C0250d.m667k());
            hashMap.put("AE12", C0250d.m668l());
            hashMap.put("AE13", C0250d.m669m());
            hashMap.put("AE14", C0250d.m670n());
            hashMap.put("AE15", C0250d.m671o());
        }
        return hashMap;
    }
}
