package com.alipay.sdk.data;

import android.content.Context;
import android.text.TextUtils;
import com.alipay.sdk.sys.C0204b;
import com.alipay.sdk.util.C0214h;
import org.json.JSONObject;

/* renamed from: com.alipay.sdk.data.a */
/* loaded from: classes.dex */
public final class C0181a {

    /* renamed from: a */
    public static final int f359a = 3500;

    /* renamed from: b */
    public static final String f360b = "http://h5.m.taobao.com/trade/paySuccess.html?bizOrderId=$OrderId$&";

    /* renamed from: c */
    public static final int f361c = 1000;

    /* renamed from: d */
    public static final int f362d = 20000;

    /* renamed from: e */
    public static final String f363e = "alipay_cashier_dynamic_config";

    /* renamed from: f */
    public static final String f364f = "timeout";

    /* renamed from: g */
    public static final String f365g = "st_sdk_config";

    /* renamed from: h */
    public static final String f366h = "tbreturl";

    /* renamed from: k */
    private static C0181a f367k;

    /* renamed from: j */
    private int f369j = f359a;

    /* renamed from: i */
    public String f368i = f360b;

    /* renamed from: a */
    private static /* synthetic */ void m308a(C0181a c0181a) {
        try {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put(f364f, c0181a.m314a());
            jSONObject.put(f366h, c0181a.f368i);
            C0214h.m486a(C0204b.m426a().f447a, f363e, jSONObject.toString());
        } catch (Exception e) {
        }
    }

    /* renamed from: a */
    public final int m314a() {
        if (this.f369j < 1000 || this.f369j > 20000) {
            return f359a;
        }
        String str = "DynamicConfig::getJumpTimeout >" + this.f369j;
        return this.f369j;
    }

    /* renamed from: c */
    private String m311c() {
        return this.f368i;
    }

    /* renamed from: b */
    public static C0181a m310b() {
        if (f367k == null) {
            C0181a c0181a = new C0181a();
            f367k = c0181a;
            c0181a.m316a(C0214h.m485a(C0204b.m426a().f447a, f363e));
        }
        return f367k;
    }

    /* renamed from: d */
    private void m312d() {
        m316a(C0214h.m485a(C0204b.m426a().f447a, f363e));
    }

    /* renamed from: e */
    private void m313e() {
        try {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put(f364f, m314a());
            jSONObject.put(f366h, this.f368i);
            C0214h.m486a(C0204b.m426a().f447a, f363e, jSONObject.toString());
        } catch (Exception e) {
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: a */
    public final void m316a(String str) {
        if (!TextUtils.isEmpty(str)) {
            try {
                JSONObject optJSONObject = new JSONObject(str).optJSONObject(f365g);
                this.f369j = optJSONObject.optInt(f364f, f359a);
                this.f368i = optJSONObject.optString(f366h, f360b).trim();
            } catch (Throwable th) {
            }
        }
    }

    /* renamed from: a */
    public final void m315a(Context context) {
        new Thread(new RunnableC0182b(this, context)).start();
    }
}
