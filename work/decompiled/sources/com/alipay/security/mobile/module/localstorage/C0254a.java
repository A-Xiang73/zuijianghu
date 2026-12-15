package com.alipay.security.mobile.module.localstorage;

import android.os.Environment;
import com.alipay.security.mobile.module.localstorage.util.C0258a;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/* renamed from: com.alipay.security.mobile.module.localstorage.a */
/* loaded from: classes.dex */
public final class C0254a {
    /* renamed from: a */
    public static String m703a(String str) {
        String str2 = "";
        try {
            str2 = System.getProperty(str);
        } catch (Throwable th) {
        }
        return C0258a.m714a(str2) ? C0255b.m705a(".SystemConfig" + File.separator + str) : str2;
    }

    /* renamed from: a */
    public static void m704a(String str, String str2) {
        FileWriter fileWriter;
        Throwable th;
        try {
            if (!C0258a.m714a(str2)) {
                System.setProperty(str, str2);
            }
        } catch (Throwable th2) {
        }
        if (!C0255b.m707a()) {
            return;
        }
        String str3 = ".SystemConfig" + File.separator + str;
        try {
            if (!C0255b.m707a()) {
                return;
            }
            File file = new File(Environment.getExternalStorageDirectory(), str3);
            if (!file.exists()) {
                file.getParentFile().mkdirs();
            }
            FileWriter fileWriter2 = null;
            try {
                FileWriter fileWriter3 = new FileWriter(new File(file.getAbsolutePath()), false);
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
                } catch (Throwable th3) {
                    th = th3;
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
            } catch (Throwable th4) {
                fileWriter = null;
                th = th4;
            }
        } catch (Exception e6) {
        }
    }
}
