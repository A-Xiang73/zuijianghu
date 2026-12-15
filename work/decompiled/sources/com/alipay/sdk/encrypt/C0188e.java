package com.alipay.sdk.encrypt;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/* renamed from: com.alipay.sdk.encrypt.e */
/* loaded from: classes.dex */
public final class C0188e {

    /* renamed from: a */
    private static String f390a = "DESede/CBC/PKCS5Padding";

    /* renamed from: a */
    public static byte[] m344a(String str, byte[] bArr) {
        try {
            SecretKeySpec secretKeySpec = new SecretKeySpec(str.getBytes(), "DESede");
            IvParameterSpec ivParameterSpec = new IvParameterSpec(new byte[8]);
            Cipher cipher = Cipher.getInstance(f390a);
            cipher.init(1, secretKeySpec, ivParameterSpec);
            return cipher.doFinal(bArr);
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: b */
    public static byte[] m346b(String str, byte[] bArr) {
        try {
            SecretKeySpec secretKeySpec = new SecretKeySpec(str.getBytes(), "DESede");
            IvParameterSpec ivParameterSpec = new IvParameterSpec(new byte[8]);
            Cipher cipher = Cipher.getInstance(f390a);
            cipher.init(2, secretKeySpec, ivParameterSpec);
            return cipher.doFinal(bArr);
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: a */
    public static String m343a(String str, String str2) {
        try {
            return C0184a.m331a(m344a(str, str2.getBytes()));
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: b */
    public static String m345b(String str, String str2) {
        try {
            return new String(m346b(str, C0184a.m333a(str2)));
        } catch (Exception e) {
            return null;
        }
    }
}
