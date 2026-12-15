package com.igexin.p016a.p018b;

import com.igexin.p016a.p017a.C0267i;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p022c.C0308c;
import com.igexin.p016a.p018b.p022c.C0310e;
import com.igexin.p016a.p018b.p022c.EnumC0314i;
import com.igexin.sdk.aidl.AbstractBinderC0537c;

/* renamed from: com.igexin.a.b.p */
/* loaded from: classes.dex */
final class BinderC0352p extends AbstractBinderC0537c {
    BinderC0352p() {
    }

    @Override // com.igexin.sdk.aidl.IGexinMsgService
    public byte[] extFunction(byte[] bArr) {
        return null;
    }

    @Override // com.igexin.sdk.aidl.IGexinMsgService
    public int isStarted(String str) {
        int m903a = C0308c.m902a().m903a(C0310e.m908a().m919b(str), EnumC0314i.IS_STARTED);
        if (m903a != 0 || C0343g.f852l) {
            return m903a;
        }
        return 1;
    }

    @Override // com.igexin.sdk.aidl.IGexinMsgService
    public int onASNLConnected(String str, String str2, String str3, long j) {
        if (C0340f.m977a() != null) {
            return C0340f.m977a().m993g().m1297a(str3);
        }
        return -1;
    }

    @Override // com.igexin.sdk.aidl.IGexinMsgService
    public int onASNLNetworkConnected() {
        if (C0340f.m977a().m992f().m1324a()) {
            return -1;
        }
        C0340f.m977a().m992f().m1325b();
        return 0;
    }

    @Override // com.igexin.sdk.aidl.IGexinMsgService
    public int onASNLNetworkDisconnected() {
        if (C0340f.m977a().m992f().m1324a()) {
            return -1;
        }
        C0340f.m977a().m992f().m1326b(false);
        return 0;
    }

    @Override // com.igexin.sdk.aidl.IGexinMsgService
    public int onPSNLConnected(String str, String str2, String str3, long j) {
        if (C0340f.m977a() == null || str.equals("") || str2.equals("")) {
            return -1;
        }
        return C0340f.m977a().m993g().m1299a(str, str2);
    }

    @Override // com.igexin.sdk.aidl.IGexinMsgService
    public int receiveToPSNL(String str, String str2, byte[] bArr) {
        if (str2 == null || bArr == null) {
            return -1;
        }
        if (C0340f.m977a().m992f().m1324a()) {
            return -1;
        }
        return C0340f.m977a().m993g().m1306b(str, str2, bArr);
    }

    @Override // com.igexin.sdk.aidl.IGexinMsgService
    public int sendByASNL(String str, String str2, byte[] bArr) {
        if (str2 == null || bArr == null) {
            return -1;
        }
        if (C0340f.m977a().m992f().m1324a()) {
            return C0340f.m977a().m993g().m1300a(str, str2, bArr);
        }
        return -1;
    }

    @Override // com.igexin.sdk.aidl.IGexinMsgService
    public int setSilentTime(int i, int i2, String str) {
        String m919b = C0310e.m908a().m919b(str);
        int m903a = C0308c.m902a().m903a(m919b, EnumC0314i.SET_SILENTTIME);
        if (m903a == 0 && C0267i.f604o) {
            C0282f.m743a().m753a(i, i2, m919b);
        }
        return m903a;
    }

    @Override // com.igexin.sdk.aidl.IGexinMsgService
    public int startService(String str) {
        String m919b = C0310e.m908a().m919b(str);
        int m903a = C0308c.m902a().m903a(m919b, EnumC0314i.START_SERVICE);
        if (m903a == 0) {
            C0340f.m977a().m989c();
            C0343g.f813D = m919b;
        }
        return m903a;
    }

    @Override // com.igexin.sdk.aidl.IGexinMsgService
    public int stopService(String str) {
        String m919b = C0310e.m908a().m919b(str);
        int m903a = C0308c.m902a().m903a(m919b, EnumC0314i.STOP_SERVICE);
        if (m903a == 0) {
            C0340f.m977a().m987a(m919b);
        }
        return m903a;
    }
}
