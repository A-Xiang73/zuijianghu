package com.alipay.security.mobile.module.deviceinfo;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.graphics.Point;
import android.hardware.Camera;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.util.DisplayMetrics;
import com.alipay.security.mobile.module.commonutils.C0232a;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.LineNumberReader;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/* renamed from: com.alipay.security.mobile.module.deviceinfo.b */
/* loaded from: classes.dex */
public final class C0247b {

    /* renamed from: a */
    private static C0247b f560a = new C0247b();

    /* renamed from: com.alipay.security.mobile.module.deviceinfo.b$a */
    private class a implements Comparator<Camera.Size> {
        private a() {
        }

        /* synthetic */ a(C0247b c0247b, byte b) {
            this();
        }

        /* renamed from: a */
        private static int m653a(Camera.Size size, Camera.Size size2) {
            if (size.width == size2.width) {
                return 0;
            }
            return size.width > size2.width ? 1 : -1;
        }

        @Override // java.util.Comparator
        public final /* bridge */ /* synthetic */ int compare(Camera.Size size, Camera.Size size2) {
            Camera.Size size3 = size;
            Camera.Size size4 = size2;
            if (size3.width == size4.width) {
                return 0;
            }
            return size3.width > size4.width ? 1 : -1;
        }
    }

    private C0247b() {
    }

    /* renamed from: a */
    public static C0247b m616a() {
        return f560a;
    }

