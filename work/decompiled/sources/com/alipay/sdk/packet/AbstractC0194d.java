package com.alipay.sdk.packet;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.text.TextUtils;
import android.widget.TextView;
import com.alipay.sdk.cons.C0178a;
import com.alipay.sdk.cons.C0179b;
import com.alipay.sdk.data.C0183c;
import com.alipay.sdk.net.C0189a;
import com.alipay.sdk.sys.C0204b;
import com.alipay.sdk.tid.C0206b;
import com.alipay.sdk.util.C0207a;
import com.alipay.sdk.util.C0208b;
import com.alipay.sdk.util.C0215i;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.http.Header;
import org.apache.http.HttpResponse;
import org.apache.http.message.BasicHeader;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.alipay.sdk.packet.d */
/* loaded from: classes.dex */
public abstract class AbstractC0194d {

    /* renamed from: a */
    public static final String f401a = "msp-gzip";

    /* renamed from: b */
    public static final String f402b = "Msp-Param";

    /* renamed from: c */
    public static final String f403c = "Operation-Type";

    /* renamed from: d */
    public static final String f404d = "content-type";

    /* renamed from: e */
    public static final String f405e = "Version";

    /* renamed from: f */
    public static final String f406f = "AppId";

    /* renamed from: g */
    public static final String f407g = "des-mode";

    /* renamed from: h */
    public static final String f408h = "namespace";

    /* renamed from: i */
    public static final String f409i = "api_name";

    /* renamed from: j */
    public static final String f410j = "api_version";

    /* renamed from: k */
    public static final String f411k = "data";

    /* renamed from: l */
    public static final String f412l = "params";

    /* renamed from: m */
    public static final String f413m = "public_key";

    /* renamed from: n */
    public static final String f414n = "device";

    /* renamed from: o */
    public static final String f415o = "action";

    /* renamed from: p */
    public static final String f416p = "type";

    /* renamed from: q */
    public static final String f417q = "method";

    /* renamed from: t */
    private static C0189a f418t;

    /* renamed from: r */
    protected boolean f419r = true;

    /* renamed from: s */
    protected boolean f420s = true;

    /* renamed from: a */
    protected abstract JSONObject mo399a() throws JSONException;

    /* renamed from: a */
    protected List<Header> mo398a(boolean z, String str) {
        ArrayList arrayList = new ArrayList();
        arrayList.add(new BasicHeader(f401a, String.valueOf(z)));
        arrayList.add(new BasicHeader(f403c, "alipay.msp.cashier.dispatch.bytes"));
        arrayList.add(new BasicHeader(f404d, "application/octet-stream"));
        arrayList.add(new BasicHeader(f405e, "2.0"));
        arrayList.add(new BasicHeader(f406f, "TAOBAO"));
        arrayList.add(new BasicHeader(f402b, C0191a.m371a(str)));
        arrayList.add(new BasicHeader(f407g, "CBC"));
        return arrayList;
    }

    /* renamed from: b */
    protected String mo400b() {
        return "4.9.0";
    }

    /* renamed from: c */
    protected String mo401c() throws JSONException {
        HashMap hashMap = new HashMap();
        hashMap.put(f414n, Build.MODEL);
        hashMap.put("namespace", "com.alipay.mobilecashier");
        hashMap.put(f409i, "com.alipay.mcpay");
        hashMap.put(f410j, mo400b());
        return m387a((HashMap<String, String>) hashMap, (HashMap<String, String>) new HashMap());
    }

    /* renamed from: a */
    public static JSONObject m389a(String str, String str2) throws JSONException {
        JSONObject jSONObject = new JSONObject();
        JSONObject jSONObject2 = new JSONObject();
        jSONObject2.put(f416p, str);
        jSONObject2.put(f417q, str2);
        jSONObject.put("action", jSONObject2);
        return jSONObject;
    }

