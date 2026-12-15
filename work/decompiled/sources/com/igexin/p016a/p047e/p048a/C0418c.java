package com.igexin.p016a.p047e.p048a;

import com.igexin.p016a.p047e.p050c.C0423b;
import com.igexin.p016a.p047e.p050c.C0428g;
import com.igexin.p016a.p047e.p050c.C0429h;
import com.igexin.p056b.p057a.p058a.C0461a;
import com.igexin.p056b.p057a.p059b.AbstractC0471c;
import com.igexin.p056b.p057a.p059b.AbstractC0474f;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p059b.C0473e;
import com.igexin.p056b.p057a.p059b.C0475g;
import com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f;
import com.igexin.p056b.p065b.C0493a;
import java.nio.ByteBuffer;

/* renamed from: com.igexin.a.e.a.c */
/* loaded from: classes.dex */
public class C0418c extends AbstractC0471c {

    /* renamed from: e */
    private byte[] f1048e;

    /* renamed from: f */
    private boolean f1049f;

    /* renamed from: g */
    private boolean f1050g;

    C0418c(String str) {
        super(str, true);
        this.f1048e = null;
        this.f1049f = false;
        this.f1050g = false;
    }

    /* renamed from: a */
    static C0428g m1242a(int i) {
        C0428g c0428g = new C0428g();
        c0428g.f1084b = 1944742139;
        c0428g.f1085c = 3;
        c0428g.f1086d = C0428g.f1083a;
        c0428g.f1091i = (byte) 0;
        c0428g.f1090h = (byte) 0;
        c0428g.f1088f = i;
        C0472d.m1372e();
        return c0428g;
    }

    /* renamed from: a */
    static C0428g m1243a(int i, byte b) {
        C0428g c0428g = new C0428g();
        c0428g.f1084b = 1944742139;
        c0428g.m1267a(b);
        c0428g.f1085c = 3;
        if (c0428g.f1090h == 48) {
            c0428g.f1085c += C0472d.m1371c().m1381a().length + 1;
        }
        c0428g.f1086d = C0428g.f1083a;
        c0428g.f1088f = i;
        C0472d.m1372e();
        return c0428g;
    }

    /* renamed from: a */
    public static AbstractC0471c m1244a() {
        C0418c c0418c = new C0418c("socketProtocol");
        new C0416a("command", c0418c);
        return c0418c;
    }

    @Override // com.igexin.p056b.p057a.p059b.AbstractC0471c
    /* renamed from: a */
    public Object mo1238a(AbstractC0474f abstractC0474f, C0473e c0473e, Object obj) {
        int i;
        if (!(obj instanceof C0423b)) {
            C0423b[] c0423bArr = (C0423b[]) obj;
            C0428g m1242a = m1242a(c0423bArr.length);
            int i2 = 0;
            for (C0423b c0423b : c0423bArr) {
                i2 += c0423b.f1058a + 3;
            }
            byte[] bArr = new byte[i2 + 5 + m1242a.f1085c];
            int m1388a = C0475g.m1388a(1944742139, bArr, 0);
            int m1401c = m1388a + C0475g.m1401c(m1242a.f1085c, bArr, m1388a);
            int m1401c2 = m1401c + C0475g.m1401c(m1242a.f1086d, bArr, m1401c);
            int m1401c3 = m1401c2 + C0475g.m1401c(m1242a.m1269c(), bArr, m1401c2);
            int m1401c4 = C0475g.m1401c(m1242a.f1088f, bArr, m1401c3) + m1401c3;
            for (int i3 = 0; i3 < c0423bArr.length; i3++) {
                int m1398b = m1401c4 + C0475g.m1398b(c0423bArr[i3].f1058a, bArr, m1401c4);
                int m1401c5 = m1398b + C0475g.m1401c(c0423bArr[i3].f1059b, bArr, m1398b);
                m1401c4 = m1401c5 + C0475g.m1391a(c0423bArr[i3].f1061d, 0, bArr, m1401c5, c0423bArr[i3].f1058a);
            }
            return bArr;
        }
        C0423b c0423b2 = (C0423b) obj;
        C0428g m1243a = m1243a(c0423b2.f1059b > 0 ? 1 : 0, c0423b2.f1060c);
        if (c0423b2.f1059b > 0 && c0423b2.f1058a > 0) {
            if ((m1243a.f1089g & 192) == 128) {
                c0423b2.m1255a(C0475g.m1396a(c0423b2.f1061d));
            }
            if ((m1243a.f1090h & 48) == 48) {
                c0423b2.m1255a(C0461a.m1351a(c0423b2.f1061d, C0472d.m1371c().m1382b()));
            }
        }
        byte[] bArr2 = new byte[m1243a.f1085c + 5 + (c0423b2.f1059b > 0 ? c0423b2.f1058a + 3 : 0)];
        int m1388a2 = C0475g.m1388a(1944742139, bArr2, 0);
        int m1401c6 = m1388a2 + C0475g.m1401c(m1243a.f1085c, bArr2, m1388a2);
        int m1401c7 = m1401c6 + C0475g.m1401c(m1243a.f1086d, bArr2, m1401c6);
        int m1401c8 = m1401c7 + C0475g.m1401c(m1243a.m1269c(), bArr2, m1401c7);
        int m1401c9 = m1401c8 + C0475g.m1401c(m1243a.f1088f, bArr2, m1401c8);
        if ((m1243a.f1090h & 48) == 48) {
            byte[] m1381a = C0472d.m1371c().m1381a();
            int m1401c10 = m1401c9 + C0475g.m1401c(m1381a.length, bArr2, m1401c9);
            i = C0475g.m1391a(m1381a, 0, bArr2, m1401c10, m1381a.length) + m1401c10;
        } else {
            i = m1401c9;
        }
        if (c0423b2.f1059b > 0) {
            int m1398b2 = i + C0475g.m1398b(c0423b2.f1058a, bArr2, i);
            int m1401c11 = m1398b2 + C0475g.m1401c(c0423b2.f1059b, bArr2, m1398b2);
            if (c0423b2.f1058a > 0) {
                int m1391a = m1401c11 + C0475g.m1391a(c0423b2.f1061d, 0, bArr2, m1401c11, c0423b2.f1058a);
            }
        }
        return bArr2;
    }

