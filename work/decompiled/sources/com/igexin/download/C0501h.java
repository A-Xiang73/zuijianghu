package com.igexin.download;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Environment;
import android.os.StatFs;
import android.os.SystemClock;
import android.telephony.TelephonyManager;
import android.webkit.MimeTypeMap;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* renamed from: com.igexin.download.h */
/* loaded from: classes.dex */
public class C0501h {

    /* renamed from: a */
    public static Random f1358a = new Random(SystemClock.uptimeMillis());

    /* renamed from: b */
    private static final Pattern f1359b = Pattern.compile("attachment;\\s*filename\\s*=\\s*\"([^\"]*)\"");

    /* renamed from: a */
    public static C0494a m1520a(Context context, String str, String str2, String str3, String str4, String str5, int i, int i2) {
        String substring;
        String str6;
        String m1523a = m1523a(str, str2, str3, str4, i);
        int indexOf = m1523a.indexOf(46);
        if (indexOf < 0) {
            substring = m1523a;
            str6 = m1524a(str5, true);
        } else {
            String m1522a = m1522a(str5, i, m1523a, indexOf);
            substring = m1523a.substring(0, indexOf);
            str6 = m1522a;
        }
        if (str6 != null && str6.equals(".bin")) {
            int indexOf2 = str.indexOf("?");
            if (indexOf2 >= 0) {
                str = str.substring(0, indexOf2);
            }
            int lastIndexOf = str.lastIndexOf(".");
            int lastIndexOf2 = str.lastIndexOf("/");
            if (lastIndexOf >= 0 && lastIndexOf2 >= 0 && lastIndexOf > lastIndexOf2) {
                str6 = str.substring(lastIndexOf);
            }
        }
        if (!Environment.getExternalStorageState().equals("mounted")) {
            return new C0494a(null, null, 492);
        }
        String path = Environment.getExternalStorageDirectory().getPath();
        File file = new File(path + SdkDownLoader.f1340b);
        if (!file.isDirectory()) {
            String[] split = SdkDownLoader.f1340b.split("/");
            for (int i3 = 0; i3 < split.length; i3++) {
                if (split[i3] != null && split[i3].length() > 0) {
                    File file2 = new File(path + "/" + split[i3]);
                    if (!file2.exists()) {
                        file2.mkdir();
                    }
                }
            }
            if (!file.mkdir()) {
                return new C0494a(null, null, 492);
            }
        }
        StatFs statFs = new StatFs(file.getPath());
        if (statFs.getBlockSize() * (statFs.getAvailableBlocks() - 4) < i2) {
            return new C0494a(null, null, 492);
        }
        String m1521a = m1521a(i, file.getPath() + File.separator + substring, str6, "recovery".equalsIgnoreCase(substring + str6));
        return m1521a != null ? new C0494a(m1521a, new FileOutputStream(m1521a), 0) : new C0494a(null, null, 492);
    }

    /* renamed from: a */
    private static String m1521a(int i, String str, String str2, boolean z) {
        int i2 = 1;
        String str3 = str + str2;
        if (!new File(str3).exists()) {
            if (!z) {
                return str3;
            }
            if (i != 1 && i != 2 && i != 3) {
                return str3;
            }
        }
        String str4 = str + "-";
        int i3 = 1;
        while (i3 < 1000000000) {
            int i4 = i2;
            for (int i5 = 0; i5 < 9; i5++) {
                String str5 = str4 + i4 + str2;
                if (!new File(str5).exists()) {
                    return str5;
                }
                i4 += f1358a.nextInt(i3) + 1;
            }
            i3 *= 10;
            i2 = i4;
        }
        return null;
    }

    /* renamed from: a */
    private static String m1522a(String str, int i, String str2, int i2) {
        String str3 = null;
        if (str != null) {
            String mimeTypeFromExtension = MimeTypeMap.getSingleton().getMimeTypeFromExtension(str2.substring(str2.lastIndexOf(46) + 1));
            if ((mimeTypeFromExtension == null || !mimeTypeFromExtension.equalsIgnoreCase(str)) && (str3 = m1524a(str, false)) != null) {
            }
        }
        return str3 == null ? str2.substring(i2) : str3;
    }

