package com.alipay.p001a.p002a;

import com.alipay.p001a.p003b.C0065a;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import org.json.alipay.C0576b;
import org.json.alipay.C0577c;

/* renamed from: com.alipay.a.a.e */
/* loaded from: classes.dex */
public final class C0057e {

    /* renamed from: a */
    static List<InterfaceC0061i> f1a;

    static {
        ArrayList arrayList = new ArrayList();
        f1a = arrayList;
        arrayList.add(new C0064l());
        f1a.add(new C0056d());
        f1a.add(new C0055c());
        f1a.add(new C0060h());
        f1a.add(new C0063k());
        f1a.add(new C0054b());
        f1a.add(new C0053a());
        f1a.add(new C0059g());
    }

    /* renamed from: a */
    public static final <T> T m6a(Object obj, Type type) {
        T t;
        for (InterfaceC0061i interfaceC0061i : f1a) {
            if (interfaceC0061i.mo4a(C0065a.m11a(type)) && (t = (T) interfaceC0061i.mo3a(obj, type)) != null) {
                return t;
            }
        }
        return null;
    }

    /* renamed from: a */
    public static final Object m7a(String str, Type type) {
        if (str == null || str.length() == 0) {
            return null;
        }
        String trim = str.trim();
        return (trim.startsWith("[") && trim.endsWith("]")) ? m6a(new C0576b(trim), type) : (trim.startsWith("{") && trim.endsWith("}")) ? m6a(new C0577c(trim), type) : m6a((Object) trim, type);
    }
}
