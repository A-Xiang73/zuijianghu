package com.alipay.android.phone.mrpc.core;

import android.content.Context;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;
import com.alipay.security.mobile.module.deviceinfo.constant.C0249a;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/* renamed from: com.alipay.android.phone.mrpc.core.s */
/* loaded from: classes.dex */
public final class C0099s implements InterfaceC0086f {

    /* renamed from: b */
    private static C0099s f76b = null;

    /* renamed from: i */
    private static final ThreadFactory f77i = new ThreadFactoryC0101u();

    /* renamed from: a */
    Context f78a;

    /* renamed from: e */
    private long f81e;

    /* renamed from: f */
    private long f82f;

    /* renamed from: g */
    private long f83g;

    /* renamed from: h */
    private int f84h;

    /* renamed from: d */
    private C0089i f80d = C0089i.m45a(C0249a.f563a);

    /* renamed from: c */
    private ThreadPoolExecutor f79c = new ThreadPoolExecutor(10, 11, 3, TimeUnit.SECONDS, new ArrayBlockingQueue(20), f77i, new ThreadPoolExecutor.CallerRunsPolicy());

    private C0099s(Context context) {
        this.f78a = context;
        try {
            this.f79c.allowCoreThreadTimeOut(true);
        } catch (Exception e) {
        }
        CookieSyncManager.createInstance(this.f78a);
        CookieManager.getInstance().setAcceptCookie(true);
    }

    /* renamed from: a */
    public static final C0099s m67a(Context context) {
        return f76b != null ? f76b : m68b(context);
    }

    /* renamed from: b */
    private static final synchronized C0099s m68b(Context context) {
        C0099s c0099s;
        synchronized (C0099s.class) {
            if (f76b != null) {
                c0099s = f76b;
            } else {
                c0099s = new C0099s(context);
                f76b = c0099s;
            }
        }
        return c0099s;
    }

    /* renamed from: a */
    public final C0089i m69a() {
        return this.f80d;
    }

    @Override // com.alipay.android.phone.mrpc.core.InterfaceC0086f
    /* renamed from: a */
    public final Future<C0076ab> mo43a(AbstractC0075aa abstractC0075aa) {
        if (C0106z.m104a(this.f78a)) {
            String str = "HttpManager" + hashCode() + ": Active Task = %d, Completed Task = %d, All Task = %d,Avarage Speed = %d KB/S, Connetct Time = %d ms, All data size = %d bytes, All enqueueConnect time = %d ms, All socket time = %d ms, All request times = %d times";
            Object[] objArr = new Object[9];
            objArr[0] = Integer.valueOf(this.f79c.getActiveCount());
            objArr[1] = Long.valueOf(this.f79c.getCompletedTaskCount());
            objArr[2] = Long.valueOf(this.f79c.getTaskCount());
            objArr[3] = Long.valueOf(this.f83g == 0 ? 0L : ((this.f81e * 1000) / this.f83g) >> 10);
            objArr[4] = Long.valueOf(this.f84h == 0 ? 0L : this.f82f / this.f84h);
            objArr[5] = Long.valueOf(this.f81e);
            objArr[6] = Long.valueOf(this.f82f);
            objArr[7] = Long.valueOf(this.f83g);
            objArr[8] = Integer.valueOf(this.f84h);
            String.format(str, objArr);
        }
        CallableC0104x callableC0104x = new CallableC0104x(this, (C0102v) abstractC0075aa);
        C0100t c0100t = new C0100t(this, callableC0104x, callableC0104x);
        this.f79c.execute(c0100t);
        return c0100t;
    }

    /* renamed from: a */
    public final void m70a(long j) {
        this.f81e += j;
    }

    /* renamed from: b */
    public final void m71b(long j) {
        this.f82f += j;
        this.f84h++;
    }

    /* renamed from: c */
    public final void m72c(long j) {
        this.f83g += j;
    }
}
