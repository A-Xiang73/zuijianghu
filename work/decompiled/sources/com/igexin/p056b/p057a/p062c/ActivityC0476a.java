package com.igexin.p056b.p057a.p062c;

import android.app.Activity;
import android.os.Environment;
import android.util.Log;
import com.igexin.p016a.p017a.C0269k;
import com.igexin.p016a.p018b.C0343g;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.Thread;
import java.text.SimpleDateFormat;
import java.util.Date;

/* renamed from: com.igexin.b.a.c.a */
/* loaded from: classes.dex */
public class ActivityC0476a extends Activity implements Thread.UncaughtExceptionHandler {

    /* renamed from: a */
    public static boolean f1232a = C0269k.f614b.equals("debug");

    /* renamed from: a */
    public static synchronized void m1405a(String str) {
        synchronized (ActivityC0476a.class) {
            if (f1232a) {
                String format = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
                String str2 = C0343g.f847g;
                if (str2 == null) {
                    str2 = "unknowPacageName";
                }
                if (Environment.getExternalStorageState().equals("mounted")) {
                    File file = new File("/sdcard/libs/");
                    if (!file.exists()) {
                        file.mkdir();
                    }
                    try {
                        File file2 = new File("/sdcard/libs/" + str2 + "." + format + ".log");
                        if (!file2.exists()) {
                            file2.createNewFile();
                        }
                        FileOutputStream fileOutputStream = new FileOutputStream(file2, true);
                        fileOutputStream.write(((new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "|" + str).toString() + "\r\n").getBytes());
                        fileOutputStream.close();
                    } catch (IOException e) {
                    }
                }
            }
        }
    }

    /* renamed from: a */
    public static final void m1406a(String str, String str2) {
        if (f1232a) {
            Log.d(str, str2);
        }
    }

    @Override // java.lang.Thread.UncaughtExceptionHandler
    public void uncaughtException(Thread thread, Throwable th) {
    }
}
