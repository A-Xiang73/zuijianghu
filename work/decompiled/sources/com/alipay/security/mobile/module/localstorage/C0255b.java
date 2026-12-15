package com.alipay.security.mobile.module.localstorage;

import android.os.Environment;
import com.alipay.security.mobile.module.localstorage.util.C0258a;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/* renamed from: com.alipay.security.mobile.module.localstorage.b */
/* loaded from: classes.dex */
public final class C0255b {
    /* renamed from: a */
    public static String m705a(String str) {
        try {
            if (m707a()) {
                File file = new File(Environment.getExternalStorageDirectory(), str);
                if (file.exists()) {
                    return C0258a.m715b(file.getAbsolutePath());
                }
            }
        } catch (Exception e) {
        }
        return null;
    }

    /* renamed from: a */
    private static void m706a(String str, String str2) {
        FileWriter fileWriter;
        Throwable th;
        try {
            if (!m707a()) {
                return;
            }
            File file = new File(Environment.getExternalStorageDirectory(), str);
            if (!file.exists()) {
                file.getParentFile().mkdirs();
            }
            File file2 = new File(file.getAbsolutePath());
            FileWriter fileWriter2 = null;
            try {
                FileWriter fileWriter3 = new FileWriter(file2, false);
                try {
                    fileWriter3.write(str2);
                    try {
                        fileWriter3.close();
                    } catch (IOException e) {
                    }
                } catch (Exception e2) {
                    fileWriter2 = fileWriter3;
                    if (fileWriter2 != null) {
                        try {
                            fileWriter2.close();
                        } catch (IOException e3) {
                        }
                    }
                } catch (Throwable th2) {
                    th = th2;
                    fileWriter = fileWriter3;
                    if (fileWriter == null) {
                        throw th;
                    }
                    try {
                        fileWriter.close();
                        throw th;
                    } catch (IOException e4) {
                        throw th;
                    }
                }
            } catch (Exception e5) {
            } catch (Throwable th3) {
                fileWriter = null;
                th = th3;
            }
        } catch (Exception e6) {
        }
    }

    /* renamed from: a */
    public static boolean m707a() {
        String externalStorageState = Environment.getExternalStorageState();
        return externalStorageState != null && externalStorageState.length() > 0 && (externalStorageState.equals("mounted") || externalStorageState.equals("mounted_ro")) && Environment.getExternalStorageDirectory() != null;
    }
}
