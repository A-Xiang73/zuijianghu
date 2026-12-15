package com.alipay.sdk.tid;

import android.content.Context;
import android.text.TextUtils;
import com.alipay.sdk.sys.C0204b;
import com.alipay.sdk.util.C0207a;

/* renamed from: com.alipay.sdk.tid.b */
/* loaded from: classes.dex */
public final class C0206b {

    /* renamed from: c */
    private static C0206b f451c;

    /* renamed from: a */
    public String f452a;

    /* renamed from: b */
    public String f453b;

    private C0206b() {
    }

    /* renamed from: b */
    private String m448b() {
        return this.f452a;
    }

    /* renamed from: a */
    private void m447a(String str) {
        this.f452a = str;
    }

    /* renamed from: c */
    private String m450c() {
        return this.f453b;
    }

    /* renamed from: b */
    private void m449b(String str) {
        this.f453b = str;
    }

    /* renamed from: a */
    private void m446a(Context context) {
        C0205a c0205a = new C0205a(context);
        try {
            c0205a.m442a(C0207a.m454a(context).m461a(), C0207a.m454a(context).m462b(), this.f452a, this.f453b);
        } catch (Exception e) {
        } finally {
            c0205a.close();
        }
    }

    /* renamed from: d */
    private boolean m451d() {
        return TextUtils.isEmpty(this.f452a);
    }

    /* renamed from: a */
    public static synchronized C0206b m445a() {
        C0206b c0206b;
        synchronized (C0206b.class) {
            if (f451c == null) {
                f451c = new C0206b();
                Context context = C0204b.m426a().f447a;
                C0205a c0205a = new C0205a(context);
                String m461a = C0207a.m454a(context).m461a();
                String m462b = C0207a.m454a(context).m462b();
                f451c.f452a = c0205a.m443b(m461a, m462b);
                f451c.f453b = c0205a.m444c(m461a, m462b);
                if (TextUtils.isEmpty(f451c.f453b)) {
                    C0206b c0206b2 = f451c;
                    String hexString = Long.toHexString(System.currentTimeMillis());
                    if (hexString.length() > 10) {
                        hexString = hexString.substring(hexString.length() - 10);
                    }
                    c0206b2.f453b = hexString;
                }
                c0205a.m442a(m461a, m462b, f451c.f452a, f451c.f453b);
            }
            c0206b = f451c;
        }
        return c0206b;
    }

    /* renamed from: e */
    private static void m452e() {
        Context context = C0204b.m426a().f447a;
        String m461a = C0207a.m454a(context).m461a();
        String m462b = C0207a.m454a(context).m462b();
        C0205a c0205a = new C0205a(context);
        c0205a.m441a(m461a, m462b);
        c0205a.close();
    }

    /* renamed from: f */
    private static String m453f() {
        String hexString = Long.toHexString(System.currentTimeMillis());
        if (hexString.length() > 10) {
            return hexString.substring(hexString.length() - 10);
        }
        return hexString;
    }
}
