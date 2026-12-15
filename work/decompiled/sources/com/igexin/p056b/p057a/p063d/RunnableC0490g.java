package com.igexin.p056b.p057a.p063d;

import android.os.PowerManager;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/* renamed from: com.igexin.b.a.d.g */
/* loaded from: classes.dex */
final class RunnableC0490g implements Runnable {

    /* renamed from: a */
    final BlockingQueue f1309a = new LinkedBlockingQueue();

    /* renamed from: b */
    AbstractC0487d f1310b;

    /* renamed from: c */
    AbstractC0487d f1311c;

    /* renamed from: d */
    volatile int f1312d;

    /* renamed from: e */
    PowerManager.WakeLock f1313e;

    /* renamed from: f */
    final /* synthetic */ C0489f f1314f;

    public RunnableC0490g(C0489f c0489f, AbstractC0487d abstractC0487d) {
        this.f1314f = c0489f;
        this.f1310b = abstractC0487d;
        this.f1313e = c0489f.f1308i.f1290p.newWakeLock(1, toString());
        this.f1313e.setReferenceCounted(false);
    }

    /* renamed from: a */
    public final void m1459a() {
        this.f1309a.clear();
        this.f1311c = null;
        this.f1313e = null;
    }

    /* renamed from: a */
    public final void m1460a(AbstractC0487d abstractC0487d) {
        abstractC0487d.m1426a(this.f1313e);
        if (this.f1312d == 0) {
            this.f1312d = abstractC0487d.f1264L;
        }
        boolean z = true;
        AbstractC0487d abstractC0487d2 = abstractC0487d;
        while (z) {
            if (abstractC0487d2.f1272U) {
                this.f1313e.acquire();
            }
            try {
                try {
                    abstractC0487d2.mo1046b();
                    abstractC0487d2.m1435t();
                    abstractC0487d2.m1437v();
                    if (abstractC0487d2.f1272U) {
                        this.f1313e.release();
                    }
                    if (!abstractC0487d2.f1258F) {
                        abstractC0487d2.mo1047c();
                    }
                    if (abstractC0487d2.f1277x || !abstractC0487d2.f1253A) {
                        z = false;
                        abstractC0487d2 = null;
                    }
                } catch (Exception e) {
                    abstractC0487d2.f1258F = true;
                    abstractC0487d2.f1266N = e;
                    abstractC0487d2.m1438w();
                    abstractC0487d2.m1431p();
                    this.f1314f.f1308i.m1446a(abstractC0487d2);
                    this.f1314f.f1308i.m1449g();
                    if (abstractC0487d2.f1272U) {
                        this.f1313e.release();
                    }
                    if (!abstractC0487d2.f1258F) {
                        abstractC0487d2.mo1047c();
                    }
                    if (abstractC0487d2.f1277x || !abstractC0487d2.f1253A) {
                        z = false;
                        abstractC0487d2 = null;
                    }
                }
            } catch (Throwable th) {
                if (abstractC0487d2.f1272U) {
                    this.f1313e.release();
                }
                if (!abstractC0487d2.f1258F) {
                    abstractC0487d2.mo1047c();
                }
                if (abstractC0487d2.f1277x || !abstractC0487d2.f1253A) {
                    throw th;
                }
            }
        }
    }

    /* renamed from: b */
    final AbstractC0487d m1461b() {
        AbstractC0487d abstractC0487d;
        while (this.f1312d != 0) {
            try {
                abstractC0487d = (AbstractC0487d) this.f1309a.poll(this.f1314f.f1304e, TimeUnit.NANOSECONDS);
            } catch (InterruptedException e) {
            }
            if (abstractC0487d != null) {
                return abstractC0487d;
            }
            if (this.f1309a.isEmpty()) {
                ReentrantLock reentrantLock = this.f1314f.f1302c;
                reentrantLock.lock();
                try {
                    if (this.f1309a.isEmpty()) {
                        this.f1314f.f1301b.remove(Integer.valueOf(this.f1312d));
                        this.f1311c.mo1049e();
                        this.f1312d = 0;
                        reentrantLock.unlock();
                        return null;
                    }
                } finally {
                    reentrantLock.unlock();
                }
            } else {
                continue;
            }
        }
        return null;
    }

    @Override // java.lang.Runnable
    public final void run() {
        boolean z = true;
        while (z) {
            try {
                AbstractC0487d abstractC0487d = this.f1310b;
                this.f1310b = null;
                while (true) {
                    if (abstractC0487d == null) {
                        abstractC0487d = m1461b();
                        if (abstractC0487d == null && (abstractC0487d = this.f1314f.m1451a()) == null) {
                            break;
                        }
                    }
                    this.f1311c = null;
                    m1460a(abstractC0487d);
                    this.f1311c = abstractC0487d;
                    abstractC0487d = null;
                }
                z = this.f1314f.m1453a(this);
                if (!z) {
                    m1459a();
                }
            } catch (Exception e) {
                z = this.f1314f.m1453a(this);
                if (!z) {
                    m1459a();
                }
            } catch (Throwable th) {
                if (!this.f1314f.m1453a(this)) {
                    m1459a();
                }
                throw th;
            }
        }
    }
}
