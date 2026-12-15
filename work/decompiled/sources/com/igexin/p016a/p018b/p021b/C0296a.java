package com.igexin.p016a.p018b.p021b;

import android.os.Build;
import com.alipay.sdk.packet.AbstractC0194d;
import com.alipay.security.mobile.module.deviceinfo.constant.C0249a;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.sdk.PushConfig;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.b.a */
/* loaded from: classes.dex */
public class C0296a {

    /* renamed from: f */
    public String f665f = "open";

    /* renamed from: e */
    public String f664e = PushConfig.sdk_conf_version;

    /* renamed from: b */
    public String f661b = C0343g.f863w;

    /* renamed from: c */
    public String f662c = C0343g.f862v;

    /* renamed from: d */
    public String f663d = C0343g.f865y;

    /* renamed from: i */
    public String f668i = C0343g.f866z;

    /* renamed from: a */
    public String f660a = C0343g.f864x;

    /* renamed from: h */
    public String f667h = "ANDROID";

    /* renamed from: j */
    public String f669j = C0249a.f563a + Build.VERSION.RELEASE;

    /* renamed from: k */
    public String f670k = "MDP";

    /* renamed from: g */
    public String f666g = C0343g.f810A;

    /* renamed from: l */
    public long f671l = System.currentTimeMillis();

    /* renamed from: a */
    public static String m809a(C0296a c0296a) {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("model", c0296a.f660a == null ? "" : c0296a.f660a);
        jSONObject.put("sim", c0296a.f661b == null ? "" : c0296a.f661b);
        jSONObject.put("imei", c0296a.f662c == null ? "" : c0296a.f662c);
        jSONObject.put("mac", c0296a.f663d == null ? "" : c0296a.f663d);
        jSONObject.put("version", c0296a.f664e == null ? "" : c0296a.f664e);
        jSONObject.put("channelid", c0296a.f665f == null ? "" : c0296a.f665f);
        jSONObject.put(AbstractC0194d.f416p, "ANDROID");
        jSONObject.put("app", c0296a.f670k == null ? "" : c0296a.f670k);
        jSONObject.put("deviceid", "ANDROID-" + (c0296a.f666g == null ? "" : c0296a.f666g));
        jSONObject.put("system_version", c0296a.f669j == null ? "" : c0296a.f669j);
        jSONObject.put("cell", c0296a.f668i == null ? "" : c0296a.f668i);
        JSONObject jSONObject2 = new JSONObject();
        jSONObject2.put("action", "addphoneinfo");
        jSONObject2.put("id", String.valueOf(c0296a.f671l));
        jSONObject2.put("info", jSONObject);
        return jSONObject2.toString();
    }
}
