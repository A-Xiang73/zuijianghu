package com.igexin.p016a.p018b;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.telephony.TelephonyManager;
import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p017a.C0267i;
import com.igexin.p056b.p065b.C0493a;
import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/* renamed from: com.igexin.a.b.g */
/* loaded from: classes.dex */
public class C0343g {

    /* renamed from: A */
    public static String f810A;

    /* renamed from: B */
    public static String f811B;

    /* renamed from: C */
    public static String f812C;

    /* renamed from: N */
    public static long f823N;

    /* renamed from: O */
    public static long f824O;

    /* renamed from: Q */
    public static long f826Q;

    /* renamed from: R */
    public static String f827R;

    /* renamed from: S */
    public static String f828S;

    /* renamed from: T */
    public static String f829T;

    /* renamed from: U */
    public static String f830U;

    /* renamed from: V */
    public static String f831V;

    /* renamed from: W */
    public static String f832W;

    /* renamed from: X */
    public static Map f833X;

    /* renamed from: Y */
    public static Map f834Y;

    /* renamed from: Z */
    public static HashMap f835Z;

    /* renamed from: aa */
    public static HashMap f837aa;

    /* renamed from: ab */
    public static List f838ab;

    /* renamed from: ac */
    public static String f839ac;

    /* renamed from: ae */
    private static Map f841ae;

    /* renamed from: i */
    public static Context f849i;

    /* renamed from: t */
    public static String f860t;

    /* renamed from: u */
    public static String f861u;

    /* renamed from: v */
    public static String f862v;

    /* renamed from: w */
    public static String f863w;

    /* renamed from: x */
    public static String f864x;

    /* renamed from: y */
    public static String f865y;

    /* renamed from: z */
    public static String f866z;

    /* renamed from: ad */
    private static final String f840ad = C0266h.f589a;

    /* renamed from: a */
    public static String f836a = C0267i.f590a[0];

    /* renamed from: b */
    public static String f842b = "http://sdk.open.phone.igexin.com/api.php";

    /* renamed from: c */
    public static String f843c = "";

    /* renamed from: d */
    public static String f844d = "";

    /* renamed from: e */
    public static String f845e = "";

    /* renamed from: f */
    public static String f846f = "";

    /* renamed from: g */
    public static String f847g = "";

    /* renamed from: h */
    public static boolean f848h = false;

    /* renamed from: j */
    public static AtomicBoolean f850j = new AtomicBoolean(false);

    /* renamed from: k */
    public static boolean f851k = true;

    /* renamed from: l */
    public static boolean f852l = false;

    /* renamed from: m */
    public static boolean f853m = true;

    /* renamed from: n */
    public static boolean f854n = false;

    /* renamed from: o */
    public static boolean f855o = false;

    /* renamed from: p */
    public static boolean f856p = true;

    /* renamed from: q */
    public static int f857q = 0;

    /* renamed from: r */
    public static int f858r = 0;

    /* renamed from: s */
    public static long f859s = 0;

    /* renamed from: D */
    public static String f813D = "";

    /* renamed from: E */
    public static long f814E = -1;

    /* renamed from: F */
    public static long f815F = -1;

    /* renamed from: G */
    public static long f816G = 0;

    /* renamed from: H */
    public static long f817H = 0;

    /* renamed from: I */
    public static long f818I = 0;

    /* renamed from: J */
    public static long f819J = 0;

    /* renamed from: K */
    public static long f820K = 0;

    /* renamed from: L */
    public static long f821L = 0;

    /* renamed from: M */
    public static long f822M = 0;

    /* renamed from: P */
    public static long f825P = 0;

    /* renamed from: a */
    public static int m1022a(String str, boolean z) {
        int intValue;
        synchronized (f841ae) {
            if (f841ae.get(str) == null) {
                f841ae.put(str, 0);
            }
            intValue = ((Integer) f841ae.get(str)).intValue();
            if (z) {
                intValue--;
                f841ae.put(str, Integer.valueOf(intValue));
                if (intValue == 0) {
                    f841ae.remove(str);
                }
            }
        }
        return intValue;
    }

    /* renamed from: a */
    public static String m1023a() {
        return f842b + "?format=json&t=1";
    }

    /* renamed from: a */
    public static void m1024a(long j) {
        f859s = j;
        f860t = C0493a.m1463a(String.valueOf(f859s));
    }

