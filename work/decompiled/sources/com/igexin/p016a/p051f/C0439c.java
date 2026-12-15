package com.igexin.p016a.p051f;

import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.RemoteException;
import com.igexin.p016a.p017a.C0267i;
import com.igexin.p016a.p018b.C0340f;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.C0354r;
import com.igexin.p016a.p018b.EnumC0305c;
import com.igexin.p016a.p018b.EnumC0315d;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p047e.p050c.AbstractC0426e;
import com.igexin.p016a.p047e.p050c.C0422a;
import com.igexin.p016a.p047e.p050c.C0423b;
import com.igexin.p016a.p047e.p050c.C0424c;
import com.igexin.p016a.p047e.p050c.C0425d;
import com.igexin.p016a.p047e.p050c.C0427f;
import com.igexin.p016a.p047e.p050c.C0430i;
import com.igexin.p016a.p047e.p050c.C0432k;
import com.igexin.p016a.p047e.p050c.C0433l;
import com.igexin.p016a.p047e.p050c.C0434m;
import com.igexin.p016a.p047e.p050c.C0435n;
import com.igexin.p016a.p047e.p050c.C0436o;
import com.igexin.p016a.p052g.p054b.AbstractC0458h;
import com.igexin.p056b.p057a.p059b.C0475g;
import com.igexin.p056b.p065b.C0493a;
import com.igexin.sdk.PushService;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/* renamed from: com.igexin.a.f.c */
/* loaded from: classes.dex */
public class C0439c {

    /* renamed from: a */
    private Context f1125a;

    /* renamed from: b */
    private EnumC0315d f1126b;

    /* renamed from: c */
    private AbstractC0458h f1127c;

    /* renamed from: d */
    private AbstractC0458h f1128d;

    /* renamed from: e */
    private C0438b f1129e;

    /* renamed from: f */
    private List f1130f;

    /* renamed from: g */
    private Map f1131g;

    /* renamed from: h */
    private Map f1132h;

    /* renamed from: i */
    private boolean f1133i;

