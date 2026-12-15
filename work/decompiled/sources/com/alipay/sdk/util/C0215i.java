package com.alipay.sdk.util;

import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import com.alipay.sdk.cons.C0178a;
import com.alipay.sdk.sys.C0203a;
import com.t4game.Defaults;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.net.URLDecoder;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* renamed from: com.alipay.sdk.util.i */
/* loaded from: classes.dex */
public final class C0215i {

    /* renamed from: a */
    static final String f489a = "com.alipay.android.app";

    /* renamed from: b */
    public static final String f490b = "com.eg.android.AlipayGphone";

    /* renamed from: c */
    private static final String f491c = "7.0.0";

    /* renamed from: com.alipay.sdk.util.i$a */
    public static class a {

        /* renamed from: a */
        public byte[] f492a;

        /* renamed from: b */
        public int f493b;
    }

    /* renamed from: a */
    public static Map<String, String> m494a(String str) {
        HashMap hashMap = new HashMap();
        for (String str2 : str.split(C0203a.f433b)) {
            String[] split = str2.split("=");
            hashMap.put(split[0], URLDecoder.decode(split[1]));
        }
        return hashMap;
    }

    /* renamed from: a */
    public static String m492a(String str, String str2, String str3) {
        try {
            int indexOf = str3.indexOf(str) + str.length();
            if (indexOf <= str.length()) {
                return "";
            }
            int i = 0;
            if (!TextUtils.isEmpty(str2)) {
                i = str3.indexOf(str2, indexOf);
            }
            if (i <= 0) {
                return str3.substring(indexOf);
            }
            return str3.substring(indexOf, i);
        } catch (Throwable th) {
            return "";
        }
    }

