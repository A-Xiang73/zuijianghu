package com.igexin.getuiext.util;

/* loaded from: classes.dex */
public class BsPatchUtil {
    static {
        System.loadLibrary("getuiext");
    }

    private native int bsPatch(String str, String str2, String str3);

    /* renamed from: a */
    public int m1617a(String str, String str2, String str3) {
        return bsPatch(str, str2, str3);
    }
}
