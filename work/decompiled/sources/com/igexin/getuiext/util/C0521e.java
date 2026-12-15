package com.igexin.getuiext.util;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.net.Uri;
import android.os.Environment;
import java.io.File;
import java.util.List;

/* renamed from: com.igexin.getuiext.util.e */
/* loaded from: classes.dex */
public class C0521e {

    /* renamed from: a */
    public static final String f1433a = Environment.getExternalStorageDirectory().getAbsolutePath() + "/libs/tmp/";

    /* renamed from: a */
    public static String m1633a(Context context, String str) {
        if (str == null) {
            return null;
        }
        List<ApplicationInfo> installedApplications = context.getPackageManager().getInstalledApplications(0);
        int size = installedApplications.size();
        for (int i = 0; i < size; i++) {
            ApplicationInfo applicationInfo = installedApplications.get(i);
            if (str.equals(applicationInfo.packageName)) {
                return applicationInfo.sourceDir;
            }
        }
        return null;
    }

    /* renamed from: a */
    public static void m1634a(Context context, String str, String str2, String str3) {
        String m1633a;
        if (new File(str).exists() && (m1633a = m1633a(context, str3)) != null && new BsPatchUtil().m1617a(m1633a, str2, str) == 0) {
            m1635b(context, str2);
        }
    }

    /* renamed from: b */
    public static void m1635b(Context context, String str) {
        Intent intent = new Intent("android.intent.action.VIEW");
        intent.addFlags(268435456);
        intent.setDataAndType(Uri.fromFile(new File(str)), "application/vnd.android.package-archive");
        context.startActivity(intent);
    }
}
