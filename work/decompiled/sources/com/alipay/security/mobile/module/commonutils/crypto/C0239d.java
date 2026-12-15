package com.alipay.security.mobile.module.commonutils.crypto;

import com.alipay.sdk.sys.C0203a;
import com.alipay.security.mobile.module.commonutils.C0232a;
import java.security.MessageDigest;

/* renamed from: com.alipay.security.mobile.module.commonutils.crypto.d */
/* loaded from: classes.dex */
public final class C0239d {
    /* renamed from: a */
    public static String m580a(String str) {
        try {
            if (C0232a.m556a(str)) {
                return null;
            }
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-1");
            messageDigest.update(str.getBytes(C0203a.f443l));
            byte[] digest = messageDigest.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", Byte.valueOf(b)));
            }
            return sb.toString();
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: a */
    private static String m581a(byte[] bArr) {
        if (bArr == null || bArr.length == 0) {
            return "";
        }
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA1");
            messageDigest.update(bArr);
            byte[] digest = messageDigest.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", Byte.valueOf(b)));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* renamed from: b */
    private static byte[] m582b(String str) {
        try {
            if (C0232a.m556a(str)) {
                return null;
            }
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-1");
            messageDigest.update(str.getBytes(C0203a.f443l));
            return messageDigest.digest();
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: c */
    private static String m583c(String str) {
        try {
            if (C0232a.m556a(str)) {
                return null;
            }
            MessageDigest messageDigest = MessageDigest.getInstance("MD5");
            messageDigest.update(str.getBytes(C0203a.f443l));
            byte[] digest = messageDigest.digest();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 16; i++) {
                sb.append(String.format("%02x", Byte.valueOf(digest[i])));
            }
            return sb.toString();
        } catch (Exception e) {
            return null;
        }
    }
}
