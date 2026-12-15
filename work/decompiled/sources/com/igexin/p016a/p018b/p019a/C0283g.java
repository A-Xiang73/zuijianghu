package com.igexin.p016a.p018b.p019a;

import com.igexin.p016a.p018b.p021b.C0303h;
import java.util.Comparator;

/* renamed from: com.igexin.a.b.a.g */
/* loaded from: classes.dex */
class C0283g implements Comparator {

    /* renamed from: a */
    final /* synthetic */ C0282f f645a;

    C0283g(C0282f c0282f) {
        this.f645a = c0282f;
    }

    @Override // java.util.Comparator
    /* renamed from: a, reason: merged with bridge method [inline-methods] */
    public int compare(C0303h c0303h, C0303h c0303h2) {
        if (c0303h.m887c() != c0303h2.m887c()) {
            return c0303h.m887c().compareTo(c0303h2.m887c());
        }
        return 0;
    }
}
