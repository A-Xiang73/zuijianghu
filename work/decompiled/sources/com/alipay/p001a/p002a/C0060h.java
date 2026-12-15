package com.alipay.p001a.p002a;

import com.alipay.p001a.p003b.C0065a;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.json.alipay.C0577c;

/* renamed from: com.alipay.a.a.h */
/* loaded from: classes.dex */
public final class C0060h implements InterfaceC0061i, InterfaceC0062j {
    /* renamed from: a */
    private static Map<Object, Object> m10a(Type type) {
        while (type != Properties.class) {
            if (type == Hashtable.class) {
                return new Hashtable();
            }
            if (type == IdentityHashMap.class) {
                return new IdentityHashMap();
            }
            if (type == SortedMap.class || type == TreeMap.class) {
                return new TreeMap();
            }
            if (type == ConcurrentMap.class || type == ConcurrentHashMap.class) {
                return new ConcurrentHashMap();
            }
            if (type == Map.class || type == HashMap.class) {
                return new HashMap();
            }
            if (type == LinkedHashMap.class) {
                return new LinkedHashMap();
            }
            if (!(type instanceof ParameterizedType)) {
                Class cls = (Class) type;
                if (cls.isInterface()) {
                    throw new IllegalArgumentException("unsupport type " + type);
                }
                try {
                    return (Map) cls.newInstance();
                } catch (Exception e) {
                    throw new IllegalArgumentException("unsupport type " + type, e);
                }
            }
            type = ((ParameterizedType) type).getRawType();
        }
        return new Properties();
    }

    @Override // com.alipay.p001a.p002a.InterfaceC0062j
    /* renamed from: a */
    public final Object mo2a(Object obj) {
        TreeMap treeMap = new TreeMap();
        for (Map.Entry entry : ((Map) obj).entrySet()) {
            if (!(entry.getKey() instanceof String)) {
                throw new IllegalArgumentException("Map key must be String!");
            }
            treeMap.put((String) entry.getKey(), C0058f.m9b(entry.getValue()));
        }
        return treeMap;
    }

    @Override // com.alipay.p001a.p002a.InterfaceC0061i
    /* renamed from: a */
    public final Object mo3a(Object obj, Type type) {
        if (!obj.getClass().equals(C0577c.class)) {
            return null;
        }
        C0577c c0577c = (C0577c) obj;
        Map<Object, Object> m10a = m10a(type);
        if (!(type instanceof ParameterizedType)) {
            throw new IllegalArgumentException("Deserialize Map must be Generics!");
        }
        ParameterizedType parameterizedType = (ParameterizedType) type;
        Type type2 = parameterizedType.getActualTypeArguments()[0];
        Type type3 = parameterizedType.getActualTypeArguments()[1];
        if (String.class != type2) {
            throw new IllegalArgumentException("Deserialize Map Key must be String.class");
        }
        Iterator m1667a = c0577c.m1667a();
        while (m1667a.hasNext()) {
            String str = (String) m1667a.next();
            if (C0065a.m12a((Class<?>) type3)) {
                m10a.put(str, c0577c.m1666a(str));
            } else {
                m10a.put(str, C0057e.m6a(c0577c.m1666a(str), type3));
            }
        }
        return m10a;
    }

    @Override // com.alipay.p001a.p002a.InterfaceC0061i, com.alipay.p001a.p002a.InterfaceC0062j
    /* renamed from: a */
    public final boolean mo4a(Class<?> cls) {
        return Map.class.isAssignableFrom(cls);
    }
}
