package com.igexin.p016a.p018b.p023d;

import android.content.ContentValues;
import com.igexin.p016a.p026c.AbstractC0358d;

/* renamed from: com.igexin.a.b.d.e */
/* loaded from: classes.dex */
class C0320e extends AbstractC0358d {

    /* renamed from: a */
    final /* synthetic */ long f759a;

    /* renamed from: b */
    final /* synthetic */ C0318c f760b;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    C0320e(C0318c c0318c, ContentValues contentValues, long j) {
        super(contentValues);
        this.f760b = c0318c;
        this.f759a = j;
    }

    @Override // com.igexin.p016a.p026c.AbstractC0358d
    /* renamed from: a */
    public void mo727a() {
        this.f897c.delete("ral", "id=?", new String[]{String.valueOf(this.f759a)});
    }
}
