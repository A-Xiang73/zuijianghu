package com.alipay.sdk.authjs;

import com.igexin.sdk.PushConfig;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.alipay.sdk.authjs.a */
/* loaded from: classes.dex */
public final class C0172a {

    /* renamed from: a */
    public static final String f293a = "CallInfo";

    /* renamed from: b */
    public static final String f294b = "call";

    /* renamed from: c */
    public static final String f295c = "callback";

    /* renamed from: d */
    public static final String f296d = "bundleName";

    /* renamed from: e */
    public static final String f297e = "clientId";

    /* renamed from: f */
    public static final String f298f = "param";

    /* renamed from: g */
    public static final String f299g = "func";

    /* renamed from: h */
    public static final String f300h = "msgType";

    /* renamed from: i */
    public String f301i;

    /* renamed from: j */
    public String f302j;

    /* renamed from: k */
    public String f303k;

    /* renamed from: l */
    public String f304l;

    /* renamed from: m */
    public JSONObject f305m;

    /* renamed from: n */
    private boolean f306n = false;

    /* renamed from: com.alipay.sdk.authjs.a$a */
    public enum a {
        NONE_ERROR,
        FUNCTION_NOT_FOUND,
        INVALID_PARAMETER,
        RUNTIME_ERROR,
        NONE_PERMISS
    }

    /* renamed from: a */
    private static String m285a(a aVar) {
        switch (C0173b.f313a[aVar.ordinal()]) {
            case 1:
                return "function not found";
            case 2:
                return "invalid parameter";
            case 3:
                return "runtime error";
            default:
                return PushConfig.sdk_conf_debug_level;
        }
    }

    /* renamed from: a */
    private boolean m289a() {
        return this.f306n;
    }

    /* renamed from: a */
    private void m288a(boolean z) {
        this.f306n = z;
    }

    public C0172a(String str) {
        this.f304l = str;
    }

    /* renamed from: b */
    private String m290b() {
        return this.f301i;
    }

    /* renamed from: a */
    private void m286a(String str) {
        this.f301i = str;
    }

    /* renamed from: c */
    private String m292c() {
        return this.f302j;
    }

    /* renamed from: b */
    private void m291b(String str) {
        this.f302j = str;
    }

    /* renamed from: d */
    private String m294d() {
        return this.f303k;
    }

    /* renamed from: c */
    private void m293c(String str) {
        this.f303k = str;
    }

    /* renamed from: e */
    private String m296e() {
        return this.f304l;
    }

    /* renamed from: d */
    private void m295d(String str) {
        this.f304l = str;
    }

    /* renamed from: f */
    private JSONObject m297f() {
        return this.f305m;
    }

    /* renamed from: a */
    private void m287a(JSONObject jSONObject) {
        this.f305m = jSONObject;
    }

    /* renamed from: g */
    private String m298g() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put(f297e, this.f301i);
        jSONObject.put(f299g, this.f303k);
        jSONObject.put(f298f, this.f305m);
        jSONObject.put(f300h, this.f304l);
        return jSONObject.toString();
    }
}