    /* renamed from: a */
    public static String m617a(Context context) {
        if (context == null) {
            return null;
        }
        try {
            TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService("phone");
            if (telephonyManager != null) {
                return telephonyManager.getDeviceId();
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: a */
    private String m618a(Context context, int i) {
        Camera camera;
        Camera camera2;
        Camera camera3;
        Camera open;
        float m651t = m651t(context.getApplicationContext());
        try {
            open = Camera.open(i);
        } catch (RuntimeException e) {
            camera3 = null;
        } catch (Exception e2) {
            camera2 = null;
        } catch (Throwable th) {
            th = th;
            camera = null;
        }
        try {
            List<Camera.Size> supportedPreviewSizes = open.getParameters().getSupportedPreviewSizes();
            Collections.sort(supportedPreviewSizes, new a(this, (byte) 0));
            int i2 = 0;
            for (Camera.Size size : supportedPreviewSizes) {
                if (size.width >= 600) {
                    if (((double) Math.abs((((float) size.width) / ((float) size.height)) - m651t)) <= 0.03d) {
                        break;
                    }
                }
                i2++;
            }
            Camera.Size size2 = supportedPreviewSizes.get(i2 == supportedPreviewSizes.size() ? supportedPreviewSizes.size() - 1 : i2);
            String format = size2 != null ? String.format(Locale.ENGLISH, "%2$d*%3$d", Integer.valueOf(i), Integer.valueOf(size2.width), Integer.valueOf(size2.height)) : "";
            if (open == null) {
                return format;
            }
            open.release();
            return format;
        } catch (RuntimeException e3) {
            camera3 = open;
            if (camera3 != null) {
                camera3.release();
                return "";
            }
            return "";
        } catch (Exception e4) {
            camera2 = open;
            if (camera2 != null) {
                camera2.release();
                return "";
            }
            return "";
        } catch (Throwable th2) {
            th = th2;
            camera = open;
            if (camera != null) {
                camera.release();
            }
            throw th;
        }
    }

    /* renamed from: b */
    public static String m619b() {
        LineNumberReader lineNumberReader;
        InputStreamReader inputStreamReader;
        String str = "0000000000000000";
        try {
            inputStreamReader = new InputStreamReader(Runtime.getRuntime().exec("cat /proc/cpuinfo | grep Serial").getInputStream());
            try {
                lineNumberReader = new LineNumberReader(inputStreamReader);
                for (int i = 1; i < 100; i++) {
                    try {
                        String readLine = lineNumberReader.readLine();
                        if (readLine != null) {
                            if (readLine.indexOf("Serial") >= 0) {
                                str = readLine.substring(readLine.indexOf(":") + 1, readLine.length()).trim();
                                break;
                            }
                        }
                    } catch (Exception e) {
                        if (lineNumberReader != null) {
                            try {
                                lineNumberReader.close();
                            } catch (IOException e2) {
                            }
                        }
                        if (inputStreamReader != null) {
                            try {
                                inputStreamReader.close();
                            } catch (IOException e3) {
                            }
                        }
                        return str;
                    } catch (Throwable th) {
                        th = th;
                        if (lineNumberReader != null) {
                            try {
                                lineNumberReader.close();
                            } catch (IOException e4) {
                            }
                        }
                        if (inputStreamReader == null) {
                            throw th;
                        }
                        try {
                            inputStreamReader.close();
                            throw th;
                        } catch (IOException e5) {
                            throw th;
                        }
                    }
                }
                try {
                    lineNumberReader.close();
                } catch (IOException e6) {
                }
                try {
                    inputStreamReader.close();
                } catch (IOException e7) {
                }
            } catch (Exception e8) {
                lineNumberReader = null;
            } catch (Throwable th2) {
                th = th2;
                lineNumberReader = null;
            }
        } catch (Exception e9) {
            lineNumberReader = null;
            inputStreamReader = null;
        } catch (Throwable th3) {
            th = th3;
            lineNumberReader = null;
            inputStreamReader = null;
        }
        return str;
    }

    /* renamed from: b */
    public static String m620b(Context context) {
        if (context == null) {
            return null;
        }
        try {
            TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService("phone");
            if (telephonyManager != null) {
                return telephonyManager.getSubscriberId();
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: c */
    public static String m621c(Context context) {
        if (context == null) {
            return "";
        }
        try {
            TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService("phone");
            return telephonyManager != null ? telephonyManager.getLine1Number() : "";
        } catch (Exception e) {
            return "";
        }
    }

    /* renamed from: d */
    public static String m622d() {
        String m638l = m638l();
        return !C0232a.m556a(m638l) ? m638l : m640m();
    }

    /* renamed from: d */
    public static String m623d(Context context) {
        List<Sensor> sensorList;
        if (context == null) {
            return null;
        }
        try {
            SensorManager sensorManager = (SensorManager) context.getSystemService("sensor");
            if (sensorManager == null || (sensorList = sensorManager.getSensorList(-1)) == null || sensorList.size() <= 0) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            for (Sensor sensor : sensorList) {
                sb.append(sensor.getName());
                sb.append(sensor.getVersion());
                sb.append(sensor.getVendor());
            }
            return C0232a.m561d(sb.toString());
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: e */
    public static String m624e() {
        FileReader fileReader;
        BufferedReader bufferedReader;
        FileReader fileReader2;
        BufferedReader bufferedReader2;
        long j;
        try {
            FileReader fileReader3 = new FileReader("/proc/meminfo");
            try {
                BufferedReader bufferedReader3 = new BufferedReader(fileReader3, 8192);
                try {
                    long parseInt = bufferedReader3.readLine() != null ? Integer.parseInt(r4.split("\\s+")[1]) : 0L;
                    try {
                        fileReader3.close();
                    } catch (IOException e) {
                    }
                    try {
                        bufferedReader3.close();
                        j = parseInt;
                    } catch (IOException e2) {
                        j = parseInt;
                    }
                } catch (IOException e3) {
                    bufferedReader2 = bufferedReader3;
                    fileReader2 = fileReader3;
                    if (fileReader2 != null) {
                        try {
                            fileReader2.close();
                        } catch (IOException e4) {
                        }
                    }
                    if (bufferedReader2 != null) {
                        try {
                            bufferedReader2.close();
                        } catch (IOException e5) {
                            j = 0;
                        }
                    }
                    j = 0;
                    return String.valueOf(j);
                } catch (Throwable th) {
                    bufferedReader = bufferedReader3;
                    th = th;
                    fileReader = fileReader3;
                    if (fileReader != null) {
                        try {
                            fileReader.close();
                        } catch (IOException e6) {
                        }
                    }
                    if (bufferedReader == null) {
                        throw th;
                    }
                    try {
                        bufferedReader.close();
                        throw th;
                    } catch (IOException e7) {
                        throw th;
                    }
                }
            } catch (IOException e8) {
                fileReader2 = fileReader3;
                bufferedReader2 = null;
            } catch (Throwable th2) {
                th = th2;
                fileReader = fileReader3;
                bufferedReader = null;
            }
        } catch (IOException e9) {
            fileReader2 = null;
            bufferedReader2 = null;
        } catch (Throwable th3) {
            th = th3;
            fileReader = null;
            bufferedReader = null;
        }
        return String.valueOf(j);
    }

    /* renamed from: e */
    public static String m625e(Context context) {
        try {
            DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
            return Integer.toString(displayMetrics.widthPixels) + "*" + Integer.toString(displayMetrics.heightPixels);
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: f */
    public static String m626f() {
        long j = 0;
        try {
            StatFs statFs = new StatFs(Environment.getDataDirectory().getPath());
            j = statFs.getBlockCount() * statFs.getBlockSize();
        } catch (Exception e) {
        }
        return String.valueOf(j);
    }

    /* renamed from: f */
    public static String m627f(Context context) {
        try {
            return new StringBuilder().append(context.getResources().getDisplayMetrics().widthPixels).toString();
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: g */
    public static String m628g() {
        long j = 0;
        try {
            if ("mounted".equals(Environment.getExternalStorageState())) {
                StatFs statFs = new StatFs(Environment.getExternalStorageDirectory().getPath());
                j = statFs.getBlockCount() * statFs.getBlockSize();
            }
        } catch (Exception e) {
        }
        return String.valueOf(j);
    }

    /* renamed from: g */
    public static String m629g(Context context) {
        try {
            return new StringBuilder().append(context.getResources().getDisplayMetrics().heightPixels).toString();
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: h */
    public static String m630h() {
        try {
            BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
            return (defaultAdapter == null || defaultAdapter.isEnabled()) ? defaultAdapter.getAddress() : "";
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: h */
    public static String m631h(Context context) {
        try {
            return ((WifiManager) context.getSystemService("wifi")).getConnectionInfo().getMacAddress();
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: i */
    public static String m632i() {
        try {
            Class<?> cls = Class.forName("android.os.SystemProperties");
            return (String) cls.getMethod("get", String.class, String.class).invoke(cls.newInstance(), "gsm.version.baseband", "no message");
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: i */
    public static String m633i(Context context) {
        try {
            return ((TelephonyManager) context.getSystemService("phone")).getSimSerialNumber();
        } catch (Exception e) {
            return "";
        }
    }

    /* renamed from: j */
    public static String m634j() {
        try {
            return Build.SERIAL;
        } catch (Exception e) {
            return "";
        }
    }

    /* renamed from: j */
    public static String m635j(Context context) {
        try {
            return Settings.Secure.getString(context.getContentResolver(), "android_id");
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: k */
    private static String m636k() {
        LineNumberReader lineNumberReader;
        InputStreamReader inputStreamReader;
        String str = "-1";
        try {
            inputStreamReader = new InputStreamReader(Runtime.getRuntime().exec("cat /proc/cpuinfo | grep Hardware").getInputStream());
            try {
                lineNumberReader = new LineNumberReader(inputStreamReader);
                for (int i = 1; i < 100; i++) {
                    try {
                        String readLine = lineNumberReader.readLine();
                        if (readLine != null) {
                            if (readLine.indexOf("Hardware") >= 0) {
                                str = readLine.substring(readLine.indexOf(":") + 1, readLine.length()).trim();
                                break;
                            }
                        }
                    } catch (Exception e) {
                        if (lineNumberReader != null) {
                            try {
                                lineNumberReader.close();
                            } catch (IOException e2) {
                            }
                        }
                        if (inputStreamReader != null) {
                            try {
                                inputStreamReader.close();
                            } catch (IOException e3) {
                            }
                        }
                        return str;
                    } catch (Throwable th) {
                        th = th;
                        if (lineNumberReader != null) {
                            try {
                                lineNumberReader.close();
                            } catch (IOException e4) {
                            }
                        }
                        if (inputStreamReader == null) {
                            throw th;
                        }
                        try {
                            inputStreamReader.close();
                            throw th;
                        } catch (IOException e5) {
                            throw th;
                        }
                    }
                }
                try {
                    lineNumberReader.close();
                } catch (IOException e6) {
                }
                try {
                    inputStreamReader.close();
                } catch (IOException e7) {
                }
            } catch (Exception e8) {
                lineNumberReader = null;
            } catch (Throwable th2) {
                th = th2;
                lineNumberReader = null;
            }
        } catch (Exception e9) {
            lineNumberReader = null;
            inputStreamReader = null;
        } catch (Throwable th3) {
            th = th3;
            lineNumberReader = null;
            inputStreamReader = null;
        }
        return str;
    }

    /* renamed from: k */
    public static String m637k(Context context) {
        try {
            TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService("phone");
            if (telephonyManager != null) {
                return String.valueOf(telephonyManager.getNetworkType());
            }
        } catch (Exception e) {
        }
        return null;
    }

    /* renamed from: l */
    private static String m638l() {
        BufferedReader bufferedReader;
        FileReader fileReader;
        BufferedReader bufferedReader2;
        FileReader fileReader2;
        String readLine;
        try {
            fileReader2 = new FileReader("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq");
            try {
                bufferedReader2 = new BufferedReader(fileReader2, 8192);
            } catch (IOException e) {
                bufferedReader2 = null;
            } catch (Throwable th) {
                th = th;
                fileReader = fileReader2;
                bufferedReader = null;
            }
        } catch (IOException e2) {
            bufferedReader2 = null;
            fileReader2 = null;
        } catch (Throwable th2) {
            th = th2;
            bufferedReader = null;
            fileReader = null;
        }
        try {
            readLine = bufferedReader2.readLine();
        } catch (IOException e3) {
            try {
                bufferedReader2.close();
            } catch (IOException e4) {
            }
            try {
                fileReader2.close();
            } catch (IOException e5) {
            }
            return null;
        } catch (Throwable th3) {
            fileReader = fileReader2;
            bufferedReader = bufferedReader2;
            th = th3;
            try {
                bufferedReader.close();
            } catch (IOException e6) {
            }
            try {
                fileReader.close();
                throw th;
            } catch (IOException e7) {
                throw th;
            }
        }
        if (C0232a.m556a(readLine)) {
            try {
                bufferedReader2.close();
            } catch (IOException e8) {
            }
            try {
                fileReader2.close();
            } catch (IOException e9) {
            }
            return null;
        }
        String trim = readLine.trim();
        try {
            bufferedReader2.close();
        } catch (IOException e10) {
        }
        try {
            fileReader2.close();
        } catch (IOException e11) {
        }
        return trim;
    }

    /* renamed from: l */
    public static String m639l(Context context) {
        try {
            WifiManager wifiManager = (WifiManager) context.getSystemService("wifi");
            if (wifiManager.isWifiEnabled()) {
                return wifiManager.getConnectionInfo().getBSSID();
            }
        } catch (Throwable th) {
        }
        return "";
    }

    /* JADX WARN: Code restructure failed: missing block: B:22:0x0032, code lost:
    
        r2 = r2[1].trim();
     */
    /* renamed from: m */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static java.lang.String m640m() {
        /*
            r6 = 1
            r5 = 0
            java.lang.String r0 = "/proc/cpuinfo"
            java.io.FileReader r1 = new java.io.FileReader     // Catch: java.io.IOException -> L41 java.lang.Throwable -> L50
            r1.<init>(r0)     // Catch: java.io.IOException -> L41 java.lang.Throwable -> L50
            java.io.BufferedReader r0 = new java.io.BufferedReader     // Catch: java.lang.Throwable -> L6a java.io.IOException -> L74
            r2 = 8192(0x2000, float:1.14794E-41)
            r0.<init>(r1, r2)     // Catch: java.lang.Throwable -> L6a java.io.IOException -> L74
        L10:
            java.lang.String r2 = r0.readLine()     // Catch: java.lang.Throwable -> L6e java.io.IOException -> L77
            if (r2 == 0) goto L79
            boolean r3 = com.alipay.security.mobile.module.commonutils.C0232a.m556a(r2)     // Catch: java.lang.Throwable -> L6e java.io.IOException -> L77
            if (r3 != 0) goto L10
            java.lang.String r3 = ":"
            java.lang.String[] r2 = r2.split(r3)     // Catch: java.lang.Throwable -> L6e java.io.IOException -> L77
            if (r2 == 0) goto L10
            int r3 = r2.length     // Catch: java.lang.Throwable -> L6e java.io.IOException -> L77
            if (r3 <= r6) goto L10
            r3 = 0
            r3 = r2[r3]     // Catch: java.lang.Throwable -> L6e java.io.IOException -> L77
            java.lang.String r4 = "BogoMIPS"
            boolean r3 = r3.contains(r4)     // Catch: java.lang.Throwable -> L6e java.io.IOException -> L77
            if (r3 == 0) goto L10
            r3 = 1
            r2 = r2[r3]     // Catch: java.lang.Throwable -> L6e java.io.IOException -> L77
            java.lang.String r2 = r2.trim()     // Catch: java.lang.Throwable -> L6e java.io.IOException -> L77
        L39:
            r1.close()     // Catch: java.io.IOException -> L5e
        L3c:
            r0.close()     // Catch: java.io.IOException -> L60
        L3f:
            r0 = r2
        L40:
            return r0
        L41:
            r0 = move-exception
            r0 = r5
            r1 = r5
        L44:
            if (r1 == 0) goto L49
            r1.close()     // Catch: java.io.IOException -> L62
        L49:
            if (r0 == 0) goto L4e
            r0.close()     // Catch: java.io.IOException -> L64
        L4e:
            r0 = r5
            goto L40
        L50:
            r0 = move-exception
            r1 = r5
            r2 = r5
        L53:
            if (r2 == 0) goto L58
            r2.close()     // Catch: java.io.IOException -> L66
        L58:
            if (r1 == 0) goto L5d
            r1.close()     // Catch: java.io.IOException -> L68
        L5d:
            throw r0
        L5e:
            r1 = move-exception
            goto L3c
        L60:
            r0 = move-exception
            goto L3f
        L62:
            r1 = move-exception
            goto L49
        L64:
            r0 = move-exception
            goto L4e
        L66:
            r2 = move-exception
            goto L58
        L68:
            r1 = move-exception
            goto L5d
        L6a:
            r0 = move-exception
            r2 = r1
            r1 = r5
            goto L53
        L6e:
            r2 = move-exception
            r7 = r2
            r2 = r1
            r1 = r0
            r0 = r7
            goto L53
        L74:
            r0 = move-exception
            r0 = r5
            goto L44
        L77:
            r2 = move-exception
            goto L44
        L79:
            r2 = r5
            goto L39
        */
        throw new UnsupportedOperationException("Method not decompiled: com.alipay.security.mobile.module.deviceinfo.C0247b.m640m():java.lang.String");
    }

    /* renamed from: m */
    public static Map<String, Integer> m641m(Context context) {
        HashMap hashMap = new HashMap();
        try {
            List<PackageInfo> installedPackages = context.getPackageManager().getInstalledPackages(0);
            if (installedPackages != null && installedPackages.size() > 0) {
                for (PackageInfo packageInfo : installedPackages) {
                    hashMap.put(packageInfo.packageName, Integer.valueOf(packageInfo.applicationInfo.uid));
                }
            }
        } catch (Throwable th) {
        }
        return hashMap;
    }

    /* renamed from: n */
    private static String m642n() {
        BufferedReader bufferedReader;
        FileReader fileReader;
        BufferedReader bufferedReader2;
        FileReader fileReader2;
        FileReader fileReader3;
        String[] split;
        try {
            fileReader3 = new FileReader("/proc/cpuinfo");
            try {
                bufferedReader = new BufferedReader(fileReader3);
                try {
                    split = bufferedReader.readLine().split(":\\s+", 2);
                } catch (IOException e) {
                    fileReader2 = fileReader3;
                    bufferedReader2 = bufferedReader;
                    if (fileReader2 != null) {
                        try {
                            fileReader2.close();
                        } catch (IOException e2) {
                        }
                    }
                    if (bufferedReader2 != null) {
                        try {
                            bufferedReader2.close();
                        } catch (IOException e3) {
                        }
                    }
                    return null;
                } catch (Throwable th) {
                    fileReader = fileReader3;
                    th = th;
                    if (fileReader != null) {
                        try {
                            fileReader.close();
                        } catch (IOException e4) {
                        }
                    }
                    if (bufferedReader == null) {
                        throw th;
                    }
                    try {
                        bufferedReader.close();
                        throw th;
                    } catch (IOException e5) {
                        throw th;
                    }
                }
            } catch (IOException e6) {
                fileReader2 = fileReader3;
                bufferedReader2 = null;
            } catch (Throwable th2) {
                fileReader = fileReader3;
                th = th2;
                bufferedReader = null;
            }
        } catch (IOException e7) {
            bufferedReader2 = null;
            fileReader2 = null;
        } catch (Throwable th3) {
            th = th3;
            bufferedReader = null;
            fileReader = null;
        }
        if (split == null || split.length <= 1) {
            try {
                fileReader3.close();
            } catch (IOException e8) {
            }
            try {
                bufferedReader.close();
            } catch (IOException e9) {
            }
            return null;
        }
        String str = split[1];
        try {
            fileReader3.close();
        } catch (IOException e10) {
        }
        try {
            bufferedReader.close();
        } catch (IOException e11) {
        }
        return str;
    }

    /* renamed from: n */
    private static String m643n(Context context) {
        if (context == null) {
            return null;
        }
        try {
            TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService("phone");
            if (telephonyManager != null) {
                return telephonyManager.getSimOperator();
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: o */
    private static String m644o(Context context) {
        if (context == null) {
            return null;
        }
        try {
            TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService("phone");
            if (telephonyManager != null) {
                return telephonyManager.getSimOperatorName();
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: o */
    private static boolean m645o() {
        try {
            BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
            if (defaultAdapter != null) {
                if (defaultAdapter.isEnabled()) {
                    return true;
                }
            }
        } catch (Exception e) {
        }
        return false;
    }

    /* JADX WARN: Removed duplicated region for block: B:18:0x0042 A[Catch: Exception -> 0x0071, TRY_LEAVE, TryCatch #8 {Exception -> 0x0071, blocks: (B:16:0x003c, B:18:0x0042), top: B:15:0x003c }] */
    /* renamed from: p */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static java.lang.String m646p() {
        /*
            java.lang.String r5 = ""
            java.lang.String r0 = ""
            r0 = 0
            java.lang.String r1 = ""
            java.io.FileInputStream r1 = new java.io.FileInputStream     // Catch: java.io.FileNotFoundException -> L33
            java.lang.String r2 = "/proc/version"
            r1.<init>(r2)     // Catch: java.io.FileNotFoundException -> L33
            java.io.BufferedReader r2 = new java.io.BufferedReader     // Catch: java.io.IOException -> L5a java.lang.Throwable -> L66
            java.io.InputStreamReader r3 = new java.io.InputStreamReader     // Catch: java.io.IOException -> L5a java.lang.Throwable -> L66
            r3.<init>(r1)     // Catch: java.io.IOException -> L5a java.lang.Throwable -> L66
            r4 = 8192(0x2000, float:1.14794E-41)
            r2.<init>(r3, r4)     // Catch: java.io.IOException -> L5a java.lang.Throwable -> L66
            r0 = r5
        L1b:
            java.lang.String r3 = r2.readLine()     // Catch: java.lang.Throwable -> L76 java.io.IOException -> L78
            if (r3 == 0) goto L36
            java.lang.StringBuilder r4 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L76 java.io.IOException -> L78
            r4.<init>()     // Catch: java.lang.Throwable -> L76 java.io.IOException -> L78
            java.lang.StringBuilder r4 = r4.append(r0)     // Catch: java.lang.Throwable -> L76 java.io.IOException -> L78
            java.lang.StringBuilder r3 = r4.append(r3)     // Catch: java.lang.Throwable -> L76 java.io.IOException -> L78
            java.lang.String r0 = r3.toString()     // Catch: java.lang.Throwable -> L76 java.io.IOException -> L78
            goto L1b
        L33:
            r0 = move-exception
            r0 = r5
        L35:
            return r0
        L36:
            r2.close()     // Catch: java.io.IOException -> L7a
            r1.close()     // Catch: java.io.IOException -> L7a
        L3c:
            boolean r1 = com.alipay.security.mobile.module.commonutils.C0232a.m558b(r0)     // Catch: java.lang.Exception -> L71
            if (r1 == 0) goto L72
            java.lang.String r1 = "version "
            int r1 = r0.indexOf(r1)     // Catch: java.lang.Exception -> L71
            int r1 = r1 + 8
            java.lang.String r0 = r0.substring(r1)     // Catch: java.lang.Exception -> L71
            java.lang.String r1 = " "
            int r1 = r0.indexOf(r1)     // Catch: java.lang.Exception -> L71
            r2 = 0
            java.lang.String r0 = r0.substring(r2, r1)     // Catch: java.lang.Exception -> L71
            goto L35
        L5a:
            r2 = move-exception
            r2 = r0
            r0 = r5
        L5d:
            r2.close()     // Catch: java.io.IOException -> L64
            r1.close()     // Catch: java.io.IOException -> L64
            goto L3c
        L64:
            r1 = move-exception
            goto L3c
        L66:
            r2 = move-exception
            r6 = r2
            r2 = r0
            r0 = r6
        L6a:
            r2.close()     // Catch: java.io.IOException -> L74
            r1.close()     // Catch: java.io.IOException -> L74
        L70:
            throw r0
        L71:
            r0 = move-exception
        L72:
            r0 = r5
            goto L35
        L74:
            r1 = move-exception
            goto L70
        L76:
            r0 = move-exception
            goto L6a
        L78:
            r3 = move-exception
            goto L5d
        L7a:
            r1 = move-exception
            goto L3c
        */
        throw new UnsupportedOperationException("Method not decompiled: com.alipay.security.mobile.module.deviceinfo.C0247b.m646p():java.lang.String");
    }

    /* renamed from: p */
    private static String m647p(Context context) {
        if (context == null) {
            return null;
        }
        try {
            TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService("phone");
            if (telephonyManager != null) {
                return telephonyManager.getVoiceMailNumber();
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: q */
    private static String m648q(Context context) {
        if (context == null) {
            return null;
        }
        try {
            TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService("phone");
            if (telephonyManager != null) {
                return telephonyManager.getVoiceMailAlphaTag();
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: r */
    private static String m649r(Context context) {
        try {
            return new StringBuilder().append(context.getResources().getDisplayMetrics().densityDpi).toString();
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: s */
    private String m650s(Context context) {
        m651t(context.getApplicationContext());
        int i = -1;
        StringBuilder sb = new StringBuilder();
        try {
            if (Integer.parseInt(Build.VERSION.SDK) > 8) {
                i = Camera.getNumberOfCameras();
            }
        } catch (Throwable th) {
        }
        int i2 = 0;
        while (i2 < i) {
            sb.append(i2 == 0 ? String.format(Locale.ENGLISH, "%1$d:%2$s", Integer.valueOf(i2), m618a(context, i2)) : String.format(Locale.ENGLISH, "#%1$d:%2$s", Integer.valueOf(i2), m618a(context, i2)));
            i2++;
        }
        return sb.toString();
    }

    /* renamed from: t */
    private static float m651t(Context context) {
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        Point point = new Point(displayMetrics.widthPixels, displayMetrics.heightPixels);
        return point.y / point.x;
    }

    /* renamed from: c */
    public final String m652c() {
        try {
            return String.valueOf(new File("/sys/devices/system/cpu/").listFiles(new C0248c(this)).length);
        } catch (Exception e) {
            return "1";
        }
    }
}
