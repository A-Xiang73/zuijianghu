package com.igexin.p016a.p026c;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.C0340f;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;

/* renamed from: com.igexin.a.c.d */
/* loaded from: classes.dex */
public abstract class AbstractC0358d extends AbstractC0487d {

    /* renamed from: a */
    private static final String f896a = C0266h.f589a;

    /* renamed from: c */
    protected SQLiteDatabase f897c;

    /* renamed from: d */
    protected Cursor f898d;

    /* renamed from: e */
    protected ContentValues f899e;

    /* renamed from: f */
    public C0357c f900f;

    public AbstractC0358d() {
        super(1);
    }

    public AbstractC0358d(ContentValues contentValues) {
        super(1);
        this.f899e = contentValues;
    }

    /* renamed from: a */
    public abstract void mo727a();

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public final int mo968a_() {
        return -2147483640;
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: b */
    public void mo1046b() {
        super.mo1046b();
        this.f897c = C0340f.m977a().m996j().getWritableDatabase();
        mo727a();
        if (this.f900f != null) {
            C0472d.m1371c().m1446a(this.f900f);
            C0472d.m1371c().m1383d();
        }
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: c */
    public void mo1047c() {
        super.mo1047c();
        if (this.f898d == null || this.f898d.isClosed()) {
            return;
        }
        try {
            this.f898d.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: d */
    public void mo1048d() {
        this.f1279z = true;
        this.f1272U = true;
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: e */
    protected void mo1049e() {
    }
}
