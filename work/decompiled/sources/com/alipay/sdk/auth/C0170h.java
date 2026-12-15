package com.alipay.sdk.auth;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import com.alipay.sdk.data.C0183c;
import com.alipay.sdk.sys.C0204b;
import com.alipay.sdk.widget.C0216a;

/* renamed from: com.alipay.sdk.auth.h */
/* loaded from: classes.dex */
public final class C0170h {

    /* renamed from: a */
    private static final String f286a = "com.eg.android.AlipayGphone";

    /* renamed from: b */
    private static final int f287b = 65;

    /* renamed from: c */
    private static C0216a f288c = null;

    /* renamed from: d */
    private static String f289d = null;

    /* renamed from: b */
    static /* synthetic */ C0216a m281b() {
        f288c = null;
        return null;
    }

    /* renamed from: a */
    private static boolean m280a(Context context) {
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo("com.eg.android.AlipayGphone", 128);
            if (packageInfo == null) {
                return false;
            }
            return packageInfo.versionCode >= 65;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    /* renamed from: a */
    public static void m278a(Activity activity, APAuthInfo aPAuthInfo) {
        C0204b m426a = C0204b.m426a();
        C0183c.m317a();
        m426a.m431a(activity);
        if (m280a(activity)) {
            m279a(activity, "alipayauth://platformapi/startapp?appId=20000122&approveType=005&scope=kuaijie&productId=" + aPAuthInfo.getProductId() + "&thirdpartyId=" + aPAuthInfo.getAppId() + "&redirectUri=" + aPAuthInfo.getRedirectUri());
            return;
        }
        if (activity != null) {
            try {
                if (!activity.isFinishing()) {
                    C0216a c0216a = new C0216a(activity, C0216a.f494a);
                    f288c = c0216a;
                    c0216a.m517a();
                }
            } catch (Exception e) {
                f288c = null;
            }
        }
        StringBuilder sb = new StringBuilder();
        sb.append("app_id=");
        sb.append(aPAuthInfo.getAppId());
        sb.append("&partner=");
        sb.append(aPAuthInfo.getPid());
        sb.append("&scope=kuaijie");
        sb.append("&login_goal=auth");
        sb.append("&redirect_url=");
        sb.append(aPAuthInfo.getRedirectUri());
        sb.append("&view=wap");
        sb.append("&prod_code=");
        sb.append(aPAuthInfo.getProductId());
        new Thread(new RunnableC0171i(activity, sb, aPAuthInfo)).start();
    }

    /* renamed from: b */
    private static void m282b(Activity activity, APAuthInfo aPAuthInfo) {
        m279a(activity, "alipayauth://platformapi/startapp?appId=20000122&approveType=005&scope=kuaijie&productId=" + aPAuthInfo.getProductId() + "&thirdpartyId=" + aPAuthInfo.getAppId() + "&redirectUri=" + aPAuthInfo.getRedirectUri());
    }

    /* renamed from: c */
    private static void m284c(Activity activity, APAuthInfo aPAuthInfo) {
        if (activity != null) {
            try {
                if (!activity.isFinishing()) {
                    C0216a c0216a = new C0216a(activity, C0216a.f494a);
                    f288c = c0216a;
                    c0216a.m517a();
                }
            } catch (Exception e) {
                f288c = null;
            }
        }
        StringBuilder sb = new StringBuilder();
        sb.append("app_id=");
        sb.append(aPAuthInfo.getAppId());
        sb.append("&partner=");
        sb.append(aPAuthInfo.getPid());
        sb.append("&scope=kuaijie");
        sb.append("&login_goal=auth");
        sb.append("&redirect_url=");
        sb.append(aPAuthInfo.getRedirectUri());
        sb.append("&view=wap");
        sb.append("&prod_code=");
        sb.append(aPAuthInfo.getProductId());
        new Thread(new RunnableC0171i(activity, sb, aPAuthInfo)).start();
    }

    /* renamed from: a */
    public static void m279a(Activity activity, String str) {
        try {
            Intent intent = new Intent("android.intent.action.VIEW");
            intent.setData(Uri.parse(str));
            activity.startActivity(intent);
        } catch (ActivityNotFoundException e) {
        }
    }
}
