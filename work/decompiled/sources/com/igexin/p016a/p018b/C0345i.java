package com.igexin.p016a.p018b;

import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import com.igexin.p016a.p017a.C0267i;

/* renamed from: com.igexin.a.b.i */
/* loaded from: classes.dex */
public class C0345i {

    /* renamed from: e */
    private static C0345i f867e;

    /* renamed from: a */
    public long f868a = 240000;

    /* renamed from: b */
    private EnumC0348l f869b = EnumC0348l.DETECT;

    /* renamed from: c */
    private long f870c = 0;

    /* renamed from: d */
    private ConnectivityManager f871d = C0340f.m977a().m995i();

    private C0345i() {
    }

    /* renamed from: a */
    public static C0345i m1028a() {
        if (f867e == null) {
            f867e = new C0345i();
        }
        return f867e;
    }

    /* renamed from: a */
    public long m1029a(long j, long j2) {
        return j > j2 ? j : j2;
    }

    /* renamed from: a */
    public void m1030a(long j) {
        this.f868a = j;
    }

    /* renamed from: a */
    public void m1031a(EnumC0347k enumC0347k) {
        switch (this.f869b) {
            case DETECT:
                switch (enumC0347k) {
                    case HEARTBEAT_OK:
                        m1030a(m1034b(this.f868a + 60000, 420000L));
                        m1032a(EnumC0348l.DETECT);
                        break;
                    case HEARTBEAT_TIMEOUT:
                    case NETWORK_ERROR:
                        this.f870c++;
                        if (this.f870c >= 2) {
                            m1030a(m1029a(this.f868a - 60000, 240000L));
                            m1032a(EnumC0348l.STABLE);
                            break;
                        }
                        break;
                    case NETWORK_SWITCH:
                        m1030a(240000L);
                        m1032a(EnumC0348l.DETECT);
                        break;
                }
            case STABLE:
                switch (enumC0347k) {
                    case HEARTBEAT_OK:
                        m1032a(EnumC0348l.STABLE);
                        break;
                    case HEARTBEAT_TIMEOUT:
                    case NETWORK_ERROR:
                        m1030a(m1029a(this.f868a - 60000, 240000L));
                        this.f870c++;
                        if (this.f870c >= 2) {
                            m1030a(240000L);
                            m1032a(EnumC0348l.PENDING);
                            break;
                        }
                        break;
                    case NETWORK_SWITCH:
                        m1030a(240000L);
                        m1032a(EnumC0348l.DETECT);
                        break;
                }
            case PENDING:
                switch (enumC0347k) {
                    case HEARTBEAT_OK:
                        m1030a(240000L);
                        m1032a(EnumC0348l.DETECT);
                        break;
                    case HEARTBEAT_TIMEOUT:
                    case NETWORK_ERROR:
                        m1032a(EnumC0348l.PENDING);
                        break;
                    case NETWORK_SWITCH:
                        m1030a(240000L);
                        m1032a(EnumC0348l.DETECT);
                        break;
                }
        }
    }

    /* renamed from: a */
    public void m1032a(EnumC0348l enumC0348l) {
        this.f869b = enumC0348l;
        this.f870c = 0L;
    }

    /* renamed from: b */
    public long m1033b() {
        long j = this.f868a;
        if (C0267i.f597h > 0) {
            j = C0267i.f597h * 1000;
        }
        NetworkInfo activeNetworkInfo = this.f871d.getActiveNetworkInfo();
        if (activeNetworkInfo == null || !activeNetworkInfo.isAvailable()) {
            return 3600000L;
        }
        if (C0343g.f854n && C0340f.m977a().m992f().m1324a()) {
            return j;
        }
        return 3600000L;
    }

    /* renamed from: b */
    public long m1034b(long j, long j2) {
        return j < j2 ? j : j2;
    }
}