    /* renamed from: a */
    protected String mo397a(String str, JSONObject jSONObject) {
        String str2;
        String str3;
        C0204b m426a = C0204b.m426a();
        C0206b m445a = C0206b.m445a();
        JSONObject m464a = C0208b.m464a(new JSONObject(), jSONObject);
        try {
            m464a.put(C0179b.f337c, m445a.f452a);
            C0183c m317a = C0183c.m317a();
            Context context = C0204b.m426a().f447a;
            C0207a m454a = C0207a.m454a(context);
            if (TextUtils.isEmpty(m317a.f376a)) {
                String m491a = C0215i.m491a();
                String m497b = C0215i.m497b();
                String m503d = C0215i.m503d(context);
                String str4 = C0178a.f320a;
                m317a.f376a = "Msp/15.0.4 (" + m491a + ";" + m497b + ";" + m503d + ";" + str4.substring(0, str4.indexOf("://")) + ";" + C0215i.m505e(context) + ";" + Float.toString(new TextView(context).getTextSize());
            }
            String m477a = C0207a.m456b(context).m477a();
            String m461a = m454a.m461a();
            String m462b = m454a.m462b();
            Context context2 = C0204b.m426a().f447a;
            SharedPreferences sharedPreferences = context2.getSharedPreferences("virtualImeiAndImsi", 0);
            String string = sharedPreferences.getString("virtual_imsi", null);
            if (TextUtils.isEmpty(string)) {
                if (TextUtils.isEmpty(C0206b.m445a().f452a)) {
                    String m432c = C0204b.m426a().m432c();
                    str2 = TextUtils.isEmpty(m432c) ? C0183c.m321b() : m432c.substring(3, 18);
                } else {
                    str2 = C0207a.m454a(context2).m461a();
                }
                sharedPreferences.edit().putString("virtual_imsi", str2).commit();
            } else {
                str2 = string;
            }
            Context context3 = C0204b.m426a().f447a;
            SharedPreferences sharedPreferences2 = context3.getSharedPreferences("virtualImeiAndImsi", 0);
            String string2 = sharedPreferences2.getString("virtual_imei", null);
            if (TextUtils.isEmpty(string2)) {
                str3 = TextUtils.isEmpty(C0206b.m445a().f452a) ? C0183c.m321b() : C0207a.m454a(context3).m462b();
                sharedPreferences2.edit().putString("virtual_imei", str3).commit();
            } else {
                str3 = string2;
            }
            if (m445a != null) {
                m317a.f378c = m445a.f453b;
            }
            String replace = Build.MANUFACTURER.replace(";", " ");
            String replace2 = Build.MODEL.replace(";", " ");
            boolean m428b = C0204b.m428b();
            String m463c = m454a.m463c();
            WifiInfo connectionInfo = ((WifiManager) context.getSystemService("wifi")).getConnectionInfo();
            String ssid = connectionInfo != null ? connectionInfo.getSSID() : "-1";
            WifiInfo connectionInfo2 = ((WifiManager) context.getSystemService("wifi")).getConnectionInfo();
            String bssid = connectionInfo2 != null ? connectionInfo2.getBSSID() : "00";
            StringBuilder sb = new StringBuilder();
            sb.append(m317a.f376a).append(";").append(m477a).append(";").append("-1;-1").append(";").append("1").append(";").append(m461a).append(";").append(m462b).append(";").append(m317a.f378c).append(";").append(replace).append(";").append(replace2).append(";").append(m428b).append(";").append(m463c).append(";-1;-1;").append(m317a.f377b).append(";").append(str2).append(";").append(str3).append(";").append(ssid).append(";").append(bssid);
            if (m445a != null) {
                HashMap hashMap = new HashMap();
                hashMap.put(C0179b.f337c, m445a.f452a);
                hashMap.put(C0179b.f341g, C0204b.m426a().m432c());
                String m319a = C0183c.m319a(context, hashMap);
                if (!TextUtils.isEmpty(m319a)) {
                    sb.append(";").append(m319a);
                }
            }
            sb.append(")");
            m464a.put(C0179b.f336b, sb.toString());
            m464a.put(C0179b.f339e, C0215i.m498b(m426a.f447a));
            m464a.put(C0179b.f340f, C0215i.m495a(m426a.f447a));
            m464a.put(C0179b.f338d, str);
            m464a.put(C0179b.f342h, C0178a.f322c);
            m464a.put(C0179b.f341g, m426a.m432c());
            m464a.put(C0179b.f344j, m445a.f453b);
        } catch (Throwable th) {
        }
        return m464a.toString();
    }

    /* renamed from: a */
    private static boolean m391a(HttpResponse httpResponse) {
        String str;
        String name;
        if (httpResponse == null) {
            str = null;
        } else {
            Header[] allHeaders = httpResponse.getAllHeaders();
            if (allHeaders != null && allHeaders.length > 0) {
                for (Header header : allHeaders) {
                    if (header != null && (name = header.getName()) != null && name.equalsIgnoreCase(f401a)) {
                        str = header.getValue();
                        break;
                    }
                }
            }
            str = null;
        }
        return Boolean.valueOf(str).booleanValue();
    }

    /* renamed from: a */
    private static String m388a(HttpResponse httpResponse, String str) {
        String name;
        if (httpResponse == null || str == null) {
            return null;
        }
        Header[] allHeaders = httpResponse.getAllHeaders();
        if (allHeaders != null && allHeaders.length > 0) {
            for (Header header : allHeaders) {
                if (header != null && (name = header.getName()) != null && name.equalsIgnoreCase(str)) {
                    return header.getValue();
                }
            }
        }
        return null;
    }