    /* renamed from: a */
    public static boolean m1025a(Context context) {
        f849i = context;
        f847g = context.getPackageName();
        try {
            ApplicationInfo applicationInfo = context.getPackageManager().getApplicationInfo(f847g, 128);
            if (applicationInfo == null || applicationInfo.metaData == null) {
                return false;
            }
            String string = applicationInfo.metaData.getString("PUSH_APPID");
            String string2 = applicationInfo.metaData.getString("PUSH_APPSECRET");
            String obj = applicationInfo.metaData.get("PUSH_APPKEY") != null ? applicationInfo.metaData.get("PUSH_APPKEY").toString() : null;
            String obj2 = applicationInfo.metaData.get("PUSH_GROUPID") != null ? applicationInfo.metaData.get("PUSH_GROUPID").toString() : "";
            if (string == null || string2 == null || obj == null) {
                return false;
            }
            f843c = string;
            f844d = obj;
            f845e = string2;
            f846f = obj2;
            try {
                PackageInfo packageInfo = context.getPackageManager().getPackageInfo(f847g, 4096);
                if (packageInfo == null || packageInfo.requestedPermissions == null) {
                    return false;
                }
                for (String str : packageInfo.requestedPermissions) {
                    if (str.equals("android.permission.CALL_PHONE")) {
                        f848h = true;
                    }
                }
                context.getFilesDir();
                File file = new File("/sdcard/libs");
                if (!file.exists()) {
                    file.mkdir();
                }
                f829T = "/sdcard/libs/" + f847g + ".db";
                f830U = "/sdcard/libs/com.igexin.sdk.deviceId.db";
                f831V = "/sdcard/libs/app.db";
                f832W = "/sdcard/libs/imsi.db";
                f828S = "/data/data/" + f847g + "/files/" + f847g + ".properties";
                try {
                    TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService("phone");
                    f862v = telephonyManager.getDeviceId();
                    f863w = telephonyManager.getSubscriberId();
                    if (f866z == null || f866z.equals("")) {
                        if (C0267i.f600k) {
                            HashMap m1027b = m1027b();
                            if (m1027b != null && f863w != null && !f863w.equals("")) {
                                f866z = (String) m1027b.get(f863w);
                            }
                            if (f866z == null || !f866z.equals("")) {
                                f866z = null;
                            }
                        } else {
                            f866z = null;
                        }
                    }
                    f864x = Build.MODEL;
                    f865y = ((WifiManager) context.getSystemService("wifi")).getConnectionInfo().getMacAddress();
                    if (C0340f.m977a().m995i().getActiveNetworkInfo() == null || !C0340f.m977a().m995i().getActiveNetworkInfo().isAvailable()) {
                        f851k = false;
                    } else {
                        f851k = true;
                    }
                } catch (Exception e) {
                }
                f812C = C0493a.m1463a(f862v == null ? "cantgetimei" : f862v);
                f833X = new HashMap();
                f834Y = new HashMap();
                f835Z = new HashMap();
                f837aa = new HashMap();
                f838ab = new ArrayList();
                f826Q = System.currentTimeMillis();
                f827R = "com.igexin.sdk.action.snlresponse." + f847g;
                f852l = new C0353q(context).m1042c();
                f839ac = C0493a.m1462a(32);
                f841ae = new HashMap();
                return true;
            } catch (PackageManager.NameNotFoundException e2) {
                return false;
            }
        } catch (PackageManager.NameNotFoundException e3) {
            return false;
        }
    }

    /* renamed from: a */
    public static boolean m1026a(String str, Integer num, boolean z) {
        boolean z2;
        synchronized (f841ae) {
            int intValue = num.intValue();
            if (z && f841ae.get(str) != null && (intValue = ((Integer) f841ae.get(str)).intValue() + num.intValue()) == 0) {
                f841ae.remove(str);
                z2 = false;
            } else {
                f841ae.put(str, Integer.valueOf(intValue));
                z2 = true;
            }
        }
        return z2;
    }

    /* renamed from: b */
    public static HashMap m1027b() {
        if (!new File(f832W).exists()) {
            return null;
        }
        try {
            ObjectInputStream objectInputStream = new ObjectInputStream(new FileInputStream(f832W));
            HashMap hashMap = (HashMap) objectInputStream.readObject();
            try {
                objectInputStream.close();
                return hashMap;
            } catch (Exception e) {
                return hashMap;
            }
        } catch (Exception e2) {
            return null;
        }
    }
}
