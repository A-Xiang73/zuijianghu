package com.alipay.apmobilesecuritysdk.p011f;

import com.alipay.security.mobile.module.commonutils.crypto.C0236a;
import java.util.Map;
import java.util.Set;

/* renamed from: com.alipay.apmobilesecuritysdk.f.a */
/* loaded from: classes.dex */
public final class C0127a {
    /* renamed from: a */
    public static String m167a(Map<String, Integer> map, String str, String str2) {
        int i = 0;
        if (str2 == null || str2.length() <= 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(str2 + ":");
        if (str == null || str.length() <= 0) {
            return sb.toString();
        }
        String[] split = str.split(",");
        if (split == null || split.length <= 0) {
            return sb.toString();
        }
        if (map == null || map.size() <= 0) {
            return sb.toString();
        }
        Set<String> keySet = map.keySet();
        if (keySet == null || keySet.size() <= 0) {
            return sb.toString();
        }
        try {
            byte[] bArr = new byte[(split.length / 8) + 1];
            for (int i2 = 0; i2 < bArr.length; i2++) {
                bArr[i2] = 0;
            }
            for (String str3 : split) {
                byte b = bArr[i / 8];
                bArr[i / 8] = (byte) ((keySet.contains(str3) ? (128 >> (i % 8)) | b : b) & 255);
                i++;
            }
            sb.append(C0236a.m573a(bArr));
        } catch (Throwable th) {
        }
        return sb.toString();
    }
}
