package com.igexin.p016a.p018b;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageInfo;
import android.content.pm.ServiceInfo;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Handler;
import android.os.Message;
import android.os.Process;
import com.igexin.p016a.p017a.C0259a;
import com.igexin.p016a.p017a.C0265g;
import com.igexin.p016a.p017a.C0269k;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p022c.C0310e;
import com.igexin.p016a.p018b.p023d.C0317b;
import com.igexin.p016a.p018b.p023d.C0318c;
import com.igexin.p016a.p018b.p023d.C0321f;
import com.igexin.p016a.p026c.C0355a;
import com.igexin.p016a.p026c.C0356b;
import com.igexin.p016a.p027d.C0359a;
import com.igexin.p016a.p047e.C0415a;
import com.igexin.p016a.p047e.p048a.C0418c;
import com.igexin.p016a.p051f.C0437a;
import com.igexin.p016a.p051f.C0439c;
import com.igexin.p016a.p051f.C0446j;
import com.igexin.p016a.p052g.p054b.AbstractC0458h;
import com.igexin.p016a.p052g.p054b.C0451a;
import com.igexin.p016a.p052g.p054b.C0452b;
import com.igexin.p016a.p052g.p054b.C0454d;
import com.igexin.p016a.p052g.p054b.C0455e;
import com.igexin.p016a.p052g.p054b.C0456f;
import com.igexin.p016a.p052g.p054b.C0457g;
import com.igexin.p056b.p057a.p059b.AbstractC0471c;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import com.igexin.p056b.p057a.p063d.C0488e;
import com.igexin.p056b.p057a.p063d.p064a.InterfaceC0479b;
import com.igexin.p056b.p057a.p063d.p064a.InterfaceC0480c;
import com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f;
import com.igexin.p056b.p065b.C0493a;
import com.igexin.sdk.PushService;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

/* renamed from: com.igexin.a.b.f */
/* loaded from: classes.dex */
public class C0340f implements InterfaceC0480c {

    /* renamed from: l */
    private static C0340f f793l;

    /* renamed from: a */
    private Context f794a;

    /* renamed from: c */
    private Handler f796c;

    /* renamed from: e */
    private C0282f f798e;

    /* renamed from: f */
    private ConnectivityManager f799f;

    /* renamed from: g */
    private C0472d f800g;

    /* renamed from: h */
    private AbstractC0471c f801h;

    /* renamed from: i */
    private C0446j f802i;

    /* renamed from: j */
    private C0439c f803j;

    /* renamed from: k */
    private C0356b f804k;

    /* renamed from: d */
    private ConcurrentLinkedQueue f797d = new ConcurrentLinkedQueue();

    /* renamed from: b */
    private C0344h f795b = new C0344h();

    private C0340f() {
    }

    /* renamed from: a */
    public static C0340f m977a() {
        if (f793l == null) {
            f793l = new C0340f();
        }
        return f793l;
    }

    /* renamed from: o */
    private void m978o() {
        ServiceInfo[] serviceInfoArr;
        String packageName = this.f794a.getPackageName();
        List<PackageInfo> installedPackages = this.f794a.getPackageManager().getInstalledPackages(4);
        if (installedPackages != null) {
            for (PackageInfo packageInfo : installedPackages) {
                if ((packageInfo.applicationInfo.flags & 1) == 0 && (serviceInfoArr = packageInfo.services) != null) {
                    for (ServiceInfo serviceInfo : serviceInfoArr) {
                        if (C0270a.f634r.equals(serviceInfo.name) || C0270a.f633q.equals(serviceInfo.name) || C0270a.f635s.equals(serviceInfo.name)) {
                            String str = packageInfo.packageName;
                            if (!packageName.equals(str)) {
                                C0321f.m940a().m954c().put(str, serviceInfo.name);
                            }
                        }
                    }
                }
            }
        }
    }

