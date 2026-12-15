package com.alipay.security.mobile.module.commonutils.crypto;

import com.alipay.sdk.sys.C0203a;
import com.alipay.security.mobile.module.commonutils.C0232a;
import java.security.NoSuchAlgorithmException;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/* renamed from: com.alipay.security.mobile.module.commonutils.crypto.c */
/* loaded from: classes.dex */
public final class C0238c {

    /* renamed from: a */
    public static final String f543a = "HmacSHA1";

    /* renamed from: b */
    public static final String f544b = "HMAC-SHA-1";

    /* renamed from: c */
    public static final String f545c = "RAW";

    /* renamed from: d */
    public static final byte[] f546d = C0240e.m587a("7B726A5DDD72CBF8D1700FB6EB278AFD7559C40A3761E5A71614D0AC9461ED8EE9F6AAEB443CD648");

    private C0238c() {
    }

    /* renamed from: a */
    private static String m578a(String str) {
        Mac mac;
        if (C0232a.m556a(str)) {
            return null;
        }
        try {
            mac = Mac.getInstance(f543a);
        } catch (NoSuchAlgorithmException e) {
            try {
                mac = Mac.getInstance(f544b);
            } catch (NoSuchAlgorithmException e2) {
                return null;
            }
        }
        try {
            mac.init(new SecretKeySpec(f546d, f545c));
            byte[] doFinal = mac.doFinal(str.getBytes(C0203a.f443l));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 16; i++) {
                sb.append(String.format("%02x", Byte.valueOf(doFinal[i])));
            }
            return sb.toString();
        } catch (Exception e3) {
            return null;
        }
    }

    /* renamed from: a */
    public static byte[] m579a(byte[] bArr, byte[] bArr2) {
        Mac mac;
        try {
            mac = Mac.getInstance(f543a);
        } catch (NoSuchAlgorithmException e) {
            mac = Mac.getInstance(f544b);
        }
        mac.init(new SecretKeySpec(bArr2, f545c));
        return mac.doFinal(bArr);
    }
}
