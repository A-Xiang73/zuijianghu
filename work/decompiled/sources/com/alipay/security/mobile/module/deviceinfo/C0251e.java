package com.alipay.security.mobile.module.deviceinfo;

import android.content.Context;
import android.location.LocationManager;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* renamed from: com.alipay.security.mobile.module.deviceinfo.e */
/* loaded from: classes.dex */
public final class C0251e {

    /* renamed from: a */
    volatile int f566a = 0;

    /* renamed from: b */
    private Context f567b;

    /* renamed from: c */
    private String f568c;

    /* renamed from: d */
    private String f569d;

    /* renamed from: e */
    private String f570e;

    /* renamed from: f */
    private String f571f;

    /* renamed from: g */
    private String f572g;

    /* renamed from: h */
    private String f573h;

    /* renamed from: i */
    private String f574i;

    /* renamed from: j */
    private String f575j;

    /* renamed from: k */
    private String f576k;

    /* renamed from: l */
    private String f577l;

    private C0251e() {
    }

    /* JADX WARN: Can't wrap try/catch for region: R(18:8|9|(23:11|13|14|(1:71)(1:18)|19|20|21|22|23|24|26|27|(1:29)|31|32|(2:34|(7:36|37|(1:47)|49|50|(1:52)|54))|58|37|(5:39|41|43|45|47)|49|50|(0)|54)|74|24|26|27|(0)|31|32|(0)|58|37|(0)|49|50|(0)|54) */
    /* JADX WARN: Code restructure failed: missing block: B:56:0x01e9, code lost:
    
        r0 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:57:0x01ea, code lost:
    
        r0.fillInStackTrace();
     */
    /* JADX WARN: Code restructure failed: missing block: B:59:0x01e3, code lost:
    
        r0 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:60:0x01e4, code lost:
    
        r0.fillInStackTrace();
     */
    /* JADX WARN: Removed duplicated region for block: B:29:0x01d4 A[Catch: Throwable -> 0x01e0, TRY_ENTER, TRY_LEAVE, TryCatch #6 {Throwable -> 0x01e0, blocks: (B:27:0x0065, B:29:0x01d4), top: B:26:0x0065 }] */
    /* JADX WARN: Removed duplicated region for block: B:34:0x007f A[Catch: Exception -> 0x01e3, TryCatch #9 {Exception -> 0x01e3, blocks: (B:32:0x006f, B:34:0x007f, B:36:0x009c, B:37:0x00c3, B:39:0x00cd, B:41:0x00d3, B:43:0x00db, B:45:0x00e3, B:47:0x00eb), top: B:31:0x006f }] */
    /* JADX WARN: Removed duplicated region for block: B:39:0x00cd A[Catch: Exception -> 0x01e3, TryCatch #9 {Exception -> 0x01e3, blocks: (B:32:0x006f, B:34:0x007f, B:36:0x009c, B:37:0x00c3, B:39:0x00cd, B:41:0x00d3, B:43:0x00db, B:45:0x00e3, B:47:0x00eb), top: B:31:0x006f }] */
    /* JADX WARN: Removed duplicated region for block: B:52:0x014d A[Catch: Exception -> 0x01e9, TRY_LEAVE, TryCatch #5 {Exception -> 0x01e9, blocks: (B:50:0x011f, B:52:0x014d), top: B:49:0x011f }] */
    /* renamed from: a */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static com.alipay.security.mobile.module.deviceinfo.C0251e m676a(android.content.Context r12) {
        /*
            Method dump skipped, instructions count: 551
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.alipay.security.mobile.module.deviceinfo.C0251e.m676a(android.content.Context):com.alipay.security.mobile.module.deviceinfo.e");
    }

    /* renamed from: a */
    private void m677a(int i) {
        this.f566a = i;
    }

    /* renamed from: a */
    private void m678a(String str) {
        this.f568c = str;
    }

    /* renamed from: a */
    private boolean m679a() {
        return this.f566a != 0;
    }

    /* renamed from: b */
    private double m680b() {
        return this.f566a;
    }

    /* renamed from: b */
    private void m681b(String str) {
        this.f569d = str;
    }

    /* renamed from: c */
    private List<Map<String, String>> m682c() {
        WifiManager wifiManager;
        List<ScanResult> scanResults;
        ArrayList arrayList = new ArrayList();
        if (this.f567b != null && (wifiManager = (WifiManager) this.f567b.getSystemService("wifi")) != null && (scanResults = wifiManager.getScanResults()) != null) {
            for (ScanResult scanResult : scanResults) {
                HashMap hashMap = new HashMap();
                hashMap.put("wifiMac", scanResult.BSSID == null ? "" : scanResult.BSSID);
                hashMap.put("ssid", scanResult.SSID);
                hashMap.put("rssi", new StringBuilder().append(scanResult.level).toString());
                arrayList.add(hashMap);
            }
        }
        return arrayList;
    }

    /* renamed from: c */
    private void m683c(String str) {
        this.f570e = str;
    }

    /* renamed from: d */
    private void m684d(String str) {
        this.f571f = str;
    }

    /* renamed from: d */
    private boolean m685d() {
        LocationManager locationManager;
        if (this.f567b != null && (locationManager = (LocationManager) this.f567b.getSystemService("location")) != null) {
            return locationManager.isProviderEnabled("gps");
        }
        return false;
    }

    /* renamed from: e */
    private void m686e(String str) {
        this.f572g = str;
    }

    /* renamed from: e */
    private boolean m687e() {
        WifiManager wifiManager;
        WifiInfo connectionInfo;
        WifiConfiguration wifiConfiguration;
        List<WifiConfiguration> configuredNetworks;
        if (this.f567b != null && (wifiManager = (WifiManager) this.f567b.getSystemService("wifi")) != null && (connectionInfo = wifiManager.getConnectionInfo()) != null) {
            Context context = this.f567b;
            String ssid = connectionInfo.getSSID();
            if (context == null || ssid == null) {
                wifiConfiguration = null;
            } else {
                WifiManager wifiManager2 = (WifiManager) context.getSystemService("wifi");
                if (wifiManager2 != null && (configuredNetworks = wifiManager2.getConfiguredNetworks()) != null) {
                    for (WifiConfiguration wifiConfiguration2 : configuredNetworks) {
                        if (wifiConfiguration2.SSID.equals(ssid)) {
                            wifiConfiguration = wifiConfiguration2;
                            break;
                        }
                    }
                }
                wifiConfiguration = null;
            }
            if (wifiConfiguration == null) {
                return false;
            }
            return wifiConfiguration.allowedKeyManagement.get(1) ? 2 : (wifiConfiguration.allowedKeyManagement.get(2) || wifiConfiguration.allowedKeyManagement.get(3)) ? 3 : wifiConfiguration.wepKeys[0] != null;
        }
        return false;
    }

    /* renamed from: f */
    private String m688f() {
        return this.f568c;
    }

    /* renamed from: f */
    private void m689f(String str) {
        this.f573h = str;
    }

    /* renamed from: g */
    private String m690g() {
        return this.f569d;
    }

    /* renamed from: g */
    private void m691g(String str) {
        this.f574i = str;
    }

    /* renamed from: h */
    private String m692h() {
        return this.f570e;
    }

    /* renamed from: h */
    private void m693h(String str) {
        this.f575j = str;
    }

    /* renamed from: i */
    private String m694i() {
        return this.f571f;
    }

    /* renamed from: i */
    private void m695i(String str) {
        this.f576k = str;
    }

    /* renamed from: j */
    private String m696j() {
        return this.f572g;
    }

    /* renamed from: j */
    private void m697j(String str) {
        this.f577l = str;
    }

    /* renamed from: k */
    private String m698k() {
        return this.f573h;
    }

    /* renamed from: l */
    private String m699l() {
        return this.f574i;
    }

    /* renamed from: m */
    private String m700m() {
        return this.f575j;
    }

    /* renamed from: n */
    private String m701n() {
        return this.f576k;
    }

    /* renamed from: o */
    private String m702o() {
        return this.f577l;
    }
}
