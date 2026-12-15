package com.igexin.p016a.p018b.p019a;

import android.app.ActivityManager;
import android.app.NotificationManager;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Message;
import android.os.PowerManager;
import android.support.v4.view.MotionEventCompat;
import android.util.Base64;
import android.util.Log;
import com.alipay.sdk.cons.C0180c;
import com.alipay.sdk.data.C0181a;
import com.alipay.sdk.packet.AbstractC0194d;
import com.alipay.sdk.sys.C0203a;
import com.igexin.getuiext.data.Consts;
import com.igexin.p016a.p017a.C0259a;
import com.igexin.p016a.p017a.C0267i;
import com.igexin.p016a.p018b.C0270a;
import com.igexin.p016a.p018b.C0340f;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.C0345i;
import com.igexin.p016a.p018b.EnumC0295b;
import com.igexin.p016a.p018b.EnumC0347k;
import com.igexin.p016a.p018b.p019a.p020a.C0273b;
import com.igexin.p016a.p018b.p019a.p020a.C0274c;
import com.igexin.p016a.p018b.p019a.p020a.C0275d;
import com.igexin.p016a.p018b.p019a.p020a.C0276e;
import com.igexin.p016a.p018b.p019a.p020a.C0277f;
import com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a;
import com.igexin.p016a.p018b.p021b.C0296a;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p018b.p021b.C0301f;
import com.igexin.p016a.p018b.p021b.C0303h;
import com.igexin.p016a.p018b.p023d.C0318c;
import com.igexin.p016a.p018b.p023d.C0321f;
import com.igexin.p016a.p018b.p023d.C0329n;
import com.igexin.p016a.p018b.p024e.C0334a;
import com.igexin.p016a.p018b.p024e.C0335b;
import com.igexin.p016a.p027d.C0359a;
import com.igexin.p016a.p027d.p046b.InterfaceC0414a;
import com.igexin.p016a.p047e.p049b.C0420a;
import com.igexin.p016a.p047e.p049b.C0421b;
import com.igexin.p016a.p047e.p050c.AbstractC0426e;
import com.igexin.p016a.p047e.p050c.C0422a;
import com.igexin.p016a.p047e.p050c.C0424c;
import com.igexin.p016a.p047e.p050c.C0425d;
import com.igexin.p016a.p047e.p050c.C0427f;
import com.igexin.p016a.p047e.p050c.C0429h;
import com.igexin.p016a.p047e.p050c.C0430i;
import com.igexin.p016a.p047e.p050c.C0431j;
import com.igexin.p016a.p051f.C0446j;
import com.igexin.p016a.p051f.InterfaceC0447k;
import com.igexin.p016a.p052g.p053a.C0448a;
import com.igexin.p016a.p052g.p053a.C0450c;
import com.igexin.p016a.p052g.p054b.C0453c;
import com.igexin.p016a.p052g.p054b.C0454d;
import com.igexin.p016a.p052g.p054b.C0457g;
import com.igexin.p056b.p057a.p059b.AbstractC0471c;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p059b.p060a.p061a.C0463a;
import com.igexin.p056b.p057a.p059b.p060a.p061a.C0464b;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import com.igexin.p056b.p065b.C0493a;
import com.igexin.sdk.PushConsts;
import com.t4game.Defaults;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.net.UnknownServiceException;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.UnresolvedAddressException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.a.f */
/* loaded from: classes.dex */
public class C0282f extends AbstractC0271a implements InterfaceC0447k {

    /* renamed from: a */
    private static Map f642a;

    /* renamed from: b */
    private static Map f643b;

    /* renamed from: c */
    private static C0282f f644c;

    private C0282f() {
        f642a = new HashMap();
        f642a.put(0, new C0285i());
        f642a.put(5, new C0286j());
        f642a.put(37, new C0287k());
        f642a.put(9, new C0291o());
        f642a.put(26, new C0284h());
        f642a.put(28, new C0281e());
        f643b = new HashMap();
        f643b.put("notification", new C0275d());
        f643b.put("goto", new C0274c());
        f643b.put("startapp", new C0276e());
        f643b.put("null", new C0273b());
        f643b.put("wakeupsdk", new C0277f());
    }

