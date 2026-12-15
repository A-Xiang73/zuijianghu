package com.igexin.p056b.p057a.p063d;

import android.os.Process;

/* renamed from: com.igexin.b.a.d.i */
/* loaded from: classes.dex */
final class C0492i extends Thread {

    /* renamed from: a */
    volatile boolean f1317a = true;

    /* renamed from: b */
    C0489f f1318b;

    /* renamed from: c */
    final /* synthetic */ C0488e f1319c;

    public C0492i(C0488e c0488e) {
        this.f1319c = c0488e;
        setName("taskService-processor");
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public final void run() {
        Process.setThreadPriority(-2);
        C0486c c0486c = this.f1319c.f1287m;
        char c = 1;
        AbstractC0487d abstractC0487d = null;
        while (this.f1317a) {
            switch (c) {
                case 65535:
                    try {
                        abstractC0487d.mo1048d();
                    } catch (Exception e) {
                        c = 1;
                    }
                    if (abstractC0487d.m1432q()) {
                        if (this.f1318b == null) {
                            this.f1318b = new C0489f(this.f1319c);
                        }
                        this.f1318b.m1452a(abstractC0487d);
                        c = 1;
                        abstractC0487d = null;
                    }
                case 0:
                    try {
                        try {
                            abstractC0487d.mo1046b();
                            abstractC0487d.m1435t();
                            abstractC0487d.m1437v();
                            this.f1319c.m1450h();
                            if (!abstractC0487d.f1258F) {
                                abstractC0487d.mo1047c();
                            }
                            if (!abstractC0487d.f1277x && !abstractC0487d.f1254B) {
                                abstractC0487d.f1265M = 0;
                                c0486c.m1417a(abstractC0487d);
                            }
                            c = 1;
                            abstractC0487d = null;
                        } catch (Exception e2) {
                            abstractC0487d.f1258F = true;
                            abstractC0487d.f1266N = e2;
                            abstractC0487d.m1438w();
                            abstractC0487d.m1431p();
                            this.f1319c.f1286l.offer(abstractC0487d);
                            this.f1319c.m1450h();
                            if (!abstractC0487d.f1258F) {
                                abstractC0487d.mo1047c();
                            }
                            if (!abstractC0487d.f1277x && !abstractC0487d.f1254B) {
                                abstractC0487d.f1265M = 0;
                                c0486c.m1417a(abstractC0487d);
                            }
                            c = 1;
                            abstractC0487d = null;
                        }
                    } catch (Throwable th) {
                        this.f1319c.m1450h();
                        if (!abstractC0487d.f1258F) {
                            abstractC0487d.mo1047c();
                        }
                        if (!abstractC0487d.f1277x && !abstractC0487d.f1254B) {
                            abstractC0487d.f1265M = 0;
                            c0486c.m1417a(abstractC0487d);
                        }
                        throw th;
                    }
                    break;
                case 1:
                    try {
                        abstractC0487d = c0486c.m1419c();
                    } catch (InterruptedException e3) {
                    }
                    if (abstractC0487d == null) {
                        this.f1319c.m1450h();
                        abstractC0487d = abstractC0487d;
                        c = 1;
                    } else if (abstractC0487d.f1277x || abstractC0487d.f1278y) {
                        abstractC0487d = null;
                    } else {
                        c = 65535;
                    }
                    break;
                case 2:
                    this.f1319c.m1450h();
                    abstractC0487d = abstractC0487d;
                    c = 1;
            }
        }
        c0486c.m1420d();
    }
}
