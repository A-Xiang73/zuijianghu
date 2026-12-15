package com.alipay.apmobilesecuritysdk.p009d;

import android.content.Context;

/* renamed from: com.alipay.apmobilesecuritysdk.d.b */
/* loaded from: classes.dex */
public final class C0120b {
    /* renamed from: a */
    public static String m135a(Context context) {
        try {
            return (String) Class.forName("com.ut.device.UTDevice").getMethod("getUtdid", Context.class).invoke(null, context);
        } catch (Exception e) {
            return "";
        }
    }
}
