package com.igexin.p016a.p027d;

import android.content.Context;
import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p027d.p028a.p029a.p036g.C0399a;
import com.igexin.p016a.p027d.p028a.p039b.p044e.C0412a;
import com.igexin.p016a.p027d.p046b.InterfaceC0414a;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* renamed from: com.igexin.a.d.a */
/* loaded from: classes.dex */
public class C0359a {

    /* renamed from: a */
    private static String f901a = C0266h.f589a;

    /* renamed from: c */
    private static C0359a f902c;

    /* renamed from: b */
    private List f903b = new ArrayList();

    private C0359a() {
    }

    /* renamed from: a */
    public static C0359a m1055a() {
        if (f902c == null) {
            f902c = new C0359a();
        }
        return f902c;
    }

    /* renamed from: a */
    public boolean m1056a(Context context) {
        C0399a c0399a = new C0399a();
        c0399a.mo1193a(context);
        C0412a c0412a = new C0412a();
        c0412a.mo1193a(context);
        this.f903b.add(c0399a);
        this.f903b.add(c0412a);
        return true;
    }

    /* renamed from: b */
    public void m1057b() {
        Iterator it = this.f903b.iterator();
        while (it.hasNext()) {
            ((InterfaceC0414a) it.next()).mo1192a();
        }
    }

    /* renamed from: c */
    public List m1058c() {
        return this.f903b;
    }
}
