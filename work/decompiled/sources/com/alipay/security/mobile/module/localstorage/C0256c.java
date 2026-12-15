package com.alipay.security.mobile.module.localstorage;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Map;

/* renamed from: com.alipay.security.mobile.module.localstorage.c */
/* loaded from: classes.dex */
public final class C0256c {
    /* renamed from: a */
    public static String m708a(Context context, String str, String str2, String str3) {
        return context.getSharedPreferences(str, 0).getString(str2, str3);
    }

    /* renamed from: a */
    public static void m709a(Context context, String str, Map<String, String> map) {
        SharedPreferences.Editor edit;
        if (map == null || (edit = context.getSharedPreferences(str, 0).edit()) == null) {
            return;
        }
        edit.clear();
        for (String str2 : map.keySet()) {
            edit.putString(str2, map.get(str2));
        }
        edit.commit();
    }

    /* renamed from: b */
    private static void m710b(Context context, String str, String str2, String str3) {
        SharedPreferences.Editor edit;
        if (str3 == null || (edit = context.getSharedPreferences(str, 0).edit()) == null) {
            return;
        }
        edit.clear();
        edit.putString(str2, str3);
        edit.commit();
    }
}
