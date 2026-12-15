package com.alipay.sdk.util;

import android.app.Activity;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageInfo;
import android.text.TextUtils;
import com.alipay.android.app.IAlixPay;
import com.alipay.android.app.IRemoteServiceCallback;
import com.alipay.sdk.app.statistic.C0158a;
import com.alipay.sdk.app.statistic.C0160c;
import com.alipay.sdk.cons.C0178a;
import com.alipay.sdk.data.C0181a;
import com.alipay.sdk.util.C0215i;
import java.util.Iterator;
import java.util.List;

/* renamed from: com.alipay.sdk.util.e */
/* loaded from: classes.dex */
public class C0211e {

    /* renamed from: a */
    public static final String f479a = "failed";

    /* renamed from: b */
    private Activity f480b;

    /* renamed from: c */
    private IAlixPay f481c;

    /* renamed from: e */
    private boolean f483e;

    /* renamed from: f */
    private a f484f;

    /* renamed from: d */
    private final Object f482d = IAlixPay.class;

    /* renamed from: g */
    private ServiceConnection f485g = new ServiceConnectionC0212f(this);

    /* renamed from: h */
    private IRemoteServiceCallback f486h = new BinderC0213g(this);

    /* renamed from: com.alipay.sdk.util.e$a */
    public interface a {
        /* renamed from: a */
        void mo228a();
    }

    public C0211e(Activity activity, a aVar) {
        this.f480b = activity;
        this.f484f = aVar;
    }

    /* renamed from: a */
    public final String m482a(String str) {
        C0215i.a aVar;
        String m493a;
        try {
            Iterator<PackageInfo> it = this.f480b.getPackageManager().getInstalledPackages(64).iterator();
            while (true) {
                if (!it.hasNext()) {
                    aVar = null;
                    break;
                }
                PackageInfo next = it.next();
                if (next.packageName.equals(C0215i.f490b)) {
                    C0215i.a aVar2 = new C0215i.a();
                    aVar2.f492a = next.signatures[0].toByteArray();
                    aVar2.f493b = next.versionCode;
                    aVar = aVar2;
                    break;
                }
            }
        } catch (Throwable th) {
            th.printStackTrace();
        }
        if (aVar != null && (m493a = C0215i.m493a(aVar.f492a)) != null && !TextUtils.equals(m493a, C0178a.f327h)) {
            C0158a.m242a(C0160c.f236b, C0160c.f244j, m493a);
            return f479a;
        }
        if (aVar.f493b > 78) {
            try {
                Intent intent = new Intent();
                intent.setClassName(C0215i.f490b, "com.alipay.android.app.TransProcessPayActivity");
                this.f480b.startActivity(intent);
                Thread.sleep(150L);
            } catch (Throwable th2) {
                th2.printStackTrace();
            }
        }
        Intent intent2 = new Intent();
        intent2.setPackage(C0215i.f490b);
        intent2.setAction("com.eg.android.AlipayGphone.IAlixPay");
        return m480a(str, intent2);
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* renamed from: a */
    private String m480a(String str, Intent intent) {
        String str2;
        String m507f = C0215i.m507f(this.f480b);
        this.f480b.getApplicationContext().bindService(intent, this.f485g, 1);
        synchronized (this.f482d) {
            if (this.f481c == null) {
                try {
                    this.f482d.wait(C0181a.m310b().m314a());
                } catch (InterruptedException e) {
                }
            }
            try {
            } finally {
            }
        }
        try {
            if (this.f481c == null) {
                String m507f2 = C0215i.m507f(this.f480b);
                List<PackageInfo> installedPackages = this.f480b.getPackageManager().getInstalledPackages(0);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < installedPackages.size(); i++) {
                    PackageInfo packageInfo = installedPackages.get(i);
                    int i2 = packageInfo.applicationInfo.flags;
                    if (((i2 & 1) == 0 && (i2 & 128) == 0) != false) {
                        if (packageInfo.packageName.equals(C0215i.f490b)) {
                            sb.append(packageInfo.packageName).append(packageInfo.versionCode).append("-");
                        } else if (!packageInfo.packageName.contains("theme") && !packageInfo.packageName.startsWith("com.google.") && !packageInfo.packageName.startsWith("com.android.")) {
                            sb.append(packageInfo.packageName).append("-");
                        }
                    }
                }
                C0158a.m242a(C0160c.f236b, C0160c.f245k, m507f + "|" + m507f2 + "|" + sb.toString());
                str2 = f479a;
                try {
                    this.f480b.unbindService(this.f485g);
                } catch (Throwable th) {
                }
                this.f486h = null;
                this.f485g = null;
                this.f481c = null;
                if (this.f483e) {
                    this.f480b.setRequestedOrientation(0);
                    this.f483e = false;
                }
            } else {
                if (this.f484f != null) {
                    this.f484f.mo228a();
                }
                if (this.f480b.getRequestedOrientation() == 0) {
                    this.f480b.setRequestedOrientation(1);
                    this.f483e = true;
                }
                this.f481c.registerCallback(this.f486h);
                str2 = this.f481c.Pay(str);
                this.f481c.unregisterCallback(this.f486h);
                try {
                    this.f480b.unbindService(this.f485g);
                } catch (Throwable th2) {
                }
                this.f486h = null;
                this.f485g = null;
                this.f481c = null;
                if (this.f483e) {
                    this.f480b.setRequestedOrientation(0);
                    this.f483e = false;
                }
            }
        } catch (Throwable th3) {
            C0158a.m243a(C0160c.f236b, C0160c.f248n, th3);
            str2 = f479a;
            try {
                this.f480b.unbindService(this.f485g);
            } catch (Throwable th4) {
            }
            this.f486h = null;
            this.f485g = null;
            this.f481c = null;
            if (this.f483e) {
                this.f480b.setRequestedOrientation(0);
                this.f483e = false;
            }
        }
        return str2;
    }

    /* renamed from: a */
    public final void m483a() {
        this.f480b = null;
    }
}
