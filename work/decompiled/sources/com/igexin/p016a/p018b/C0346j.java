package com.igexin.p016a.p018b;

/* renamed from: com.igexin.a.b.j */
/* loaded from: classes.dex */
/* synthetic */ class C0346j {

    /* renamed from: a */
    static final /* synthetic */ int[] f872a;

    /* renamed from: b */
    static final /* synthetic */ int[] f873b = new int[EnumC0348l.values().length];

    static {
        try {
            f873b[EnumC0348l.DETECT.ordinal()] = 1;
        } catch (NoSuchFieldError e) {
        }
        try {
            f873b[EnumC0348l.STABLE.ordinal()] = 2;
        } catch (NoSuchFieldError e2) {
        }
        try {
            f873b[EnumC0348l.PENDING.ordinal()] = 3;
        } catch (NoSuchFieldError e3) {
        }
        f872a = new int[EnumC0347k.values().length];
        try {
            f872a[EnumC0347k.HEARTBEAT_OK.ordinal()] = 1;
        } catch (NoSuchFieldError e4) {
        }
        try {
            f872a[EnumC0347k.HEARTBEAT_TIMEOUT.ordinal()] = 2;
        } catch (NoSuchFieldError e5) {
        }
        try {
            f872a[EnumC0347k.NETWORK_ERROR.ordinal()] = 3;
        } catch (NoSuchFieldError e6) {
        }
        try {
            f872a[EnumC0347k.NETWORK_SWITCH.ordinal()] = 4;
        } catch (NoSuchFieldError e7) {
        }
    }
}
