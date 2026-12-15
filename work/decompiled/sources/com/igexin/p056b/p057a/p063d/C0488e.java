package com.igexin.p056b.p057a.p063d;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.PowerManager;
import com.igexin.p056b.p057a.p059b.p060a.p061a.C0467e;
import com.igexin.p056b.p057a.p063d.p064a.InterfaceC0480c;
import com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f;
import java.util.Comparator;
import java.util.HashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/* renamed from: com.igexin.b.a.d.e */
/* loaded from: classes.dex */
public class C0488e extends BroadcastReceiver implements Comparator {

    /* renamed from: i */
    public static final String f1280i = C0488e.class.getSimpleName();

    /* renamed from: z */
    public static final long f1281z = TimeUnit.SECONDS.toMillis(2);

    /* renamed from: p */
    PowerManager f1290p;

    /* renamed from: q */
    AlarmManager f1291q;

    /* renamed from: r */
    Intent f1292r;

    /* renamed from: s */
    PendingIntent f1293s;

    /* renamed from: t */
    Intent f1294t;

    /* renamed from: u */
    PendingIntent f1295u;

    /* renamed from: v */
    Intent f1296v;

    /* renamed from: w */
    PendingIntent f1297w;

    /* renamed from: x */
    String f1298x;

    /* renamed from: y */
    volatile boolean f1299y;

    /* renamed from: h */
    public String f1283h = getClass().getSimpleName();

    /* renamed from: n */
    final ReentrantLock f1288n = new ReentrantLock();

    /* renamed from: o */
    final ReentrantLock f1289o = new ReentrantLock();

    /* renamed from: a */
    private boolean f1282a = false;

    /* renamed from: k */
    final HashMap f1285k = new HashMap(7);

    /* renamed from: m */
    final C0486c f1287m = new C0486c(this, this);

    /* renamed from: l */
    final ConcurrentLinkedQueue f1286l = new ConcurrentLinkedQueue();

    /* renamed from: j */
    final C0492i f1284j = new C0492i(this);

    protected C0488e() {
        AbstractC0487d.f1252Q = this;
    }

    @Override // java.util.Comparator
    /* renamed from: a, reason: merged with bridge method [inline-methods] */
    public final int compare(AbstractC0487d abstractC0487d, AbstractC0487d abstractC0487d2) {
        int i = abstractC0487d.f1265M > abstractC0487d2.f1265M ? -1 : abstractC0487d.f1265M < abstractC0487d2.f1265M ? 1 : abstractC0487d.f1260H < abstractC0487d2.f1260H ? -1 : abstractC0487d.f1260H > abstractC0487d2.f1260H ? 1 : 0;
        if (abstractC0487d.f1259G != abstractC0487d2.f1259G) {
            i = abstractC0487d.f1259G < abstractC0487d2.f1259G ? -1 : 1;
        }
        return i == 0 ? abstractC0487d.hashCode() - abstractC0487d2.hashCode() : i;
    }

    /* renamed from: a */
    public final void m1440a(long j) {
        if (this.f1299y) {
            long currentTimeMillis = j < 0 ? System.currentTimeMillis() + f1281z : j;
            if (this.f1293s == null || this.f1295u == null) {
                return;
            }
            this.f1291q.set(0, currentTimeMillis, this.f1293s);
            this.f1291q.set(0, currentTimeMillis + f1281z, this.f1295u);
        }
    }

    /* renamed from: a */
    public final void m1441a(Context context) {
        if (this.f1282a) {
            return;
        }
        this.f1290p = (PowerManager) context.getSystemService("power");
        this.f1299y = true;
        this.f1291q = (AlarmManager) context.getSystemService("alarm");
        context.registerReceiver(this, new IntentFilter("AlarmTaskSchedule." + context.getPackageName()));
        context.registerReceiver(this, new IntentFilter("AlarmTaskScheduleBak." + context.getPackageName()));
        context.registerReceiver(this, new IntentFilter("android.intent.action.SCREEN_OFF"));
        context.registerReceiver(this, new IntentFilter("android.intent.action.SCREEN_ON"));
        this.f1298x = "AlarmNioTaskSchedule." + context.getPackageName();
        context.registerReceiver(this, new IntentFilter(this.f1298x));
        this.f1292r = new Intent("AlarmTaskSchedule." + context.getPackageName());
        this.f1293s = PendingIntent.getBroadcast(context, hashCode(), this.f1292r, 134217728);
        this.f1294t = new Intent("AlarmTaskScheduleBak." + context.getPackageName());
        this.f1295u = PendingIntent.getBroadcast(context, hashCode() + 1, this.f1294t, 134217728);
        this.f1296v = new Intent(this.f1298x);
        this.f1297w = PendingIntent.getBroadcast(context, hashCode() + 2, this.f1296v, 134217728);
        this.f1284j.start();
        Thread.yield();
        this.f1282a = true;
    }