    /* renamed from: A */
    private int m742A() {
        if (C0343g.f833X.isEmpty() && C0343g.f856p) {
            Cursor m1051a = C0340f.m977a().m996j().m1051a("message", new String[]{"status"}, new String[]{"0"}, null, null);
            if (m1051a != null && m1051a.getCount() > 0) {
                while (m1051a.moveToNext()) {
                    try {
                        JSONObject jSONObject = new JSONObject(m1051a.getString(m1051a.getColumnIndex("info")));
                        String string = jSONObject.getString("id");
                        String string2 = jSONObject.getString("appid");
                        String string3 = jSONObject.getString("messageid");
                        String string4 = jSONObject.getString("taskid");
                        String string5 = jSONObject.getString(C0203a.f437f);
                        String m750a = m743a().m750a(string4, string3);
                        C0300e c0300e = new C0300e();
                        c0300e.m846a(string2);
                        c0300e.m857c(string3);
                        c0300e.m859d(string4);
                        c0300e.m853b(string);
                        c0300e.m863f(string5);
                        c0300e.m845a(1);
                        c0300e.m856c(m1051a.getInt(m1051a.getColumnIndex("status")));
                        if (jSONObject.has("cdnType")) {
                            c0300e.m849a(jSONObject.getBoolean("cdnType"));
                        }
                        if (jSONObject.has("condition")) {
                            m748b(jSONObject, c0300e);
                        }
                        C0343g.f833X.put(m750a, c0300e);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            }
            C0343g.f856p = false;
            m1051a.close();
        }
        return C0343g.f833X.size();
    }

    /* renamed from: a */
    public static C0282f m743a() {
        if (f644c == null) {
            f644c = new C0282f();
        }
        return f644c;
    }

    /* renamed from: a */
    private void m744a(int i, String str, String str2) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("status", Integer.valueOf(i));
        C0340f.m977a().m996j().m1053a("message", contentValues, new String[]{"taskid"}, new String[]{str});
    }

    /* renamed from: a */
    private void m745a(C0424c c0424c, C0300e c0300e, String str, String str2) {
        long m792k = m792k();
        ActivityC0476a.m1406a("CoreAction", "------sdk createRetrySendTimer randomTime: " + m792k);
        c0424c.m1258a(new C0453c(c0300e, str, m792k));
        C0343g.f837aa.put(str2, c0424c);
    }

    /* renamed from: a */
    private void m746a(List list) {
        C0283g c0283g = new C0283g(this);
        PackageManager packageManager = C0343g.f849i.getPackageManager();
        List<PackageInfo> installedPackages = packageManager.getInstalledPackages(0);
        for (int i = 0; i < installedPackages.size(); i++) {
            try {
                PackageInfo packageInfo = installedPackages.get(i);
                ApplicationInfo applicationInfo = packageInfo.applicationInfo;
                if ((applicationInfo.flags & 1) <= 0) {
                    C0303h c0303h = new C0303h();
                    c0303h.m884a(applicationInfo.loadLabel(packageManager).toString());
                    c0303h.m888c(applicationInfo.packageName);
                    c0303h.m886b(String.valueOf(packageInfo.versionCode));
                    list.add(c0303h);
                }
            } catch (Exception e) {
            }
        }
        Collections.sort(list, c0283g);
    }

    /* renamed from: b */
    private void m747b(List list) {
        if (list.size() <= 0) {
            return;
        }
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 >= list.size()) {
                return;
            }
            String str = (String) list.get(i2);
            C0300e c0300e = (C0300e) C0343g.f833X.get(str);
            c0300e.m856c(C0270a.f631o);
            C0343g.f833X.put(str, c0300e);
            i = i2 + 1;
        }
    }

    /* renamed from: b */
    private void m748b(JSONObject jSONObject, C0300e c0300e) {
        try {
            JSONObject jSONObject2 = jSONObject.getJSONObject("condition");
            HashMap hashMap = new HashMap();
            if (jSONObject2.has("wifi")) {
                hashMap.put("wifi", jSONObject2.getString("wifi"));
            }
            if (jSONObject2.has("screenOn")) {
                hashMap.put("screenOn", jSONObject2.getString("screenOn"));
            }
            if (jSONObject2.has("ssid")) {
                hashMap.put("ssid", jSONObject2.getString("ssid"));
            }
            if (jSONObject2.has("duration")) {
                String string = jSONObject2.getString("duration");
                if (string.contains("-")) {
                    int indexOf = string.indexOf("-");
                    String substring = string.substring(0, indexOf);
                    String substring2 = string.substring(indexOf + 1, string.length());
                    hashMap.put("startTime", substring);
                    hashMap.put("endTime", substring2);
                }
            }
            c0300e.m848a(hashMap);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    /* renamed from: f */
    private void m749f(String str) {
        FileOutputStream fileOutputStream;
        Throwable th;
        FileOutputStream fileOutputStream2 = null;
        try {
            File file = new File(C0343g.f831V);
            if (!file.exists()) {
                file.createNewFile();
            }
            fileOutputStream = new FileOutputStream(C0343g.f831V);
            try {
                fileOutputStream.write(C0493a.m1463a(str).getBytes());
                if (fileOutputStream != null) {
                    try {
                        fileOutputStream.close();
                    } catch (Exception e) {
                    }
                }
            } catch (Exception e2) {
                fileOutputStream2 = fileOutputStream;
                if (fileOutputStream2 != null) {
                    try {
                        fileOutputStream2.close();
                    } catch (Exception e3) {
                    }
                }
            } catch (Throwable th2) {
                th = th2;
                if (fileOutputStream != null) {
                    try {
                        fileOutputStream.close();
                    } catch (Exception e4) {
                    }
                }
                throw th;
            }
        } catch (Exception e5) {
        } catch (Throwable th3) {
            fileOutputStream = null;
            th = th3;
        }
    }

    /* renamed from: a */
    public String m750a(String str, String str2) {
        return str + ":" + str2;
    }

    /* renamed from: a */
    public String m751a(boolean z, int i) {
        Cursor cursor;
        String str;
        Cursor cursor2;
        Cursor cursor3;
        String str2;
        String format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        try {
            if (i == -1) {
                str = format + "|" + C0343g.f811B + "|register|" + C0343g.f861u;
                cursor3 = null;
            } else if (i == 0) {
                Cursor m1051a = z ? C0340f.m977a().m996j().m1051a("bi", new String[]{AbstractC0194d.f416p}, new String[]{"1", Consts.BITYPE_UPDATE}, null, null) : C0340f.m977a().m996j().m1051a("bi", new String[]{AbstractC0194d.f416p}, new String[]{Consts.BITYPE_UPDATE}, null, null);
                if (m1051a != null) {
                    str2 = null;
                    while (m1051a.moveToNext()) {
                        try {
                            int i2 = m1051a.getInt(m1051a.getColumnIndexOrThrow("start_service_count"));
                            int i3 = m1051a.getInt(m1051a.getColumnIndexOrThrow("login_count"));
                            int i4 = m1051a.getInt(m1051a.getColumnIndexOrThrow("loginerror_nonetwork_count"));
                            int i5 = m1051a.getInt(m1051a.getColumnIndexOrThrow("loginerror_connecterror_count"));
                            int i6 = m1051a.getInt(m1051a.getColumnIndexOrThrow("online_time"));
                            int i7 = m1051a.getInt(m1051a.getColumnIndexOrThrow("network_time"));
                            int i8 = m1051a.getInt(m1051a.getColumnIndexOrThrow("running_time"));
                            String str3 = m1051a.getString(m1051a.getColumnIndexOrThrow("create_time")) + " 00:00:00";
                            str2 = str2 == null ? str3 + "|" + C0343g.f811B + "|startservice|" + i2 + Defaults.CUTSTRING + str3 + "|" + C0343g.f811B + "|login|" + i3 + Defaults.CUTSTRING + str3 + "|" + C0343g.f811B + "|loginerror-nonetwork|" + i4 + Defaults.CUTSTRING + str3 + "|" + C0343g.f811B + "|loginerror-connecterror|" + i5 + Defaults.CUTSTRING + str3 + "|" + C0343g.f811B + "|online|" + i6 + Defaults.CUTSTRING + str3 + "|" + C0343g.f811B + "|network|" + i7 + Defaults.CUTSTRING + str3 + "|" + C0343g.f811B + "|running|" + i8 : str2 + Defaults.CUTSTRING + str3 + "|" + C0343g.f811B + "|startservice|" + i2 + Defaults.CUTSTRING + str3 + "|" + C0343g.f811B + "|login|" + i3 + Defaults.CUTSTRING + str3 + "|" + C0343g.f811B + "|loginerror-nonetwork|" + i4 + Defaults.CUTSTRING + str3 + "|" + C0343g.f811B + "|loginerror-connecterror|" + i5 + Defaults.CUTSTRING + str3 + "|" + C0343g.f811B + "|online|" + i6 + Defaults.CUTSTRING + str3 + "|" + C0343g.f811B + "|network|" + i7 + Defaults.CUTSTRING + str3 + "|" + C0343g.f811B + "|running|" + i8;
                        } catch (Exception e) {
                            String str4 = str2;
                            cursor2 = m1051a;
                            str = str4;
                            if (cursor2 != null) {
                                cursor2.close();
                            }
                            return str;
                        } catch (Throwable th) {
                            cursor = m1051a;
                            th = th;
                            if (cursor != null) {
                                cursor.close();
                            }
                            throw th;
                        }
                    }
                } else {
                    str2 = null;
                }
                String str5 = str2;
                cursor3 = m1051a;
                str = str5;
            } else if (i == 1) {
                long j = C0345i.m1028a().f868a;
                if (C0267i.f597h > 0) {
                    j = C0267i.f597h * 1000;
                }
                str = format + "|" + C0343g.f860t + "|" + C0343g.f843c + "|" + C0343g.f852l + "|" + (C0267i.f594e + "," + C0267i.f595f) + "|" + j + "|";
                cursor3 = null;
            } else if (i == 4) {
                str = format + "|" + C0343g.f860t + "|" + C0343g.f843c + "|";
                cursor3 = null;
            } else if (i == 5) {
                str = format + "|" + C0343g.f860t + "|" + C0343g.f843c;
                cursor3 = null;
            } else {
                str = null;
                cursor3 = null;
            }
            if (cursor3 != null) {
                cursor3.close();
            }
        } catch (Exception e2) {
            str = null;
            cursor2 = null;
        } catch (Throwable th2) {
            th = th2;
            cursor = null;
        }
        return str;
    }

    /* renamed from: a */
    public void m752a(int i) {
        Intent intent = new Intent();
        intent.setAction("com.igexin.sdk.action." + C0343g.f843c);
        Bundle bundle = new Bundle();
        bundle.putInt("action", PushConsts.GET_SDKSERVICEPID);
        bundle.putInt("pid", i);
        intent.putExtras(bundle);
        C0340f.m977a().m982a(intent);
    }

    /* renamed from: a */
    public void m753a(int i, int i2, String str) {
        C0267i.f594e = i;
        C0267i.f595f = i2;
        C0259a.m716a().m720b();
        C0457g.m1345g().m1346h();
    }

    /* renamed from: a */
    public void m754a(int i, String str) {
        C0267i.f597h = i;
        C0259a.m716a().m722c();
        if (C0343g.f854n) {
            ActivityC0476a.m1405a("setHeartbeatInterval heartbeatReq");
            if (System.currentTimeMillis() - C0343g.f825P > 5000) {
                C0343g.f825P = System.currentTimeMillis();
                m787f();
            }
        }
    }

    /* renamed from: a */
    public void m755a(Intent intent) {
        if (intent != null) {
            C0340f.m977a().m989c();
            if (intent.hasExtra("op_app")) {
                C0343g.f813D = intent.getStringExtra("op_app");
            } else {
                C0343g.f813D = "";
            }
            if (C0343g.f854n) {
                m793l();
            }
        }
    }

    /* renamed from: a */
    public void m756a(Bundle bundle) {
        String string = bundle.getString("action");
        if (string.equals("setTag")) {
            if (C0267i.f603n) {
                m782c(bundle.getString("tags"));
                return;
            }
            return;
        }
        if (string.equals("setSilentTime")) {
            if (C0267i.f604o) {
                m753a(bundle.getInt("beginHour", 0), bundle.getInt("duration", 0), C0343g.f849i.getPackageName());
                return;
            }
            return;
        }
        if (string.equals("sendMessage")) {
            if (C0267i.f602m) {
                m764a(bundle.getString("taskid"), bundle.getByteArray("extraData"));
            }
        } else {
            if (string.equals("stopService")) {
                C0340f.m977a().m987a(C0343g.f849i.getPackageName());
                return;
            }
            if (string.equals("setHeartbeatInterval")) {
                if (C0267i.f605p) {
                    m754a(bundle.getInt("interval", 0), C0343g.f849i.getPackageName());
                }
            } else if (string.equals("setSocketTimeout") && C0267i.f606q) {
                m774b(bundle.getInt(C0181a.f364f, 0), C0343g.f849i.getPackageName());
            }
        }
    }

    /* renamed from: a */
    public void m757a(C0300e c0300e) {
        C0424c c0424c = new C0424c();
        c0424c.m1259b();
        c0424c.f1064c = "RCV" + c0300e.m851b();
        c0424c.f1065d = C0343g.f860t;
        c0424c.f1062a = (int) System.currentTimeMillis();
        C0340f.m977a().m992f().m1320a("C-" + C0343g.f860t, c0424c);
        ActivityC0476a.m1405a("---------------RCV|" + c0300e.m851b());
    }

    /* renamed from: a */
    public void m758a(C0300e c0300e, String str) {
        if (c0300e.m867i()) {
            m776b(c0300e, str);
        } else {
            m759a(c0300e, str, "ok");
        }
    }

    /* renamed from: a */
    public void m759a(C0300e c0300e, String str, String str2) {
        long currentTimeMillis = System.currentTimeMillis();
        String str3 = "{\"action\":\"pushmessage_feedback\",\"appid\":\"" + c0300e.m844a() + "\", \"id\":\"" + currentTimeMillis + "\", \"appkey\":\"" + c0300e.m865g() + "\", \"messageid\":\"" + c0300e.m851b() + "\",\"taskid\":\"" + c0300e.m858d() + "\",\"actionid\": \"" + str + "\",\"result\":\"" + str2 + "\",\"timestamp\":\"" + System.currentTimeMillis() + "\"}";
        C0425d c0425d = new C0425d();
        c0425d.m1262b();
        c0425d.f1069a = (int) currentTimeMillis;
        c0425d.f1072d = "17258000";
        c0425d.f1073e = str3;
        c0425d.f1075g = C0343g.f860t;
        C0340f.m977a().m992f().m1320a("C-" + C0343g.f860t, c0425d);
        C0318c m934a = C0318c.m934a();
        if (m934a != null) {
            m934a.m937a(new C0301f(currentTimeMillis, str3, (byte) 3, currentTimeMillis));
        }
    }

    /* renamed from: a */
    public void m760a(String str) {
        C0425d c0425d = new C0425d();
        c0425d.m1262b();
        c0425d.f1069a = (int) System.currentTimeMillis();
        c0425d.f1072d = "17258000";
        c0425d.f1073e = "{\"action\":\"received\",\"id\":\"" + str + "\"}";
        c0425d.f1075g = C0343g.f860t;
        C0340f.m977a().m992f().m1320a("C-" + C0343g.f860t, c0425d);
    }

    /* renamed from: a */
    public void m761a(String str, C0422a c0422a, C0300e c0300e) {
        C0472d.m1371c().m1445a((AbstractC0487d) new C0448a(new C0335b(str, c0422a, c0300e)), false, true);
    }

    /* renamed from: a */
    public void m762a(String str, String str2, String str3, String str4) {
        Intent intent = new Intent("com.igexin.sdk.action.execute");
        intent.putExtra("taskid", str);
        intent.putExtra("messageid", str2);
        intent.putExtra("appid", C0343g.f843c);
        intent.putExtra("pkgname", C0343g.f847g);
        C0340f.m977a().m982a(intent);
    }

    /* renamed from: a */
    public void m763a(String str, String str2, String str3, String str4, long j) {
        Intent intent = new Intent();
        intent.setAction("com.igexin.sdk.action." + C0343g.f843c);
        Bundle bundle = new Bundle();
        bundle.putInt("action", PushConsts.THIRDPART_FEEDBACK);
        bundle.putString("appid", str);
        bundle.putString("taskid", str2);
        bundle.putString("actionid", str3);
        bundle.putString("result", str4);
        bundle.putLong("timestamp", j);
        intent.putExtras(bundle);
        C0340f.m977a().m982a(intent);
    }

    /* renamed from: a */
    public void m764a(String str, byte[] bArr) {
        if (C0343g.f860t != null) {
            JSONObject jSONObject = new JSONObject();
            long currentTimeMillis = System.currentTimeMillis();
            try {
                jSONObject.put("action", "sendmessage");
                jSONObject.put("id", String.valueOf(currentTimeMillis));
                jSONObject.put("cid", C0343g.f860t);
                jSONObject.put("appid", C0343g.f843c);
                jSONObject.put("taskid", str);
                String jSONObject2 = jSONObject.toString();
                C0318c.m934a().m937a(new C0301f(currentTimeMillis, jSONObject2, (byte) 6, currentTimeMillis));
                C0425d c0425d = new C0425d();
                c0425d.m1262b();
                c0425d.f1069a = (int) currentTimeMillis;
                c0425d.f1072d = C0343g.f860t;
                c0425d.f1073e = jSONObject2;
                c0425d.f1074f = bArr;
                c0425d.f1075g = C0343g.f860t;
                C0340f.m977a().m992f().m1320a("C-" + C0343g.f860t, c0425d);
            } catch (JSONException e) {
            }
        }
    }

    @Override // com.igexin.p016a.p051f.InterfaceC0447k
    /* renamed from: a */
    public void mo765a(boolean z) {
    }

    /* renamed from: a */
    public void m766a(byte[] bArr) {
        try {
            JSONObject jSONObject = new JSONObject(new String(C0493a.m1466c(Base64.decode(bArr, 0))));
            if (jSONObject.has("result") && "ok".equals(jSONObject.getString("result"))) {
                C0321f.m940a().m958f(System.currentTimeMillis());
                if (jSONObject.has("config")) {
                    JSONObject jSONObject2 = new JSONObject(jSONObject.getString("config"));
                    if (jSONObject2.has("sdk.uploadapplist.enable")) {
                        String string = jSONObject2.getString("sdk.uploadapplist.enable");
                        if (string.equals("true") || string.equals("false")) {
                            C0267i.f601l = Boolean.valueOf(string).booleanValue();
                        }
                    }
                    if (jSONObject2.has("sdk.feature.sendmessage.enable")) {
                        String string2 = jSONObject2.getString("sdk.feature.sendmessage.enable");
                        if (string2.equals("true") || string2.equals("false")) {
                            C0267i.f602m = Boolean.valueOf(string2).booleanValue();
                        }
                    }
                    if (jSONObject2.has("sdk.readlocalcell.enable")) {
                        String string3 = jSONObject2.getString("sdk.readlocalcell.enable");
                        if (string3.equals("true") || string3.equals("false")) {
                            C0267i.f600k = Boolean.valueOf(string3).booleanValue();
                        }
                    }
                    if (jSONObject2.has("sdk.ca.enable")) {
                        String string4 = jSONObject2.getString("sdk.ca.enable");
                        if (string4.equals("true") || string4.equals("false")) {
                            C0267i.f607r = Boolean.valueOf(string4).booleanValue();
                        }
                    }
                    if (jSONObject2.has("sdk.snl.enable")) {
                        String string5 = jSONObject2.getString("sdk.snl.enable");
                        if (string5.equals("true") || string5.equals("false")) {
                            C0267i.f608s = Boolean.valueOf(string5).booleanValue();
                        }
                    }
                    if (jSONObject2.has("sdk.domainbackup.enable")) {
                        String string6 = jSONObject2.getString("sdk.domainbackup.enable");
                        if (string6.equals("true") || string6.equals("false")) {
                            C0267i.f599j = Boolean.valueOf(string6).booleanValue();
                        }
                    }
                    if (jSONObject2.has("sdk.feature.setsilenttime.enable")) {
                        String string7 = jSONObject2.getString("sdk.feature.setsilenttime.enable");
                        if (string7.equals("true") || string7.equals("false")) {
                            C0267i.f604o = Boolean.valueOf(string7).booleanValue();
                            if (!C0267i.f604o && C0267i.f595f != 0) {
                                m753a(12, 0, "server");
                            }
                        }
                    }
                    if (jSONObject2.has("sdk.snl.maxactiveflow")) {
                        try {
                            C0267i.f609t = Integer.parseInt(jSONObject2.getString("sdk.snl.maxactiveflow"));
                        } catch (Exception e) {
                        }
                    }
                    if (jSONObject2.has("sdk.feature.settag.enable")) {
                        String string8 = jSONObject2.getString("sdk.feature.settag.enable");
                        if (string8.equals("true") || string8.equals("false")) {
                            C0267i.f603n = Boolean.valueOf(string8).booleanValue();
                        }
                    }
                    if (jSONObject2.has("sdk.feature.setheartbeatinterval.enable")) {
                        String string9 = jSONObject2.getString("sdk.feature.setheartbeatinterval.enable");
                        if (string9.equals("true") || string9.equals("false")) {
                            C0267i.f605p = Boolean.valueOf(string9).booleanValue();
                        }
                    }
                    if (jSONObject2.has("sdk.feature.setsockettimeout.enable")) {
                        String string10 = jSONObject2.getString("sdk.feature.setsockettimeout.enable");
                        if (string10.equals("true") || string10.equals("false")) {
                            C0267i.f606q = Boolean.valueOf(string10).booleanValue();
                        }
                    }
                    if (jSONObject2.has("sdk.guard.enable")) {
                        String string11 = jSONObject2.getString("sdk.guard.enable");
                        if (string11.equals("true") || string11.equals("false")) {
                            C0267i.f610u = Boolean.valueOf(string11).booleanValue();
                        }
                    }
                    if (jSONObject2.has("sdk.wakeupsdk.enable")) {
                        String string12 = jSONObject2.getString("sdk.wakeupsdk.enable");
                        if (string12.equals("true") || string12.equals("false")) {
                            C0267i.f611v = Boolean.valueOf(string12).booleanValue();
                        }
                    }
                    C0259a.m716a().m726f();
                }
            }
        } catch (Exception e2) {
        }
    }

    /* renamed from: a */
    public boolean m767a(long j) {
        Date date = new Date(j);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        int i = calendar.get(11);
        int i2 = C0267i.f594e + C0267i.f595f;
        if (i2 >= 24) {
            i2 -= 24;
        }
        if (C0267i.f595f == 0) {
            return false;
        }
        if (C0267i.f594e < i2) {
            if (i >= C0267i.f594e && i < i2) {
                return true;
            }
        } else if (C0267i.f594e > i2) {
            if (i >= 0 && i < i2) {
                return true;
            }
            if (i >= C0267i.f594e && i < 24) {
                return true;
            }
        }
        return false;
    }

    @Override // com.igexin.p016a.p051f.InterfaceC0447k
    /* renamed from: a */
    public boolean mo768a(AbstractC0426e abstractC0426e) {
        if (abstractC0426e == null) {
            return false;
        }
        AbstractC0271a abstractC0271a = (AbstractC0271a) f642a.get(Integer.valueOf(abstractC0426e.f1077i));
        if (abstractC0271a != null) {
            abstractC0271a.mo733a(abstractC0426e);
        }
        C0454d.m1338g().m1339h();
        return true;
    }

    @Override // com.igexin.p016a.p018b.p019a.AbstractC0271a
    /* renamed from: a */
    public boolean mo732a(AbstractC0487d abstractC0487d) {
        switch (abstractC0487d.mo968a_()) {
            case -2047:
                ActivityC0476a.m1405a("disconnected|network");
                C0345i.m1028a().m1031a(EnumC0347k.NETWORK_ERROR);
                C0329n.m964d();
                if ((abstractC0487d.f1266N instanceof ClosedChannelException) || (abstractC0487d.f1266N instanceof SocketTimeoutException) || (abstractC0487d.f1266N instanceof UnknownHostException) || (abstractC0487d.f1266N instanceof UnresolvedAddressException) || (abstractC0487d.f1266N instanceof UnknownServiceException)) {
                    C0329n.m959a();
                }
                if (!C0343g.f852l) {
                    if (C0343g.f854n) {
                        C0343g.f854n = false;
                        m794m();
                        break;
                    }
                } else {
                    C0340f.m977a().m992f().m1328c(false);
                    if (C0343g.f854n) {
                        C0343g.f854n = false;
                        m794m();
                        break;
                    }
                }
                break;
            case -2046:
            default:
                return true;
            case -2045:
                C0329n.m964d();
                if (C0343g.f854n) {
                    C0343g.f854n = false;
                    m794m();
                    break;
                }
                break;
        }
        return false;
    }

    @Override // com.igexin.p016a.p018b.p019a.AbstractC0271a
    /* renamed from: a */
    public boolean mo733a(Object obj) {
        C0446j m992f = C0340f.m977a().m992f();
        if ((obj instanceof AbstractC0426e) && m992f != null) {
            m992f.m1322a((AbstractC0426e) obj);
        } else if (obj instanceof C0464b) {
            if (C0343g.f854n) {
                C0343g.f854n = false;
                m794m();
            }
        } else if (!(obj instanceof C0463a)) {
            if (obj instanceof C0420a) {
                m992f.m1328c(false);
            } else if (obj instanceof C0421b) {
                m992f.m1328c(true);
            }
        }
        return true;
    }

    /* renamed from: a */
    public boolean m769a(String str, String str2, String str3) {
        Bundle bundle = new Bundle();
        bundle.putString("taskid", str);
        bundle.putString("messageid", str2);
        bundle.putString("actionid", str3);
        Message message = new Message();
        message.what = C0270a.f629m;
        message.obj = bundle;
        return C0340f.m977a().m983a(message);
    }

    /* renamed from: a */
    public boolean m770a(JSONObject jSONObject, C0300e c0300e) {
        C0297b c0297b;
        InterfaceC0272a interfaceC0272a;
        boolean z;
        ArrayList arrayList = new ArrayList();
        try {
            JSONArray jSONArray = jSONObject.getJSONArray("action_chains");
            for (int i = 0; i < jSONArray.length(); i++) {
                String string = ((JSONObject) jSONArray.get(i)).getString(AbstractC0194d.f416p);
                if (string != null) {
                    Iterator it = C0359a.m1055a().m1058c().iterator();
                    while (true) {
                        if (!it.hasNext()) {
                            z = false;
                            break;
                        }
                        if (((InterfaceC0414a) it.next()).mo1194a(string)) {
                            z = true;
                            break;
                        }
                    }
                    if (!z && f643b.get(string) == null) {
                        return false;
                    }
                }
            }
            for (int i2 = 0; i2 < jSONArray.length(); i2++) {
                JSONObject jSONObject2 = (JSONObject) jSONArray.get(i2);
                String string2 = jSONObject2.getString(AbstractC0194d.f416p);
                if (string2 != null) {
                    Iterator it2 = C0359a.m1055a().m1058c().iterator();
                    C0297b c0297b2 = null;
                    while (true) {
                        if (!it2.hasNext()) {
                            c0297b = c0297b2;
                            break;
                        }
                        c0297b2 = ((InterfaceC0414a) it2.next()).mo1190a(jSONObject2);
                        if (c0297b2 != null) {
                            c0297b = c0297b2;
                            break;
                        }
                    }
                    C0297b mo734a = (c0297b != null || (interfaceC0272a = (InterfaceC0272a) f643b.get(string2)) == null) ? c0297b : interfaceC0272a.mo734a(jSONObject2);
                    if (mo734a == null) {
                        return false;
                    }
                    arrayList.add(mo734a);
                }
            }
        } catch (JSONException e) {
        }
        c0300e.m847a(arrayList);
        return true;
    }

    /* renamed from: a */
    public boolean m771a(JSONObject jSONObject, byte[] bArr) {
        Cursor cursor;
        Cursor cursor2;
        try {
            if (jSONObject.has("action") && jSONObject.getString("action").equals("pushmessage")) {
                String string = jSONObject.getString("id");
                String string2 = jSONObject.getString("appid");
                String string3 = jSONObject.getString("messageid");
                String string4 = jSONObject.getString("taskid");
                String string5 = jSONObject.getString(C0203a.f437f);
                JSONArray jSONArray = jSONObject.getJSONArray("action_chains");
                ActivityC0476a.m1405a("pushmessage|" + string4 + "|" + string3 + "|" + string2);
                if (string2 != null && string != null && string3 != null && string4 != null && jSONArray != null && string2.equals(C0343g.f843c)) {
                    C0300e c0300e = new C0300e();
                    c0300e.m846a(string2);
                    c0300e.m857c(string3);
                    c0300e.m859d(string4);
                    c0300e.m853b(string);
                    c0300e.m863f(string5);
                    c0300e.m845a(1);
                    if (jSONObject.has("cdnType")) {
                        c0300e.m849a(jSONObject.getBoolean("cdnType"));
                    }
                    String m750a = m743a().m750a(string4, string3);
                    m743a().m758a(c0300e, "0");
                    if (m743a().m767a(System.currentTimeMillis())) {
                        return true;
                    }
                    ContentValues contentValues = new ContentValues();
                    contentValues.put("messageid", string3);
                    contentValues.put("taskid", string4);
                    contentValues.put("appid", string2);
                    contentValues.put("key", "CACHE_" + m750a);
                    contentValues.put("info", jSONObject.toString());
                    contentValues.put("createtime", Long.valueOf(System.currentTimeMillis()));
                    if (bArr != null) {
                        contentValues.put("msgextra", bArr);
                        c0300e.m850a(bArr);
                    }
                    if (jSONArray.length() > 0 && !m743a().m770a(jSONObject, c0300e)) {
                        return true;
                    }
                    try {
                        cursor2 = C0340f.m977a().m996j().m1051a("message", new String[]{"taskid"}, new String[]{string4}, null, null);
                        if (cursor2 != null) {
                            try {
                                if (cursor2.getCount() != 0) {
                                    if (cursor2 != null) {
                                        cursor2.close();
                                    }
                                    return true;
                                }
                                if (jSONObject.has("condition")) {
                                    m748b(jSONObject, c0300e);
                                    c0300e.m856c(C0270a.f630n);
                                    contentValues.put("status", Integer.valueOf(C0270a.f630n));
                                } else {
                                    c0300e.m856c(C0270a.f631o);
                                    contentValues.put("status", Integer.valueOf(C0270a.f631o));
                                }
                                C0340f.m977a().m996j().m1052a("message", contentValues);
                                C0343g.f833X.put(m750a, c0300e);
                                if (jSONObject.has("condition")) {
                                    m802u();
                                } else {
                                    m743a().m762a(string4, string3, C0343g.f843c, C0343g.f847g);
                                }
                            } catch (Exception e) {
                                if (cursor2 != null) {
                                    cursor2.close();
                                }
                                return true;
                            } catch (Throwable th) {
                                cursor = cursor2;
                                th = th;
                                if (cursor == null) {
                                    throw th;
                                }
                                cursor.close();
                                throw th;
                            }
                        }
                        if (cursor2 != null) {
                            cursor2.close();
                        }
                    } catch (Exception e2) {
                        cursor2 = null;
                    } catch (Throwable th2) {
                        th = th2;
                        cursor = null;
                    }
                }
            }
        } catch (JSONException e3) {
            e3.printStackTrace();
        }
        return true;
    }

    /* renamed from: b */
    public EnumC0295b m772b(String str, String str2) {
        EnumC0295b enumC0295b;
        EnumC0295b enumC0295b2;
        EnumC0295b enumC0295b3 = EnumC0295b.success;
        C0300e c0300e = (C0300e) C0343g.f833X.get(str + ":" + str2);
        if (c0300e == null) {
            return EnumC0295b.stop;
        }
        int i = 0;
        EnumC0295b enumC0295b4 = enumC0295b3;
        for (C0297b c0297b : c0300e.m855c()) {
            EnumC0295b enumC0295b5 = EnumC0295b.stop;
            if (c0297b == null) {
                return enumC0295b5;
            }
            Iterator it = C0359a.m1055a().m1058c().iterator();
            while (true) {
                if (!it.hasNext()) {
                    enumC0295b = enumC0295b5;
                    break;
                }
                enumC0295b5 = ((InterfaceC0414a) it.next()).mo1191a(c0300e, c0297b);
                if (enumC0295b5 != EnumC0295b.stop) {
                    enumC0295b = enumC0295b5;
                    break;
                }
            }
            if (enumC0295b == EnumC0295b.stop) {
                InterfaceC0272a interfaceC0272a = (InterfaceC0272a) f643b.get(c0297b.m812b());
                if (interfaceC0272a == null) {
                    return enumC0295b;
                }
                enumC0295b2 = interfaceC0272a.mo735a(c0300e, c0297b);
                if (enumC0295b2 == EnumC0295b.stop) {
                    return enumC0295b2;
                }
            } else {
                enumC0295b2 = enumC0295b;
            }
            EnumC0295b enumC0295b6 = enumC0295b4 == EnumC0295b.success ? enumC0295b2 : enumC0295b4;
            i = enumC0295b2 == EnumC0295b.wait ? i + 1 : i;
            enumC0295b4 = enumC0295b6;
        }
        return (i == 0 || C0343g.m1026a(str, Integer.valueOf(i), true)) ? enumC0295b4 : EnumC0295b.success;
    }

    @Override // com.igexin.p016a.p051f.InterfaceC0447k
    /* renamed from: b */
    public void mo773b() {
        m783d();
    }

    /* renamed from: b */
    public void m774b(int i, String str) {
        C0267i.f598i = i;
        C0259a.m716a().m724d();
    }

    /* renamed from: b */
    public void m775b(Intent intent) {
        if (intent != null && intent.hasExtra("isSlave") && intent.getBooleanExtra("isSlave", false)) {
            C0340f.m977a().m989c();
            if (intent.hasExtra("op_app")) {
                C0343g.f813D = intent.getStringExtra("op_app");
            } else {
                C0343g.f813D = "";
            }
            if (C0343g.f854n) {
                m793l();
            }
        }
    }

    /* renamed from: b */
    public void m776b(C0300e c0300e, String str) {
        String str2 = c0300e.m851b() + "|" + str;
        if (C0343g.f837aa.containsKey(str2)) {
            C0424c c0424c = (C0424c) C0343g.f837aa.get(str2);
            if (c0424c.m1260c() < 2) {
                C0340f.m977a().m992f().m1320a("C-" + C0343g.f860t, c0424c);
                c0424c.m1257a(c0424c.m1260c() + 1);
                m745a(c0424c, c0300e, str, str2);
                return;
            }
            return;
        }
        C0424c c0424c2 = new C0424c();
        long currentTimeMillis = System.currentTimeMillis();
        c0424c2.m1259b();
        c0424c2.f1064c = "FDB" + c0300e.m851b() + "|" + c0300e.m858d() + "|" + str + "|ok|" + currentTimeMillis;
        c0424c2.f1065d = C0343g.f860t;
        c0424c2.f1062a = (int) currentTimeMillis;
        C0340f.m977a().m992f().m1320a("C-" + C0343g.f860t, c0424c2);
        ActivityC0476a.m1406a("CoreAction", "------XXX feedbackCDNMessageAction feedback CDNData taskId: " + c0300e.m858d());
        m745a(c0424c2, c0300e, str, str2);
    }

    /* renamed from: b */
    public void m777b(String str) {
        if (str != null) {
            long currentTimeMillis = System.currentTimeMillis();
            String str2 = "{\"action\":\"bindapp\",\"appid\":\"" + str + "\",\"cid\":\"" + C0343g.f860t + "\",\"id\":\"" + currentTimeMillis + "\",\"type\":\"bind\"}";
            C0318c m934a = C0318c.m934a();
            if (m934a != null) {
                m934a.m937a(new C0301f(currentTimeMillis, str2, (byte) 1, currentTimeMillis));
            }
            if (str2 != null) {
                C0425d c0425d = new C0425d();
                c0425d.m1262b();
                c0425d.f1069a = (int) currentTimeMillis;
                c0425d.f1072d = "17258000";
                c0425d.f1073e = str2;
                c0425d.f1075g = C0343g.f860t;
                C0340f.m977a().m992f().m1320a("C-" + C0343g.f860t, c0425d);
            }
        }
    }

    /* renamed from: b */
    public void m778b(String str, String str2, String str3, String str4) {
        Intent intent = new Intent();
        Bundle bundle = new Bundle();
        bundle.putInt("action", 10001);
        bundle.putString("taskid", str);
        bundle.putString("messageid", str2);
        bundle.putString("appid", str3);
        bundle.putString("packagename", C0343g.f847g);
        intent.setAction("com.igexin.sdk.action." + str3);
        byte[] bArr = null;
        if (str4 != null) {
            bArr = str4.getBytes();
        } else {
            C0300e c0300e = (C0300e) C0343g.f833X.get(m750a(str, str2));
            if (c0300e != null) {
                bArr = c0300e.m861e();
            }
        }
        if (bArr != null) {
        }
        bundle.putByteArray("payload", bArr);
        intent.putExtras(bundle);
        try {
            ActivityC0476a.m1405a("startapp|broadcast|" + str3 + "|" + new String(bArr, "utf-8"));
        } catch (Exception e) {
        }
        C0343g.f849i.sendBroadcast(intent);
    }

    /* renamed from: b */
    public boolean m779b(String str, String str2, String str3) {
        C0300e c0300e = (C0300e) C0343g.f833X.get(str + ":" + str2);
        if (c0300e == null) {
            return false;
        }
        m743a().m758a(c0300e, str3);
        C0297b m864g = c0300e.m864g(str3);
        if (m864g == null) {
            return false;
        }
        Iterator it = C0359a.m1055a().m1058c().iterator();
        while (it.hasNext()) {
            if (((InterfaceC0414a) it.next()).mo1195b(c0300e, m864g)) {
                return true;
            }
        }
        InterfaceC0272a interfaceC0272a = (InterfaceC0272a) f643b.get(m864g.m812b());
        if (interfaceC0272a == null || c0300e.m870l()) {
            return false;
        }
        return interfaceC0272a.mo736b(c0300e, m864g);
    }

    /* renamed from: c */
    public C0430i m780c() {
        C0430i c0430i = new C0430i();
        c0430i.f1092a = C0343g.f859s;
        c0430i.f1093b = (byte) 0;
        c0430i.f1094c = MotionEventCompat.ACTION_POINTER_INDEX_MASK;
        ArrayList arrayList = new ArrayList();
        WifiManager wifiManager = (WifiManager) C0343g.f849i.getSystemService("wifi");
        if (wifiManager.isWifiEnabled()) {
            String ssid = wifiManager.getConnectionInfo().getSSID();
            C0431j c0431j = new C0431j();
            c0431j.f1096a = (byte) 1;
            c0431j.f1097b = ssid;
            arrayList.add(c0431j);
        }
        if (arrayList.size() > 0) {
            c0430i.f1095d = arrayList;
        }
        return c0430i;
    }

    /* renamed from: c */
    public void m781c(Intent intent) {
        String dataString;
        ServiceInfo[] serviceInfoArr;
        Cursor cursor;
        Cursor cursor2;
        if (intent == null) {
            return;
        }
        if ("android.net.conn.CONNECTIVITY_CHANGE".endsWith(intent.getAction())) {
            if (C0472d.m1371c() != null) {
                C0345i.m1028a().m1031a(EnumC0347k.NETWORK_SWITCH);
                if (C0340f.m977a().m995i().getActiveNetworkInfo() == null || !C0340f.m977a().m995i().getActiveNetworkInfo().isAvailable()) {
                    C0343g.f851k = false;
                } else {
                    C0343g.f851k = true;
                }
                if (!C0343g.f854n) {
                    C0340f.m977a().m992f().m1328c(true);
                } else if (System.currentTimeMillis() - C0343g.f825P > 5000) {
                    C0343g.f825P = System.currentTimeMillis();
                    if (m787f() == -2) {
                        C0343g.f854n = false;
                        m794m();
                    }
                }
                if (m803v()) {
                    m802u();
                    return;
                }
                return;
            }
            return;
        }
        if ("com.igexin.sdk.action.snlrefresh".equals(intent.getAction()) || C0343g.f827R.equals(intent.getAction()) || "com.igexin.sdk.action.snlretire".equals(intent.getAction())) {
            C0340f.m977a().m993g().m1302a(intent);
            return;
        }
        if (!"com.igexin.sdk.action.execute".equals(intent.getAction())) {
            if ("com.igexin.sdk.action.doaction".equals(intent.getAction())) {
                String stringExtra = intent.getStringExtra("taskid");
                String stringExtra2 = intent.getStringExtra("messageid");
                String stringExtra3 = intent.getStringExtra("actionid");
                String stringExtra4 = intent.getStringExtra("accesstoken");
                if (C0343g.f834Y.get(stringExtra) != null) {
                    ((NotificationManager) C0343g.f849i.getSystemService("notification")).cancel(((Integer) C0343g.f834Y.get(stringExtra)).intValue());
                    if (stringExtra4.equals(C0343g.f839ac)) {
                        m779b(stringExtra, stringExtra2, stringExtra3);
                        return;
                    }
                    return;
                }
                return;
            }
            if ("android.intent.action.TIME_SET".equals(intent.getAction())) {
                if (C0267i.f595f != 0) {
                    C0457g.m1345g().m1346h();
                    return;
                }
                return;
            }
            if ("android.intent.action.SCREEN_ON".equals(intent.getAction())) {
                C0343g.f858r = 1;
                if (m803v()) {
                    m802u();
                    return;
                }
                return;
            }
            if ("android.intent.action.SCREEN_OFF".equals(intent.getAction())) {
                C0343g.f858r = 0;
                return;
            }
            if (!"android.intent.action.PACKAGE_ADDED".equals(intent.getAction())) {
                if ("android.intent.action.PACKAGE_REMOVED".equals(intent.getAction()) && (dataString = intent.getDataString()) != null && dataString.startsWith("package:")) {
                    String substring = dataString.substring(8);
                    if (C0321f.m940a().m954c().containsKey(substring)) {
                        C0321f.m940a().m954c().remove(substring);
                        for (String str : C0321f.m940a().m954c().keySet()) {
                        }
                        return;
                    }
                    return;
                }
                return;
            }
            String dataString2 = intent.getDataString();
            if (dataString2 == null || !dataString2.startsWith("package:")) {
                return;
            }
            String substring2 = dataString2.substring(8);
            try {
                PackageInfo packageInfo = C0343g.f849i.getPackageManager().getPackageInfo(substring2, 4);
                if (packageInfo == null || (serviceInfoArr = packageInfo.services) == null) {
                    return;
                }
                for (ServiceInfo serviceInfo : serviceInfoArr) {
                    if (C0270a.f634r.equals(serviceInfo.name) || C0270a.f633q.equals(serviceInfo.name) || C0270a.f635s.equals(serviceInfo.name)) {
                        C0321f.m940a().m954c().put(substring2, serviceInfo.name);
                        break;
                    }
                }
                for (String str2 : C0321f.m940a().m954c().keySet()) {
                }
                return;
            } catch (PackageManager.NameNotFoundException e) {
                e.printStackTrace();
                return;
            }
        }
        String stringExtra5 = intent.getStringExtra("taskid");
        String stringExtra6 = intent.getStringExtra("messageid");
        String stringExtra7 = intent.getStringExtra("appid");
        String stringExtra8 = intent.getStringExtra("pkgname");
        ContentValues contentValues = new ContentValues();
        String str3 = "EXEC_" + stringExtra5;
        contentValues.put("taskid", stringExtra5);
        contentValues.put("appid", stringExtra7);
        contentValues.put("key", str3);
        contentValues.put("createtime", Long.valueOf(System.currentTimeMillis()));
        try {
            cursor2 = C0340f.m977a().m996j().m1051a("message", new String[]{"key"}, new String[]{str3}, null, null);
            if (cursor2 != null) {
                try {
                    if (cursor2.getCount() == 0) {
                        C0340f.m977a().m996j().m1052a("message", contentValues);
                        if (stringExtra8.equals(C0343g.f847g)) {
                            if (stringExtra6 == null || stringExtra5 == null) {
                                if (cursor2 != null) {
                                    cursor2.close();
                                    return;
                                }
                                return;
                            } else if (C0340f.m977a() != null && m772b(stringExtra5, stringExtra6) == EnumC0295b.success) {
                                m769a(stringExtra5, stringExtra6, "1");
                            }
                        }
                    }
                } catch (Exception e2) {
                    if (cursor2 != null) {
                        cursor2.close();
                        return;
                    }
                    return;
                } catch (Throwable th) {
                    cursor = cursor2;
                    th = th;
                    if (cursor != null) {
                        cursor.close();
                    }
                    throw th;
                }
            }
            if (cursor2 != null) {
                cursor2.close();
            }
        } catch (Exception e3) {
            cursor2 = null;
        } catch (Throwable th2) {
            th = th2;
            cursor = null;
        }
    }

    /* renamed from: c */
    public void m782c(String str) {
        if (C0343g.f860t != null) {
            long currentTimeMillis = System.currentTimeMillis();
            String str2 = "{\"action\":\"set_tag\",\"id\":\"" + currentTimeMillis + "\", \"cid\":\"" + C0343g.f860t + "\", \"appid\":\"" + C0343g.f843c + "\", \"tags\":\"" + str + "\"}";
            C0318c m934a = C0318c.m934a();
            if (m934a != null) {
                m934a.m937a(new C0301f(currentTimeMillis, str2, (byte) 2, currentTimeMillis));
            }
            C0425d c0425d = new C0425d();
            c0425d.m1262b();
            c0425d.f1072d = "17258000";
            c0425d.f1073e = str2;
            C0472d.m1371c().m1374a(C0343g.f836a, 3, C0340f.m977a().m991e(), c0425d, false);
        }
    }

    /* renamed from: d */
    public int m783d() {
        boolean z;
        Cursor cursor;
        Cursor cursor2;
        if (!C0343g.f852l || m767a(System.currentTimeMillis()) || !m795n()) {
            return -1;
        }
        if (C0343g.f853m) {
            C0343g.f853m = !C0343g.f853m;
            C0343g.f822M = (Math.abs(new Random().nextInt() % 24) * 3600000) + System.currentTimeMillis();
        }
        C0329n.m962b();
        if (C0343g.f859s == 0) {
            ActivityC0476a.m1405a("registerReq");
            z = C0340f.m977a().m992f().m1320a(new StringBuilder().append("R-").append(C0343g.f811B).toString(), new C0427f(C0343g.f862v, C0343g.f863w, C0343g.f811B, C0343g.f843c)) >= 0;
        } else {
            z = C0340f.m977a().m992f().m1320a(new StringBuilder().append("S-").append(String.valueOf(C0343g.f859s)).toString(), m780c()) >= 0;
            if (z) {
                ActivityC0476a.m1405a("loginReq|" + C0343g.f860t);
            }
        }
        if (z) {
            return 1;
        }
        try {
            String format = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            cursor2 = C0340f.m977a().m996j().m1051a("bi", new String[]{AbstractC0194d.f416p}, new String[]{"1"}, null, null);
            if (cursor2 != null) {
                try {
                    if (cursor2.getCount() == 0) {
                        ContentValues contentValues = new ContentValues();
                        contentValues.put("loginerror_nonetwork_count", Integer.valueOf(0 + 1));
                        contentValues.put("create_time", format);
                        contentValues.put(AbstractC0194d.f416p, "1");
                        C0340f.m977a().m996j().m1052a("bi", contentValues);
                    } else {
                        int i = 0;
                        while (cursor2.moveToNext()) {
                            String string = cursor2.getString(cursor2.getColumnIndexOrThrow("create_time"));
                            String string2 = cursor2.getString(cursor2.getColumnIndexOrThrow("id"));
                            if (format.equals(string)) {
                                i = cursor2.getInt(cursor2.getColumnIndexOrThrow("loginerror_nonetwork_count"));
                                ContentValues contentValues2 = new ContentValues();
                                contentValues2.put("loginerror_nonetwork_count", Integer.valueOf(i + 1));
                                C0340f.m977a().m996j().m1053a("bi", contentValues2, new String[]{"id"}, new String[]{string2});
                            } else {
                                ContentValues contentValues3 = new ContentValues();
                                contentValues3.put(AbstractC0194d.f416p, Consts.BITYPE_UPDATE);
                                C0340f.m977a().m996j().m1053a("bi", contentValues3, new String[]{"id"}, new String[]{string2});
                                ContentValues contentValues4 = new ContentValues();
                                contentValues4.put("loginerror_nonetwork_count", Integer.valueOf(i + 1));
                                contentValues4.put("create_time", format);
                                contentValues4.put(AbstractC0194d.f416p, "1");
                                C0340f.m977a().m996j().m1052a("bi", contentValues4);
                            }
                        }
                    }
                } catch (Exception e) {
                    if (cursor2 != null) {
                        cursor2.close();
                    }
                    return 0;
                } catch (Throwable th) {
                    cursor = cursor2;
                    th = th;
                    if (cursor == null) {
                        throw th;
                    }
                    cursor.close();
                    throw th;
                }
            }
            if (cursor2 != null) {
                cursor2.close();
            }
        } catch (Exception e2) {
            cursor2 = null;
        } catch (Throwable th2) {
            th = th2;
            cursor = null;
        }
        return 0;
    }

    /* renamed from: d */
    public boolean m784d(String str) {
        PackageManager packageManager = C0343g.f849i.getPackageManager();
        Intent intent = new Intent("android.intent.action.MAIN", (Uri) null);
        intent.addCategory("android.intent.category.LAUNCHER");
        Iterator<ResolveInfo> it = packageManager.queryIntentActivities(intent, 0).iterator();
        while (it.hasNext()) {
            if (it.next().activityInfo.packageName.equals(str)) {
                return true;
            }
        }
        return false;
    }

    /* renamed from: e */
    public void m785e() {
        C0472d.m1371c().m1373a(C0343g.f836a.replaceFirst("socket", "disConnect"), 0, (AbstractC0471c) null);
    }

    /* renamed from: e */
    public boolean m786e(String str) {
        Iterator<ActivityManager.RunningAppProcessInfo> it = ((ActivityManager) C0343g.f849i.getSystemService("activity")).getRunningAppProcesses().iterator();
        while (it.hasNext()) {
            if (str.equals(it.next().processName)) {
                return true;
            }
        }
        return false;
    }

    /* renamed from: f */
    public int m787f() {
        return C0340f.m977a().m992f().m1320a("H-" + C0343g.f860t, new C0429h());
    }

    /* renamed from: g */
    public void m788g() {
        for (C0301f c0301f : C0318c.m934a().m939b()) {
            if (c0301f.m874d() + Defaults.chatLimitTime <= System.currentTimeMillis()) {
                long currentTimeMillis = System.currentTimeMillis();
                C0425d c0425d = new C0425d();
                c0425d.m1262b();
                c0425d.f1069a = (int) currentTimeMillis;
                c0425d.f1072d = "17258000";
                c0425d.f1073e = c0301f.m872b();
                c0425d.f1075g = C0343g.f860t;
                C0340f.m977a().m992f().m1320a("C-" + C0343g.f860t, c0425d);
                ActivityC0476a.m1405a("freshral|" + c0301f.m872b());
                return;
            }
        }
    }

    /* renamed from: h */
    public void m789h() {
        long currentTimeMillis = System.currentTimeMillis();
        C0425d c0425d = new C0425d();
        c0425d.m1262b();
        c0425d.f1069a = (int) currentTimeMillis;
        c0425d.f1072d = "17258000";
        c0425d.f1073e = "{\"action\":\"request_deviceid\",\"id\":\"" + currentTimeMillis + "\"}";
        c0425d.f1075g = C0343g.f860t;
        C0340f.m977a().m992f().m1320a("C-" + C0343g.f860t, c0425d);
    }

    /* renamed from: i */
    public void m790i() {
        String str;
        long j = -1;
        try {
            C0296a c0296a = new C0296a();
            j = c0296a.f671l;
            str = C0296a.m809a(c0296a);
        } catch (JSONException e) {
            str = null;
        }
        if (str != null) {
            C0318c m934a = C0318c.m934a();
            if (m934a != null) {
                m934a.m937a(new C0301f(j, str, (byte) 5, j));
            }
            C0425d c0425d = new C0425d();
            c0425d.m1262b();
            c0425d.f1069a = (int) j;
            c0425d.f1072d = "17258000";
            c0425d.f1073e = str;
            c0425d.f1075g = C0343g.f860t;
            C0340f.m977a().m992f().m1320a("C-" + C0343g.f860t, c0425d);
        }
    }

    /* renamed from: j */
    public void m791j() {
        long currentTimeMillis = System.currentTimeMillis();
        String str = "{\"action\":\"request_ca_list\",\"id\":\"" + currentTimeMillis + "\", \"appid\":\"" + C0343g.f843c + "\", \"cid\":\"" + C0343g.f860t + "\"}";
        C0425d c0425d = new C0425d();
        c0425d.m1262b();
        c0425d.f1069a = (int) currentTimeMillis;
        c0425d.f1072d = "17258000";
        c0425d.f1073e = str;
        c0425d.f1075g = C0343g.f860t;
        C0340f.m977a().m992f().m1320a("C-" + C0343g.f860t, c0425d);
    }

    /* renamed from: k */
    public long m792k() {
        return (new Random().nextInt(6) + 2) * 60000;
    }

    /* renamed from: l */
    public void m793l() {
        Intent intent = new Intent();
        intent.setAction("com.igexin.sdk.action." + C0343g.f843c);
        Bundle bundle = new Bundle();
        bundle.putInt("action", 10002);
        bundle.putString("clientid", C0343g.f860t);
        intent.putExtras(bundle);
        C0340f.m977a().m982a(intent);
        Log.d("PushService", "clientid is " + C0343g.f860t);
    }

    /* renamed from: m */
    public void m794m() {
        Intent intent = new Intent();
        intent.setAction("com.igexin.sdk.action." + C0343g.f843c);
        Bundle bundle = new Bundle();
        bundle.putInt("action", PushConsts.GET_SDKONLINESTATE);
        bundle.putBoolean("onlineState", C0343g.f854n);
        intent.putExtras(bundle);
        C0340f.m977a().m982a(intent);
    }

    /* renamed from: n */
    public boolean m795n() {
        return System.currentTimeMillis() > C0267i.f596g;
    }

    /* renamed from: o */
    public String m796o() {
        ByteArrayOutputStream byteArrayOutputStream;
        FileInputStream fileInputStream;
        ByteArrayOutputStream byteArrayOutputStream2;
        FileInputStream fileInputStream2;
        if (new File(C0343g.f831V).exists()) {
            byte[] bArr = new byte[1024];
            try {
                fileInputStream2 = new FileInputStream(C0343g.f831V);
                try {
                    ByteArrayOutputStream byteArrayOutputStream3 = new ByteArrayOutputStream();
                    while (true) {
                        try {
                            int read = fileInputStream2.read(bArr);
                            if (read == -1) {
                                break;
                            }
                            byteArrayOutputStream3.write(bArr, 0, read);
                        } catch (Exception e) {
                            byteArrayOutputStream2 = byteArrayOutputStream3;
                            if (fileInputStream2 != null) {
                                try {
                                    fileInputStream2.close();
                                } catch (Exception e2) {
                                }
                            }
                            if (byteArrayOutputStream2 != null) {
                                try {
                                    byteArrayOutputStream2.close();
                                    return null;
                                } catch (Exception e3) {
                                    return null;
                                }
                            }
                            return null;
                        } catch (Throwable th) {
                            th = th;
                            fileInputStream = fileInputStream2;
                            byteArrayOutputStream = byteArrayOutputStream3;
                            if (fileInputStream != null) {
                                try {
                                    fileInputStream.close();
                                } catch (Exception e4) {
                                }
                            }
                            if (byteArrayOutputStream == null) {
                                throw th;
                            }
                            try {
                                byteArrayOutputStream.close();
                                throw th;
                            } catch (Exception e5) {
                                throw th;
                            }
                        }
                    }
                    String str = new String(byteArrayOutputStream3.toByteArray());
                    if (fileInputStream2 != null) {
                        try {
                            fileInputStream2.close();
                        } catch (Exception e6) {
                        }
                    }
                    if (byteArrayOutputStream3 == null) {
                        return str;
                    }
                    try {
                        byteArrayOutputStream3.close();
                        return str;
                    } catch (Exception e7) {
                        return str;
                    }
                } catch (Exception e8) {
                    byteArrayOutputStream2 = null;
                } catch (Throwable th2) {
                    th = th2;
                    fileInputStream = fileInputStream2;
                    byteArrayOutputStream = null;
                }
            } catch (Exception e9) {
                byteArrayOutputStream2 = null;
                fileInputStream2 = null;
            } catch (Throwable th3) {
                th = th3;
                byteArrayOutputStream = null;
                fileInputStream = null;
            }
        }
        return null;
    }

    /* renamed from: p */
    public void m797p() {
        ArrayList arrayList = new ArrayList();
        m746a((List) arrayList);
        int size = arrayList.size();
        if (size <= 0) {
            return;
        }
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put("action", "reportapplist");
            jSONObject.put("session_last", C0343g.f859s);
            JSONArray jSONArray = new JSONArray();
            for (int i = 0; i < size; i++) {
                JSONObject jSONObject2 = new JSONObject();
                jSONObject2.put("appid", ((C0303h) arrayList.get(i)).m887c());
                jSONObject2.put(C0180c.f349e, ((C0303h) arrayList.get(i)).m883a());
                jSONObject2.put("version", ((C0303h) arrayList.get(i)).m885b());
                jSONArray.put(jSONObject2);
            }
            jSONObject.put("applist", jSONArray);
        } catch (JSONException e) {
        }
        byte[] m1465b = C0493a.m1465b(jSONObject.toString().getBytes());
        if (m1465b != null) {
            C0472d.m1371c().m1445a((AbstractC0487d) new C0450c(new C0334a(C0343g.m1023a(), m1465b)), false, true);
            m749f(m798q());
            ActivityC0476a.m1405a("reportapplist");
        }
    }

    /* renamed from: q */
    public String m798q() {
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        m746a((List) arrayList2);
        int size = arrayList2.size();
        if (size > 0) {
            for (int i = 0; i < size; i++) {
                arrayList.add(((C0303h) arrayList2.get(i)).m887c());
            }
        }
        return arrayList.toString();
    }

    /* renamed from: r */
    public boolean m799r() {
        boolean z;
        boolean z2;
        boolean z3;
        boolean z4;
        boolean z5;
        String packageName = C0343g.f849i.getApplicationContext().getPackageName();
        try {
            ServiceInfo[] serviceInfoArr = C0343g.f849i.getPackageManager().getPackageInfo(packageName, 4).services;
            if (serviceInfoArr != null) {
                boolean z6 = false;
                for (ServiceInfo serviceInfo : serviceInfoArr) {
                    try {
                        if (serviceInfo.name.indexOf("DownloadService") != -1) {
                            z6 = true;
                        }
                    } catch (PackageManager.NameNotFoundException e) {
                        z = false;
                        z2 = false;
                        z3 = z6;
                    }
                }
                z4 = z6;
            } else {
                z4 = false;
            }
            try {
                ProviderInfo[] providerInfoArr = C0343g.f849i.getPackageManager().getPackageInfo(packageName, 8).providers;
                if (providerInfoArr != null) {
                    boolean z7 = false;
                    for (ProviderInfo providerInfo : providerInfoArr) {
                        try {
                            if (providerInfo.name.indexOf("DownloadProvider") != -1) {
                                z7 = true;
                            }
                        } catch (PackageManager.NameNotFoundException e2) {
                            z = false;
                            z3 = z4;
                            z2 = z7;
                        }
                    }
                    z5 = z7;
                } else {
                    z5 = false;
                }
                try {
                    ActivityInfo[] activityInfoArr = C0343g.f849i.getPackageManager().getPackageInfo(packageName, 2).receivers;
                    if (activityInfoArr != null) {
                        boolean z8 = false;
                        for (ActivityInfo activityInfo : activityInfoArr) {
                            try {
                                if (activityInfo.name.indexOf("DownloadReceiver") != -1) {
                                    z8 = true;
                                }
                            } catch (PackageManager.NameNotFoundException e3) {
                                z = z8;
                                boolean z9 = z5;
                                z3 = z4;
                                z2 = z9;
                            }
                        }
                        z = z8;
                    } else {
                        z = false;
                    }
                    boolean z10 = z5;
                    z3 = z4;
                    z2 = z10;
                } catch (PackageManager.NameNotFoundException e4) {
                    z = false;
                    boolean z11 = z5;
                    z3 = z4;
                    z2 = z11;
                }
            } catch (PackageManager.NameNotFoundException e5) {
                z = false;
                z3 = z4;
                z2 = false;
            }
        } catch (PackageManager.NameNotFoundException e6) {
            z = false;
            z2 = false;
            z3 = false;
        }
        return z3 && z2 && z;
    }

    /* renamed from: s */
    public void m800s() {
        C0340f.m977a().m996j().m1054a("message", "createtime <= " + (System.currentTimeMillis() - 604800000));
    }

    /* renamed from: t */
    public void m801t() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String format = simpleDateFormat.format(new Date());
        File file = new File("/sdcard/libs/");
        String str = C0343g.f847g;
        if (str == null) {
            str = "unknowPacageName";
        }
        if (file.exists()) {
            String[] list = file.list();
            int length = list.length;
            for (int i = 0; i < length; i++) {
                int length2 = list[i].length();
                if (list[i].startsWith(str) && list[i].endsWith(".log") && length2 > str.length() + 14 && str.equals(list[i].substring(0, length2 - 15))) {
                    try {
                        if (Math.abs((simpleDateFormat.parse(format).getTime() - simpleDateFormat.parse(list[i].substring(str.length() + 1, length2 - 4)).getTime()) / Consts.TIME_24HOUR) > 6) {
                            File file2 = new File("/sdcard/libs/" + list[i]);
                            if (file2.exists()) {
                                file2.delete();
                            }
                        }
                    } catch (Exception e) {
                    }
                }
            }
        }
    }

    /* renamed from: u */
    public void m802u() {
        if (m742A() > 0) {
            ArrayList arrayList = new ArrayList();
            Iterator it = C0343g.f833X.entrySet().iterator();
            while (it.hasNext()) {
                String str = (String) ((Map.Entry) it.next()).getKey();
                C0300e c0300e = (C0300e) C0343g.f833X.get(str);
                if (c0300e != null && c0300e.m868j() == C0270a.f630n) {
                    String m858d = c0300e.m858d();
                    Map m869k = c0300e.m869k();
                    if (m869k == null) {
                        return;
                    }
                    if (!m869k.containsKey("endTime") || Long.valueOf((String) m869k.get("endTime")).longValue() >= System.currentTimeMillis()) {
                        if (m869k.containsKey("wifi")) {
                            int intValue = Integer.valueOf((String) m869k.get("wifi")).intValue();
                            m805x();
                            if (intValue == C0343g.f857q) {
                            }
                        }
                        if (m869k.containsKey("screenOn")) {
                            int intValue2 = Integer.valueOf((String) m869k.get("screenOn")).intValue();
                            m804w();
                            if (intValue2 == C0343g.f858r) {
                            }
                        }
                        if (m869k.containsKey("ssid")) {
                            String str2 = (String) m869k.get("ssid");
                            m806y();
                            if (C0343g.f838ab.contains(str2)) {
                            }
                        }
                        if (!m869k.containsKey("startTime") || Long.valueOf((String) m869k.get("startTime")).longValue() <= System.currentTimeMillis()) {
                            m743a().m762a(m858d, c0300e.m851b(), C0343g.f843c, C0343g.f847g);
                            m744a(C0270a.f631o, m858d, str);
                            arrayList.add(str);
                        }
                    } else {
                        m744a(C0270a.f632p, m858d, str);
                        arrayList.add(str);
                    }
                }
            }
            m747b(arrayList);
        }
    }

    /* renamed from: v */
    public boolean m803v() {
        long currentTimeMillis = System.currentTimeMillis();
        if (C0343g.f820K <= 0) {
            C0343g.f820K = currentTimeMillis - 60000;
            return true;
        }
        if (currentTimeMillis - C0343g.f820K > 60000) {
            C0343g.f820K = currentTimeMillis;
            return true;
        }
        ActivityC0476a.m1406a("CoreAction", "--------checkConditionStatus only execute once in one minute...--------");
        return false;
    }

    /* renamed from: w */
    public void m804w() {
        if (((PowerManager) C0343g.f849i.getSystemService("power")).isScreenOn()) {
            C0343g.f858r = 1;
        } else {
            C0343g.f858r = 0;
        }
    }

    /* renamed from: x */
    public void m805x() {
        NetworkInfo.State state = ((ConnectivityManager) C0343g.f849i.getSystemService("connectivity")).getNetworkInfo(1).getState();
        if (state == NetworkInfo.State.CONNECTED || state == NetworkInfo.State.CONNECTING) {
            C0343g.f857q = 1;
        } else {
            C0343g.f857q = 0;
        }
    }

    /* renamed from: y */
    public void m806y() {
        ArrayList arrayList = new ArrayList();
        List<ScanResult> scanResults = ((WifiManager) C0343g.f849i.getSystemService("wifi")).getScanResults();
        if (scanResults != null) {
            for (int i = 0; i < scanResults.size(); i++) {
                arrayList.add(scanResults.get(i).SSID);
            }
            if (arrayList.size() > 0) {
                C0343g.f838ab.clear();
                C0343g.f838ab = arrayList;
            }
        }
    }

    /* renamed from: z */
    public void m807z() {
        Map m954c;
        if (!C0267i.f610u || (m954c = C0321f.m940a().m954c()) == null || m954c.size() <= 0) {
            return;
        }
        for (String str : m954c.keySet()) {
            String str2 = (String) m954c.get(str);
            try {
                Intent intent = new Intent();
                intent.setClassName(str, str2);
                C0343g.f849i.startService(intent);
            } catch (Exception e) {
            }
        }
    }
}
