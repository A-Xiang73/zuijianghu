package com.igexin.p056b.p057a.p063d;

import com.t4game.MathFP;
import java.util.HashMap;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/* renamed from: com.igexin.b.a.d.f */
/* loaded from: classes.dex */
final class C0489f {

    /* renamed from: g */
    volatile int f1306g;

    /* renamed from: i */
    final /* synthetic */ C0488e f1308i;

    /* renamed from: c */
    final ReentrantLock f1302c = new ReentrantLock();

    /* renamed from: a */
    final BlockingQueue f1300a = new SynchronousQueue();

    /* renamed from: b */
    final HashMap f1301b = new HashMap();

    /* renamed from: e */
    volatile long f1304e = TimeUnit.SECONDS.toNanos(60);

    /* renamed from: f */
    volatile int f1305f = 0;

    /* renamed from: d */
    ThreadFactory f1303d = new ThreadFactoryC0491h(this);

    /* renamed from: h */
    volatile int f1307h = MathFP.MAX_VALUE;

    public C0489f(C0488e c0488e) {
        this.f1308i = c0488e;
    }

    /* renamed from: a */
    final AbstractC0487d m1451a() {
        AbstractC0487d abstractC0487d;
        while (true) {
            try {
                abstractC0487d = this.f1306g > this.f1305f ? (AbstractC0487d) this.f1300a.poll(this.f1304e, TimeUnit.NANOSECONDS) : (AbstractC0487d) this.f1300a.take();
            } catch (InterruptedException e) {
            }
            if (abstractC0487d != null) {
                return abstractC0487d;
            }
            if (this.f1300a.isEmpty()) {
                return null;
            }
        }
    }

    /* renamed from: a */
    final void m1452a(AbstractC0487d abstractC0487d) {
        if (abstractC0487d == null) {
            throw new NullPointerException();
        }
        if (abstractC0487d.f1264L != 0) {
            ReentrantLock reentrantLock = this.f1302c;
            reentrantLock.lock();
            try {
                RunnableC0490g runnableC0490g = (RunnableC0490g) this.f1301b.get(Integer.valueOf(abstractC0487d.f1264L));
                if (runnableC0490g != null) {
                    runnableC0490g.f1309a.offer(abstractC0487d);
                    return;
                }
            } finally {
                reentrantLock.unlock();
            }
        }
        m1454b(abstractC0487d);
    }

    /* renamed from: a */
    final boolean m1453a(RunnableC0490g runnableC0490g) {
        ReentrantLock reentrantLock = this.f1302c;
        reentrantLock.lock();
        try {
            int i = this.f1306g - 1;
            this.f1306g = i;
            if (i == 0 && !this.f1300a.isEmpty()) {
                Thread m1458f = m1458f(null);
                if (m1458f != null) {
                    m1458f.start();
                }
            } else if (!runnableC0490g.f1309a.isEmpty()) {
                return true;
            }
            this.f1301b.remove(Integer.valueOf(runnableC0490g.f1312d));
            return false;
        } finally {
            reentrantLock.unlock();
        }
    }

    /* renamed from: b */
    final void m1454b(AbstractC0487d abstractC0487d) {
        if (this.f1306g >= this.f1305f || !m1455c(abstractC0487d)) {
            if (!this.f1300a.offer(abstractC0487d)) {
                if (!m1456d(abstractC0487d)) {
                }
            } else if (this.f1306g == 0) {
                m1457e(abstractC0487d);
            }
        }
    }

    /* renamed from: c */
    final boolean m1455c(AbstractC0487d abstractC0487d) {
        ReentrantLock reentrantLock = this.f1302c;
        reentrantLock.lock();
        try {
            Thread m1458f = this.f1306g < this.f1305f ? m1458f(abstractC0487d) : null;
            if (m1458f == null) {
                return false;
            }
            m1458f.start();
            return true;
        } finally {
            reentrantLock.unlock();
        }
    }

    /* renamed from: d */
    final boolean m1456d(AbstractC0487d abstractC0487d) {
        ReentrantLock reentrantLock = this.f1302c;
        reentrantLock.lock();
        try {
            Thread m1458f = this.f1306g < this.f1307h ? m1458f(abstractC0487d) : null;
            if (m1458f == null) {
                return false;
            }
            m1458f.start();
            return true;
        } finally {
            reentrantLock.unlock();
        }
    }

    /* renamed from: e */
    final void m1457e(AbstractC0487d abstractC0487d) {
        ReentrantLock reentrantLock = this.f1302c;
        reentrantLock.lock();
        try {
            Thread m1458f = (this.f1306g >= Math.max(this.f1305f, 1) || this.f1300a.isEmpty()) ? null : m1458f(null);
            if (m1458f != null) {
                m1458f.start();
            }
        } finally {
            reentrantLock.unlock();
        }
    }

    /* renamed from: f */
    final Thread m1458f(AbstractC0487d abstractC0487d) {
        RunnableC0490g runnableC0490g = new RunnableC0490g(this, abstractC0487d);
        if (abstractC0487d != null && abstractC0487d.f1264L != 0) {
            this.f1301b.put(Integer.valueOf(abstractC0487d.f1264L), runnableC0490g);
        }
        Thread newThread = this.f1303d.newThread(runnableC0490g);
        if (newThread != null) {
            this.f1306g++;
        }
        return newThread;
    }
}
