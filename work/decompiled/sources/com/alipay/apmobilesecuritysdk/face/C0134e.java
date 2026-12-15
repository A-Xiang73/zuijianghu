package com.alipay.apmobilesecuritysdk.face;

import android.content.Context;
import com.alipay.apmobilesecuritysdk.p005a.C0107a;
import java.util.Map;

/* renamed from: com.alipay.apmobilesecuritysdk.face.e */
/* loaded from: classes.dex */
public final class C0134e {
    /* renamed from: a */
    public static synchronized String m184a(Context context, Map<String, String> map) {
        String m111a;
        synchronized (C0134e.class) {
            m111a = new C0107a(context).m111a(map);
        }
        return m111a;
    }
}
