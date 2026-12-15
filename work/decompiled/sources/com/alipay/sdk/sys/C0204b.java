package com.alipay.sdk.sys;

import android.content.Context;
import android.text.TextUtils;
import com.alipay.sdk.data.C0183c;
import com.p067ta.utdid2.device.UTDevice;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;

/* renamed from: com.alipay.sdk.sys.b */
/* loaded from: classes.dex */
public final class C0204b {

    /* renamed from: b */
    private static C0204b f446b;

    /* renamed from: a */
    public Context f447a;

    private C0204b() {
    }

    /* renamed from: a */
    public static C0204b m426a() {
        if (f446b == null) {
            f446b = new C0204b();
        }
        return f446b;
    }

    /* renamed from: d */
    private Context m429d() {
        return this.f447a;
    }

    /* renamed from: a */
    public final void m431a(Context context) {
        this.f447a = context.getApplicationContext();
    }

    /* renamed from: e */
    private static C0183c m430e() {
        return C0183c.m317a();
    }

    /* renamed from: b */
    public static boolean m428b() {
        for (String str : new String[]{"/system/xbin/", "/system/bin/", "/system/sbin/", "/sbin/", "/vendor/bin/"}) {
            try {
                String str2 = str + "su";
                if (new File(str2).exists()) {
                    String m427a = m427a(new String[]{"ls", "-l", str2});
                    if (!TextUtils.isEmpty(m427a)) {
                        if (m427a.indexOf("root") != m427a.lastIndexOf("root")) {
                            return true;
                        }
                    }
                    return false;
                }
            } catch (Exception e) {
            }
        }
        return false;
    }

    /* renamed from: a */
    private static String m427a(String[] strArr) {
        String str;
        Process process;
        String str2 = "";
        Process process2 = null;
        try {
            try {
                ProcessBuilder processBuilder = new ProcessBuilder(strArr);
                processBuilder.redirectErrorStream(false);
                Process start = processBuilder.start();
                try {
                    DataOutputStream dataOutputStream = new DataOutputStream(start.getOutputStream());
                    str2 = new DataInputStream(start.getInputStream()).readLine();
                    dataOutputStream.writeBytes("exit\n");
                    dataOutputStream.flush();
                    start.waitFor();
                    try {
                        start.destroy();
                        return str2;
                    } catch (Exception e) {
                        return str2;
                    }
                } catch (Throwable th) {
                    str = str2;
                    process = start;
                    try {
                        process.destroy();
                        return str;
                    } catch (Exception e2) {
                        return str;
                    }
                }
            } catch (Throwable th2) {
                try {
                    process2.destroy();
                } catch (Exception e3) {
                }
                throw th2;
            }
        } catch (Throwable th3) {
            str = "";
            process = null;
        }
    }

    /* renamed from: c */
    public final String m432c() {
        try {
            return UTDevice.getUtdid(this.f447a);
        } catch (Throwable th) {
            return "";
        }
    }
}
