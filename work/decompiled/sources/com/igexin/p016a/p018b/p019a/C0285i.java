package com.igexin.p016a.p018b.p019a;

import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.C0345i;
import com.igexin.p016a.p018b.EnumC0347k;
import com.igexin.p016a.p047e.p050c.C0429h;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;

/* renamed from: com.igexin.a.b.a.i */
/* loaded from: classes.dex */
public class C0285i extends AbstractC0271a {

    /* renamed from: a */
    private static final String f648a = C0266h.f589a;

    @Override // com.igexin.p016a.p018b.p019a.AbstractC0271a
    /* renamed from: a */
    public boolean mo732a(AbstractC0487d abstractC0487d) {
        return false;
    }

    @Override // com.igexin.p016a.p018b.p019a.AbstractC0271a
    /* renamed from: a */
    public boolean mo733a(Object obj) {
        if (!(obj instanceof C0429h)) {
            return true;
        }
        ActivityC0476a.m1405a("heartbeatRsp");
        C0345i.m1028a().m1031a(EnumC0347k.HEARTBEAT_OK);
        return true;
    }
}
