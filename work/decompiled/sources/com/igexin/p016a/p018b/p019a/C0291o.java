package com.igexin.p016a.p018b.p019a;

import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.C0340f;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.p023d.C0321f;
import com.igexin.p016a.p047e.p050c.C0430i;
import com.igexin.p016a.p047e.p050c.C0436o;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import com.igexin.p056b.p065b.C0493a;

/* renamed from: com.igexin.a.b.a.o */
/* loaded from: classes.dex */
public class C0291o extends AbstractC0271a {

    /* renamed from: a */
    private static final String f653a = C0266h.f589a;

    @Override // com.igexin.p016a.p018b.p019a.AbstractC0271a
    /* renamed from: a */
    public boolean mo732a(AbstractC0487d abstractC0487d) {
        return false;
    }

    @Override // com.igexin.p016a.p018b.p019a.AbstractC0271a
    /* renamed from: a */
    public boolean mo733a(Object obj) {
        boolean z;
        if (obj instanceof C0436o) {
            C0436o c0436o = (C0436o) obj;
            if (c0436o.f1117a != C0343g.f859s) {
                C0343g.f855o = false;
                C0321f.m940a().m951a(c0436o.f1117a);
                C0343g.f817H = 0L;
                z = true;
            } else {
                z = false;
            }
            C0430i m780c = C0282f.m743a().m780c();
            ActivityC0476a.m1405a("CoreAction loginCommand.session|" + m780c.f1092a);
            ActivityC0476a.m1405a("newtoken|" + C0493a.m1463a(String.valueOf(C0343g.f859s)));
            C0340f.m977a().m992f().m1320a("S-" + m780c.f1092a, m780c);
            if (z) {
            }
        }
        return true;
    }
}
