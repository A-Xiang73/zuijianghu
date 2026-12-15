package com.alipay.sdk.util;

import com.igexin.sdk.PushConfig;

/* renamed from: com.alipay.sdk.util.d */
/* loaded from: classes.dex */
public enum EnumC0210d {
    WIFI(0, "WIFI"),
    NETWORK_TYPE_1(1, "unicom2G"),
    NETWORK_TYPE_2(2, "mobile2G"),
    NETWORK_TYPE_4(4, "telecom2G"),
    NETWORK_TYPE_5(5, "telecom3G"),
    NETWORK_TYPE_6(6, "telecom3G"),
    NETWORK_TYPE_12(12, "telecom3G"),
    NETWORK_TYPE_8(8, "unicom3G"),
    NETWORK_TYPE_3(3, "unicom3G"),
    NETWORK_TYPE_13(13, "LTE"),
    NETWORK_TYPE_11(11, "IDEN"),
    NETWORK_TYPE_9(9, "HSUPA"),
    NETWORK_TYPE_10(10, "HSPA"),
    NETWORK_TYPE_15(15, "HSPAP"),
    NONE(-1, PushConfig.sdk_conf_debug_level);


    /* renamed from: p */
    private int f477p;

    /* renamed from: q */
    private String f478q;

    EnumC0210d(int i, String str) {
        this.f477p = i;
        this.f478q = str;
    }

    /* renamed from: b */
    private int m476b() {
        return this.f477p;
    }

    /* renamed from: a */
    public final String m477a() {
        return this.f478q;
    }

    /* renamed from: a */
    public static EnumC0210d m475a(int i) {
        for (EnumC0210d enumC0210d : values()) {
            if (enumC0210d.f477p == i) {
                return enumC0210d;
            }
        }
        return NONE;
    }
}
