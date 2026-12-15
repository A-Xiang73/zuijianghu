package com.igexin.p016a.p026c;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.C0340f;
import com.igexin.p016a.p018b.p023d.InterfaceC0316a;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/* renamed from: com.igexin.a.c.a */
/* loaded from: classes.dex */
public class C0355a extends AbstractC0487d {

    /* renamed from: e */
    private static final String f889e = C0266h.f589a;

    /* renamed from: a */
    protected SQLiteDatabase f890a;

    /* renamed from: b */
    protected Cursor f891b;

    /* renamed from: c */
    List f892c;

    /* renamed from: d */
    boolean f893d;

    public C0355a() {
        super(1);
        this.f892c = new LinkedList();
    }

    /* renamed from: a */
    public void m1045a(InterfaceC0316a interfaceC0316a) {
        this.f892c.add(interfaceC0316a);
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public final int mo968a_() {
        return -2147483639;
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: b */
    public void mo1046b() {
        super.mo1046b();
        this.f890a = C0340f.m977a().m996j().getWritableDatabase();
        this.f890a.setVersion(1);
        Iterator it = this.f892c.iterator();
        while (it.hasNext()) {
            ((InterfaceC0316a) it.next()).mo719a(this.f890a);
        }
        for (InterfaceC0316a interfaceC0316a : this.f892c) {
            if (this.f893d) {
                interfaceC0316a.mo723c(this.f890a);
            } else {
                interfaceC0316a.mo721b(this.f890a);
            }
        }
        C0472d.m1371c().m1446a(new C0357c(-980948));
        C0472d.m1371c().m1383d();
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: c */
    public void mo1047c() {
        super.mo1047c();
        if (this.f891b != null) {
            try {
                this.f891b.close();
            } catch (Exception e) {
            }
        }
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: d */
    public void mo1048d() {
        super.mo1048d();
        this.f1279z = true;
        this.f1272U = true;
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: e */
    protected void mo1049e() {
    }
}
