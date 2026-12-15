package com.igexin.p016a.p018b.p019a;

import com.igexin.getuiext.data.Consts;
import com.igexin.p016a.p017a.C0267i;
import com.igexin.p016a.p018b.C0340f;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.p023d.C0321f;
import com.igexin.p016a.p018b.p023d.C0329n;
import com.igexin.p016a.p018b.p024e.C0338e;
import com.igexin.p016a.p047e.p049b.C0421b;
import com.igexin.p016a.p047e.p050c.C0432k;
import com.igexin.p016a.p052g.p053a.C0450c;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import com.igexin.p056b.p065b.C0493a;

/* renamed from: com.igexin.a.b.a.j */
/* loaded from: classes.dex */
public class C0286j extends AbstractC0271a {
    @Override // com.igexin.p016a.p018b.p019a.AbstractC0271a
    /* renamed from: a */
    public boolean mo732a(AbstractC0487d abstractC0487d) {
        return false;
    }

    @Override // com.igexin.p016a.p018b.p019a.AbstractC0271a
    /* renamed from: a */
    public boolean mo733a(Object obj) {
        if ((obj instanceof C0432k) && !C0343g.f854n) {
            C0329n.m963c();
            if (((C0432k) obj).f1098a) {
                ActivityC0476a.m1405a("loginRsp|" + C0343g.f860t + "|success");
                C0282f.m743a().m788g();
                C0343g.f854n = true;
                C0282f.m743a().m794m();
                if (C0343g.f810A == null) {
                    C0282f.m743a().m789h();
                }
                try {
                    if ((System.currentTimeMillis() - C0343g.f819J) - 259200000 > 0 && C0267i.f601l) {
                        if (!C0493a.m1463a(C0282f.m743a().m798q()).equals(C0282f.m743a().m796o()) || C0343g.f819J == 0) {
                            C0343g.f819J = System.currentTimeMillis();
                            C0282f.m743a().m797p();
                        }
                    }
                } catch (Exception e) {
                }
                try {
                    if ((System.currentTimeMillis() - C0343g.f818I) - Consts.TIME_24HOUR > 0) {
                        C0282f.m743a().m791j();
                    }
                } catch (Exception e2) {
                }
                if ((System.currentTimeMillis() - C0343g.f817H) - Consts.TIME_24HOUR > 0) {
                    C0282f.m743a().m777b(C0343g.f843c);
                    C0282f.m743a().m790i();
                    C0343g.f817H = System.currentTimeMillis();
                }
                if (!C0343g.f855o) {
                    C0282f.m743a().m793l();
                    C0343g.f855o = true;
                }
                try {
                    if ((System.currentTimeMillis() - C0343g.f821L) - Consts.TIME_24HOUR > 0) {
                        C0472d.m1371c().m1445a((AbstractC0487d) new C0450c(new C0338e(C0343g.m1023a())), false, true);
                    }
                } catch (Exception e3) {
                }
                C0321f.m940a().m952b();
                C0340f.m977a().m993g().m1304a();
            } else {
                ActivityC0476a.m1405a("loginRsp|" + C0343g.f860t + "|failed");
                C0321f.m940a().m951a(0L);
                C0282f.m743a().m785e();
                C0472d.m1371c().m1446a(new C0421b());
                C0472d.m1371c().m1383d();
            }
        }
        return true;
    }
}
