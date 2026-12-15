package com.alipay.sdk.util;

import android.content.Context;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import com.alipay.sdk.app.statistic.C0158a;
import com.alipay.sdk.app.statistic.C0160c;
import com.alipay.sdk.encrypt.C0188e;

/* renamed from: com.alipay.sdk.util.h */
/* loaded from: classes.dex */
public final class C0214h {
    /* renamed from: b */
    private static boolean m487b(Context context, String str) {
        try {
            return PreferenceManager.getDefaultSharedPreferences(context).contains(str);
        } catch (Throwable th) {
            return false;
        }
    }

    /* renamed from: c */
    private static void m488c(Context context, String str) {
        try {
            PreferenceManager.getDefaultSharedPreferences(context).edit().remove(str).commit();
        } catch (Throwable th) {
        }
    }

    /* renamed from: a */
    public static void m486a(Context context, String str, String str2) {
        try {
            String m343a = C0188e.m343a("1234567812345678A1F20E7=", str2);
            if (!TextUtils.isEmpty(str2) && TextUtils.isEmpty(m343a)) {
                C0158a.m242a(C0160c.f237c, C0160c.f247m, String.format("%s,%s", str, str2));
            }
            PreferenceManager.getDefaultSharedPreferences(context).edit().putString(str, m343a).commit();
        } catch (Throwable th) {
        }
    }

    /* renamed from: a */
    public static String m485a(Context context, String str) {
        try {
            String string = PreferenceManager.getDefaultSharedPreferences(context).getString(str, null);
            String m345b = !TextUtils.isEmpty(string) ? C0188e.m345b("1234567812345678A1F20E7=", string) : null;
            try {
                if (!TextUtils.isEmpty(string) && TextUtils.isEmpty(m345b)) {
                    C0158a.m242a(C0160c.f237c, C0160c.f246l, String.format("%s,%s", str, string));
                }
                return m345b;
            } catch (Exception e) {
                return m345b;
            }
        } catch (Exception e2) {
            return null;
        }
    }

    /* renamed from: a */
    private static String m484a() {
        return "1234567812345678A1F20E7=";
    }
}
