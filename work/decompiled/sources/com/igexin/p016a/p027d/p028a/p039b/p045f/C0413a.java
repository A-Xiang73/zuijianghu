package com.igexin.p016a.p027d.p028a.p039b.p045f;

import android.content.Context;
import com.alipay.sdk.sys.C0203a;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p027d.p028a.p039b.p040a.C0407b;
import com.igexin.p016a.p027d.p028a.p039b.p040a.InterfaceC0406a;
import com.igexin.p016a.p027d.p028a.p039b.p041b.C0409a;
import com.igexin.p016a.p027d.p028a.p039b.p043d.C0411a;
import com.igexin.p016a.p052g.p053a.C0450c;
import com.igexin.p016a.p052g.p054b.AbstractC0458h;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;

/* renamed from: com.igexin.a.d.a.b.f.a */
/* loaded from: classes.dex */
public class C0413a extends AbstractC0458h {

    /* renamed from: a */
    private static C0413a f1037a;

    /* renamed from: c */
    private static Context f1038c;

    /* renamed from: d */
    private static ArrayList f1039d = new ArrayList();

    public C0413a() {
        super(0L);
        this.f1253A = true;
        f1038c = C0409a.f1032a;
        f1039d.add(new C0407b(f1038c));
        m1235h();
    }

    /* renamed from: a */
    private boolean m1232a(String str) {
        String[] split = str.split(" ");
        String[] split2 = new SimpleDateFormat("mm HH dd MM yy").format(new Date()).split(" ");
        for (int i = 0; i < split2.length; i++) {
            if (!split[i].equals("*")) {
                if (split[i].startsWith("*/")) {
                    int intValue = Integer.valueOf(split[i].substring(2)).intValue();
                    if (intValue > 0 && Integer.valueOf(split2[i]).intValue() % intValue != 0) {
                        return false;
                    }
                } else if (!split2[i].equals(split[i])) {
                    return false;
                }
            }
        }
        return true;
    }

    /* renamed from: g */
    public static C0413a m1233g() {
        if (f1037a == null) {
            f1037a = new C0413a();
        }
        return f1037a;
    }

    /* renamed from: j */
    private long m1234j() {
        Date date = new Date(new Date().getTime() - C0409a.f1034c);
        return (3600 - (((Integer.valueOf(new SimpleDateFormat("mm").format(date)).intValue() * 60) + Integer.valueOf(new SimpleDateFormat("ss").format(date)).intValue()) % 3600)) * 1000;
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
        m1235h();
    }

    /* renamed from: h */
    public void m1235h() {
        m1421a(m1234j(), TimeUnit.MILLISECONDS);
    }

    @Override // com.igexin.p016a.p052g.p054b.AbstractC0458h
    /* renamed from: i */
    protected void mo1198i() {
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        Iterator it = f1039d.iterator();
        while (it.hasNext()) {
            InterfaceC0406a interfaceC0406a = (InterfaceC0406a) it.next();
            if (m1232a(interfaceC0406a.mo1212b())) {
                arrayList.add(interfaceC0406a);
            }
            if (m1232a(interfaceC0406a.mo1214c())) {
                arrayList2.add(interfaceC0406a);
            }
        }
        Iterator it2 = arrayList.iterator();
        while (it2.hasNext()) {
            ((InterfaceC0406a) it2.next()).mo1211a(f1038c);
        }
        Iterator it3 = arrayList2.iterator();
        while (it3.hasNext()) {
            InterfaceC0406a interfaceC0406a2 = (InterfaceC0406a) it3.next();
            String mo1213b = interfaceC0406a2.mo1213b(f1038c);
            if (mo1213b != null && !mo1213b.equals("")) {
                ActivityC0476a.m1406a("GBD", "bitype:" + interfaceC0406a2.mo1210a() + " bidata:" + mo1213b);
                try {
                    C0472d.m1371c().m1445a((AbstractC0487d) new C0450c(new C0411a(C0343g.m1023a(), mo1213b.getBytes(C0203a.f443l), interfaceC0406a2.mo1210a(), false)), false, true);
                } catch (Exception e) {
                }
            }
        }
    }
}
