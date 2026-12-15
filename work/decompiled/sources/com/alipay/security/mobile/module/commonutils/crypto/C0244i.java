package com.alipay.security.mobile.module.commonutils.crypto;

import android.annotation.SuppressLint;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/* renamed from: com.alipay.security.mobile.module.commonutils.crypto.i */
/* loaded from: classes.dex */
public final class C0244i {

    /* renamed from: a */
    public static final String f554a = "SecurityUtils";

    /* renamed from: b */
    private static String f555b = new String("idnjfhncnsfuobcnt847y929o449u474w7j3h22aoddc98euk#%&&)*&^%#");

    /* renamed from: a */
    public static String m600a() {
        String str = new String();
        for (int i = 0; i < f555b.length() - 1; i += 4) {
            str = str + f555b.charAt(i);
        }
        return str;
    }

    /* renamed from: a */
    private static String m601a(String str) {
        return m606b(str.getBytes());
    }

    /* renamed from: a */
    public static String m602a(String str, String str2) {
        byte[] bArr = null;
        try {
            byte[] m603a = m603a(str.getBytes());
            byte[] bytes = str2.getBytes();
            SecretKeySpec secretKeySpec = new SecretKeySpec(m603a, "AES");
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(1, secretKeySpec, new IvParameterSpec(new byte[cipher.getBlockSize()]));
            bArr = cipher.doFinal(bytes);
        } catch (Exception e) {
        }
        return m606b(bArr);
    }

    @SuppressLint({"TrulyRandom"})
    /* renamed from: a */
    private static byte[] m603a(byte[] bArr) {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        SecureRandom secureRandom = SecureRandom.getInstance("SHA1PRNG", "Crypto");
        C0243h.m598a(secureRandom, C0243h.m599a(new String(C0236a.m574a("c2VlZA==")), (Class<?>) SecureRandom.class, bArr.getClass()), new Object[]{bArr});
        keyGenerator.init(128, secureRandom);
        return keyGenerator.generateKey().getEncoded();
    }

    /* renamed from: b */
    private static String m604b(String str) {
        return new String(m607c(str));
    }

    /* renamed from: b */
    public static String m605b(String str, String str2) {
        try {
            byte[] m603a = m603a(str.getBytes());
            byte[] m607c = m607c(str2);
            SecretKeySpec secretKeySpec = new SecretKeySpec(m603a, "AES");
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(2, secretKeySpec, new IvParameterSpec(new byte[cipher.getBlockSize()]));
            return new String(cipher.doFinal(m607c));
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: b */
    private static String m606b(byte[] bArr) {
        if (bArr == null) {
            return "";
        }
        StringBuffer stringBuffer = new StringBuffer(bArr.length * 2);
        for (byte b : bArr) {
            stringBuffer.append("0123456789ABCDEF".charAt((b >> 4) & 15)).append("0123456789ABCDEF".charAt(b & 15));
        }
        return stringBuffer.toString();
    }

    /* renamed from: c */
    private static byte[] m607c(String str) {
        int length = str.length() / 2;
        byte[] bArr = new byte[length];
        for (int i = 0; i < length; i++) {
            bArr[i] = Integer.valueOf(str.substring(i * 2, (i * 2) + 2), 16).byteValue();
        }
        return bArr;
    }
}
