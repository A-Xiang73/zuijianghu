package com.alipay.apmobilesecuritysdk.face;

import android.content.Context;
import com.alipay.apmobilesecuritysdk.p005a.C0107a;
import com.alipay.apmobilesecuritysdk.p009d.C0119a;
import com.alipay.apmobilesecuritysdk.p009d.C0120b;
import com.alipay.apmobilesecuritysdk.p011f.C0128b;
import com.alipay.sdk.cons.C0179b;
import com.alipay.security.mobile.module.commonutils.C0232a;
import com.alipay.security.mobile.module.p012a.p013a.C0222a;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

/* renamed from: com.alipay.apmobilesecuritysdk.face.a */
/* loaded from: classes.dex */
public final class C0130a {

    /* renamed from: a */
    private static C0130a f152a;

    /* renamed from: b */
    private static Object f153b = new Object();

    /* renamed from: c */
    private Context f154c;

    /* renamed from: e */
    private Thread f156e;

    /* renamed from: d */
    private volatile boolean f155d = false;

    /* renamed from: f */
    private LinkedList<b> f157f = new LinkedList<>();

    /* renamed from: com.alipay.apmobilesecuritysdk.face.a$a */
    public interface a {
        /* renamed from: a */
        void m182a();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: com.alipay.apmobilesecuritysdk.face.a$b */
    class b {

        /* renamed from: a */
        int f158a = 0;

        /* renamed from: b */
        String f159b;

        /* renamed from: c */
        String f160c;

        /* renamed from: d */
        String f161d;

        /* renamed from: e */
        a f162e;

        public b(String str, String str2, String str3) {
            this.f161d = str3;
            if (C0232a.m556a(str)) {
                this.f159b = C0120b.m135a(C0130a.this.f154c);
            } else {
                this.f159b = str;
            }
            String str4 = "Utdid = " + this.f159b;
            this.f160c = str2;
            this.f162e = null;
        }

        /* renamed from: a */
        private void m183a() {
            if (C0130a.this.f155d) {
                return;
            }
            C0130a.this.f155d = true;
            try {
                C0119a.m132a(C0130a.this.f154c);
                int i = this.f158a;
                C0119a.m134b();
                HashMap hashMap = new HashMap();
                hashMap.put(C0179b.f337c, this.f160c);
                hashMap.put(C0179b.f341g, this.f159b);
                C0119a.m132a(C0130a.this.f154c);
                hashMap.put("umid", C0119a.m133a());
                hashMap.put("userId", this.f161d);
                C0134e.m184a(C0130a.this.f154c, hashMap);
                if (this.f162e != null) {
                    c cVar = C0130a.this.new c();
                    cVar.f166c = C0107a.m110b(C0130a.this.f154c);
                    cVar.f165b = C0107a.m105a(C0130a.this.f154c);
                    C0119a.m132a(C0130a.this.f154c);
                    cVar.f164a = C0119a.m133a();
                    cVar.f167d = C0128b.m168a(C0130a.this.f154c);
                    String str = "[*]result.apdid     = " + cVar.f166c;
                    String str2 = "[*]result.token     = " + cVar.f165b;
                    String str3 = "[*]result.umid      = " + cVar.f164a;
                    String str4 = "[*]result.clientKey = " + cVar.f167d;
                    a aVar = this.f162e;
                }
                C0130a.this.f155d = false;
            } catch (Throwable th) {
                C0130a.this.f155d = false;
                throw th;
            }
        }
    }

    /* renamed from: com.alipay.apmobilesecuritysdk.face.a$c */
    public class c {

        /* renamed from: a */
        public String f164a;

        /* renamed from: b */
        public String f165b;

        /* renamed from: c */
        public String f166c;

        /* renamed from: d */
        public String f167d;

        public c() {
        }
    }

    private C0130a(Context context) {
        this.f154c = context;
    }

    /* renamed from: a */
    public static C0130a m173a(Context context) {
        C0130a c0130a;
        synchronized (f153b) {
            if (f152a == null) {
                f152a = new C0130a(context);
            }
            c0130a = f152a;
        }
        return c0130a;
    }

    /* renamed from: a */
    private String m174a() {
        return C0107a.m105a(this.f154c);
    }

    /* renamed from: b */
    private c m177b() {
        c cVar = new c();
        try {
            long currentTimeMillis = System.currentTimeMillis();
            cVar.f165b = C0107a.m105a(this.f154c);
            String str = "getLocalApdidToken spend " + (System.currentTimeMillis() - currentTimeMillis) + " ms";
            cVar.f166c = C0107a.m110b(this.f154c);
            C0119a.m132a(this.f154c);
            cVar.f164a = C0119a.m133a();
            cVar.f167d = C0128b.m168a(this.f154c);
        } catch (Throwable th) {
        }
        return cVar;
    }

    /* renamed from: b */
    static /* synthetic */ Thread m178b(C0130a c0130a) {
        c0130a.f156e = null;
        return null;
    }

    /* renamed from: a */
    public final void m181a(Map<String, String> map) {
        String m555a = C0232a.m555a(map, C0179b.f341g, "");
        String m555a2 = C0232a.m555a(map, C0179b.f337c, "");
        String m555a3 = C0232a.m555a(map, "userId", "");
        C0222a.m528a("https://mobilegw.alipay.com/mgw.htm");
        this.f157f.addLast(new b(m555a, m555a2, m555a3));
        if (this.f156e == null) {
            this.f156e = new Thread(new RunnableC0131b(this));
            this.f156e.setUncaughtExceptionHandler(new C0132c(this));
            this.f156e.start();
        }
    }
}
