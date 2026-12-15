package com.alipay.sdk.packet.impl;

import com.alipay.sdk.packet.AbstractC0194d;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.alipay.sdk.packet.impl.b */
/* loaded from: classes.dex */
public final class C0197b extends AbstractC0194d {
    @Override // com.alipay.sdk.packet.AbstractC0194d
    /* renamed from: b */
    protected final String mo400b() {
        return "5.0.0";
    }

    @Override // com.alipay.sdk.packet.AbstractC0194d
    /* renamed from: a */
    protected final JSONObject mo399a() throws JSONException {
        return AbstractC0194d.m389a("sdkConfig", "obtain");
    }
}