    @Override // com.igexin.p056b.p057a.p059b.AbstractC0471c
    /* renamed from: b, reason: merged with bridge method [inline-methods] */
    public InterfaceC0483f mo1240c(AbstractC0474f abstractC0474f, C0473e c0473e, Object obj) {
        if (c0473e.m1386b() == null) {
            c0473e.m1385a(new C0417b());
        }
        C0417b c0417b = (C0417b) c0473e.m1386b();
        ByteBuffer wrap = obj instanceof byte[] ? ByteBuffer.wrap((byte[]) obj) : (ByteBuffer) obj;
        if (c0417b.f1042a == 0) {
            if (c0417b.f1045d == 0) {
                c0417b.f1047f = new byte[8];
            }
            while (wrap.remaining() > 0) {
                byte b = wrap.get();
                byte[] bArr = c0417b.f1047f;
                int i = c0417b.f1045d;
                c0417b.f1045d = i + 1;
                bArr[i] = b;
                if (c0417b.f1045d == 4 && C0475g.m1402c(c0417b.f1047f, 0) != 1944742139) {
                    c0417b.f1045d = 0;
                }
                if (c0417b.f1045d >= 8) {
                    C0428g c0428g = new C0428g();
                    c0428g.f1085c = c0417b.f1047f[4] & 255;
                    c0428g.f1086d = c0417b.f1047f[5] & 255;
                    c0428g.m1267a(c0417b.f1047f[6]);
                    if (c0428g.f1090h == 48) {
                        this.f1050g = true;
                        int i2 = wrap.get();
                        this.f1048e = new byte[i2];
                        for (int i3 = 0; i3 < i2; i3++) {
                            this.f1048e[i3] = wrap.get();
                        }
                    } else {
                        this.f1050g = false;
                    }
                    if (c0428g.f1089g == Byte.MIN_VALUE) {
                        this.f1049f = true;
                    } else {
                        this.f1049f = false;
                    }
                    c0428g.f1088f = c0417b.f1047f[7] & 255;
                    c0417b.m1241a(c0428g.f1088f);
                    c0417b.f1045d = 0;
                    c0417b.f1047f = null;
                    if (c0428g.f1088f > 0) {
                        c0417b.f1042a = 1;
                        return mo1240c(abstractC0474f, c0473e, wrap);
                    }
                    C0472d.m1371c().m1446a(new C0429h());
                    C0472d.m1371c().m1383d();
                    if (wrap.remaining() > 0) {
                        return mo1240c(abstractC0474f, c0473e, wrap);
                    }
                }
            }
            return null;
        }
        while (c0417b.f1042a == 1 && wrap.remaining() > 0) {
            byte b2 = wrap.get();
            if (c0417b.f1045d == 0) {
                c0417b.f1047f = new byte[2];
            }
            byte[] bArr2 = c0417b.f1047f;
            int i4 = c0417b.f1045d;
            c0417b.f1045d = i4 + 1;
            bArr2[i4] = b2;
            if (c0417b.f1045d >= 2) {
                if (c0417b.f1045d == 2) {
                    c0417b.f1046e = C0475g.m1399b(c0417b.f1047f, 0);
                    c0417b.f1047f = null;
                    c0417b.f1047f = new byte[c0417b.f1046e + 3];
                    C0475g.m1398b(c0417b.f1046e, c0417b.f1047f, 0);
                } else if (c0417b.f1045d >= c0417b.f1046e + 3) {
                    C0423b c0423b = new C0423b();
                    c0423b.f1058a = c0417b.f1046e;
                    c0423b.f1059b = c0417b.f1047f[2];
                    if (c0423b.f1058a > 0) {
                        byte[] bArr3 = new byte[c0423b.f1058a];
                        C0475g.m1391a(c0417b.f1047f, 3, bArr3, 0, c0423b.f1058a);
                        if (this.f1050g) {
                            bArr3 = C0461a.m1351a(bArr3, this.f1048e == null ? C0472d.m1371c().m1382b() : C0493a.m1464a(this.f1048e));
                        }
                        if (this.f1049f) {
                            bArr3 = C0475g.m1400b(bArr3);
                        }
                        c0423b.m1255a(bArr3);
                    }
                    c0417b.f1046e = 0;
                    c0417b.f1045d = 0;
                    c0417b.f1047f = null;
                    if (this.f1214b != null) {
                        C0472d.m1371c().m1446a(this.f1214b.mo1240c(abstractC0474f, c0473e, c0423b));
                    }
                    c0417b.f1043b++;
                    if (c0417b.f1043b == c0417b.f1044c) {
                        c0417b.f1042a = 0;
                    }
                }
            }
        }
        if (c0417b.f1043b > 0) {
            C0472d.m1371c().m1383d();
        }
        if (wrap.remaining() > 0) {
            return mo1240c(abstractC0474f, c0473e, wrap);
        }
        return null;
    }
}
