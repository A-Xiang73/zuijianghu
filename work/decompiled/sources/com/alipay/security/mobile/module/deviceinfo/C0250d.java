package com.alipay.security.mobile.module.deviceinfo;

import android.content.Context;
import android.net.ConnectivityManager;
import android.os.Build;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import com.alipay.security.mobile.module.commonutils.C0232a;
import com.alipay.security.mobile.module.deviceinfo.constant.C0249a;
import java.io.File;

/* renamed from: com.alipay.security.mobile.module.deviceinfo.d */
/* loaded from: classes.dex */
public final class C0250d {

    /* renamed from: a */
    private static C0250d f565a = new C0250d();

    private C0250d() {
    }

    /* renamed from: a */
    public static C0250d m654a() {
        return f565a;
    }

    /* renamed from: a */
    private static String m655a(String str, String str2) {
        try {
            return (String) Class.forName("android.os.SystemProperties").getMethod("get", String.class, String.class).invoke(null, str, str2);
        } catch (Exception e) {
            return str2;
        }
    }

    /* renamed from: a */
    public static boolean m656a(Context context) {
        boolean z;
        int length;
        try {
            if (Build.HARDWARE.contains("goldfish") || Build.PRODUCT.contains("sdk") || Build.FINGERPRINT.contains("generic")) {
                return true;
            }
            TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService("phone");
            if (telephonyManager != null) {
                String deviceId = telephonyManager.getDeviceId();
                if (deviceId != null && (length = deviceId.length()) != 0) {
                    int i = 0;
                    while (true) {
                        if (i >= length) {
                            z = true;
                            break;
                        }
                        if (!Character.isWhitespace(deviceId.charAt(i)) && deviceId.charAt(i) != '0') {
                            z = false;
                            break;
                        }
                        i++;
                    }
                } else {
                    z = true;
                }
                if (z) {
                    return true;
                }
            }
            return C0232a.m556a(Settings.Secure.getString(context.getContentResolver(), "android_id"));
        } catch (Exception e) {
            return false;
        }
    }

    /* renamed from: b */
    public static String m657b() {
        return C0249a.f563a;
    }

    /* renamed from: b */
    private static String m658b(Context context) {
        try {
            ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService("connectivity");
            if (connectivityManager.getActiveNetworkInfo().isConnected()) {
                String typeName = connectivityManager.getActiveNetworkInfo().getTypeName();
                return typeName == null ? false : typeName.equalsIgnoreCase("WIFI") ? "WIFI" : connectivityManager.getActiveNetworkInfo().getExtraInfo();
            }
        } catch (Exception e) {
        }
        return "";
    }

    /* renamed from: c */
    public static boolean m659c() {
        String[] strArr = {"/system/bin/", "/system/xbin/", "/system/sbin/", "/sbin/", "/vendor/bin/"};
        for (int i = 0; i < 5; i++) {
            try {
                if (new File(strArr[i] + "su").exists()) {
                    return true;
                }
            } catch (Exception e) {
            }
        }
        return false;
    }

    /* renamed from: d */
    public static String m660d() {
        return Build.BOARD;
    }

    /* renamed from: e */
    public static String m661e() {
        return Build.BRAND;
    }

    /* renamed from: f */
    public static String m662f() {
        return Build.DEVICE;
    }

    /* renamed from: g */
    public static String m663g() {
        return Build.DISPLAY;
    }

    /* renamed from: h */
    public static String m664h() {
        return Build.VERSION.INCREMENTAL;
    }

    /* renamed from: i */
    public static String m665i() {
        return Build.MANUFACTURER;
    }

    /* renamed from: j */
    public static String m666j() {
        return Build.MODEL;
    }

    /* renamed from: k */
    public static String m667k() {
        return Build.PRODUCT;
    }

    /* renamed from: l */
    public static String m668l() {
        return Build.VERSION.RELEASE;
    }

    /* renamed from: m */
    public static String m669m() {
        return Build.VERSION.SDK;
    }

    /* renamed from: n */
    public static String m670n() {
        return Build.TAGS;
    }

    /* renamed from: o */
    public static String m671o() {
        return m655a("ro.kernel.qemu", "0");
    }

    /* renamed from: p */
    private static String m672p() {
        return m655a("gsm.sim.state", "");
    }

    /* renamed from: q */
    private static String m673q() {
        return m655a("gsm.sim.state.2", "");
    }

    /* renamed from: r */
    private static String m674r() {
        return m655a("wifi.interface", "");
    }

    /* renamed from: s */
    private static String m675s() {
        return m655a("sys.usb.state", "");
    }
}
