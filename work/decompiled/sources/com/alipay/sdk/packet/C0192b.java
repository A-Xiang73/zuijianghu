package com.alipay.sdk.packet;

import android.text.TextUtils;
import org.json.JSONObject;

/* renamed from: com.alipay.sdk.packet.b */
/* loaded from: classes.dex */
public final class C0192b {

    /* renamed from: a */
    String f397a;

    /* renamed from: b */
    public String f398b;

    public C0192b(String str, String str2) {
        this.f397a = str;
        this.f398b = str2;
    }

    /* renamed from: b */
    private String m378b() {
        return this.f397a;
    }

    /* renamed from: a */
    private void m377a(String str) {
        this.f397a = str;
    }

    /* renamed from: c */
    private String m380c() {
        return this.f398b;
    }

    /* renamed from: b */
    private void m379b(String str) {
        this.f398b = str;
    }

    /* renamed from: a */
    public final JSONObject m381a() {
        if (TextUtils.isEmpty(this.f398b)) {
            return null;
        }
        try {
            return new JSONObject(this.f398b);
        } catch (Exception e) {
            return null;
        }
    }

    public final String toString() {
        return "\nenvelop:" + this.f397a + "\nbody:" + this.f398b;
    }
}
