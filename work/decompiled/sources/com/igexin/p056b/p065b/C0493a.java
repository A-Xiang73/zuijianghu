package com.igexin.p056b.p065b;

import com.igexin.p056b.p057a.p059b.C0475g;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Random;

/* renamed from: com.igexin.b.b.a */
/* loaded from: classes.dex */
public class C0493a {

    /* renamed from: a */
    private static final char[] f1320a = {'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z'};

    /* renamed from: a */
    public static String m1462a(int i) {
        int i2 = i < 0 ? 100 : i;
        if (i2 > 100) {
            i2 = 10;
        }
        Random random = new Random();
        char[] cArr = new char[i2];
        for (int i3 = 0; i3 < i2; i3++) {
            cArr[i3] = f1320a[random.nextInt(f1320a.length)];
        }
        return new String(cArr);
    }

    /* renamed from: a */
    public static String m1463a(String str) {
        MessageDigest messageDigest;
        byte[] bytes = str.getBytes();
        char[] cArr = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};
        try {
            messageDigest = MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            messageDigest = null;
        }
        if (messageDigest == null) {
            return null;
        }
        messageDigest.update(bytes);
        byte[] digest = messageDigest.digest();
        char[] cArr2 = new char[32];
        int i = 0;
        for (int i2 = 0; i2 < 16; i2++) {
            byte b = digest[i2];
            int i3 = i + 1;
            cArr2[i] = cArr[(b >>> 4) & 15];
            i = i3 + 1;
            cArr2[i3] = cArr[b & 15];
        }
        return new String(cArr2);
    }

    /* renamed from: a */
    public static byte[] m1464a(byte[] bArr) {
        MessageDigest messageDigest;
        try {
            messageDigest = MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            messageDigest = null;
        }
        if (messageDigest == null) {
            return null;
        }
        messageDigest.update(bArr);
        return messageDigest.digest();
    }

    /* renamed from: b */
    public static byte[] m1465b(byte[] bArr) {
        byte[] m1396a;
        if (bArr != null && (m1396a = C0475g.m1396a(bArr)) != null) {
            String m1463a = m1463a(String.valueOf(System.currentTimeMillis()));
            int length = m1396a.length;
            byte[] bArr2 = new byte[length + 16];
            byte[] bytes = m1463a.substring(0, 8).getBytes();
            byte[] bytes2 = m1463a.substring(24, 32).getBytes();
            System.arraycopy(bytes, 0, bArr2, 0, 8);
            System.arraycopy(m1396a, 0, bArr2, 8, length);
            System.arraycopy(bytes2, 0, bArr2, length + 8, 8);
            return bArr2;
        }
        return null;
    }

    /* renamed from: c */
    public static byte[] m1466c(byte[] bArr) {
        if (bArr == null || bArr.length < 16) {
            return null;
        }
        byte[] bArr2 = new byte[bArr.length - 16];
        System.arraycopy(bArr, 8, bArr2, 0, bArr.length - 16);
        return C0475g.m1400b(bArr2);
    }
}