    /* renamed from: a */
    private static String m1523a(String str, String str2, String str3, String str4, int i) {
        String decode;
        int lastIndexOf;
        String decode2;
        int lastIndexOf2;
        String str5 = null;
        if (0 == 0 && str2 != null && !str2.endsWith("/") && str2.length() > 0) {
            int lastIndexOf3 = str2.lastIndexOf(47) + 1;
            str5 = lastIndexOf3 > 0 ? str2.substring(lastIndexOf3) : str2;
        }
        if (str5 == null && str3 != null && (str5 = m1530b(str3)) != null && (lastIndexOf2 = str5.lastIndexOf(47) + 1) > 0) {
            str5 = str5.substring(lastIndexOf2);
        }
        if (str5 == null && str4 != null && (decode2 = Uri.decode(str4)) != null && !decode2.endsWith("/") && decode2.indexOf(63) < 0) {
            int lastIndexOf4 = decode2.lastIndexOf(47) + 1;
            str5 = lastIndexOf4 > 0 ? decode2.substring(lastIndexOf4) : decode2;
        }
        if (str5 == null && (decode = Uri.decode(str)) != null && !decode.endsWith("/") && decode.indexOf(63) < 0 && (lastIndexOf = decode.lastIndexOf(47) + 1) > 0) {
            str5 = decode.substring(lastIndexOf);
        }
        return str5 == null ? "downloadfile" : str5;
    }

    /* renamed from: a */
    private static String m1524a(String str, boolean z) {
        String str2 = null;
        if (str != null && (str2 = MimeTypeMap.getSingleton().getExtensionFromMimeType(str)) != null) {
            str2 = "." + str2;
        }
        return str2 == null ? (str == null || !str.toLowerCase().startsWith("text/")) ? z ? ".bin" : str2 : str.equalsIgnoreCase("text/html") ? ".html" : z ? ".txt" : str2 : str2;
    }

    /* renamed from: a */
    private static void m1525a(C0502i c0502i) {
        while (true) {
            if (c0502i.m1536a() == 1) {
                c0502i.m1537b();
                m1525a(c0502i);
                if (c0502i.m1536a() != 2) {
                    throw new IllegalArgumentException("syntax error, unmatched parenthese");
                }
                c0502i.m1537b();
            } else {
                m1531b(c0502i);
            }
            if (c0502i.m1536a() != 3) {
                return;
            } else {
                c0502i.m1537b();
            }
        }
    }

    /* renamed from: a */
    public static void m1526a(String str, Set set) {
        if (str == null) {
            return;
        }
        try {
            C0502i c0502i = new C0502i(str, set);
            m1525a(c0502i);
            if (c0502i.m1536a() != 9) {
                throw new IllegalArgumentException("syntax error");
            }
        } catch (RuntimeException e) {
            throw e;
        }
    }

    /* renamed from: a */
    public static boolean m1527a(Context context) {
        NetworkInfo[] allNetworkInfo;
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService("connectivity");
        if (connectivityManager != null && (allNetworkInfo = connectivityManager.getAllNetworkInfo()) != null) {
            for (NetworkInfo networkInfo : allNetworkInfo) {
                if (networkInfo.getState() == NetworkInfo.State.CONNECTED) {
                    return true;
                }
            }
        }
        return false;
    }

