package com.igexin.p016a.p018b.p023d;

import com.igexin.getuiext.data.Consts;
import com.igexin.p016a.p017a.C0267i;
import com.igexin.p016a.p018b.C0343g;
import java.util.List;

/* renamed from: com.igexin.a.b.d.n */
/* loaded from: classes.dex */
public class C0329n {

    /* renamed from: c */
    private static List f773c;

    /* renamed from: a */
    private static int f771a = 0;

    /* renamed from: b */
    private static int f772b = 0;

    /* renamed from: d */
    private static EnumC0331p f774d = EnumC0331p.NORMAL;

    /* renamed from: e */
    private static int f775e = 0;

    /* renamed from: a */
    public static void m959a() {
        String m965e = m965e();
        if (m965e == null) {
            if (!C0267i.f599j) {
                int i = f771a + 1;
                f771a = i;
                f771a = i % C0267i.f590a.length;
                m965e = C0267i.f590a[f771a];
            } else if (f774d == EnumC0331p.BACKUP) {
                int i2 = f771a + 1;
                f771a = i2;
                f771a = i2 % C0267i.f592c.length;
                m965e = C0267i.f592c[f771a];
            } else {
                int i3 = f771a + 1;
                f771a = i3;
                f771a = i3 % C0267i.f590a.length;
                m965e = C0267i.f590a[f771a];
            }
        }
        C0343g.f836a = m965e;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* renamed from: a */
    private static void m960a(EnumC0331p enumC0331p) {
        if (C0267i.f599j) {
            if (f774d != enumC0331p) {
                m961a((List) null);
            }
            switch (enumC0331p) {
                case NORMAL:
                    C0343g.f836a = C0267i.f590a[0];
                    C0343g.f842b = C0267i.f591b;
                    break;
                case BACKUP:
                    if (f774d != enumC0331p) {
                        C0321f.m940a().m956d(System.currentTimeMillis());
                    }
                    C0343g.f836a = C0267i.f592c[0];
                    C0343g.f842b = C0267i.f593d;
                    break;
                case TRY_NORMAL:
                    if (f774d != enumC0331p) {
                        f775e = 0;
                    }
                    C0343g.f836a = C0267i.f590a[0];
                    C0343g.f842b = C0267i.f591b;
                    break;
            }
            f774d = enumC0331p;
        }
    }

    /* renamed from: a */
    public static void m961a(List list) {
        f773c = list;
        f772b = 0;
    }

    /* renamed from: b */
    public static void m962b() {
        switch (f774d) {
            case BACKUP:
                if (System.currentTimeMillis() - C0343g.f824O > Consts.TIME_24HOUR) {
                    m960a(EnumC0331p.TRY_NORMAL);
                    break;
                }
                break;
        }
    }

    /* renamed from: c */
    public static void m963c() {
        switch (f774d) {
            case NORMAL:
                C0321f.m940a().m953b(System.currentTimeMillis());
                break;
            case TRY_NORMAL:
                m960a(EnumC0331p.NORMAL);
                break;
        }
    }

    /* renamed from: d */
    public static void m964d() {
        m966f();
        if (C0343g.f854n) {
            C0321f.m940a().m953b(System.currentTimeMillis());
        }
        switch (f774d) {
            case TRY_NORMAL:
                int i = f775e + 1;
                f775e = i;
                if (i >= 10) {
                    m960a(EnumC0331p.BACKUP);
                    break;
                }
                break;
        }
    }

    /* renamed from: e */
    private static String m965e() {
        if (f773c != null) {
            long currentTimeMillis = System.currentTimeMillis();
            while (!f773c.isEmpty()) {
                if (f772b >= f773c.size()) {
                    f772b = 0;
                }
                C0332q c0332q = (C0332q) f773c.get(f772b);
                if (c0332q.f782b >= currentTimeMillis) {
                    f772b++;
                    return c0332q.f781a;
                }
                f773c.remove(c0332q);
            }
        }
        return null;
    }

    /* renamed from: f */
    private static void m966f() {
        switch (f774d) {
            case NORMAL:
                long currentTimeMillis = System.currentTimeMillis();
                if (currentTimeMillis - C0343g.f823N > 1296000000) {
                    if (currentTimeMillis - C0343g.f824O <= Consts.TIME_24HOUR) {
                        m960a(EnumC0331p.BACKUP);
                        break;
                    } else {
                        m960a(EnumC0331p.TRY_NORMAL);
                        break;
                    }
                }
                break;
            case BACKUP:
                if (System.currentTimeMillis() - C0343g.f824O > Consts.TIME_24HOUR) {
                    m960a(EnumC0331p.TRY_NORMAL);
                    break;
                }
                break;
        }
    }
}
