package com.igexin.getuiext.service;

import com.igexin.getuiext.data.C0508d;
import java.util.Comparator;

/* renamed from: com.igexin.getuiext.service.d */
/* loaded from: classes.dex */
final class C0512d implements Comparator {
    C0512d() {
    }

    @Override // java.util.Comparator
    /* renamed from: a, reason: merged with bridge method [inline-methods] */
    public int compare(C0508d c0508d, C0508d c0508d2) {
        if (c0508d.m1587a() != c0508d2.m1587a()) {
            return c0508d.m1587a().compareTo(c0508d2.m1587a());
        }
        return 0;
    }
}
