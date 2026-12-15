package com.alipay.android.phone.mrpc.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import org.apache.http.Header;

/* renamed from: com.alipay.android.phone.mrpc.core.v */
/* loaded from: classes.dex */
public final class C0102v extends AbstractC0075aa {

    /* renamed from: a */
    String f88a;

    /* renamed from: b */
    byte[] f89b;

    /* renamed from: e */
    boolean f92e;

    /* renamed from: d */
    ArrayList<Header> f91d = new ArrayList<>();

    /* renamed from: h */
    private Map<String, String> f93h = new HashMap();

    /* renamed from: c */
    String f90c = "application/x-www-form-urlencoded";

    public C0102v(String str) {
        this.f88a = str;
    }

    /* renamed from: a */
    private void m73a(boolean z) {
        this.f92e = z;
    }

    /* renamed from: a */
    private void m74a(byte[] bArr) {
        this.f89b = bArr;
    }

    /* renamed from: b */
    private String m75b() {
        return this.f88a;
    }

    /* renamed from: b */
    private void m76b(String str) {
        this.f90c = str;
    }

    /* renamed from: c */
    private byte[] m77c() {
        return this.f89b;
    }

    /* renamed from: d */
    private String m78d() {
        return this.f90c;
    }

    /* renamed from: e */
    private ArrayList<Header> m79e() {
        return this.f91d;
    }

    /* renamed from: f */
    private boolean m80f() {
        return this.f92e;
    }

    /* renamed from: a */
    public final String m81a(String str) {
        if (this.f93h == null) {
            return null;
        }
        return this.f93h.get(str);
    }

    /* renamed from: a */
    public final void m82a(String str, String str2) {
        if (this.f93h == null) {
            this.f93h = new HashMap();
        }
        this.f93h.put(str, str2);
    }

    /* renamed from: a */
    public final void m83a(Header header) {
        this.f91d.add(header);
    }

    public final boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj != null && getClass() == obj.getClass()) {
            C0102v c0102v = (C0102v) obj;
            if (this.f89b == null) {
                if (c0102v.f89b != null) {
                    return false;
                }
            } else if (!this.f89b.equals(c0102v.f89b)) {
                return false;
            }
            if (this.f88a == null) {
                if (c0102v.f88a != null) {
                    return false;
                }
            } else if (!this.f88a.equals(c0102v.f88a)) {
                return false;
            }
            return true;
        }
        return false;
    }

    public final int hashCode() {
        int i = 1;
        if (this.f93h != null && this.f93h.containsKey("id")) {
            i = this.f93h.get("id").hashCode() + 31;
        }
        return (i * 31) + (this.f88a == null ? 0 : this.f88a.hashCode());
    }

    public final String toString() {
        return String.format("Url : %s,HttpHeader: %s", this.f88a, this.f91d);
    }
}
