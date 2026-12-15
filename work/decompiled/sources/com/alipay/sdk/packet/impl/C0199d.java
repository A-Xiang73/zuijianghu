package com.alipay.sdk.packet.impl;

import android.content.Context;
import com.alipay.sdk.packet.AbstractC0194d;
import com.alipay.sdk.packet.C0192b;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.apache.http.Header;
import org.apache.http.message.BasicHeader;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.alipay.sdk.packet.impl.d */
/* loaded from: classes.dex */
public final class C0199d extends AbstractC0194d {

    /* renamed from: t */
    public static final String f423t = "log_v";

    @Override // com.alipay.sdk.packet.AbstractC0194d
    /* renamed from: a */
    protected final List<Header> mo398a(boolean z, String str) {
        ArrayList arrayList = new ArrayList();
        arrayList.add(new BasicHeader(AbstractC0194d.f401a, String.valueOf(z)));
        arrayList.add(new BasicHeader(AbstractC0194d.f404d, "application/octet-stream"));
        arrayList.add(new BasicHeader(AbstractC0194d.f407g, "CBC"));
        return arrayList;
    }

    @Override // com.alipay.sdk.packet.AbstractC0194d
    /* renamed from: c */
    protected final String mo401c() throws JSONException {
        HashMap hashMap = new HashMap();
        hashMap.put(AbstractC0194d.f409i, "/sdk/log");
        hashMap.put(AbstractC0194d.f410j, "1.0.0");
        HashMap hashMap2 = new HashMap();
        hashMap2.put(f423t, "1.0");
        return m387a((HashMap<String, String>) hashMap, (HashMap<String, String>) hashMap2);
    }

    @Override // com.alipay.sdk.packet.AbstractC0194d
    /* renamed from: a */
    protected final JSONObject mo399a() throws JSONException {
        return null;
    }

    @Override // com.alipay.sdk.packet.AbstractC0194d
    /* renamed from: a */
    protected final String mo397a(String str, JSONObject jSONObject) {
        return str;
    }

    @Override // com.alipay.sdk.packet.AbstractC0194d
    /* renamed from: a */
    public final C0192b mo395a(Context context, String str) throws Throwable {
        return m396a(context, str, "http://mcgw.alipay.com/sdklog.do", true);
    }
}
