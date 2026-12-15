package com.alipay.security.mobile.module.deviceinfo;

import android.content.Context;
import android.content.pm.PackageInfo;
import java.io.ByteArrayInputStream;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;

/* renamed from: com.alipay.security.mobile.module.deviceinfo.a */
/* loaded from: classes.dex */
public final class C0246a {

    /* renamed from: a */
    private static C0246a f559a = new C0246a();

    private C0246a() {
    }

    /* renamed from: a */
    private static C0246a m613a() {
        return f559a;
    }

    /* renamed from: a */
    private static byte[] m614a(Context context, String str) {
        try {
            for (PackageInfo packageInfo : context.getPackageManager().getInstalledPackages(64)) {
                if (packageInfo.packageName.equals(str)) {
                    return packageInfo.signatures[0].toByteArray();
                }
            }
        } catch (Exception e) {
        }
        return null;
    }

    /* renamed from: b */
    private static byte[] m615b(Context context, String str) {
        try {
            return ((X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(new ByteArrayInputStream(m614a(context, str)))).getPublicKey().getEncoded();
        } catch (Exception e) {
            return null;
        }
    }
}
