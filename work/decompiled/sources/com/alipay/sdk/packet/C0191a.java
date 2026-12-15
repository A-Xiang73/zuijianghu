package com.alipay.sdk.packet;

import android.text.TextUtils;
import com.alipay.sdk.app.statistic.C0160c;
import com.alipay.sdk.sys.C0203a;

/* renamed from: com.alipay.sdk.packet.a */
/* loaded from: classes.dex */
public final class C0191a {
    /* renamed from: a */
    public static String m371a(String str) {
        if (TextUtils.isEmpty(str)) {
            return "";
        }
        String[] split = str.split(C0203a.f433b);
        if (split.length == 0) {
            return "";
        }
        String str2 = null;
        String str3 = null;
        String str4 = null;
        String str5 = null;
        for (String str6 : split) {
            if (TextUtils.isEmpty(str5)) {
                str5 = !str6.contains("biz_type") ? null : m375e(str6);
            }
            if (TextUtils.isEmpty(str4)) {
                str4 = !str6.contains("biz_no") ? null : m375e(str6);
            }
            if (TextUtils.isEmpty(str3)) {
                str3 = (!str6.contains(C0160c.f251q) || str6.startsWith(C0160c.f250p)) ? null : m375e(str6);
            }
            if (TextUtils.isEmpty(str2)) {
                str2 = !str6.contains("app_userid") ? null : m375e(str6);
            }
        }
        StringBuilder sb = new StringBuilder();
        if (!TextUtils.isEmpty(str5)) {
            sb.append("biz_type=" + str5 + ";");
        }
        if (!TextUtils.isEmpty(str4)) {
            sb.append("biz_no=" + str4 + ";");
        }
        if (!TextUtils.isEmpty(str3)) {
            sb.append("trade_no=" + str3 + ";");
        }
        if (!TextUtils.isEmpty(str2)) {
            sb.append("app_userid=" + str2 + ";");
        }
        String sb2 = sb.toString();
        if (sb2.endsWith(";")) {
            return sb2.substring(0, sb2.length() - 1);
        }
        return sb2;
    }

    /* renamed from: b */
    private static String m372b(String str) {
        if (str.contains("biz_type")) {
            return m375e(str);
        }
        return null;
    }

    /* renamed from: c */
    private static String m373c(String str) {
        if (str.contains("biz_no")) {
            return m375e(str);
        }
        return null;
    }

    /* renamed from: d */
    private static String m374d(String str) {
        if (!str.contains(C0160c.f251q) || str.startsWith(C0160c.f250p)) {
            return null;
        }
        return m375e(str);
    }

    /* renamed from: e */
    private static String m375e(String str) {
        String[] split = str.split("=");
        if (split.length <= 1) {
            return null;
        }
        String str2 = split[1];
        return str2.contains(C0203a.f436e) ? str2.replaceAll(C0203a.f436e, "") : str2;
    }

    /* renamed from: f */
    private static String m376f(String str) {
        if (str.contains("app_userid")) {
            return m375e(str);
        }
        return null;
    }
}
