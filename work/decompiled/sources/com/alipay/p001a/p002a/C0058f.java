package com.alipay.p001a.p002a;

import com.alipay.p001a.p003b.C0065a;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.json.alipay.C0576b;
import org.json.alipay.C0577c;

/* renamed from: com.alipay.a.a.f */
/* loaded from: classes.dex */
public final class C0058f {

    /* renamed from: a */
    private static List<InterfaceC0062j> f2a;

    static {
        ArrayList arrayList = new ArrayList();
        f2a = arrayList;
        arrayList.add(new C0064l());
        f2a.add(new C0056d());
        f2a.add(new C0055c());
        f2a.add(new C0060h());
        f2a.add(new C0054b());
        f2a.add(new C0053a());
        f2a.add(new C0059g());
    }

    /* renamed from: a */
    public static String m8a(Object obj) {
        if (obj == null) {
            return null;
        }
        Object m9b = m9b(obj);
        if (C0065a.m12a(m9b.getClass())) {
            return C0577c.m1665c(m9b.toString());
        }
        if (Collection.class.isAssignableFrom(m9b.getClass())) {
            return new C0576b((Collection) m9b).toString();
        }
        if (Map.class.isAssignableFrom(m9b.getClass())) {
            return new C0577c((Map) m9b).toString();
        }
        throw new IllegalArgumentException("Unsupported Class : " + m9b.getClass());
    }

    /* renamed from: b */
    public static Object m9b(Object obj) {
        Object mo2a;
        if (obj == null) {
            return null;
        }
        for (InterfaceC0062j interfaceC0062j : f2a) {
            if (interfaceC0062j.mo4a(obj.getClass()) && (mo2a = interfaceC0062j.mo2a(obj)) != null) {
                return mo2a;
            }
        }
        throw new IllegalArgumentException("Unsupported Class : " + obj.getClass());
    }
}
