package com.alipay.sdk.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.widget.TextView;
import com.alipay.mobilesecuritysdk.face.C0138a;
import com.alipay.sdk.cons.C0178a;
import com.alipay.sdk.cons.C0179b;
import com.alipay.sdk.sys.C0204b;
import com.alipay.sdk.tid.C0206b;
import com.alipay.sdk.util.C0207a;
import com.alipay.sdk.util.C0215i;
import java.util.HashMap;
import java.util.Random;

/* renamed from: com.alipay.sdk.data.c */
/* loaded from: classes.dex */
public final class C0183c {

    /* renamed from: d */
    private static final String f372d = "virtualImeiAndImsi";

    /* renamed from: e */
    private static final String f373e = "virtual_imei";

    /* renamed from: f */
    private static final String f374f = "virtual_imsi";

    /* renamed from: g */
    private static C0183c f375g;

    /* renamed from: a */
    public String f376a;

    /* renamed from: b */
    public String f377b = "sdk-and-lite";

    /* renamed from: c */
    public String f378c;

    /* renamed from: c */
    private String m323c() {
        return this.f378c;
    }

    private C0183c() {
    }

    /* renamed from: a */
    public static synchronized C0183c m317a() {
        C0183c c0183c;
        synchronized (C0183c.class) {
            if (f375g == null) {
                f375g = new C0183c();
            }
            c0183c = f375g;
        }
        return c0183c;
    }

    /* renamed from: a */
    public final synchronized void m329a(String str) {
        if (!TextUtils.isEmpty(str)) {
            PreferenceManager.getDefaultSharedPreferences(C0204b.m426a().f447a).edit().putString(C0179b.f343i, str).commit();
            C0178a.f321b = str;
        }
    }

    /* renamed from: d */
    private static String m325d() {
        return "1";
    }

    /* renamed from: a */
    private static String m318a(Context context) {
        return Float.toString(new TextView(context).getTextSize());
    }

    /* renamed from: e */
    private static String m326e() {
        return "-1;-1";
    }

    /* renamed from: a */
    private String m320a(C0206b c0206b) {
        String str;
        String str2;
        Context context = C0204b.m426a().f447a;
        C0207a m454a = C0207a.m454a(context);
        if (TextUtils.isEmpty(this.f376a)) {
            String m491a = C0215i.m491a();
            String m497b = C0215i.m497b();
            String m503d = C0215i.m503d(context);
            String str3 = C0178a.f320a;
            this.f376a = "Msp/15.0.4 (" + m491a + ";" + m497b + ";" + m503d + ";" + str3.substring(0, str3.indexOf("://")) + ";" + C0215i.m505e(context) + ";" + Float.toString(new TextView(context).getTextSize());
        }
        String m477a = C0207a.m456b(context).m477a();
        String m461a = m454a.m461a();
        String m462b = m454a.m462b();
        Context context2 = C0204b.m426a().f447a;
        SharedPreferences sharedPreferences = context2.getSharedPreferences(f372d, 0);
        String string = sharedPreferences.getString(f374f, null);
        if (TextUtils.isEmpty(string)) {
            if (TextUtils.isEmpty(C0206b.m445a().f452a)) {
                String m432c = C0204b.m426a().m432c();
                str = TextUtils.isEmpty(m432c) ? m321b() : m432c.substring(3, 18);
            } else {
                str = C0207a.m454a(context2).m461a();
            }
            sharedPreferences.edit().putString(f374f, str).commit();
        } else {
            str = string;
        }
        Context context3 = C0204b.m426a().f447a;
        SharedPreferences sharedPreferences2 = context3.getSharedPreferences(f372d, 0);
        String string2 = sharedPreferences2.getString(f373e, null);
        if (TextUtils.isEmpty(string2)) {
            str2 = TextUtils.isEmpty(C0206b.m445a().f452a) ? m321b() : C0207a.m454a(context3).m462b();
            sharedPreferences2.edit().putString(f373e, str2).commit();
        } else {
            str2 = string2;
        }
        if (c0206b != null) {
            this.f378c = c0206b.f453b;
        }
        String replace = Build.MANUFACTURER.replace(";", " ");
        String replace2 = Build.MODEL.replace(";", " ");
        boolean m428b = C0204b.m428b();
        String m463c = m454a.m463c();
        WifiInfo connectionInfo = ((WifiManager) context.getSystemService("wifi")).getConnectionInfo();
        String ssid = connectionInfo != null ? connectionInfo.getSSID() : "-1";
        WifiInfo connectionInfo2 = ((WifiManager) context.getSystemService("wifi")).getConnectionInfo();
        String bssid = connectionInfo2 != null ? connectionInfo2.getBSSID() : "00";
        StringBuilder sb = new StringBuilder();
        sb.append(this.f376a).append(";").append(m477a).append(";").append("-1;-1").append(";").append("1").append(";").append(m461a).append(";").append(m462b).append(";").append(this.f378c).append(";").append(replace).append(";").append(replace2).append(";").append(m428b).append(";").append(m463c).append(";-1;-1;").append(this.f377b).append(";").append(str).append(";").append(str2).append(";").append(ssid).append(";").append(bssid);
        if (c0206b != null) {
            HashMap hashMap = new HashMap();
            hashMap.put(C0179b.f337c, c0206b.f452a);
            hashMap.put(C0179b.f341g, C0204b.m426a().m432c());
            String m319a = m319a(context, hashMap);
            if (!TextUtils.isEmpty(m319a)) {
                sb.append(";").append(m319a);
            }
        }
        sb.append(")");
        return sb.toString();
    }

