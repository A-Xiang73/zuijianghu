package com.alipay.sdk.encrypt;

import com.alipay.sdk.sys.C0203a;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

/* renamed from: com.alipay.sdk.encrypt.b */
/* loaded from: classes.dex */
public final class C0185b {
    /* renamed from: a */
    private static String m337a(String str, String str2) {
        return m336a(1, str, str2);
    }

    /* renamed from: b */
    private static String m338b(String str, String str2) {
        return m336a(2, str, str2);
    }

    /* renamed from: a */
    public static String m336a(int i, String str, String str2) {
        byte[] bytes;
        try {
            SecretKeySpec secretKeySpec = new SecretKeySpec(str2.getBytes(), "DES");
            Cipher cipher = Cipher.getInstance("DES");
            cipher.init(i, secretKeySpec);
            if (i == 2) {
                bytes = C0184a.m333a(str);
            } else {
                bytes = str.getBytes(C0203a.f443l);
            }
            byte[] doFinal = cipher.doFinal(bytes);
            if (i == 2) {
                return new String(doFinal);
            }
            return C0184a.m331a(doFinal);
        } catch (Exception e) {
            return null;
        }
    }
}