    /* renamed from: a */
    public static String m493a(byte[] bArr) {
        try {
            String obj = ((X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(new ByteArrayInputStream(bArr))).getPublicKey().toString();
            if (obj.indexOf("modulus") != -1) {
                return obj.substring(obj.indexOf("modulus") + 8, obj.lastIndexOf(",")).trim();
            }
        } catch (Exception e) {
        }
        return null;
    }

    /* renamed from: a */
    private static a m490a(Context context, String str) {
        for (PackageInfo packageInfo : context.getPackageManager().getInstalledPackages(64)) {
            if (packageInfo.packageName.equals(str)) {
                a aVar = new a();
                aVar.f492a = packageInfo.signatures[0].toByteArray();
                aVar.f493b = packageInfo.versionCode;
                return aVar;
            }
        }
        return null;
    }

    /* renamed from: a */
    public static boolean m495a(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(f489a, 128) != null;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:24:0x0091, code lost:
    
        r0 = java.lang.Integer.parseInt((java.lang.String) r2.get(r1)) - java.lang.Integer.parseInt((java.lang.String) r3.get(r1));
     */
    /* renamed from: b */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static boolean m498b(android.content.Context r7) {
        /*
            r6 = 0
            java.lang.String r0 = "\\."
            java.lang.String r0 = "0"
            android.content.pm.PackageManager r0 = r7.getPackageManager()     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            java.lang.String r1 = "com.eg.android.AlipayGphone"
            r2 = 128(0x80, float:1.794E-43)
            android.content.pm.PackageInfo r0 = r0.getPackageInfo(r1, r2)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            if (r0 != 0) goto L15
            r0 = r6
        L14:
            return r0
        L15:
            java.lang.String r0 = r0.versionName     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            java.lang.String r1 = "7.0.0"
            java.util.ArrayList r2 = new java.util.ArrayList     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            r2.<init>()     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            java.util.ArrayList r3 = new java.util.ArrayList     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            r3.<init>()     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            java.lang.String r4 = "\\."
            java.lang.String[] r0 = r0.split(r4)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            java.util.List r0 = java.util.Arrays.asList(r0)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            r2.addAll(r0)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            java.lang.String r0 = "\\."
            java.lang.String[] r0 = r1.split(r0)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            java.util.List r0 = java.util.Arrays.asList(r0)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            r3.addAll(r0)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            int r0 = r2.size()     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            int r1 = r3.size()     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            int r0 = java.lang.Math.max(r0, r1)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
        L49:
            int r1 = r2.size()     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            if (r1 >= r0) goto L58
            java.lang.String r1 = "0"
            r2.add(r1)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            goto L49
        L55:
            r0 = move-exception
            r0 = r6
            goto L14
        L58:
            int r1 = r3.size()     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            if (r1 >= r0) goto L64
            java.lang.String r1 = "0"
            r3.add(r1)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            goto L58
        L64:
            r1 = r6
        L65:
            if (r1 >= r0) goto L9a
            java.lang.Object r7 = r2.get(r1)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            java.lang.String r7 = (java.lang.String) r7     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            int r4 = java.lang.Integer.parseInt(r7)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            java.lang.Object r7 = r3.get(r1)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            java.lang.String r7 = (java.lang.String) r7     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            int r5 = java.lang.Integer.parseInt(r7)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            if (r4 == r5) goto L97
            java.lang.Object r7 = r2.get(r1)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            java.lang.String r7 = (java.lang.String) r7     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            int r0 = java.lang.Integer.parseInt(r7)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            java.lang.Object r7 = r3.get(r1)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            java.lang.String r7 = (java.lang.String) r7     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            int r1 = java.lang.Integer.parseInt(r7)     // Catch: android.content.pm.PackageManager.NameNotFoundException -> L55
            int r0 = r0 - r1
        L92:
            if (r0 >= 0) goto L9c
            r0 = r6
            goto L14
        L97:
            int r1 = r1 + 1
            goto L65
        L9a:
            r0 = r6
            goto L92
        L9c:
            r0 = 1
            goto L14
        */
        throw new UnsupportedOperationException("Method not decompiled: com.alipay.sdk.util.C0215i.m498b(android.content.Context):boolean");
    }

    /* renamed from: c */
    public static String m501c(Context context) {
        return " (" + m491a() + ";" + m497b() + ";" + m503d(context) + ";;" + m505e(context) + ")(sdk android)";
    }

    /* renamed from: a */
    public static String m491a() {
        return "Android " + Build.VERSION.RELEASE;
    }

    /* renamed from: b */
    public static String m497b() {
        String m502d = m502d();
        int indexOf = m502d.indexOf("-");
        if (indexOf != -1) {
            m502d = m502d.substring(0, indexOf);
        }
        int indexOf2 = m502d.indexOf(Defaults.CUTSTRING);
        if (indexOf2 != -1) {
            m502d = m502d.substring(0, indexOf2);
        }
        return "Linux " + m502d;
    }

    /* renamed from: d */
    private static String m502d() {
        try {
            BufferedReader bufferedReader = new BufferedReader(new FileReader("/proc/version"), 256);
            try {
                String readLine = bufferedReader.readLine();
                bufferedReader.close();
                Matcher matcher = Pattern.compile("\\w+\\s+\\w+\\s+([^\\s]+)\\s+\\(([^\\s@]+(?:@[^\\s.]+)?)[^)]*\\)\\s+\\((?:[^(]*\\([^)]*\\))?[^)]*\\)\\s+([^\\s]+)\\s+(?:PREEMPT\\s+)?(.+)").matcher(readLine);
                if (matcher.matches() && matcher.groupCount() >= 4) {
                    return matcher.group(1) + Defaults.CUTSTRING + matcher.group(2) + " " + matcher.group(3) + Defaults.CUTSTRING + matcher.group(4);
                }
                return "Unavailable";
            } catch (Throwable th) {
                bufferedReader.close();
                throw th;
            }
        } catch (IOException e) {
            return "Unavailable";
        }
    }

    /* renamed from: d */
    public static String m503d(Context context) {
        return context.getResources().getConfiguration().locale.toString();
    }

    /* renamed from: e */
    public static String m505e(Context context) {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        ((WindowManager) context.getSystemService("window")).getDefaultDisplay().getMetrics(displayMetrics);
        return displayMetrics.widthPixels + "*" + displayMetrics.heightPixels;
    }

    /* renamed from: g */
    private static DisplayMetrics m508g(Context context) {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        ((WindowManager) context.getSystemService("window")).getDefaultDisplay().getMetrics(displayMetrics);
        return displayMetrics;
    }

    /* renamed from: e */
    private static String m504e() {
        String str = C0178a.f320a;
        return str.substring(0, str.indexOf("://"));
    }

    /* renamed from: f */
    private static String m506f() {
        return "-1;-1";
    }

    /* renamed from: c */
    public static String m500c() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 24; i++) {
            switch (random.nextInt(3)) {
                case 0:
                    sb.append(String.valueOf((char) Math.round((Math.random() * 25.0d) + 65.0d)));
                    break;
                case 1:
                    sb.append(String.valueOf((char) Math.round((Math.random() * 25.0d) + 97.0d)));
                    break;
                case 2:
                    sb.append(String.valueOf(new Random().nextInt(10)));
                    break;
            }
        }
        return sb.toString();
    }

