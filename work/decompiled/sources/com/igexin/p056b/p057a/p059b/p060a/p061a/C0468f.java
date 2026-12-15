package com.igexin.p056b.p057a.p059b.p060a.p061a;

import java.util.Comparator;

/* renamed from: com.igexin.b.a.b.a.a.f */
/* loaded from: classes.dex */
class C0468f implements Comparator {

    /* renamed from: a */
    final /* synthetic */ C0467e f1210a;

    C0468f(C0467e c0467e) {
        this.f1210a = c0467e;
    }

    @Override // java.util.Comparator
    /* renamed from: a, reason: merged with bridge method [inline-methods] */
    public int compare(C0469g c0469g, C0469g c0469g2) {
        if (c0469g == null) {
            return 1;
        }
        if (c0469g2 == null) {
            return -1;
        }
        if (c0469g.f1263K + c0469g.f1261I > c0469g2.f1263K + c0469g2.f1261I) {
            return 1;
        }
        return ((long) c0469g.f1263K) + c0469g.f1261I < ((long) c0469g2.f1263K) + c0469g2.f1261I ? -1 : 0;
    }
}