    /* renamed from: a */
    protected static String m387a(HashMap<String, String> hashMap, HashMap<String, String> hashMap2) throws JSONException {
        JSONObject jSONObject = new JSONObject();
        JSONObject jSONObject2 = new JSONObject();
        if (hashMap != null) {
            for (Map.Entry<String, String> entry : hashMap.entrySet()) {
                jSONObject2.put(entry.getKey(), entry.getValue());
            }
        }
        if (hashMap2 != null) {
            JSONObject jSONObject3 = new JSONObject();
            for (Map.Entry<String, String> entry2 : hashMap2.entrySet()) {
                jSONObject3.put(entry2.getKey(), entry2.getValue());
            }
            jSONObject2.put("params", jSONObject3);
        }
        jSONObject.put(f411k, jSONObject2);
        return jSONObject.toString();
    }

    /* renamed from: a */
    private static boolean m390a(String str) {
        JSONObject jSONObject;
        if (TextUtils.isEmpty(str)) {
            return false;
        }
        try {
            jSONObject = new JSONObject(str).getJSONObject(f411k);
        } catch (JSONException e) {
        }
        if (!jSONObject.has("params")) {
            return false;
        }
        String optString = jSONObject.getJSONObject("params").optString(f413m, null);
        if (!TextUtils.isEmpty(optString)) {
            C0204b.m426a();
            C0183c.m317a().m329a(optString);
            return true;
        }
        return false;
    }

    /* renamed from: b */
    private static C0189a m392b(Context context, String str) {
        if (f418t == null) {
            f418t = new C0189a(context, str);
        } else if (!TextUtils.equals(str, f418t.f392b)) {
            f418t.f392b = str;
        }
        return f418t;
    }

    /* renamed from: a */
    public final C0192b m394a(Context context) throws Throwable {
        return m396a(context, "", C0178a.f320a, true);
    }

    /* renamed from: a */
    public C0192b mo395a(Context context, String str) throws Throwable {
        return m396a(context, str, C0178a.f320a, true);
    }

    /* renamed from: a */
    private C0192b m386a(Context context, String str, String str2) throws Throwable {
        return m396a(context, str, str2, true);
    }

    /* renamed from: a */
    protected final C0192b m396a(Context context, String str, String str2, boolean z) throws Throwable {
        String str3 = "PacketTask::request url >" + str2;
        C0195e c0195e = new C0195e(this.f420s);
        C0193c m409a = c0195e.m409a(new C0192b(mo401c(), mo397a(str, mo399a())), this.f419r);
        if (f418t == null) {
            f418t = new C0189a(context, str2);
        } else if (!TextUtils.equals(str2, f418t.f392b)) {
            f418t.f392b = str2;
        }
        HttpResponse m355a = f418t.m355a(m409a.f400b, mo398a(m409a.f399a, str));
        C0192b m408a = c0195e.m408a(new C0193c(m391a(m355a), m393b(m355a)));
        if (m408a != null && m390a(m408a.f397a) && z) {
            return m396a(context, str, str2, false);
        }
        return m408a;
    }

    /* renamed from: b */
    private static byte[] m393b(HttpResponse httpResponse) throws IllegalStateException, IOException {
        InputStream inputStream;
        ByteArrayOutputStream byteArrayOutputStream;
        byte[] bArr = new byte[1024];
        try {
            inputStream = httpResponse.getEntity().getContent();
            try {
                byteArrayOutputStream = new ByteArrayOutputStream();
                while (true) {
                    try {
                        int read = inputStream.read(bArr);
                        if (read == -1) {
                            break;
                        }
                        byteArrayOutputStream.write(bArr, 0, read);
                    } catch (Throwable th) {
                        th = th;
                        if (inputStream != null) {
                            try {
                                inputStream.close();
                            } catch (Exception e) {
                            }
                        }
                        if (byteArrayOutputStream != null) {
                            try {
                                byteArrayOutputStream.close();
                                throw th;
                            } catch (Exception e2) {
                                throw th;
                            }
                        }
                        throw th;
                    }
                }
                byte[] byteArray = byteArrayOutputStream.toByteArray();
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (Exception e3) {
                    }
                }
                try {
                    byteArrayOutputStream.close();
                } catch (Exception e4) {
                }
                return byteArray;
            } catch (Throwable th2) {
                th = th2;
                byteArrayOutputStream = null;
            }
        } catch (Throwable th3) {
            th = th3;
            inputStream = null;
            byteArrayOutputStream = null;
        }
    }
}
