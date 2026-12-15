package com.igexin.p056b.p057a.p059b;

import com.igexin.p056b.p057a.p063d.C0488e;
import com.igexin.p056b.p057a.p063d.p064a.InterfaceC0479b;
import com.igexin.p056b.p057a.p063d.p064a.InterfaceC0481d;
import com.igexin.p056b.p057a.p063d.p064a.InterfaceC0484g;
import com.igexin.p056b.p065b.C0493a;
import java.util.concurrent.TimeUnit;

/* renamed from: com.igexin.b.a.b.d */
/* loaded from: classes.dex */
public class C0472d extends C0488e {

    /* renamed from: a */
    static C0472d f1217a;

    /* renamed from: f */
    public static boolean f1218f;

    /* renamed from: A */
    private byte[] f1219A;

    /* renamed from: B */
    private byte[] f1220B;

    /* renamed from: b */
    public volatile long f1221b;

    /* renamed from: c */
    public volatile long f1222c;

    /* renamed from: d */
    public volatile long f1223d;

    /* renamed from: e */
    public volatile long f1224e;

    /* renamed from: g */
    InterfaceC0479b f1225g;

    /* renamed from: c */
    public static C0472d m1371c() {
        if (f1217a == null) {
            f1217a = new C0472d();
        }
        return f1217a;
    }

    /* renamed from: e */
    public static void m1372e() {
        f1217a.f1221b = 0L;
        f1217a.f1223d = 0L;
        f1217a.f1222c = 0L;
        f1217a.f1224e = 0L;
    }

    /* renamed from: a */
    public AbstractC0474f m1373a(String str, int i, AbstractC0471c abstractC0471c) {
        return m1375a(str, i, abstractC0471c, null, false, -1, -1L, (byte) 0, null, null);
    }

    /* renamed from: a */
    public AbstractC0474f m1374a(String str, int i, AbstractC0471c abstractC0471c, Object obj, boolean z) {
        return m1375a(str, i, abstractC0471c, obj, z, -1, -1L, (byte) 0, null, null);
    }

    /* renamed from: a */
    public AbstractC0474f m1375a(String str, int i, AbstractC0471c abstractC0471c, Object obj, boolean z, int i2, long j, byte b, Object obj2, InterfaceC0481d interfaceC0481d) {
        return m1376a(str, i, abstractC0471c, obj, z, i2, j, b, obj2, interfaceC0481d, 0, null);
    }

    /* renamed from: a */
    public AbstractC0474f m1376a(String str, int i, AbstractC0471c abstractC0471c, Object obj, boolean z, int i2, long j, byte b, Object obj2, InterfaceC0481d interfaceC0481d, int i3, InterfaceC0484g interfaceC0484g) {
        AbstractC0474f abstractC0474f;
        if (this.f1225g == null || (abstractC0474f = (AbstractC0474f) this.f1225g.mo1237a(str, Integer.valueOf(i), abstractC0471c)) == null || abstractC0474f.m1433r()) {
            return null;
        }
        if (interfaceC0484g != null) {
            abstractC0474f.m1424a(i3, interfaceC0484g);
        }
        m1380a(abstractC0474f, obj, z, i2, j, b, obj2, interfaceC0481d);
        return abstractC0474f;
    }

    /* renamed from: a */
    public AbstractC0474f m1377a(String str, int i, AbstractC0471c abstractC0471c, Object obj, boolean z, int i2, InterfaceC0484g interfaceC0484g) {
        return m1376a(str, i, abstractC0471c, obj, z, -1, -1L, (byte) 0, null, null, i2, interfaceC0484g);
    }

    /* renamed from: a */
    public void m1378a(InterfaceC0479b interfaceC0479b) {
        this.f1225g = interfaceC0479b;
    }

    /* renamed from: a */
    public void m1379a(byte[] bArr) {
        this.f1219A = bArr;
        this.f1220B = C0493a.m1464a(bArr);
    }

    /* renamed from: a */
    boolean m1380a(AbstractC0474f abstractC0474f, Object obj, boolean z, int i, long j, byte b, Object obj2, InterfaceC0481d interfaceC0481d) {
        abstractC0474f.f1230c = obj;
        abstractC0474f.m1421a(j, TimeUnit.MILLISECONDS);
        abstractC0474f.f1262J = i;
        abstractC0474f.m1423a((int) b);
        abstractC0474f.f1267O = obj2;
        abstractC0474f.m1427a(interfaceC0481d);
        return m1444a(abstractC0474f, z);
    }

    /* renamed from: a */
    public byte[] m1381a() {
        return this.f1219A;
    }

    /* renamed from: b */
    public byte[] m1382b() {
        return this.f1220B;
    }

    /* renamed from: d */
    public final void m1383d() {
        m1449g();
    }
}
