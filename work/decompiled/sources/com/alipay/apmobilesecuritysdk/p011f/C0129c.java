package com.alipay.apmobilesecuritysdk.p011f;

import android.content.Context;
import com.alipay.security.mobile.module.commonutils.C0232a;
import com.alipay.security.mobile.module.commonutils.crypto.C0244i;
import com.alipay.security.mobile.module.localstorage.C0254a;
import com.alipay.security.mobile.module.localstorage.C0256c;
import java.util.HashMap;
import org.json.JSONObject;

/* renamed from: com.alipay.apmobilesecuritysdk.f.c */
/* loaded from: classes.dex */
public final class C0129c {
    /* renamed from: a */
    public static String m169a(Context context, String str, String str2) {
        if (context == null || C0232a.m556a(str) || C0232a.m556a(str2)) {
            return null;
        }
        try {
            String m708a = C0256c.m708a(context, str, str2, "");
            if (C0232a.m556a(m708a)) {
                return null;
            }
            return C0244i.m605b(C0244i.m600a(), m708a);
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: a */
    public static String m170a(String str, String str2) {
        if (C0232a.m556a(str) || C0232a.m556a(str2)) {
            return null;
        }
        try {
            String m703a = C0254a.m703a(str);
            if (C0232a.m556a(m703a)) {
                return null;
            }
            String string = new JSONObject(m703a).getString(str2);
            if (C0232a.m556a(string)) {
                return null;
            }
            return C0244i.m605b(C0244i.m600a(), string);
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: a */
    public static void m171a(Context context, String str, String str2, String str3) {
        if (C0232a.m556a(str) || C0232a.m556a(str2) || context == null || C0232a.m556a(str3)) {
            return;
        }
        try {
            String m602a = C0244i.m602a(C0244i.m600a(), str3);
            HashMap hashMap = new HashMap();
            hashMap.put(str2, m602a);
            C0256c.m709a(context, str, hashMap);
        } catch (Exception e) {
        }
    }

    /* renamed from: a */
    public static void m172a(String str, String str2, String str3) {
        if (C0232a.m556a(str) || C0232a.m556a(str2) || C0232a.m556a(str3)) {
            return;
        }
        try {
            String m602a = C0244i.m602a(C0244i.m600a(), str3);
            JSONObject jSONObject = new JSONObject();
            jSONObject.put(str2, m602a);
            C0254a.m704a(str, jSONObject.toString());
        } catch (Exception e) {
        }
    }
}
