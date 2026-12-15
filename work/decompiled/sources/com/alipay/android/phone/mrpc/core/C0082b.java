package com.alipay.android.phone.mrpc.core;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/* renamed from: com.alipay.android.phone.mrpc.core.b */
/* loaded from: classes.dex */
public final class C0082b implements Serializable {

    /* renamed from: a */
    private static final long f38a = -6098125857367743614L;

    /* renamed from: b */
    private Map<String, String> f39b = new HashMap();

    /* renamed from: a */
    private Map<String, String> m30a() {
        return this.f39b;
    }

    /* renamed from: a */
    private void m31a(Map<String, String> map) {
        this.f39b = map;
    }

    /* renamed from: a */
    public final String m32a(String str) {
        return this.f39b.get(str);
    }

    /* renamed from: a */
    public final void m33a(String str, String str2) {
        this.f39b.put(str, str2);
    }
}
