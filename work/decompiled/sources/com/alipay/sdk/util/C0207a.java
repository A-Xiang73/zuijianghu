package com.alipay.sdk.util;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;

/* renamed from: com.alipay.sdk.util.a */
/* loaded from: classes.dex */
public final class C0207a {

    /* renamed from: a */
    private static final String f454a = "00:00:00:00:00:00";

    /* renamed from: e */
    private static C0207a f455e = null;

    /* renamed from: b */
    private String f456b;

    /* renamed from: c */
    private String f457c;

    /* renamed from: d */
    private String f458d;

    /* renamed from: a */
    public static C0207a m454a(Context context) {
        if (f455e == null) {
            f455e = new C0207a(context);
        }
        return f455e;
    }

    private C0207a(Context context) {
        try {
            try {
                TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService("phone");
                m457b(telephonyManager.getDeviceId());
                String subscriberId = telephonyManager.getSubscriberId();
                this.f456b = subscriberId != null ? (subscriberId + "000000000000000").substring(0, 15) : subscriberId;
                this.f458d = ((WifiManager) context.getSystemService("wifi")).getConnectionInfo().getMacAddress();
                if (TextUtils.isEmpty(this.f458d)) {
                    this.f458d = f454a;
                }
            } catch (Exception e) {
                e.printStackTrace();
                if (TextUtils.isEmpty(this.f458d)) {
                    this.f458d = f454a;
                }
            }
        } catch (Throwable th) {
            if (TextUtils.isEmpty(this.f458d)) {
                this.f458d = f454a;
            }
            throw th;
        }
    }

    /* renamed from: a */
    public final String m461a() {
        if (TextUtils.isEmpty(this.f456b)) {
            this.f456b = "000000000000000";
        }
        return this.f456b;
    }

    /* renamed from: b */
    public final String m462b() {
        if (TextUtils.isEmpty(this.f457c)) {
            this.f457c = "000000000000000";
        }
        return this.f457c;
    }

    /* renamed from: a */
    private void m455a(String str) {
        this.f456b = str != null ? (str + "000000000000000").substring(0, 15) : str;
    }

    /* renamed from: b */
    private void m457b(String str) {
        String str2;
        if (str != null) {
            byte[] bytes = str.getBytes();
            for (int i = 0; i < bytes.length; i++) {
                if (bytes[i] < 48 || bytes[i] > 57) {
                    bytes[i] = 48;
                }
            }
            str2 = (new String(bytes) + "000000000000000").substring(0, 15);
        } else {
            str2 = str;
        }
        this.f457c = str2;
    }

    /* renamed from: d */
    private String m459d() {
        String str = m462b() + "|";
        String m461a = m461a();
        if (TextUtils.isEmpty(m461a)) {
            return str + "000000000000000";
        }
        return str + m461a;
    }

    /* renamed from: c */
    public final String m463c() {
        return this.f458d;
    }

    /* renamed from: b */
    public static EnumC0210d m456b(Context context) {
        EnumC0210d enumC0210d;
        try {
            NetworkInfo activeNetworkInfo = ((ConnectivityManager) context.getSystemService("connectivity")).getActiveNetworkInfo();
            if (activeNetworkInfo != null && activeNetworkInfo.getType() == 0) {
                enumC0210d = EnumC0210d.m475a(activeNetworkInfo.getSubtype());
            } else if (activeNetworkInfo != null && activeNetworkInfo.getType() == 1) {
                enumC0210d = EnumC0210d.WIFI;
            } else {
                enumC0210d = EnumC0210d.NONE;
            }
            return enumC0210d;
        } catch (Exception e) {
            return EnumC0210d.NONE;
        }
    }

    /* renamed from: c */
    public static String m458c(Context context) {
        C0207a m454a = m454a(context);
        String str = m454a.m462b() + "|";
        String m461a = m454a.m461a();
        return (TextUtils.isEmpty(m461a) ? str + "000000000000000" : str + m461a).substring(0, 8);
    }

    /* renamed from: d */
    public static String m460d(Context context) {
        if (context == null) {
            return "";
        }
        try {
            return context.getResources().getConfiguration().locale.toString();
        } catch (Throwable th) {
            return "";
        }
    }
}