    /* renamed from: f */
    private static String m327f() {
        String m462b;
        Context context = C0204b.m426a().f447a;
        SharedPreferences sharedPreferences = context.getSharedPreferences(f372d, 0);
        String string = sharedPreferences.getString(f373e, null);
        if (!TextUtils.isEmpty(string)) {
            return string;
        }
        if (TextUtils.isEmpty(C0206b.m445a().f452a)) {
            m462b = m321b();
        } else {
            m462b = C0207a.m454a(context).m462b();
        }
        sharedPreferences.edit().putString(f373e, m462b).commit();
        return m462b;
    }

    /* renamed from: g */
    private static String m328g() {
        String m461a;
        Context context = C0204b.m426a().f447a;
        SharedPreferences sharedPreferences = context.getSharedPreferences(f372d, 0);
        String string = sharedPreferences.getString(f374f, null);
        if (!TextUtils.isEmpty(string)) {
            return string;
        }
        if (TextUtils.isEmpty(C0206b.m445a().f452a)) {
            String m432c = C0204b.m426a().m432c();
            if (TextUtils.isEmpty(m432c)) {
                m461a = m321b();
            } else {
                m461a = m432c.substring(3, 18);
            }
        } else {
            m461a = C0207a.m454a(context).m461a();
        }
        sharedPreferences.edit().putString(f374f, m461a).commit();
        return m461a;
    }

    /* renamed from: b */
    public static String m321b() {
        return Long.toHexString(System.currentTimeMillis()) + (new Random().nextInt(9000) + 1000);
    }

    /* renamed from: b */
    private static String m322b(Context context) {
        WifiInfo connectionInfo = ((WifiManager) context.getSystemService("wifi")).getConnectionInfo();
        return connectionInfo != null ? connectionInfo.getSSID() : "-1";
    }

    /* renamed from: c */
    private static String m324c(Context context) {
        WifiInfo connectionInfo = ((WifiManager) context.getSystemService("wifi")).getConnectionInfo();
        return connectionInfo != null ? connectionInfo.getBSSID() : "00";
    }

    /* renamed from: a */
    public static String m319a(Context context, HashMap<String, String> hashMap) {
        String str = "";
        try {
            str = C0138a.m186a(context, hashMap);
        } catch (Throwable th) {
        }
        String str2 = "apdid:" + str;
        return str;
    }
}