    /* renamed from: a */
    private static int m489a(String str, String str2) {
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        arrayList.addAll(Arrays.asList(str.split("\\.")));
        arrayList2.addAll(Arrays.asList(str2.split("\\.")));
        int max = Math.max(arrayList.size(), arrayList2.size());
        while (arrayList.size() < max) {
            arrayList.add("0");
        }
        while (arrayList2.size() < max) {
            arrayList2.add("0");
        }
        for (int i = 0; i < max; i++) {
            if (Integer.parseInt((String) arrayList.get(i)) != Integer.parseInt((String) arrayList2.get(i))) {
                return Integer.parseInt((String) arrayList.get(i)) - Integer.parseInt((String) arrayList2.get(i));
            }
        }
        return 0;
    }

    /* renamed from: b */
    public static boolean m499b(String str) {
        return Pattern.compile("^http(s)?://([a-z0-9_\\-]+\\.)*(alipay|taobao)\\.(com|net)(:\\d+)?(/.*)?$").matcher(str).matches();
    }

    /* renamed from: f */
    public static String m507f(Context context) {
        String str;
        try {
            String str2 = "";
            for (ActivityManager.RunningAppProcessInfo runningAppProcessInfo : ((ActivityManager) context.getSystemService("activity")).getRunningAppProcesses()) {
                if (runningAppProcessInfo.processName.equals(f490b)) {
                    str2 = str2 + "#M";
                } else if (runningAppProcessInfo.processName.startsWith("com.eg.android.AlipayGphone:")) {
                    str2 = str2 + "#" + runningAppProcessInfo.processName.replace("com.eg.android.AlipayGphone:", "");
                }
            }
            str = str2;
        } catch (Throwable th) {
            str = "";
        }
        if (str.length() > 0) {
            str = str.substring(1);
        }
        if (str.length() == 0) {
            return "N";
        }
        return str;
    }

    /* renamed from: h */
    private static String m509h(Context context) {
        List<PackageInfo> installedPackages = context.getPackageManager().getInstalledPackages(0);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < installedPackages.size(); i++) {
            PackageInfo packageInfo = installedPackages.get(i);
            int i2 = packageInfo.applicationInfo.flags;
            if ((i2 & 1) == 0 && (i2 & 128) == 0) {
                if (packageInfo.packageName.equals(f490b)) {
                    sb.append(packageInfo.packageName).append(packageInfo.versionCode).append("-");
                } else if (!packageInfo.packageName.contains("theme") && !packageInfo.packageName.startsWith("com.google.") && !packageInfo.packageName.startsWith("com.android.")) {
                    sb.append(packageInfo.packageName).append("-");
                }
            }
        }
        return sb.toString();
    }

    /* renamed from: a */
    private static boolean m496a(PackageInfo packageInfo) {
        int i = packageInfo.applicationInfo.flags;
        return (i & 1) == 0 && (i & 128) == 0;
    }
}
