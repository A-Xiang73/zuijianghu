package com.alipay.apmobilesecuritysdk.p005a;

import android.content.Context;
import com.alipay.apmobilesecuritysdk.p005a.p006a.C0108a;
import com.alipay.apmobilesecuritysdk.p008c.C0118e;
import com.alipay.apmobilesecuritysdk.p010e.C0121a;
import com.alipay.apmobilesecuritysdk.p010e.C0122b;
import com.alipay.apmobilesecuritysdk.p010e.C0125e;
import com.alipay.apmobilesecuritysdk.p010e.C0126f;
import com.alipay.apmobilesecuritysdk.p011f.C0128b;
import com.alipay.security.mobile.module.commonutils.C0232a;
import com.alipay.security.mobile.module.commonutils.C0245d;
import com.alipay.security.mobile.module.deviceinfo.constant.C0249a;
import com.alipay.security.mobile.module.p012a.C0231d;
import com.alipay.security.mobile.module.p012a.p014b.C0224a;
import com.alipay.security.mobile.module.p012a.p014b.C0226c;
import com.alipay.security.mobile.module.p012a.p014b.C0227d;
import com.igexin.getuiext.data.Consts;
import java.util.Map;

/* renamed from: com.alipay.apmobilesecuritysdk.a.a */
/* loaded from: classes.dex */
public final class C0107a {

    /* renamed from: b */
    private static boolean f118b = false;

    /* renamed from: a */
    private final Context f119a;

    public C0107a(Context context) {
        this.f119a = context;
    }

    /* renamed from: a */
    public static String m105a(Context context) {
        C0122b m137a;
        String str = "";
        try {
            String m166b = C0126f.m166b();
            if (!C0232a.m556a(m166b) || (m137a = C0121a.m137a(context)) == null || C0232a.m556a(m137a.f142c)) {
                return m166b;
            }
            str = m137a.f142c;
            C0126f.m164a(m137a);
            return str;
        } catch (Throwable th) {
            return str;
        }
    }

    /* renamed from: a */
    static /* synthetic */ void m106a(C0107a c0107a, String str, String str2, String str3) {
        try {
            C0224a mo550a = C0231d.m554a(c0107a.f119a).mo550a(C0249a.f563a, str, str2, str3);
            if (mo550a.f515c) {
                C0125e.m156a(c0107a.f119a, mo550a.f514b, mo550a.f513a);
            }
        } catch (Throwable th) {
            C0245d.m610a(th);
        } finally {
            m107a(false);
        }
    }

    /* renamed from: a */
    private static synchronized void m107a(boolean z) {
        synchronized (C0107a.class) {
            f118b = z;
        }
    }

    /* renamed from: a */
    private static synchronized boolean m108a() {
        boolean z;
        synchronized (C0107a.class) {
            z = f118b;
        }
        return z;
    }

    /* renamed from: b */
    private C0226c m109b(Map<String, String> map) {
        String str;
        String str2;
        String str3;
        String str4;
        String str5;
        try {
            Context context = this.f119a;
            C0227d c0227d = new C0227d();
            String m555a = C0232a.m555a(map, "umid", "");
            C0122b m139b = C0121a.m139b(context);
            if (m139b != null) {
                String str6 = m139b.f142c;
                String str7 = m139b.f140a;
                str = m139b.f143d;
                str3 = str6;
                str2 = str7;
            } else {
                str = "";
                str2 = "";
                str3 = "";
            }
            C0122b m136a = C0121a.m136a();
            String str8 = m136a != null ? m136a.f140a : "";
            if (C0232a.m556a(str2) && C0232a.m556a(str8)) {
                str4 = C0108a.m116b(context);
                str5 = C0108a.m112a();
            } else {
                String str9 = str8;
                str4 = str2;
                str5 = str9;
            }
            c0227d.f524a = C0249a.f563a;
            c0227d.f527d = str4;
            c0227d.f526c = str5;
            c0227d.f528e = str3;
            c0227d.f529f = m555a;
            c0227d.f531h = str;
            c0227d.f530g = Consts.BITYPE_RECOMMEND;
            c0227d.f532i = C0118e.m128a(context, map);
            return C0231d.m554a(this.f119a).mo551a(c0227d);
        } catch (Throwable th) {
            C0245d.m610a(th);
            return null;
        }
    }

    /* renamed from: b */
    public static String m110b(Context context) {
        String str = "";
        try {
            str = C0126f.m163a();
            if (C0232a.m556a(str)) {
                C0122b m137a = C0121a.m137a(context);
                if (m137a == null || C0232a.m556a(m137a.f140a)) {
                    str = C0108a.m113a(context);
                    if (C0232a.m556a(str)) {
                        str = C0128b.m168a(context);
                        if (!C0232a.m556a(str)) {
                        }
                    }
                } else {
                    C0126f.m164a(m137a);
                    str = m137a.f140a;
                }
            }
        } catch (Throwable th) {
        }
        return str;
    }

    /* JADX WARN: Removed duplicated region for block: B:61:0x0191  */
    /* JADX WARN: Removed duplicated region for block: B:77:0x0295 A[Catch: Throwable -> 0x01b9, TRY_ENTER, TRY_LEAVE, TryCatch #4 {Throwable -> 0x01b9, blocks: (B:59:0x017a, B:63:0x0194, B:65:0x019a, B:68:0x01a2, B:71:0x01aa, B:77:0x0295), top: B:58:0x017a }] */
    /* renamed from: a */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final java.lang.String m111a(java.util.Map<java.lang.String, java.lang.String> r14) {
        /*
            Method dump skipped, instructions count: 682
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.alipay.apmobilesecuritysdk.p005a.C0107a.m111a(java.util.Map):java.lang.String");
    }
}
