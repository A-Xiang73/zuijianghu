package com.alipay.apmobilesecuritysdk.p008c;

import android.content.Context;
import com.alipay.sdk.sys.C0203a;
import com.alipay.security.mobile.module.commonutils.crypto.C0239d;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/* renamed from: com.alipay.apmobilesecuritysdk.c.e */
/* loaded from: classes.dex */
public final class C0118e {

    /* renamed from: a */
    private static Map<String, String> f134a = null;

    /* renamed from: b */
    private static final String[] f135b = {"AD1", "AD2", "AD3", "AD5", "AD6", "AD7", "AD8", "AD9", "AD10", "AD11", "AD12", "AD13", "AD14", "AD15", "AD16", "AD18", "AD19", "AD20", "AD21", "AL3", "AA1", "AA2", "AA3", "AA4", "AA5", "AC1", "AC2", "AC4", "AE1", "AE2", "AE3", "AE4", "AE5", "AE6", "AE7", "AE8", "AE9", "AE10", "AE11", "AE12", "AE13", "AE14", "AE15"};

    /* renamed from: a */
    private static String m127a(Map<String, String> map) {
        StringBuffer stringBuffer = new StringBuffer();
        ArrayList arrayList = new ArrayList(map.keySet());
        Collections.sort(arrayList);
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 >= arrayList.size()) {
                return stringBuffer.toString();
            }
            String str = (String) arrayList.get(i2);
            stringBuffer.append((i2 == 0 ? "" : C0203a.f433b) + str + "=" + map.get(str));
            i = i2 + 1;
        }
    }

    /* renamed from: a */
    public static synchronized Map<String, String> m128a(Context context, Map<String, String> map) {
        Map<String, String> map2;
        synchronized (C0118e.class) {
            if (f134a == null) {
                m131c(context, map);
            }
            map2 = f134a;
        }
        return map2;
    }

    /* renamed from: a */
    public static synchronized void m129a() {
        synchronized (C0118e.class) {
            f134a = null;
        }
    }

    /* renamed from: b */
    public static synchronized String m130b(Context context, Map<String, String> map) {
        String m580a;
        synchronized (C0118e.class) {
            m128a(context, map);
            TreeMap treeMap = new TreeMap();
            for (String str : f135b) {
                if (f134a.containsKey(str)) {
                    treeMap.put(str, f134a.get(str));
                }
            }
            m580a = C0239d.m580a(m127a(treeMap));
        }
        return m580a;
    }

    /* renamed from: c */
    private static synchronized void m131c(Context context, Map<String, String> map) {
        synchronized (C0118e.class) {
            TreeMap treeMap = new TreeMap();
            f134a = treeMap;
            treeMap.putAll(C0115b.m124a(context, map));
            f134a.putAll(C0117d.m126a(context));
            f134a.putAll(C0116c.m125a(context));
            f134a.putAll(C0114a.m122a(context));
        }
    }
}
