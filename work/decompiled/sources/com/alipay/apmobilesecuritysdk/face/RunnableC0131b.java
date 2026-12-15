package com.alipay.apmobilesecuritysdk.face;

import com.alipay.apmobilesecuritysdk.face.C0130a;
import com.alipay.apmobilesecuritysdk.face.C0130a.c;
import com.alipay.apmobilesecuritysdk.p005a.C0107a;
import com.alipay.apmobilesecuritysdk.p009d.C0119a;
import com.alipay.apmobilesecuritysdk.p011f.C0128b;
import com.alipay.sdk.cons.C0179b;
import java.util.HashMap;
import java.util.LinkedList;

/* renamed from: com.alipay.apmobilesecuritysdk.face.b */
/* loaded from: classes.dex */
final class RunnableC0131b implements Runnable {

    /* renamed from: a */
    final /* synthetic */ C0130a f169a;

    RunnableC0131b(C0130a c0130a) {
        this.f169a = c0130a;
    }

    @Override // java.lang.Runnable
    public final void run() {
        LinkedList linkedList;
        LinkedList linkedList2;
        while (true) {
            try {
                linkedList = this.f169a.f157f;
                if (linkedList.isEmpty()) {
                    return;
                }
                linkedList2 = this.f169a.f157f;
                C0130a.b bVar = (C0130a.b) linkedList2.pollFirst();
                if (bVar != null && !C0130a.this.f155d) {
                    C0130a.this.f155d = true;
                    try {
                        C0119a.m132a(C0130a.this.f154c);
                        int i = bVar.f158a;
                        C0119a.m134b();
                        HashMap hashMap = new HashMap();
                        hashMap.put(C0179b.f337c, bVar.f160c);
                        hashMap.put(C0179b.f341g, bVar.f159b);
                        C0119a.m132a(C0130a.this.f154c);
                        hashMap.put("umid", C0119a.m133a());
                        hashMap.put("userId", bVar.f161d);
                        C0134e.m184a(C0130a.this.f154c, hashMap);
                        if (bVar.f162e != null) {
                            C0130a.c cVar = C0130a.this.new c();
                            cVar.f166c = C0107a.m110b(C0130a.this.f154c);
                            cVar.f165b = C0107a.m105a(C0130a.this.f154c);
                            C0119a.m132a(C0130a.this.f154c);
                            cVar.f164a = C0119a.m133a();
                            cVar.f167d = C0128b.m168a(C0130a.this.f154c);
                            String str = "[*]result.apdid     = " + cVar.f166c;
                            String str2 = "[*]result.token     = " + cVar.f165b;
                            String str3 = "[*]result.umid      = " + cVar.f164a;
                            String str4 = "[*]result.clientKey = " + cVar.f167d;
                            C0130a.a aVar = bVar.f162e;
                        }
                        C0130a.this.f155d = false;
                    } catch (Throwable th) {
                        C0130a.this.f155d = false;
                        throw th;
                    }
                }
            } catch (Throwable th2) {
                return;
            } finally {
                C0130a.m178b(this.f169a);
            }
        }
    }
}
