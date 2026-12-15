package com.igexin.p016a.p018b.p022c;

import java.util.HashMap;
import java.util.Map;

/* renamed from: com.igexin.a.b.c.b */
/* loaded from: classes.dex */
public class C0307b {

    /* renamed from: a */
    public static C0307b f729a;

    /* renamed from: b */
    private Map f730b = new HashMap();

    /* renamed from: a */
    public static C0307b m899a() {
        if (f729a == null) {
            f729a = new C0307b();
        }
        return f729a;
    }

    /* renamed from: a */
    public C0306a m900a(String str) {
        return (C0306a) this.f730b.get(str);
    }

    /* renamed from: a */
    public void m901a(String str, C0306a c0306a) {
        this.f730b.put(str, c0306a);
    }
}