    /* renamed from: p */
    private boolean m979p() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
        intentFilter.addAction("com.igexin.sdk.action.snlrefresh");
        intentFilter.addAction("com.igexin.sdk.action.snlretire");
        intentFilter.addAction(C0343g.f827R);
        intentFilter.addAction("com.igexin.sdk.action.execute");
        intentFilter.addAction("com.igexin.sdk.action.doaction");
        intentFilter.addAction("android.intent.action.TIME_SET");
        intentFilter.addAction("android.intent.action.SCREEN_ON");
        intentFilter.addAction("android.intent.action.SCREEN_OFF");
        this.f794a.registerReceiver(C0350n.m1038a(), intentFilter);
        IntentFilter intentFilter2 = new IntentFilter();
        intentFilter2.addDataScheme("package");
        intentFilter2.addAction("android.intent.action.PACKAGE_ADDED");
        intentFilter2.addAction("android.intent.action.PACKAGE_REMOVED");
        this.f794a.registerReceiver(C0349m.m1037a(), intentFilter2);
        return true;
    }

    /* renamed from: a */
    public void m980a(HandlerC0333e handlerC0333e) {
        this.f796c = handlerC0333e;
    }

    /* renamed from: a */
    public boolean m981a(Context context) {
        this.f794a = context;
        this.f795b.start();
        return true;
    }

    /* renamed from: a */
    public boolean m982a(Intent intent) {
        if (C0343g.f849i == null) {
            return false;
        }
        C0343g.f849i.sendBroadcast(intent);
        return true;
    }

    /* renamed from: a */
    public boolean m983a(Message message) {
        if (C0343g.f850j.get()) {
            this.f796c.sendMessage(message);
        } else {
            this.f797d.add(message);
        }
        return true;
    }

    /* renamed from: a */
    public boolean m984a(AbstractC0458h abstractC0458h) {
        if (abstractC0458h != null) {
            return C0472d.m1371c().m1445a((AbstractC0487d) abstractC0458h, false, true);
        }
        return false;
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0480c
    /* renamed from: a */
    public boolean mo985a(InterfaceC0483f interfaceC0483f, C0488e c0488e) {
        if (this.f798e != null) {
            return this.f798e.mo733a(interfaceC0483f);
        }
        return false;
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0480c
    /* renamed from: a */
    public boolean mo986a(AbstractC0487d abstractC0487d, C0488e c0488e) {
        if (this.f798e != null) {
            return this.f798e.mo732a(abstractC0487d);
        }
        return false;
    }

    /* renamed from: a */
    public boolean m987a(String str) {
        if (C0343g.f849i == null || this.f803j == null) {
            return true;
        }
        new C0353q(C0343g.f849i).m1041b();
        C0343g.f852l = false;
        C0343g.f855o = false;
        C0437a c0437a = new C0437a();
        c0437a.m1271a(EnumC0305c.stop);
        this.f803j.m1303a(c0437a);
        if (!C0269k.f616d.equals("1")) {
            return true;
        }
        m990d();
        return true;
    }

    /* renamed from: b */
    public void m988b() {
        this.f799f = (ConnectivityManager) this.f794a.getSystemService("connectivity");
        C0343g.m1025a(this.f794a);
        this.f804k = new C0356b(this.f794a);
        C0265g.m728a().m729b();
        m979p();
        this.f800g = C0472d.m1371c();
        this.f800g.m1378a((InterfaceC0479b) new C0415a(this.f794a, m995i()));
        this.f800g.m1442a((InterfaceC0480c) this);
        this.f800g.m1441a(this.f794a);
        C0355a c0355a = new C0355a();
        c0355a.m1045a(C0321f.m940a());
        c0355a.m1045a(C0318c.m934a());
        c0355a.m1045a(C0317b.m932a());
        c0355a.m1045a(C0310e.m908a());
        c0355a.m1045a(C0259a.m716a());
        this.f800g.m1445a((AbstractC0487d) c0355a, true, false);
        C0472d.m1371c().m1379a(C0493a.m1464a(C0343g.f811B.getBytes()));
        this.f800g.m1445a((AbstractC0487d) C0454d.m1338g(), false, true);
        this.f800g.m1445a((AbstractC0487d) C0456f.m1343g(), true, true);
        this.f800g.m1445a((AbstractC0487d) C0455e.m1341g(), false, true);
        this.f800g.m1445a((AbstractC0487d) C0457g.m1345g(), false, true);
        this.f800g.m1445a((AbstractC0487d) C0451a.m1334g(), false, true);
        this.f800g.m1445a((AbstractC0487d) C0452b.m1336g(), false, true);
        this.f798e = C0282f.m743a();
        C0359a.m1055a().m1056a(this.f794a);
        this.f802i = new C0446j();
        this.f802i.m1321a(this.f794a, this.f800g, this.f798e);
        this.f803j = new C0439c();
        this.f803j.m1301a(this.f794a);
        C0437a c0437a = new C0437a();
        c0437a.m1271a(EnumC0305c.start);
        this.f803j.m1303a(c0437a);
        C0457g.m1345g().m1346h();
        C0343g.f850j.set(true);
        Iterator it = this.f797d.iterator();
        while (it.hasNext()) {
            Message message = (Message) it.next();
            if (this.f796c != null) {
                this.f796c.sendMessage(message);
            }
        }
        C0282f.m743a().m802u();
        this.f798e.m752a(Process.myPid());
        m978o();
    }

    /* renamed from: c */
    public boolean m989c() {
        if (C0343g.f849i != null && this.f803j != null) {
            new C0353q(C0343g.f849i).m1040a();
            C0343g.f852l = true;
            C0437a c0437a = new C0437a();
            c0437a.m1271a(EnumC0305c.start);
            this.f803j.m1303a(c0437a);
        }
        return true;
    }

    /* renamed from: d */
    public void m990d() {
        this.f794a.stopService(new Intent(this.f794a, (Class<?>) PushService.class));
    }

    /* renamed from: e */
    public AbstractC0471c m991e() {
        if (this.f801h == null) {
            this.f801h = C0418c.m1244a();
        }
        return this.f801h;
    }

    /* renamed from: f */
    public C0446j m992f() {
        return this.f802i;
    }

    /* renamed from: g */
    public C0439c m993g() {
        return this.f803j;
    }

    /* renamed from: h */
    public C0282f m994h() {
        return this.f798e;
    }

    /* renamed from: i */
    public ConnectivityManager m995i() {
        return this.f799f;
    }

    /* renamed from: j */
    public C0356b m996j() {
        return this.f804k;
    }

    /* renamed from: k */
    public void m997k() {
        try {
            this.f794a.unregisterReceiver(C0349m.m1037a());
            this.f794a.unregisterReceiver(C0350n.m1038a());
            this.f794a.unregisterReceiver(C0472d.m1371c());
        } catch (Exception e) {
        }
        C0359a.m1055a().m1057b();
    }

    /* renamed from: l */
    public String m998l() {
        if (this.f799f == null) {
            return null;
        }
        NetworkInfo activeNetworkInfo = this.f799f.getActiveNetworkInfo();
        if (activeNetworkInfo != null) {
            if (activeNetworkInfo.getType() == 1) {
                return "wifi";
            }
            if (activeNetworkInfo.getType() == 0) {
                return "mobile";
            }
        }
        return null;
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0480c
    /* renamed from: m */
    public boolean mo999m() {
        return true;
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0480c
    /* renamed from: n */
    public long mo1000n() {
        return 94808L;
    }
}
