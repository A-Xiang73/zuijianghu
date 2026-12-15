package com.igexin.p016a.p027d.p028a.p039b.p040a;

import android.content.Context;
import android.location.GpsStatus;
import android.location.Location;
import android.location.LocationManager;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.telephony.NeighboringCellInfo;
import android.telephony.TelephonyManager;
import android.telephony.cdma.CdmaCellLocation;
import android.telephony.gsm.GsmCellLocation;
import com.alipay.sdk.sys.C0203a;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p027d.p028a.p039b.p041b.C0409a;
import com.igexin.p016a.p027d.p028a.p039b.p043d.C0411a;
import com.igexin.p016a.p052g.p053a.C0450c;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import com.t4game.Defaults;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

/* renamed from: com.igexin.a.d.a.b.a.b */
/* loaded from: classes.dex */
public class C0407b implements InterfaceC0406a {

    /* renamed from: a */
    private Context f1020a;

    /* renamed from: h */
    private LocationManager f1027h;

    /* renamed from: b */
    private List f1021b = null;

    /* renamed from: c */
    private int f1022c = 0;

    /* renamed from: d */
    private int f1023d = 0;

    /* renamed from: e */
    private int f1024e = 0;

    /* renamed from: f */
    private int f1025f = 0;

    /* renamed from: g */
    private List f1026g = null;

    /* renamed from: i */
    private boolean f1028i = false;

    /* renamed from: j */
    private int f1029j = 0;

    /* renamed from: k */
    private GpsStatus.Listener f1030k = new C0408c(this);

    public C0407b(Context context) {
        try {
            this.f1020a = context;
            this.f1027h = (LocationManager) C0409a.f1032a.getSystemService("location");
            this.f1027h.addGpsStatusListener(this.f1030k);
            Iterator<String> it = this.f1027h.getAllProviders().iterator();
            while (it.hasNext()) {
                ActivityC0476a.m1406a("GBD", "provider:" + it.next());
            }
        } catch (Exception e) {
        }
    }

    /* renamed from: a */
    static /* synthetic */ int m1215a(C0407b c0407b) {
        int i = c0407b.f1029j;
        c0407b.f1029j = i + 1;
        return i;
    }

    /* renamed from: a */
    private String m1217a(ScanResult scanResult) {
        if (scanResult == null) {
            return "";
        }
        return scanResult.SSID.toString().replace("|", "").replace("#", "").replace(",", "") + "#" + scanResult.BSSID + "#" + scanResult.level;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: a */
    public void m1219a(boolean z) {
        Location location;
        String str;
        try {
            if (this.f1027h != null) {
                StringBuilder sb = new StringBuilder();
                if (C0343g.f860t == null) {
                    return;
                }
                Location lastKnownLocation = this.f1027h.getLastKnownLocation("gps");
                if (lastKnownLocation != null) {
                    location = lastKnownLocation;
                    str = "gps";
                } else {
                    if (z) {
                        return;
                    }
                    Location lastKnownLocation2 = this.f1027h.getLastKnownLocation("network");
                    if (lastKnownLocation2 == null) {
                        Location lastKnownLocation3 = this.f1027h.getLastKnownLocation("passive");
                        if (lastKnownLocation3 == null) {
                            return;
                        }
                        location = lastKnownLocation3;
                        str = "passive";
                    } else {
                        location = lastKnownLocation2;
                        str = "network";
                    }
                }
                sb.append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "|" + C0343g.f860t + "|" + C0343g.f843c + "|" + str + "|");
                sb.append(location.getLongitude());
                sb.append("|");
                sb.append(location.getLatitude());
                sb.append("|");
                sb.append(location.getAltitude());
                sb.append("|");
                sb.append(this.f1022c + "|" + this.f1023d + "|" + this.f1024e + "|" + this.f1025f + "|");
                for (int i = 0; this.f1026g != null && i < this.f1026g.size(); i++) {
                    sb.append(((NeighboringCellInfo) this.f1026g.get(i)).getCid());
                    if (i < this.f1026g.size() - 1) {
                        sb.append(",");
                    }
                }
                sb.append("|");
                for (int i2 = 0; i2 < this.f1021b.size(); i2++) {
                    sb.append(m1217a((ScanResult) this.f1021b.get(i2)));
                    if (i2 < this.f1021b.size() - 1) {
                        sb.append(",");
                    }
                }
                sb.append(Defaults.CUTSTRING);
                String sb2 = sb.toString();
                if (sb2 != null) {
                    if (sb2.equals("")) {
                        return;
                    }
                    try {
                        C0472d.m1371c().m1445a((AbstractC0487d) new C0450c(new C0411a(C0343g.m1023a(), sb2.getBytes(C0203a.f443l), mo1210a(), false)), false, true);
                    } catch (Exception e) {
                    }
                }
            }
        } catch (Exception e2) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: c */
    public void m1225c(Context context) {
        try {
            WifiManager wifiManager = (WifiManager) context.getSystemService("wifi");
            wifiManager.startScan();
            this.f1021b = wifiManager.getScanResults();
        } catch (Exception e) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: d */
    public void m1226d(Context context) {
        try {
            TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService("phone");
            String networkOperator = telephonyManager.getNetworkOperator();
            this.f1022c = Integer.parseInt(networkOperator.substring(0, 3));
            this.f1023d = Integer.parseInt(networkOperator.substring(3));
            try {
                GsmCellLocation gsmCellLocation = (GsmCellLocation) telephonyManager.getCellLocation();
                this.f1024e = gsmCellLocation.getLac();
                this.f1025f = gsmCellLocation.getCid();
            } catch (Exception e) {
            }
            try {
                CdmaCellLocation cdmaCellLocation = (CdmaCellLocation) telephonyManager.getCellLocation();
                this.f1024e = cdmaCellLocation.getNetworkId();
                this.f1025f = cdmaCellLocation.getBaseStationId();
                this.f1025f /= 16;
            } catch (Exception e2) {
            }
            this.f1026g = telephonyManager.getNeighboringCellInfo();
        } catch (Exception e3) {
        }
    }

    @Override // com.igexin.p016a.p027d.p028a.p039b.p040a.InterfaceC0406a
    /* renamed from: a */
    public int mo1210a() {
        return 11;
    }

    @Override // com.igexin.p016a.p027d.p028a.p039b.p040a.InterfaceC0406a
    /* renamed from: a */
    public void mo1211a(Context context) {
        m1226d(context);
        m1225c(context);
        m1219a(false);
    }

    @Override // com.igexin.p016a.p027d.p028a.p039b.p040a.InterfaceC0406a
    /* renamed from: b */
    public String mo1212b() {
        return "* * * * *";
    }

    @Override // com.igexin.p016a.p027d.p028a.p039b.p040a.InterfaceC0406a
    /* renamed from: b */
    public String mo1213b(Context context) {
        return "";
    }

    @Override // com.igexin.p016a.p027d.p028a.p039b.p040a.InterfaceC0406a
    /* renamed from: c */
    public String mo1214c() {
        return "* * * * *";
    }
}
