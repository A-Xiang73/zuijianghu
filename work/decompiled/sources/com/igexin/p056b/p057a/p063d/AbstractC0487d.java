package com.igexin.p056b.p057a.p063d;

import android.os.PowerManager;
import com.igexin.p056b.p057a.p063d.p064a.EnumC0482e;
import com.igexin.p056b.p057a.p063d.p064a.InterfaceC0478a;
import com.igexin.p056b.p057a.p063d.p064a.InterfaceC0481d;
import com.igexin.p056b.p057a.p063d.p064a.InterfaceC0484g;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/* renamed from: com.igexin.b.a.d.d */
/* loaded from: classes.dex */
public abstract class AbstractC0487d extends AbstractC0477a implements InterfaceC0478a {

    /* renamed from: Q */
    protected static C0488e f1252Q;

    /* renamed from: A */
    protected volatile boolean f1253A;

    /* renamed from: B */
    protected volatile boolean f1254B;

    /* renamed from: C */
    protected volatile boolean f1255C;

    /* renamed from: D */
    protected volatile boolean f1256D;

    /* renamed from: E */
    protected volatile boolean f1257E;

    /* renamed from: F */
    protected volatile boolean f1258F;

    /* renamed from: G */
    protected volatile long f1259G;

    /* renamed from: H */
    volatile int f1260H;

    /* renamed from: I */
    public long f1261I;

    /* renamed from: J */
    public int f1262J;

    /* renamed from: K */
    public int f1263K;

    /* renamed from: L */
    public int f1264L;

    /* renamed from: M */
    public int f1265M;

    /* renamed from: N */
    public Exception f1266N;

    /* renamed from: O */
    public Object f1267O;

    /* renamed from: P */
    public InterfaceC0484g f1268P;

    /* renamed from: R */
    protected final ReentrantLock f1269R;

    /* renamed from: S */
    protected final Condition f1270S;

    /* renamed from: T */
    Thread f1271T;

    /* renamed from: U */
    protected volatile boolean f1272U;

    /* renamed from: V */
    PowerManager.WakeLock f1273V;

    /* renamed from: W */
    int f1274W;

    /* renamed from: X */
    protected InterfaceC0481d f1275X;

    /* renamed from: a */
    private byte f1276a;

    /* renamed from: x */
    protected volatile boolean f1277x;

    /* renamed from: y */
    protected volatile boolean f1278y;

    /* renamed from: z */
    protected volatile boolean f1279z;

    public AbstractC0487d(int i) {
        this(i, null);
    }

    public AbstractC0487d(int i, InterfaceC0481d interfaceC0481d) {
        this.f1264L = i;
        this.f1275X = interfaceC0481d;
        this.f1269R = new ReentrantLock();
        this.f1270S = this.f1269R.newCondition();
    }

    /* renamed from: a */
    public final int m1421a(long j, TimeUnit timeUnit) {
        if (j <= 0) {
            return 0;
        }
        switch (f1252Q.f1287m.m1415a(this, j, timeUnit)) {
            case -1:
                this.f1259G = System.currentTimeMillis() + TimeUnit.MILLISECONDS.convert(j, timeUnit);
                break;
        }
        return 0;
    }

    /* renamed from: a */
    public long m1422a(TimeUnit timeUnit) {
        return timeUnit.convert(m1430o(), TimeUnit.MILLISECONDS);
    }

    /* renamed from: a */
    public final void m1423a(int i) {
        this.f1276a = (byte) (this.f1276a & 15);
        this.f1276a = (byte) (this.f1276a | ((i & 15) << 4));
    }

    /* renamed from: a */
    public final void m1424a(int i, InterfaceC0484g interfaceC0484g) {
        if (i < 0) {
            throw new IllegalArgumentException("second must > 0");
        }
        this.f1263K = i;
        this.f1268P = interfaceC0484g;
    }

    /* renamed from: a */
    public final void m1425a(long j) {
        this.f1261I = j;
    }

    /* renamed from: a */
    public void m1426a(PowerManager.WakeLock wakeLock) {
        this.f1273V = wakeLock;
    }

    /* renamed from: a */
    public final void m1427a(InterfaceC0481d interfaceC0481d) {
        this.f1275X = interfaceC0481d;
    }

    /* renamed from: b */
    public void mo1046b() {
        this.f1271T = Thread.currentThread();
        this.f1254B = true;
    }

    /* renamed from: c */
    public void mo1047c() {
        if (this.f1277x || this.f1278y) {
            mo1187f();
        }
    }

    /* renamed from: d */
    public void mo1048d() {
        this.f1257E = true;
    }

    /* renamed from: e */
    protected abstract void mo1049e();

    /* renamed from: f */
    public void mo1187f() {
        this.f1267O = null;
        this.f1266N = null;
        this.f1271T = null;
    }

    /* renamed from: m */
    public PowerManager.WakeLock m1428m() {
        return this.f1273V;
    }

    /* renamed from: n */
    final void m1429n() {
        this.f1274W++;
        this.f1274W &= 1090519038;
    }

    /* renamed from: o */
    long m1430o() {
        return this.f1259G - System.currentTimeMillis();
    }

    /* renamed from: p */
    public final void m1431p() {
        this.f1277x = true;
    }

    /* renamed from: q */
    public final boolean m1432q() {
        return this.f1279z;
    }

    /* renamed from: r */
    public final boolean m1433r() {
        return this.f1278y;
    }

    /* renamed from: s */
    public final boolean m1434s() {
        return this.f1257E;
    }

    /* renamed from: t */
    protected void m1435t() {
    }

    /* renamed from: u */
    public final void m1436u() {
        this.f1278y = true;
    }

    /* renamed from: v */
    protected void m1437v() {
        if (!this.f1253A && !this.f1255C && !this.f1256D) {
            this.f1277x = true;
            this.f1254B = false;
        } else if (this.f1255C && !this.f1277x) {
            this.f1254B = false;
        } else {
            if (!this.f1253A || this.f1279z || this.f1277x) {
                return;
            }
            this.f1254B = false;
        }
    }

    /* renamed from: w */
    protected void m1438w() {
        if (this.f1275X != null) {
            this.f1275X.m1410a(EnumC0482e.error);
        }
    }
}
