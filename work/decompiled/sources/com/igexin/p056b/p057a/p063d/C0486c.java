package com.igexin.p056b.p057a.p063d;

import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/* renamed from: com.igexin.b.a.d.c */
/* loaded from: classes.dex */
public class C0486c {

    /* renamed from: h */
    static final /* synthetic */ boolean f1244h;

    /* renamed from: c */
    final TreeSet f1247c;

    /* renamed from: e */
    int f1249e;

    /* renamed from: f */
    C0488e f1250f;

    /* renamed from: a */
    final transient ReentrantLock f1245a = new ReentrantLock();

    /* renamed from: b */
    final transient Condition f1246b = this.f1245a.newCondition();

    /* renamed from: d */
    final AtomicInteger f1248d = new AtomicInteger(0);

    /* renamed from: g */
    public final AtomicLong f1251g = new AtomicLong(-1);

    static {
        f1244h = !C0486c.class.desiredAssertionStatus();
    }

    public C0486c(Comparator comparator, C0488e c0488e) {
        this.f1247c = new TreeSet(comparator);
        this.f1250f = c0488e;
    }

    /* renamed from: e */
    private AbstractC0487d m1414e() {
        AbstractC0487d m1416a = m1416a();
        if (m1416a != null && this.f1247c.remove(m1416a)) {
            return m1416a;
        }
        return null;
    }

    /* renamed from: a */
    public final int m1415a(AbstractC0487d abstractC0487d, long j, TimeUnit timeUnit) {
        ReentrantLock reentrantLock = this.f1245a;
        reentrantLock.lock();
        try {
            if (!this.f1247c.contains(abstractC0487d)) {
                return -1;
            }
            this.f1247c.remove(abstractC0487d);
            abstractC0487d.f1259G = System.currentTimeMillis() + TimeUnit.MILLISECONDS.convert(j, timeUnit);
            int i = m1417a(abstractC0487d) ? 1 : -2;
            reentrantLock.unlock();
            return i;
        } finally {
            reentrantLock.unlock();
        }
    }

    /* renamed from: a */
    AbstractC0487d m1416a() {
        try {
            return (AbstractC0487d) this.f1247c.first();
        } catch (NoSuchElementException e) {
            return null;
        }
    }

    /* renamed from: a */
    public final boolean m1417a(AbstractC0487d abstractC0487d) {
        if (abstractC0487d == null) {
            return false;
        }
        ReentrantLock reentrantLock = this.f1245a;
        reentrantLock.lock();
        try {
            AbstractC0487d m1416a = m1416a();
            int i = this.f1249e + 1;
            this.f1249e = i;
            abstractC0487d.f1260H = i;
            if (!this.f1247c.add(abstractC0487d)) {
                abstractC0487d.f1260H--;
                return false;
            }
            abstractC0487d.m1429n();
            if (m1416a == null || this.f1247c.comparator().compare(abstractC0487d, m1416a) < 0) {
                this.f1246b.signalAll();
            }
            return true;
        } finally {
            reentrantLock.unlock();
        }
    }

    /* renamed from: b */
    final boolean m1418b() {
        ReentrantLock reentrantLock = this.f1245a;
        reentrantLock.lock();
        try {
            return this.f1247c.isEmpty();
        } finally {
            reentrantLock.unlock();
        }
    }

    /* renamed from: c */
    public final AbstractC0487d m1419c() {
        ReentrantLock reentrantLock = this.f1245a;
        reentrantLock.lockInterruptibly();
        while (true) {
            try {
                AbstractC0487d m1416a = m1416a();
                if (m1416a == null) {
                    this.f1248d.set(1);
                    this.f1249e = 0;
                    this.f1246b.await();
                } else {
                    long m1422a = m1416a.m1422a(TimeUnit.NANOSECONDS);
                    boolean z = m1416a.f1277x || m1416a.f1278y;
                    if (m1422a <= 0 || z) {
                        break;
                    }
                    this.f1251g.set(m1416a.f1259G);
                    if (this.f1250f.f1299y) {
                        this.f1250f.m1440a(m1416a.f1259G);
                    }
                    this.f1246b.awaitNanos(m1422a);
                }
            } finally {
                reentrantLock.unlock();
            }
        }
        AbstractC0487d m1414e = m1414e();
        if (!f1244h && m1414e == null) {
            throw new AssertionError();
        }
        if (!m1418b()) {
            this.f1246b.signalAll();
        }
        this.f1251g.set(-1L);
        return m1414e;
    }

    /* renamed from: d */
    public final void m1420d() {
        this.f1247c.clear();
    }
}
