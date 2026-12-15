package com.igexin.getuiext.util;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Environment;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.getuiext.util.h */
/* loaded from: classes.dex */
public class C0524h {
    /* renamed from: a */
    public static String m1642a(Context context) {
        try {
            ApplicationInfo applicationInfo = context.getPackageManager().getApplicationInfo(context.getApplicationContext().getPackageName(), 128);
            if (applicationInfo.metaData != null) {
                return applicationInfo.metaData.getString("PUSH_APPID");
            }
            return null;
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }

    /* renamed from: b */
    public static String m1643b(Context context, String str) {
        String m1633a = C0521e.m1633a(context, str);
        return m1633a != null ? m1644c(context, str, m1633a) : "0";
    }

    /* renamed from: c */
    public static String m1644c(Context context, String str, String str2) {
        String str3 = "0";
        File file = new File(str2);
        try {
            try {
                MessageDigest messageDigest = MessageDigest.getInstance("MD5");
                if (messageDigest == null) {
                    return "0";
                }
                FileInputStream fileInputStream = new FileInputStream(file);
                byte[] bArr = new byte[10240];
                while (true) {
                    int read = fileInputStream.read(bArr);
                    if (read <= 0) {
                        byte[] digest = messageDigest.digest();
                        str3 = C0523g.m1640a(digest, 0, digest.length);
                        fileInputStream.close();
                        return str3;
                    }
                    if (read < 10240) {
                        byte[] bArr2 = new byte[read];
                        System.arraycopy(bArr, 0, bArr2, 0, read);
                        messageDigest.update(bArr2);
                    } else {
                        messageDigest.update(bArr);
                    }
                }
            } catch (NoSuchAlgorithmException e) {
                return "0";
            }
        } catch (FileNotFoundException e2) {
            return str3;
        } catch (IOException e3) {
            return str3;
        }
    }

    /* renamed from: a */
    public int m1645a(Context context, String str) {
        new ArrayList();
        List<PackageInfo> installedPackages = context.getPackageManager().getInstalledPackages(0);
        for (int i = 0; i < installedPackages.size(); i++) {
            PackageInfo packageInfo = installedPackages.get(i);
            if (str.equals(packageInfo.packageName)) {
                return packageInfo.versionCode;
            }
        }
        return -1;
    }

    /* renamed from: a */
    public JSONObject m1646a(Context context, String str, String str2) {
        int m1648b = m1648b(context, str, str2);
        if (m1648b == -1) {
            return null;
        }
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put("packageName", str);
            jSONObject.put("checksum", m1643b(context, str));
            jSONObject.put("versionCode", m1648b);
        } catch (JSONException e) {
        }
        return jSONObject;
    }

    /* renamed from: a */
    public void m1647a() {
        File file = new File(Environment.getExternalStorageDirectory().getPath() + "/libs");
        if (!file.exists()) {
            file.mkdir();
        }
        File file2 = new File(file.getPath() + "/notify.db");
        if (file2.exists()) {
            file2.delete();
        }
        try {
            if (file2.createNewFile()) {
                FileOutputStream fileOutputStream = new FileOutputStream(file2);
                fileOutputStream.write(String.valueOf(System.currentTimeMillis()).getBytes());
                fileOutputStream.close();
            }
        } catch (FileNotFoundException e) {
        } catch (IOException e2) {
        }
    }

    /* renamed from: b */
    public int m1648b(Context context, String str, String str2) {
        new ArrayList();
        List<PackageInfo> installedPackages = context.getPackageManager().getInstalledPackages(0);
        for (int i = 0; i < installedPackages.size(); i++) {
            PackageInfo packageInfo = installedPackages.get(i);
            if (str.equals(packageInfo.packageName) && packageInfo.versionCode < Integer.valueOf(str2).intValue()) {
                return packageInfo.versionCode;
            }
        }
        return -1;
    }

    /* renamed from: b */
    public long m1649b() {
        long j = 0;
        File file = new File(Environment.getExternalStorageDirectory().getPath() + "/libs/notify.db");
        if (!file.exists()) {
            return 0L;
        }
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            byte[] bArr = new byte[30];
            int i = 0;
            while (true) {
                int read = fileInputStream.read(bArr, i, 15);
                if (read == -1) {
                    byte[] bArr2 = new byte[i];
                    System.arraycopy(bArr, 0, bArr2, 0, i);
                    j = Long.parseLong(new String(bArr2));
                    fileInputStream.close();
                    return j;
                }
                i += read;
            }
        } catch (FileNotFoundException e) {
            return j;
        } catch (IOException e2) {
            return j;
        } catch (Exception e3) {
            return j;
        }
    }
}
