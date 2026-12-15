package com.alipay.sdk.protocol;

import android.content.Context;
import android.text.TextUtils;
import com.alipay.sdk.cons.C0179b;
import com.alipay.sdk.cons.C0180c;
import com.alipay.sdk.sys.C0203a;
import com.alipay.sdk.sys.C0204b;
import com.alipay.sdk.tid.C0205a;
import com.alipay.sdk.tid.C0206b;
import com.alipay.sdk.util.C0207a;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;

/* renamed from: com.alipay.sdk.protocol.b */
/* loaded from: classes.dex */
public final class C0202b {

    /* renamed from: a */
    public EnumC0201a f429a;

    /* renamed from: b */
    public String[] f430b;

    /* renamed from: c */
    private String f431c;

    private C0202b(String str) {
        this.f431c = str;
    }

    private C0202b(String str, EnumC0201a enumC0201a) {
        this.f431c = str;
        this.f429a = enumC0201a;
    }

    /* renamed from: a */
    private static void m413a(C0202b c0202b) {
        String[] strArr = c0202b.f430b;
        if (strArr.length == 3 && TextUtils.equals(C0179b.f337c, strArr[0])) {
            Context context = C0204b.m426a().f447a;
            C0206b m445a = C0206b.m445a();
            if (!TextUtils.isEmpty(strArr[1]) && !TextUtils.isEmpty(strArr[2])) {
                m445a.f452a = strArr[1];
                m445a.f453b = strArr[2];
                C0205a c0205a = new C0205a(context);
                try {
                    c0205a.m442a(C0207a.m454a(context).m461a(), C0207a.m454a(context).m462b(), m445a.f452a, m445a.f453b);
                } catch (Exception e) {
                } finally {
                    c0205a.close();
                }
            }
        }
    }

    /* renamed from: a */
    public static List<C0202b> m412a(JSONObject jSONObject) {
        ArrayList arrayList = new ArrayList();
        if (jSONObject != null) {
            String optString = jSONObject.optString(C0180c.f349e, "");
            String[] split = !TextUtils.isEmpty(optString) ? optString.split(";") : null;
            for (int i = 0; i < split.length; i++) {
                EnumC0201a m410a = EnumC0201a.m410a(split[i]);
                if (m410a != EnumC0201a.None) {
                    C0202b c0202b = new C0202b(split[i], m410a);
                    c0202b.f430b = m414a(split[i]);
                    arrayList.add(c0202b);
                }
            }
        }
        return arrayList;
    }

    /* renamed from: a */
    private static String[] m414a(String str) {
        ArrayList arrayList = new ArrayList();
        int indexOf = str.indexOf(40);
        int lastIndexOf = str.lastIndexOf(41);
        if (indexOf == -1 || lastIndexOf == -1 || lastIndexOf <= indexOf) {
            return null;
        }
        String[] split = str.substring(indexOf + 1, lastIndexOf).split(",");
        if (split != null) {
            for (int i = 0; i < split.length; i++) {
                if (!TextUtils.isEmpty(split[i])) {
                    arrayList.add(split[i].trim().replaceAll("'", "").replaceAll(C0203a.f436e, ""));
                }
            }
        }
        return (String[]) arrayList.toArray(new String[0]);
    }

    /* renamed from: b */
    private static String[] m416b(String str) {
        if (TextUtils.isEmpty(str)) {
            return null;
        }
        return str.split(";");
    }

    /* renamed from: a */
    private String m411a() {
        return this.f431c;
    }

    /* renamed from: b */
    private EnumC0201a m415b() {
        return this.f429a;
    }

    /* renamed from: c */
    private String[] m417c() {
        return this.f430b;
    }
}