    /* renamed from: a */
    public final boolean m1442a(InterfaceC0480c interfaceC0480c) {
        if (interfaceC0480c == null) {
            throw new NullPointerException();
        }
        ReentrantLock reentrantLock = this.f1288n;
        if (!reentrantLock.tryLock()) {
            return false;
        }
        try {
            if (this.f1285k.keySet().contains(Long.valueOf(interfaceC0480c.mo1000n()))) {
                return false;
            }
            this.f1285k.put(Long.valueOf(interfaceC0480c.mo1000n()), interfaceC0480c);
            return true;
        } finally {
            reentrantLock.unlock();
        }
    }

    /* renamed from: a */
    final boolean m1443a(InterfaceC0483f interfaceC0483f, InterfaceC0480c interfaceC0480c) {
        int mo968a_ = interfaceC0483f.mo968a_();
        if (mo968a_ <= Integer.MIN_VALUE || mo968a_ >= 0) {
            if (mo968a_ < 0 || mo968a_ >= Integer.MAX_VALUE) {
                return false;
            }
            return interfaceC0480c.mo985a(interfaceC0483f, this);
        }
        AbstractC0487d abstractC0487d = (AbstractC0487d) interfaceC0483f;
        boolean mo986a = abstractC0487d.f1258F ? interfaceC0480c.mo986a(abstractC0487d, this) : interfaceC0480c.mo985a(interfaceC0483f, this);
        if (mo986a) {
            abstractC0487d.mo1047c();
        }
        return mo986a;
    }

    /* renamed from: a */
    public final boolean m1444a(AbstractC0487d abstractC0487d, boolean z) {
        if (abstractC0487d == null) {
            throw new NullPointerException();
        }
        if (abstractC0487d.f1254B || abstractC0487d.f1277x) {
            return false;
        }
        C0486c c0486c = this.f1287m;
        abstractC0487d.f1265M = z ? c0486c.f1248d.incrementAndGet() : 0;
        return c0486c.m1417a(abstractC0487d);
    }

    /* renamed from: a */
    public final boolean m1445a(AbstractC0487d abstractC0487d, boolean z, boolean z2) {
        boolean z3;
        if (abstractC0487d == null) {
            throw new NullPointerException();
        }
        if (abstractC0487d.f1278y) {
            return false;
        }
        if (!z || z2) {
            return m1444a(abstractC0487d, z2 && z);
        }
        abstractC0487d.mo1048d();
        try {
            try {
                abstractC0487d.mo1046b();
                abstractC0487d.m1435t();
                abstractC0487d.m1437v();
                if (!abstractC0487d.f1258F) {
                    abstractC0487d.mo1047c();
                }
                z3 = true;
            } catch (Exception e) {
                abstractC0487d.f1258F = true;
                abstractC0487d.f1266N = e;
                abstractC0487d.m1431p();
                abstractC0487d.m1438w();
                m1446a(abstractC0487d);
                m1449g();
                if (!abstractC0487d.f1258F) {
                    abstractC0487d.mo1047c();
                }
                z3 = false;
            }
            return z3;
        } catch (Throwable th) {
            if (!abstractC0487d.f1258F) {
                abstractC0487d.mo1047c();
            }
            throw th;
        }
    }

