package com.alipay.android.phone.mrpc.core;

import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import org.apache.http.Header;
import org.apache.http.message.BasicHeader;

/* renamed from: com.alipay.android.phone.mrpc.core.q */
/* loaded from: classes.dex */
public final class C0097q extends AbstractC0084d {

    /* renamed from: g */
    private InterfaceC0094n f70g;

    public C0097q(InterfaceC0094n interfaceC0094n, Method method, int i, String str, byte[] bArr, boolean z) {
        super(method, i, str, bArr, "application/x-www-form-urlencoded", z);
        this.f70g = interfaceC0094n;
    }

    @Override // com.alipay.android.phone.mrpc.core.InterfaceC0077ac
    /* renamed from: a */
    public final Object mo25a() {
        C0102v c0102v = new C0102v(this.f70g.mo57a());
        c0102v.f89b = this.f45b;
        c0102v.f90c = this.f48e;
        c0102v.f92e = this.f49f;
        c0102v.m82a("id", String.valueOf(this.f47d));
        c0102v.m82a("operationType", this.f46c);
        c0102v.m82a("gzip", String.valueOf(this.f70g.mo60d()));
        c0102v.m83a(new BasicHeader("uuid", UUID.randomUUID().toString()));
        List<Header> list = this.f70g.mo59c().f51b;
        if (list != null && !list.isEmpty()) {
            Iterator<Header> it = list.iterator();
            while (it.hasNext()) {
                c0102v.m83a(it.next());
            }
        }
        new StringBuilder("threadid = ").append(Thread.currentThread().getId()).append("; ").append(c0102v.toString());
        try {
            C0076ab c0076ab = this.f70g.mo58b().mo43a(c0102v).get();
            if (c0076ab == null) {
                throw new C0083c((Integer) 9, "response is null");
            }
            return c0076ab.m24a();
        } catch (InterruptedException e) {
            throw new C0083c(13, "", e);
        } catch (CancellationException e2) {
            throw new C0083c(13, "", e2);
        } catch (ExecutionException e3) {
            Throwable cause = e3.getCause();
            if (cause == null || !(cause instanceof C0068a)) {
                throw new C0083c(9, "", e3);
            }
            C0068a c0068a = (C0068a) cause;
            int m15a = c0068a.m15a();
            switch (m15a) {
                case 1:
                    m15a = 2;
                    break;
                case 2:
                    m15a = 3;
                    break;
                case 3:
                    m15a = 4;
                    break;
                case 4:
                    m15a = 5;
                    break;
                case 5:
                    m15a = 6;
                    break;
                case 6:
                    m15a = 7;
                    break;
                case 7:
                    m15a = 8;
                    break;
                case 8:
                    m15a = 15;
                    break;
                case 9:
                    m15a = 16;
                    break;
            }
            throw new C0083c(Integer.valueOf(m15a), c0068a.m16b());
        }
    }
}