    /* JADX WARN: Removed duplicated region for block: B:21:0x0066 A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:22:0x0073  */
    /* renamed from: a */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static final boolean m1528a(android.content.Context r11, long r12) {
        /*
            r8 = 0
            r7 = 0
            r6 = 0
            android.content.ContentResolver r0 = r11.getContentResolver()     // Catch: java.lang.Throwable -> L6d java.lang.Exception -> L7a
            android.net.Uri r1 = com.igexin.download.Downloads.f1337a     // Catch: java.lang.Throwable -> L6d java.lang.Exception -> L7a
            r2 = 0
            java.lang.String r3 = "( status = '200' AND destination = '2' )"
            r4 = 0
            java.lang.String r5 = "lastmod"
            android.database.Cursor r0 = r0.query(r1, r2, r3, r4, r5)     // Catch: java.lang.Throwable -> L6d java.lang.Exception -> L7a
            if (r0 != 0) goto L1b
            r0.close()
            r0 = r7
        L1a:
            return r0
        L1b:
            r0.moveToFirst()     // Catch: java.lang.Throwable -> L75 java.lang.Exception -> L7e
            r1 = r8
        L1f:
            boolean r3 = r0.isAfterLast()     // Catch: java.lang.Exception -> L5d java.lang.Throwable -> L75
            if (r3 != 0) goto L68
            int r3 = (r1 > r12 ? 1 : (r1 == r12 ? 0 : -1))
            if (r3 >= 0) goto L68
            java.io.File r3 = new java.io.File     // Catch: java.lang.Exception -> L5d java.lang.Throwable -> L75
            java.lang.String r4 = "_data"
            int r4 = r0.getColumnIndex(r4)     // Catch: java.lang.Exception -> L5d java.lang.Throwable -> L75
            java.lang.String r4 = r0.getString(r4)     // Catch: java.lang.Exception -> L5d java.lang.Throwable -> L75
            r3.<init>(r4)     // Catch: java.lang.Exception -> L5d java.lang.Throwable -> L75
            long r4 = r3.length()     // Catch: java.lang.Exception -> L5d java.lang.Throwable -> L75
            long r1 = r1 + r4
            r3.delete()     // Catch: java.lang.Exception -> L5d java.lang.Throwable -> L75
            java.lang.String r3 = "_id"
            int r3 = r0.getColumnIndex(r3)     // Catch: java.lang.Exception -> L5d java.lang.Throwable -> L75
            long r3 = r0.getLong(r3)     // Catch: java.lang.Exception -> L5d java.lang.Throwable -> L75
            android.content.ContentResolver r5 = r11.getContentResolver()     // Catch: java.lang.Exception -> L5d java.lang.Throwable -> L75
            android.net.Uri r6 = com.igexin.download.Downloads.f1337a     // Catch: java.lang.Exception -> L5d java.lang.Throwable -> L75
            android.net.Uri r3 = android.content.ContentUris.withAppendedId(r6, r3)     // Catch: java.lang.Exception -> L5d java.lang.Throwable -> L75
            r4 = 0
            r6 = 0
            r5.delete(r3, r4, r6)     // Catch: java.lang.Exception -> L5d java.lang.Throwable -> L75
            r0.moveToNext()     // Catch: java.lang.Exception -> L5d java.lang.Throwable -> L75
            goto L1f
        L5d:
            r3 = move-exception
        L5e:
            r0.close()
            r0 = r1
        L62:
            int r0 = (r0 > r8 ? 1 : (r0 == r8 ? 0 : -1))
            if (r0 <= 0) goto L73
            r0 = 1
            goto L1a
        L68:
            r0.close()
            r0 = r1
            goto L62
        L6d:
            r0 = move-exception
            r1 = r6
        L6f:
            r1.close()
            throw r0
        L73:
            r0 = r7
            goto L1a
        L75:
            r1 = move-exception
            r10 = r1
            r1 = r0
            r0 = r10
            goto L6f
        L7a:
            r0 = move-exception
            r0 = r6
            r1 = r8
            goto L5e
        L7e:
            r1 = move-exception
            r1 = r8
            goto L5e
        */
        throw new UnsupportedOperationException("Method not decompiled: com.igexin.download.C0501h.m1528a(android.content.Context, long):boolean");
    }

    /* renamed from: a */
    public static boolean m1529a(String str) {
        File parentFile = new File(str).getParentFile();
        return parentFile.equals(Environment.getDownloadCacheDirectory()) || parentFile.equals(new File(new StringBuilder().append(Environment.getExternalStorageDirectory()).append("/libs/tmp").toString()));
    }

    /* renamed from: b */
    private static String m1530b(String str) {
        try {
            Matcher matcher = f1359b.matcher(str);
            if (matcher.find()) {
                return matcher.group(1);
            }
        } catch (IllegalStateException e) {
        }
        return null;
    }

    /* renamed from: b */
    private static void m1531b(C0502i c0502i) {
        if (c0502i.m1536a() != 4) {
            throw new IllegalArgumentException("syntax error, expected column name");
        }
        c0502i.m1537b();
        if (c0502i.m1536a() == 5) {
            c0502i.m1537b();
            if (c0502i.m1536a() != 6) {
                throw new IllegalArgumentException("syntax error, expected quoted string");
            }
            c0502i.m1537b();
            return;
        }
        if (c0502i.m1536a() != 7) {
            throw new IllegalArgumentException("syntax error after column name");
        }
        c0502i.m1537b();
        if (c0502i.m1536a() != 8) {
            throw new IllegalArgumentException("syntax error, expected NULL");
        }
        c0502i.m1537b();
    }

    /* renamed from: b */
    public static boolean m1532b(Context context) {
        NetworkInfo activeNetworkInfo;
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService("connectivity");
        return (connectivityManager == null || (activeNetworkInfo = connectivityManager.getActiveNetworkInfo()) == null || activeNetworkInfo.getType() != 1) ? false : true;
    }

    /* renamed from: c */
    public static boolean m1533c(Context context) {
        NetworkInfo activeNetworkInfo;
        TelephonyManager telephonyManager;
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService("connectivity");
        return (connectivityManager == null || (activeNetworkInfo = connectivityManager.getActiveNetworkInfo()) == null || activeNetworkInfo.getType() != 0 || (telephonyManager = (TelephonyManager) context.getSystemService("phone")) == null || !telephonyManager.isNetworkRoaming()) ? false : true;
    }
}
