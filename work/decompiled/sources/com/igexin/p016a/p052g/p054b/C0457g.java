package com.igexin.p016a.p052g.p054b;

import com.igexin.p016a.p017a.C0267i;
import com.igexin.p016a.p018b.C0340f;
import com.igexin.p016a.p018b.EnumC0305c;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p051f.C0437a;
import java.util.Calendar;
import java.util.concurrent.TimeUnit;

/* renamed from: com.igexin.a.g.b.g */
/* loaded from: classes.dex */
public class C0457g extends AbstractC0458h {

    /* renamed from: c */
    private static C0457g f1172c;

    /* renamed from: a */
    private boolean f1173a;

    public C0457g() {
        super(3600000L);
        this.f1173a = false;
        this.f1253A = true;
    }

    /* renamed from: g */
    public static C0457g m1345g() {
        if (f1172c == null) {
            f1172c = new C0457g();
        }
        return f1172c;
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public int mo968a_() {
        return 0;
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: c */
    public void mo1047c() {
        super.mo1047c();
        if (this.f1277x) {
            return;
        }
        m1346h();
    }

    /* renamed from: h */
    public void m1346h() {
        long j = 3600000;
        long currentTimeMillis = System.currentTimeMillis();
        if (C0267i.f595f != 0) {
            Calendar calendar = Calendar.getInstance();
            if (C0282f.m743a().m767a(currentTimeMillis)) {
                if (!this.f1173a) {
                    this.f1173a = true;
                    C0437a c0437a = new C0437a();
                    c0437a.m1271a(EnumC0305c.stop);
                    C0340f.m977a().m993g().m1303a(c0437a);
                }
                if (C0267i.f594e + C0267i.f595f > 24) {
                    calendar.set(11, (C0267i.f594e + C0267i.f595f) - 24);
                } else {
                    calendar.set(11, C0267i.f594e + C0267i.f595f);
                }
                calendar.set(12, 0);
                calendar.set(13, 0);
                if (calendar.getTimeInMillis() < currentTimeMillis) {
                    calendar.add(5, 1);
                }
            } else {
                if (this.f1173a) {
                    this.f1173a = false;
                    C0437a c0437a2 = new C0437a();
                    c0437a2.m1271a(EnumC0305c.start);
                    C0340f.m977a().m993g().m1303a(c0437a2);
                }
                calendar.set(11, C0267i.f594e);
                calendar.set(12, 0);
                calendar.set(13, 0);
                if (calendar.getTimeInMillis() < currentTimeMillis) {
                    calendar.add(5, 1);
                }
            }
            j = calendar.getTimeInMillis() - currentTimeMillis;
        } else if (this.f1173a) {
            this.f1173a = false;
            C0437a c0437a3 = new C0437a();
            c0437a3.m1271a(EnumC0305c.start);
            C0340f.m977a().m993g().m1303a(c0437a3);
        }
        if (C0267i.f596g > currentTimeMillis + j) {
            j = C0267i.f596g - currentTimeMillis;
            if (!this.f1173a) {
                this.f1173a = true;
                C0437a c0437a4 = new C0437a();
                c0437a4.m1271a(EnumC0305c.stop);
                C0340f.m977a().m993g().m1303a(c0437a4);
            }
        }
        m1421a(j, TimeUnit.MILLISECONDS);
    }

    @Override // com.igexin.p016a.p052g.p054b.AbstractC0458h
    /* renamed from: i */
    protected void mo1198i() {
    }
}