    /* renamed from: a */
    public final boolean m1446a(Object obj) {
        if (obj == null) {
            return false;
        }
        if (!(obj instanceof InterfaceC0483f)) {
            throw new ClassCastException("response Obj is not a TaskResult ");
        }
        InterfaceC0483f interfaceC0483f = (InterfaceC0483f) obj;
        if (interfaceC0483f.mo1408k()) {
            return false;
        }
        interfaceC0483f.mo1407a(false);
        this.f1286l.offer(interfaceC0483f);
        return true;
    }

    /* renamed from: b */
    public final void m1447b(long j) {
        long currentTimeMillis = j < 0 ? System.currentTimeMillis() + f1281z : j;
        if (this.f1297w != null) {
            this.f1291q.set(0, currentTimeMillis, this.f1297w);
        }
    }

    /* renamed from: f */
    public final void m1448f() {
        if (this.f1297w != null) {
            this.f1291q.cancel(this.f1297w);
        }
    }

    /* renamed from: g */
    protected final void m1449g() {
        if (this.f1284j == null || this.f1284j.isInterrupted()) {
            return;
        }
        this.f1284j.interrupt();
    }

    /* renamed from: h */
    final void m1450h() {
        int mo968a_;
        int mo968a_2;
        boolean z;
        int mo968a_3;
        while (!this.f1286l.isEmpty()) {
            InterfaceC0483f interfaceC0483f = (InterfaceC0483f) this.f1286l.poll();
            interfaceC0483f.mo1407a(true);
            boolean z2 = false;
            ReentrantLock reentrantLock = this.f1288n;
            reentrantLock.lock();
            try {
            } catch (Exception e) {
                if (0 == 0 && (mo968a_2 = interfaceC0483f.mo968a_()) > Integer.MIN_VALUE && mo968a_2 < 0) {
                    ((AbstractC0487d) interfaceC0483f).mo1047c();
                }
                reentrantLock.unlock();
            } catch (Throwable th) {
                if (0 == 0 && (mo968a_ = interfaceC0483f.mo968a_()) > Integer.MIN_VALUE && mo968a_ < 0) {
                    ((AbstractC0487d) interfaceC0483f).mo1047c();
                }
                reentrantLock.unlock();
                throw th;
            }
            if (!this.f1285k.isEmpty()) {
                long mo1409l = interfaceC0483f.mo1409l();
                if (mo1409l == 0) {
                    for (InterfaceC0480c interfaceC0480c : this.f1285k.values()) {
                        if (interfaceC0480c.mo999m()) {
                            z = m1443a(interfaceC0483f, interfaceC0480c);
                            if (z) {
                                break;
                            } else {
                                z2 = z;
                            }
                        }
                    }
                } else {
                    InterfaceC0480c interfaceC0480c2 = (InterfaceC0480c) this.f1285k.get(Long.valueOf(mo1409l));
                    if (interfaceC0480c2 != null && interfaceC0480c2.mo999m()) {
                        z = m1443a(interfaceC0483f, interfaceC0480c2);
                    }
                }
                if (!z && (mo968a_3 = interfaceC0483f.mo968a_()) > Integer.MIN_VALUE && mo968a_3 < 0) {
                    ((AbstractC0487d) interfaceC0483f).mo1047c();
                }
                reentrantLock.unlock();
            }
            z = z2;
            if (!z) {
                ((AbstractC0487d) interfaceC0483f).mo1047c();
            }
            reentrantLock.unlock();
        }
    }

    @Override // android.content.BroadcastReceiver
    public final void onReceive(Context context, Intent intent) {
        if ("android.intent.action.SCREEN_OFF".equals(intent.getAction())) {
            this.f1299y = true;
            if (this.f1287m.f1251g.get() > 0) {
                m1440a(this.f1287m.f1251g.get());
                return;
            }
            return;
        }
        if ("android.intent.action.SCREEN_ON".equals(intent.getAction())) {
            this.f1299y = false;
            return;
        }
        if (intent.getAction().startsWith("AlarmTaskSchedule.") || intent.getAction().startsWith("AlarmTaskScheduleBak.")) {
            m1449g();
        } else if (this.f1298x.equals(intent.getAction())) {
            try {
                if (C0467e.m1362h() != null) {
                    C0467e.m1362h().m1366i();
                }
            } catch (Exception e) {
            }
        }
    }
}