    /* renamed from: a */
    private AbstractC0426e m1282a(byte[] bArr) {
        C0423b m1288b = m1288b(bArr);
        AbstractC0426e abstractC0426e = null;
        switch (m1288b.f1059b) {
            case 4:
                abstractC0426e = new C0430i();
                break;
            case 5:
                abstractC0426e = new C0432k();
                break;
            case 6:
                abstractC0426e = new C0427f();
                break;
            case 9:
                abstractC0426e = new C0436o();
                break;
            case 25:
                abstractC0426e = new C0425d();
                break;
            case MessageCommands.UPGRADE_RSP_MESSAGE /* 26 */:
                abstractC0426e = new C0435n();
                break;
            case MessageCommands.ROLE_SKILL_MESSAGE /* 27 */:
                abstractC0426e = new C0424c();
                break;
            case 28:
                abstractC0426e = new C0422a();
                break;
            case 36:
                abstractC0426e = new C0433l();
                break;
            case 37:
                abstractC0426e = new C0434m();
                break;
        }
        if (abstractC0426e != null) {
            abstractC0426e.mo1250a(m1288b.f1061d);
        }
        return abstractC0426e;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: a */
    public String m1283a(ServiceConnection serviceConnection) {
        for (Map.Entry entry : this.f1131g.entrySet()) {
            String obj = entry.getKey().toString();
            if (((C0438b) entry.getValue()).m1280d() == serviceConnection) {
                return obj;
            }
        }
        return null;
    }

    /* renamed from: b */
    private C0423b m1288b(byte[] bArr) {
        C0423b c0423b = new C0423b();
        c0423b.f1058a = C0475g.m1399b(bArr, 0);
        c0423b.f1059b = bArr[2];
        c0423b.f1061d = new byte[c0423b.f1058a];
        C0475g.m1391a(bArr, 3, c0423b.f1061d, 0, c0423b.f1058a);
        return c0423b;
    }

    /* renamed from: b */
    private void m1289b(String str) {
        C0438b c0438b = (C0438b) this.f1131g.get(str);
        c0438b.m1273a(new ServiceConnectionC0443g(this));
        try {
            Context createPackageContext = this.f1125a.createPackageContext(c0438b.m1272a(), 3);
            this.f1125a.bindService(new Intent(createPackageContext, createPackageContext.getClassLoader().loadClass(c0438b.m1276b())), c0438b.m1280d(), 0);
        } catch (Exception e) {
        }
        this.f1131g.put(str, c0438b);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: c */
    public List m1291c(String str) {
        ArrayList arrayList = new ArrayList();
        for (Map.Entry entry : this.f1132h.entrySet()) {
            String obj = entry.getKey().toString();
            if (((C0438b) entry.getValue()).m1281e().equals(str)) {
                arrayList.add(obj);
            }
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: c */
    public void m1292c() {
        this.f1126b = EnumC0315d.init;
        C0437a c0437a = new C0437a();
        c0437a.m1271a(EnumC0305c.start);
        m1303a(c0437a);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: d */
    public void m1293d() {
        this.f1130f.clear();
        this.f1126b = EnumC0315d.active;
        if (this.f1133i) {
            Iterator it = this.f1131g.entrySet().iterator();
            while (it.hasNext()) {
                m1289b((String) ((Map.Entry) it.next()).getKey());
            }
            this.f1133i = false;
        }
        C0340f.m977a().m992f().m1323a(true);
    }

    /* renamed from: a */
    public int m1297a(String str) {
        if (this.f1126b != EnumC0315d.prepare || str.equals("")) {
            return -1;
        }
        this.f1128d.m1436u();
        this.f1131g.clear();
        this.f1132h.clear();
        this.f1133i = false;
        this.f1130f.clear();
        this.f1129e.m1279c(str);
        this.f1126b = EnumC0315d.passive;
        C0340f.m977a().m992f().m1323a(false);
        return 0;
    }

    /* renamed from: a */
    public int m1298a(String str, AbstractC0426e abstractC0426e) {
        C0423b c0423b = new C0423b();
        c0423b.f1061d = abstractC0426e.mo1254d();
        if (c0423b.f1061d != null) {
            c0423b.f1058a = c0423b.f1061d.length;
            c0423b.f1059b = (byte) abstractC0426e.f1077i;
            byte[] m1256a = c0423b.m1256a();
            if (this.f1129e != null) {
                try {
                    return this.f1129e.m1278c().sendByASNL(this.f1129e.m1281e(), str, m1256a);
                } catch (Exception e) {
                    m1292c();
                }
            }
        }
        return -1;
    }

    /* renamed from: a */
    public int m1299a(String str, String str2) {
        if (this.f1126b == EnumC0315d.prepare || this.f1126b == EnumC0315d.passive) {
            return -1;
        }
        C0438b c0438b = new C0438b();
        c0438b.m1275a(str);
        c0438b.m1277b(str2);
        c0438b.m1279c(str);
        this.f1131g.put(str, c0438b);
        if (this.f1126b == EnumC0315d.active) {
            m1289b(str);
        } else {
            this.f1133i = true;
        }
        return 0;
    }

    /* renamed from: a */
    public int m1300a(String str, String str2, byte[] bArr) {
        AbstractC0426e m1282a = m1282a(bArr);
        C0438b c0438b = (C0438b) this.f1131g.get(str);
        if (c0438b == null || !C0343g.f854n) {
            return -1;
        }
        this.f1132h.put(str2, c0438b);
        return C0340f.m977a().m992f().m1320a(str2, m1282a);
    }

    /* renamed from: a */
    public void m1301a(Context context) {
        this.f1125a = context;
        this.f1126b = EnumC0315d.init;
        this.f1130f = new ArrayList();
        this.f1131g = new HashMap();
        this.f1132h = new HashMap();
    }

    /* renamed from: a */
    public void m1302a(Intent intent) {
        if (intent.getAction().equals("com.igexin.sdk.action.snlrefresh") && C0267i.f608s) {
            String stringExtra = intent.getStringExtra("groupid");
            String stringExtra2 = intent.getStringExtra("responseSNLAction");
            boolean z = C0343g.f852l;
            boolean m767a = C0282f.m743a().m767a(System.currentTimeMillis());
            long m1043a = C0354r.m1043a() + C0354r.m1044b();
            if (C0343g.f846f.equals(stringExtra) && z && !m767a) {
                Intent intent2 = new Intent();
                intent2.setAction(stringExtra2);
                intent2.putExtra("groupid", C0343g.f846f);
                intent2.putExtra("pkgname", C0343g.f849i.getPackageName());
                intent2.putExtra("classname", PushService.class.getName());
                intent2.putExtra("startup_time", C0343g.f826Q);
                intent2.putExtra("network_traffic", m1043a);
                C0343g.f849i.sendBroadcast(intent2);
                return;
            }
            return;
        }
        if (intent.getAction().equals(C0343g.f827R) && C0267i.f608s) {
            C0445i c0445i = new C0445i();
            c0445i.m1310a(intent.getStringExtra("groupid"));
            c0445i.m1313b(intent.getStringExtra("pkgname"));
            c0445i.m1315c(intent.getStringExtra("classname"));
            c0445i.m1309a(intent.getLongExtra("startup_time", 0L));
            c0445i.m1312b(intent.getLongExtra("network_traffic", 0L));
            this.f1130f.add(c0445i);
            return;
        }
        if (intent.getAction().equals("com.igexin.sdk.action.snlretire") && C0267i.f608s) {
            if (C0343g.f846f.equals(intent.getStringExtra("groupid"))) {
                C0437a c0437a = new C0437a();
                c0437a.m1271a(EnumC0305c.retire);
                C0340f.m977a().m993g().m1303a(c0437a);
            }
        }
    }

    /* renamed from: a */
    public void m1303a(C0437a c0437a) {
        switch (C0444h.f1139b[this.f1126b.ordinal()]) {
            case 1:
                switch (C0444h.f1138a[c0437a.f1119a.ordinal()]) {
                    case 1:
                        this.f1130f.clear();
                        this.f1131g.clear();
                        this.f1132h.clear();
                        if (this.f1127c != null) {
                            this.f1127c.m1436u();
                        }
                        if (this.f1128d != null) {
                            this.f1128d.m1436u();
                        }
                        this.f1133i = false;
                        boolean z = C0343g.f852l;
                        boolean m767a = C0282f.m743a().m767a(System.currentTimeMillis());
                        boolean m795n = C0282f.m743a().m795n();
                        if (z && !m767a && m795n) {
                            if (!C0267i.f608s) {
                                m1293d();
                                break;
                            } else {
                                Intent intent = new Intent();
                                intent.setAction("com.igexin.sdk.action.snlrefresh");
                                intent.putExtra("groupid", C0343g.f846f);
                                intent.putExtra("responseSNLAction", C0343g.f827R);
                                this.f1125a.sendBroadcast(intent);
                                this.f1127c = new C0440d(this, 1000L);
                                if (!C0340f.m977a().m984a(this.f1127c)) {
                                }
                            }
                        }
                        break;
                    case 2:
                        int size = this.f1130f.size();
                        if (size != 0) {
                            int i = 1;
                            C0445i c0445i = (C0445i) this.f1130f.get(0);
                            while (i < size) {
                                C0445i c0445i2 = (C0445i) this.f1130f.get(i);
                                if (c0445i2.m1314c() >= c0445i.m1314c()) {
                                    c0445i2 = c0445i;
                                }
                                i++;
                                c0445i = c0445i2;
                            }
                            if (!this.f1125a.getPackageName().equals(c0445i.m1308a())) {
                                this.f1126b = EnumC0315d.prepare;
                                this.f1129e = new C0438b();
                                this.f1129e.m1275a(c0445i.m1308a());
                                this.f1129e.m1277b(c0445i.m1311b());
                                C0437a c0437a2 = new C0437a();
                                c0437a2.m1271a(EnumC0305c.determine);
                                m1303a(c0437a2);
                                break;
                            } else {
                                m1293d();
                                break;
                            }
                        } else {
                            m1293d();
                            break;
                        }
                    case 3:
                    case 4:
                        if (this.f1127c != null) {
                            this.f1127c.m1436u();
                        }
                        m1292c();
                        break;
                }
            case 2:
                switch (C0444h.f1138a[c0437a.f1119a.ordinal()]) {
                    case 3:
                    case 4:
                        if (this.f1128d != null) {
                            this.f1128d.m1436u();
                        }
                        if (this.f1129e.m1278c() != null) {
                            try {
                                this.f1125a.unbindService(this.f1129e.m1280d());
                            } catch (Exception e) {
                            }
                        }
                        m1292c();
                        break;
                    case 5:
                        this.f1128d = new C0441e(this, 5000L);
                        if (!C0340f.m977a().m984a(this.f1128d)) {
                        }
                        this.f1129e.m1273a(new ServiceConnectionC0442f(this));
                        try {
                            Context createPackageContext = this.f1125a.createPackageContext(this.f1129e.m1272a(), 3);
                            this.f1125a.bindService(new Intent(createPackageContext, createPackageContext.getClassLoader().loadClass(this.f1129e.m1276b())), this.f1129e.m1280d(), 0);
                            break;
                        } catch (Exception e2) {
                            return;
                        }
                    case 6:
                        try {
                            this.f1129e.m1278c().onPSNLConnected(this.f1125a.getPackageName(), PushService.class.getName(), "", 0L);
                            break;
                        } catch (Exception e3) {
                            return;
                        }
                }
            case 3:
                switch (C0444h.f1138a[c0437a.f1119a.ordinal()]) {
                    case 3:
                        C0340f.m977a().m992f().m1323a(false);
                        C0340f.m977a().m992f().m1326b(true);
                        if (!C0267i.f608s) {
                            C0437a c0437a3 = new C0437a();
                            c0437a3.m1271a(EnumC0305c.retire);
                            C0340f.m977a().m993g().m1303a(c0437a3);
                            break;
                        } else {
                            Intent intent2 = new Intent();
                            intent2.setAction("com.igexin.sdk.action.snlretire");
                            intent2.putExtra("groupid", C0343g.f846f);
                            this.f1125a.sendBroadcast(intent2);
                            break;
                        }
                    case 4:
                        C0343g.f826Q = System.currentTimeMillis();
                        Iterator it = this.f1131g.entrySet().iterator();
                        while (it.hasNext()) {
                            try {
                                this.f1125a.unbindService(((C0438b) ((Map.Entry) it.next()).getValue()).m1280d());
                            } catch (Exception e4) {
                            }
                        }
                        C0340f.m977a().m992f().m1323a(false);
                        m1292c();
                        break;
                    case 7:
                        Intent intent3 = new Intent();
                        intent3.setAction("com.igexin.sdk.action.snlretire");
                        intent3.putExtra("groupid", C0343g.f846f);
                        this.f1125a.sendBroadcast(intent3);
                        break;
                }
            case 4:
                switch (C0444h.f1138a[c0437a.f1119a.ordinal()]) {
                    case 3:
                        if (C0343g.f854n) {
                            C0433l c0433l = new C0433l();
                            c0433l.f1103a = C0343g.f859s;
                            C0340f.m977a().m992f().m1320a("S-" + String.valueOf(C0343g.f859s), c0433l);
                            break;
                        }
                        break;
                }
                C0343g.f826Q = System.currentTimeMillis();
                C0340f.m977a().m992f().m1326b(true);
                try {
                    this.f1125a.unbindService(this.f1129e.m1280d());
                } catch (Exception e5) {
                }
                m1292c();
                break;
        }
    }

    /* renamed from: a */
    public boolean m1304a() {
        if (this.f1126b != EnumC0315d.active) {
            return false;
        }
        Iterator it = this.f1131g.entrySet().iterator();
        while (it.hasNext()) {
            try {
                ((C0438b) ((Map.Entry) it.next()).getValue()).m1278c().onASNLNetworkConnected();
            } catch (Exception e) {
            }
        }
        return true;
    }

    /* renamed from: b */
    public int m1305b(String str, AbstractC0426e abstractC0426e) {
        C0423b c0423b = new C0423b();
        c0423b.f1061d = abstractC0426e.mo1254d();
        c0423b.f1058a = c0423b.f1061d.length;
        c0423b.f1059b = (byte) abstractC0426e.f1077i;
        byte[] m1256a = c0423b.m1256a();
        C0438b c0438b = (C0438b) this.f1132h.get(str);
        if (c0438b != null) {
            try {
                if (str.startsWith("S-")) {
                    this.f1132h.put("C-" + C0493a.m1463a(str.substring(2, str.length())), c0438b);
                }
                return c0438b.m1278c().receiveToPSNL(c0438b.m1281e(), str, m1256a);
            } catch (RemoteException e) {
                this.f1131g.remove(c0438b.m1281e());
                this.f1132h.remove(str);
            }
        }
        return -1;
    }

    /* renamed from: b */
    public int m1306b(String str, String str2, byte[] bArr) {
        C0340f.m977a().m992f().m1322a(m1282a(bArr));
        return 0;
    }

    /* renamed from: b */
    public boolean m1307b() {
        if (this.f1126b != EnumC0315d.active) {
            return false;
        }
        Iterator it = this.f1131g.entrySet().iterator();
        while (it.hasNext()) {
            try {
                ((C0438b) ((Map.Entry) it.next()).getValue()).m1278c().onASNLNetworkDisconnected();
            } catch (Exception e) {
            }
        }
        return true;
    }
}
