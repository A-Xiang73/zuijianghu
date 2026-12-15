package com.alipay.apmobilesecuritysdk.p011f;

import android.content.Context;
import android.content.SharedPreferences;
import com.alipay.security.mobile.module.commonutils.C0232a;
import com.alipay.security.mobile.module.commonutils.crypto.C0239d;
import com.alipay.security.mobile.module.localstorage.C0256c;
import java.util.UUID;

/* renamed from: com.alipay.apmobilesecuritysdk.f.b */
/* loaded from: classes.dex */
public final class C0128b {

    /* renamed from: a */
    private static String f151a = "";

    /* renamed from: a */
    public static synchronized String m168a(Context context) {
        String str;
        SharedPreferences.Editor edit;
        synchronized (C0128b.class) {
            if (C0232a.m556a(f151a)) {
                String m708a = C0256c.m708a(context, "alipay_vkey_random", "random", "");
                f151a = m708a;
                if (C0232a.m556a(m708a)) {
                    f151a = C0239d.m580a(UUID.randomUUID().toString());
                    String str2 = f151a;
                    if (str2 != null && (edit = context.getSharedPreferences("alipay_vkey_random", 0).edit()) != null) {
                        edit.clear();
                        edit.putString("random", str2);
                        edit.commit();
                    }
                }
            }
            str = f151a;
        }
        return str;
    }
}
