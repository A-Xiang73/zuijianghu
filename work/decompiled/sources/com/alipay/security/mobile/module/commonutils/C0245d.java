package com.alipay.security.mobile.module.commonutils;

import com.t4game.Defaults;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* renamed from: com.alipay.security.mobile.module.commonutils.d */
/* loaded from: classes.dex */
public final class C0245d {

    /* renamed from: a */
    private static String f556a = "";

    /* renamed from: b */
    private static String f557b = "";

    /* renamed from: c */
    private static String f558c = "";

    /* renamed from: a */
    public static synchronized void m608a(String str) {
        synchronized (C0245d.class) {
            ArrayList arrayList = new ArrayList();
            arrayList.add(str);
            m611a(arrayList);
        }
    }

    /* renamed from: a */
    public static synchronized void m609a(String str, String str2, String str3) {
        synchronized (C0245d.class) {
            f556a = str;
            f557b = str2;
            f558c = str3;
        }
    }

    /* renamed from: a */
    public static synchronized void m610a(Throwable th) {
        synchronized (C0245d.class) {
            ArrayList arrayList = new ArrayList();
            arrayList.add(m612b(th));
            m611a(arrayList);
        }
    }

    /* renamed from: a */
    private static synchronized void m611a(List<String> list) {
        synchronized (C0245d.class) {
            if (!C0232a.m556a(f557b) && !C0232a.m556a(f558c)) {
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append(f558c);
                Iterator<String> it = list.iterator();
                while (it.hasNext()) {
                    stringBuffer.append(", " + it.next());
                }
                stringBuffer.append(Defaults.CUTSTRING);
                try {
                    File file = new File(f556a);
                    if (!file.exists()) {
                        file.mkdirs();
                    }
                    File file2 = new File(f556a, f557b);
                    if (!file2.exists()) {
                        file2.createNewFile();
                    }
                    FileWriter fileWriter = file2.length() + ((long) stringBuffer.length()) <= 51200 ? new FileWriter(file2, true) : new FileWriter(file2);
                    fileWriter.write(stringBuffer.toString());
                    fileWriter.flush();
                    fileWriter.close();
                } catch (Exception e) {
                    e.toString();
                }
            }
        }
    }

    /* renamed from: b */
    public static String m612b(Throwable th) {
        if (th == null) {
            return "";
        }
        StringWriter stringWriter = new StringWriter();
        th.printStackTrace(new PrintWriter(stringWriter));
        return stringWriter.toString();
    }
}
