package com.alipay.security.mobile.module.commonutils;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/* renamed from: com.alipay.security.mobile.module.commonutils.c */
/* loaded from: classes.dex */
public final class C0234c {
    /* renamed from: a */
    public static String m567a(String str, String str2) {
        FileReader fileReader;
        try {
            File file = new File(str, str2);
            if (!file.exists()) {
                FileReader fileReader2 = null;
                try {
                    fileReader2.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                return null;
            }
            char[] cArr = new char[(int) file.length()];
            FileReader fileReader3 = new FileReader(file);
            try {
                fileReader3.read(cArr);
                String valueOf = String.valueOf(cArr);
                try {
                    fileReader3.close();
                    return valueOf;
                } catch (IOException e2) {
                    e2.printStackTrace();
                    return valueOf;
                }
            } catch (Exception e3) {
                e = e3;
                fileReader = fileReader3;
                try {
                    e.getMessage();
                    try {
                        fileReader.close();
                    } catch (IOException e4) {
                        e4.printStackTrace();
                    }
                    return "";
                } catch (Throwable th) {
                    th = th;
                    try {
                        fileReader.close();
                    } catch (IOException e5) {
                        e5.printStackTrace();
                    }
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
                fileReader = fileReader3;
                fileReader.close();
                throw th;
            }
        } catch (Exception e6) {
            e = e6;
            fileReader = null;
        } catch (Throwable th3) {
            th = th3;
            fileReader = null;
        }
    }

    /* renamed from: a */
    private static boolean m568a(String str) {
        int length;
        if (str == null || (length = str.length()) == 0) {
            return true;
        }
        for (int i = 0; i < length; i++) {
            if (!Character.isWhitespace(str.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /* renamed from: b */
    private static void m569b(String str, String str2) {
        FileWriter fileWriter;
        FileWriter fileWriter2 = null;
        try {
            FileWriter fileWriter3 = new FileWriter(new File(str), false);
            try {
                fileWriter3.write(str2);
                try {
                    fileWriter3.close();
                } catch (IOException e) {
                }
            } catch (Exception e2) {
                fileWriter = fileWriter3;
                if (fileWriter != null) {
                    try {
                        fileWriter.close();
                    } catch (IOException e3) {
                    }
                }
            } catch (Throwable th) {
                th = th;
                fileWriter2 = fileWriter3;
                if (fileWriter2 != null) {
                    try {
                        fileWriter2.close();
                    } catch (IOException e4) {
                    }
                }
                throw th;
            }
        } catch (Exception e5) {
            fileWriter = null;
        } catch (Throwable th2) {
            th = th2;
        }
    }

    /* renamed from: b */
    private static boolean m570b(String str) {
        File file = new File(str);
        if (file.exists()) {
            return false;
        }
        try {
            return file.createNewFile();
        } catch (Exception e) {
            return false;
        }
    }

    /* renamed from: c */
    private static long m571c(String str, String str2) {
        File file = new File(str, str2);
        if (file.exists()) {
            return file.length();
        }
        return 0L;
    }

    /* renamed from: c */
    private static boolean m572c(String str) {
        File file = new File(str);
        if (file.exists()) {
            return false;
        }
        return file.mkdirs();
    }
}
