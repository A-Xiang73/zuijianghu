package com.igexin.p016a.p018b.p022c;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.Signature;
import android.os.RemoteException;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p056b.p065b.C0493a;
import java.util.List;

/* renamed from: com.igexin.a.b.c.c */
/* loaded from: classes.dex */
public class C0308c {

    /* renamed from: a */
    private static C0308c f731a;

    /* renamed from: a */
    public static C0308c m902a() {
        if (f731a == null) {
            f731a = new C0308c();
        }
        return f731a;
    }

    /* renamed from: a */
    public int m903a(String str, EnumC0314i enumC0314i) {
        if (str == null) {
            return -1;
        }
        C0313h m913a = C0310e.m908a().m913a(str);
        if (System.currentTimeMillis() > Long.valueOf(m913a.m927c()).longValue()) {
            return -1;
        }
        List m930e = m913a.m930e();
        for (int i = 0; i < m930e.size(); i++) {
            if (m930e.get(i) == enumC0314i) {
                return 0;
            }
        }
        return -2;
    }

    /* renamed from: a */
    public String m904a(String str) {
        Signature[] signatureArr;
        List<PackageInfo> installedPackages = C0343g.f849i.getPackageManager().getInstalledPackages(64);
        for (int i = 0; i < installedPackages.size(); i++) {
            PackageInfo packageInfo = installedPackages.get(i);
            if (packageInfo.packageName.equals(str) && (signatureArr = packageInfo.signatures) != null && signatureArr.length > 0) {
                return signatureArr[0].toCharsString();
            }
        }
        return null;
    }

    /* renamed from: a */
    public void m905a(Intent intent) {
        if (intent == null || !intent.hasExtra("action")) {
            return;
        }
        String stringExtra = intent.getStringExtra("action");
        if (!stringExtra.equals("connected")) {
            if (stringExtra.equals("disconnected")) {
                C0306a m900a = C0307b.m899a().m900a(intent.getStringExtra("pkgname"));
                try {
                    if (m900a.m898b() != null) {
                        C0343g.f849i.unbindService(m900a.m894a());
                        return;
                    }
                    return;
                } catch (Exception e) {
                    return;
                }
            }
            return;
        }
        String stringExtra2 = intent.getStringExtra("pkgname");
        C0306a m900a2 = C0307b.m899a().m900a(stringExtra2);
        long currentTimeMillis = System.currentTimeMillis();
        C0313h m913a = C0310e.m908a().m913a(stringExtra2);
        String m925b = m913a.m925b();
        long m927c = m913a.m927c();
        if (currentTimeMillis > m927c) {
            m925b = C0493a.m1463a(stringExtra2 + "-" + currentTimeMillis);
            long j = currentTimeMillis + 604800;
            m913a.m926b(m925b);
            m913a.m922a(j);
            m927c = j;
        }
        C0310e.m908a().m916a(stringExtra2, m913a);
        try {
            if (m900a2.m898b() != null) {
                m900a2.m898b().onAuthenticated(C0343g.f847g, "com.igexin.sdk.PushService", m925b, m927c);
            }
        } catch (RemoteException e2) {
        }
        try {
            if (m900a2.m898b() != null) {
                C0343g.f849i.unbindService(m900a2.m894a());
            }
        } catch (Exception e3) {
        }
    }

    /* renamed from: b */
    public void m906b(Intent intent) {
        if (intent.getStringExtra("action").equals("com.igexin.sdk.action.refreshls")) {
            String stringExtra = intent.getStringExtra("callback_pkgname");
            String stringExtra2 = intent.getStringExtra("callback_classname");
            C0306a c0306a = new C0306a();
            c0306a.m897a(stringExtra);
            c0306a.m895a(new ServiceConnectionC0309d(this));
            C0307b.m899a().m901a(stringExtra, c0306a);
            try {
                Context createPackageContext = C0343g.f849i.createPackageContext(stringExtra, 3);
                C0343g.f849i.bindService(new Intent(createPackageContext, createPackageContext.getClassLoader().loadClass(stringExtra2)), c0306a.m894a(), 1);
            } catch (Exception e) {
            }
        }
    }
}
