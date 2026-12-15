package com.alipay.sdk.sys;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.text.TextUtils;
import com.alipay.sdk.cons.C0178a;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.alipay.sdk.sys.a */
/* loaded from: classes.dex */
public final class C0203a {

    /* renamed from: a */
    public static final String f432a = "\"&";

    /* renamed from: b */
    public static final String f433b = "&";

    /* renamed from: c */
    public static final String f434c = "bizcontext=\"";

    /* renamed from: d */
    public static final String f435d = "bizcontext=";

    /* renamed from: e */
    public static final String f436e = "\"";

    /* renamed from: f */
    public static final String f437f = "appkey";

    /* renamed from: g */
    public static final String f438g = "ty";

    /* renamed from: h */
    public static final String f439h = "sv";

    /* renamed from: i */
    public static final String f440i = "an";

    /* renamed from: j */
    public static final String f441j = "av";

    /* renamed from: k */
    public static final String f442k = "sdk_start_time";

    /* renamed from: l */
    public static final String f443l = "UTF-8";

    /* renamed from: m */
    private String f444m;

    /* renamed from: n */
    private String f445n;

    public C0203a(Context context) {
        this.f444m = "";
        this.f445n = "";
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            this.f444m = packageInfo.versionName;
            this.f445n = packageInfo.packageName;
        } catch (Exception e) {
        }
    }

    /* renamed from: a */
    public final String m424a(String str) {
        if (TextUtils.isEmpty(str)) {
            return str;
        }
        if (!str.contains(f432a)) {
            return m422c(str);
        }
        return m423d(str);
    }

    /* renamed from: b */
    private static boolean m421b(String str) {
        return !str.contains(f432a);
    }

    /* renamed from: c */
    private String m422c(String str) {
        String str2;
        try {
            String m418a = m418a(str, f433b, f435d);
            if (TextUtils.isEmpty(m418a)) {
                str2 = str + f433b + m420a(f435d, "", true);
            } else {
                int indexOf = str.indexOf(m418a);
                str2 = str.substring(0, indexOf) + m419a(m418a, f435d, "", true) + str.substring(indexOf + m418a.length());
            }
            return str2;
        } catch (Throwable th) {
            return str;
        }
    }

    /* renamed from: d */
    private String m423d(String str) {
        try {
            String m418a = m418a(str, f432a, f434c);
            if (TextUtils.isEmpty(m418a)) {
                return str + f433b + m420a(f434c, f436e, false);
            }
            if (!m418a.endsWith(f436e)) {
                m418a = m418a + f436e;
            }
            int indexOf = str.indexOf(m418a);
            return str.substring(0, indexOf) + m419a(m418a, f434c, f436e, false) + str.substring(indexOf + m418a.length());
        } catch (Throwable th) {
            return str;
        }
    }

    /* renamed from: a */
    private static String m418a(String str, String str2, String str3) {
        if (TextUtils.isEmpty(str)) {
            return null;
        }
        String[] split = str.split(str2);
        for (int i = 0; i < split.length; i++) {
            if (!TextUtils.isEmpty(split[i]) && split[i].startsWith(str3)) {
                return split[i];
            }
        }
        return null;
    }

    /* renamed from: a */
    private String m420a(String str, String str2, boolean z) throws JSONException, UnsupportedEncodingException {
        String m425a = m425a("", "");
        if (z) {
            m425a = URLEncoder.encode(m425a, f443l);
        }
        return str + m425a + str2;
    }

    /* renamed from: a */
    public final String m425a(String str, String str2) {
        try {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put(f437f, C0178a.f322c);
            jSONObject.put(f438g, "and_lite");
            jSONObject.put(f439h, C0178a.f325f);
            jSONObject.put(f440i, this.f445n);
            jSONObject.put(f441j, this.f444m);
            jSONObject.put(f442k, System.currentTimeMillis());
            if (!TextUtils.isEmpty(str)) {
                jSONObject.put(str, str2);
            }
            return jSONObject.toString();
        } catch (Throwable th) {
            return "";
        }
    }

    /* renamed from: a */
    private String m419a(String str, String str2, String str3, boolean z) throws JSONException, UnsupportedEncodingException {
        String substring = str.substring(str2.length());
        String substring2 = substring.substring(0, substring.length() - str3.length());
        if (z) {
            substring2 = URLDecoder.decode(substring2, f443l);
        }
        JSONObject jSONObject = new JSONObject(substring2);
        if (!jSONObject.has(f437f)) {
            jSONObject.put(f437f, C0178a.f322c);
        }
        if (!jSONObject.has(f438g)) {
            jSONObject.put(f438g, "and_lite");
        }
        if (!jSONObject.has(f439h)) {
            jSONObject.put(f439h, C0178a.f325f);
        }
        if (!jSONObject.has(f440i)) {
            jSONObject.put(f440i, this.f445n);
        }
        if (!jSONObject.has(f441j)) {
            jSONObject.put(f441j, this.f444m);
        }
        if (!jSONObject.has(f442k)) {
            jSONObject.put(f442k, System.currentTimeMillis());
        }
        String jSONObject2 = jSONObject.toString();
        if (z) {
            jSONObject2 = URLEncoder.encode(jSONObject2, f443l);
        }
        return str2 + jSONObject2 + str3;
    }
}
