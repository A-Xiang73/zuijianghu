package com.alipay.sdk.protocol;

import android.text.TextUtils;
import com.igexin.sdk.PushConfig;

/* renamed from: com.alipay.sdk.protocol.a */
/* loaded from: classes.dex */
public enum EnumC0201a {
    None(PushConfig.sdk_conf_debug_level),
    WapPay("js://wappay"),
    Update("js://update");


    /* renamed from: d */
    private String f428d;

    EnumC0201a(String str) {
        this.f428d = str;
    }

    /* renamed from: a */
    public static EnumC0201a m410a(String str) {
        if (TextUtils.isEmpty(str)) {
            return None;
        }
        EnumC0201a enumC0201a = None;
        for (EnumC0201a enumC0201a2 : values()) {
            if (str.startsWith(enumC0201a2.f428d)) {
                return enumC0201a2;
            }
        }
        return enumC0201a;
    }
}
