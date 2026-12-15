package com.alipay.sdk.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import com.alipay.sdk.app.statistic.C0158a;
import com.alipay.sdk.app.statistic.C0160c;
import com.alipay.sdk.cons.C0179b;
import com.alipay.sdk.cons.C0180c;
import com.alipay.sdk.data.C0181a;
import com.alipay.sdk.data.C0183c;
import com.alipay.sdk.packet.impl.C0198c;
import com.alipay.sdk.packet.impl.C0200e;
import com.alipay.sdk.protocol.C0202b;
import com.alipay.sdk.protocol.EnumC0201a;
import com.alipay.sdk.sys.C0203a;
import com.alipay.sdk.sys.C0204b;
import com.alipay.sdk.tid.C0205a;
import com.alipay.sdk.tid.C0206b;
import com.alipay.sdk.util.C0207a;
import com.alipay.sdk.util.C0211e;
import com.alipay.sdk.util.C0215i;
import com.alipay.sdk.widget.C0216a;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import javax.microedition.midlet.MIDlet;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class PayTask {

    /* renamed from: a */
    static final Object f194a = C0211e.class;

    /* renamed from: h */
    private static ConcurrentHashMap<String, String> f195h = new ConcurrentHashMap<>();

    /* renamed from: b */
    private Activity f196b;

    /* renamed from: c */
    private C0216a f197c;

    /* renamed from: d */
    private String f198d = "wappaygw.alipay.com/service/rest.htm";

    /* renamed from: e */
    private String f199e = "mclient.alipay.com/service/rest.htm";

    /* renamed from: f */
    private String f200f = "mclient.alipay.com/home/exterfaceAssign.htm";

    /* renamed from: g */
    private Map<String, C0142a> f201g = new HashMap();

    public PayTask(Activity activity) {
        this.f196b = activity;
        C0204b m426a = C0204b.m426a();
        Activity activity2 = this.f196b;
        C0183c.m317a();
        m426a.m431a(activity2);
        C0158a.m240a(activity);
        this.f197c = new C0216a(activity, C0216a.f495b);
    }

    public synchronized String pay(String str, boolean z) {
        String str2;
        if (z) {
            m222b();
        }
        str2 = "";
        try {
            try {
                str2 = m217a(str);
            } catch (Throwable th) {
                C0181a.m310b().m315a(this.f196b);
                m223c();
                C0158a.m241a(this.f196b, str);
            }
        } finally {
            C0181a.m310b().m315a(this.f196b);
            m223c();
            C0158a.m241a(this.f196b, str);
        }
        return str2;
    }

    public synchronized String fetchOrderInfoFromH5PayUrl(String str) {
        String str2;
        if (!TextUtils.isEmpty(str)) {
            String trim = str.trim();
            if (trim.startsWith(MIDlet.PROTOCOL_HTTPS + this.f198d) || trim.startsWith(MIDlet.PROTOCOL_HTTP + this.f198d)) {
                String trim2 = trim.replaceFirst("(http|https)://" + this.f198d + "\\?", "").trim();
                if (!TextUtils.isEmpty(trim2)) {
                    str2 = "_input_charset=\"utf-8\"&ordertoken=\"" + C0215i.m492a("<request_token>", "</request_token>", C0215i.m494a(trim2).get("req_data")) + "\"&pay_channel_id=\"alipay_sdk\"";
                }
            }
            if (trim.startsWith(MIDlet.PROTOCOL_HTTPS + this.f199e) || trim.startsWith(MIDlet.PROTOCOL_HTTP + this.f199e)) {
                String trim3 = trim.replaceFirst("(http|https)://" + this.f199e + "\\?", "").trim();
                if (!TextUtils.isEmpty(trim3)) {
                    str2 = "_input_charset=\"utf-8\"&ordertoken=\"" + C0215i.m492a("<request_token>", "</request_token>", C0215i.m494a(trim3).get("req_data")) + "\"&pay_channel_id=\"alipay_sdk\"";
                }
            }
            if ((trim.startsWith(MIDlet.PROTOCOL_HTTPS + this.f200f) || trim.startsWith(MIDlet.PROTOCOL_HTTP + this.f200f)) && trim.contains("alipay.wap.create.direct.pay.by.user") && !TextUtils.isEmpty(trim.replaceFirst("(http|https)://" + this.f200f + "\\?", "").trim())) {
                try {
                    JSONObject jSONObject = new JSONObject();
                    jSONObject.put("url", str);
                    jSONObject.put("bizcontext", new C0203a(this.f196b).m425a("sdk_pay_channle", "h5Tonative"));
                    str2 = "new_external_info==" + jSONObject.toString();
                } catch (Throwable th) {
                }
            }
            if (Pattern.compile("^(http|https)://(maliprod\\.alipay\\.com\\/w\\/trade_pay\\.do.?|mali\\.alipay\\.com\\/w\\/trade_pay\\.do.?|mclient\\.alipay\\.com\\/w\\/trade_pay\\.do.?)").matcher(str).find()) {
                String m492a = C0215i.m492a("?", "", str);
                if (!TextUtils.isEmpty(m492a)) {
                    Map<String, String> m494a = C0215i.m494a(m492a);
                    StringBuilder sb = new StringBuilder();
                    if (m220a(false, true, C0160c.f251q, sb, m494a, C0160c.f251q, "alipay_trade_no")) {
                        m220a(true, false, "pay_phase_id", sb, m494a, "payPhaseId", "pay_phase_id", "out_relation_id");
                        sb.append("&biz_sub_type=\"TRADE\"");
                        sb.append("&biz_type=\"trade\"");
                        String str3 = m494a.get("app_name");
                        if (TextUtils.isEmpty(str3) && !TextUtils.isEmpty(m494a.get("cid"))) {
                            str3 = "ali1688";
                        } else if (TextUtils.isEmpty(str3) && (!TextUtils.isEmpty(m494a.get("sid")) || !TextUtils.isEmpty(m494a.get("s_id")))) {
                            str3 = "tb";
                        }
                        sb.append("&app_name=\"" + str3 + C0203a.f436e);
                        if (m220a(true, true, "extern_token", sb, m494a, "extern_token", "cid", "sid", "s_id")) {
                            m220a(true, false, "appenv", sb, m494a, "appenv");
                            sb.append("&pay_channel_id=\"alipay_sdk\"");
                            C0142a c0142a = new C0142a(this, (byte) 0);
                            c0142a.f202a = m494a.get("return_url");
                            c0142a.f203b = m494a.get("pay_order_id");
                            this.f201g.put(sb.toString(), c0142a);
                            str2 = sb.toString();
                        } else {
                            str2 = "";
                        }
                    }
                }
            }
        }
        str2 = "";
        return str2;
    }

    /* renamed from: com.alipay.sdk.app.PayTask$a */
    private class C0142a {

        /* renamed from: a */
        String f202a;

        /* renamed from: b */
        String f203b;

        private C0142a() {
            this.f202a = "";
            this.f203b = "";
        }

        /* synthetic */ C0142a(PayTask payTask, byte b) {
            this();
        }

        /* renamed from: a */
        private String m224a() {
            return this.f202a;
        }

        /* renamed from: a */
        private void m225a(String str) {
            this.f202a = str;
        }

        /* renamed from: b */
        private String m226b() {
            return this.f203b;
        }

        /* renamed from: b */
        private void m227b(String str) {
            this.f203b = str;
        }
    }

    /* renamed from: a */
    private static boolean m220a(boolean z, boolean z2, String str, StringBuilder sb, Map<String, String> map, String... strArr) {
        String str2;
        int length = strArr.length;
        int i = 0;
        while (true) {
            if (i >= length) {
                str2 = "";
                break;
            }
            String str3 = strArr[i];
            if (TextUtils.isEmpty(map.get(str3))) {
                i++;
            } else {
                str2 = map.get(str3);
                break;
            }
        }
        if (TextUtils.isEmpty(str2)) {
            if (z2) {
                return false;
            }
        } else if (z) {
            sb.append(C0203a.f433b).append(str).append("=\"").append(str2).append(C0203a.f436e);
        } else {
            sb.append(str).append("=\"").append(str2).append(C0203a.f436e);
        }
        return true;
    }

    /* JADX WARN: Removed duplicated region for block: B:43:0x0122 A[Catch: Throwable -> 0x00ce, all -> 0x0133, TryCatch #1 {, blocks: (B:4:0x000a, B:6:0x000f, B:8:0x0024, B:10:0x005d, B:12:0x0065, B:13:0x0070, B:15:0x0078, B:20:0x0086, B:23:0x008e, B:25:0x009e, B:27:0x00a8, B:29:0x00b0, B:30:0x00b5, B:31:0x00bc, B:32:0x00d0, B:34:0x00de, B:36:0x00ec, B:38:0x00fa, B:40:0x010e, B:41:0x011c, B:43:0x0122, B:44:0x0128, B:46:0x0136, B:48:0x0140), top: B:3:0x000a }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public synchronized com.alipay.sdk.util.H5PayResultModel h5Pay(java.lang.String r10, boolean r11) {
        /*
            Method dump skipped, instructions count: 338
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.alipay.sdk.app.PayTask.h5Pay(java.lang.String, boolean):com.alipay.sdk.util.H5PayResultModel");
    }

    /* renamed from: a */
    private static String m218a(String str, String str2) {
        String str3 = str2 + "={";
        return str.substring(str3.length() + str.indexOf(str3), str.lastIndexOf("}"));
    }

    /* renamed from: a */
    private C0211e.a m215a() {
        return new C0155m(this);
    }

    /* renamed from: b */
    private void m222b() {
        if (this.f197c != null) {
            this.f197c.m517a();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: c */
    public void m223c() {
        if (this.f197c != null) {
            this.f197c.m518b();
        }
    }

    /* renamed from: a */
    private String m217a(String str) {
        String m424a = new C0203a(this.f196b).m424a(str);
        synchronized (f195h) {
            if (!TextUtils.isEmpty(f195h.get(str))) {
                EnumC0157o m235a = EnumC0157o.m235a(EnumC0157o.DOUBLE_REQUEST.m238a());
                return C0156n.m230a(m235a.m238a(), m235a.m239b(), "");
            }
            f195h.put(str, "true");
            if (m424a.contains("paymethod=\"expressGateway\"")) {
                String m221b = m221b(m424a);
                f195h.remove(str);
                return m221b;
            }
            if (C0215i.m498b(this.f196b)) {
                C0211e c0211e = new C0211e(this.f196b, new C0155m(this));
                String m482a = c0211e.m482a(m424a);
                c0211e.m483a();
                if (TextUtils.equals(m482a, C0211e.f479a)) {
                    String m221b2 = m221b(m424a);
                    f195h.remove(str);
                    return m221b2;
                }
                if (TextUtils.isEmpty(m482a)) {
                    String m229a = C0156n.m229a();
                    f195h.remove(str);
                    return m229a;
                }
                f195h.remove(str);
                return m482a;
            }
            String m221b3 = m221b(m424a);
            f195h.remove(str);
            return m221b3;
        }
    }

    public String getVersion() {
        return "15.0.4";
    }

    public boolean checkAccountIfExist() {
        C0204b m426a = C0204b.m426a();
        Activity activity = this.f196b;
        C0183c.m317a();
        m426a.m431a(activity);
        try {
            return new C0198c().m394a(this.f196b).m381a().optBoolean("hasAccount", false);
        } catch (Throwable th) {
            return false;
        }
    }

    /* renamed from: b */
    private String m221b(String str) {
        EnumC0157o enumC0157o;
        m222b();
        try {
            try {
                List<C0202b> m412a = C0202b.m412a(new C0200e().mo395a(this.f196b, str).m381a().optJSONObject(C0180c.f347c).optJSONObject(C0180c.f348d));
                for (int i = 0; i < m412a.size(); i++) {
                    if (m412a.get(i).f429a == EnumC0201a.Update) {
                        String[] strArr = m412a.get(i).f430b;
                        if (strArr.length == 3 && TextUtils.equals(C0179b.f337c, strArr[0])) {
                            Context context = C0204b.m426a().f447a;
                            C0206b m445a = C0206b.m445a();
                            if (!TextUtils.isEmpty(strArr[1]) && !TextUtils.isEmpty(strArr[2])) {
                                m445a.f452a = strArr[1];
                                m445a.f453b = strArr[2];
                                C0205a c0205a = new C0205a(context);
                                try {
                                    c0205a.m442a(C0207a.m454a(context).m461a(), C0207a.m454a(context).m462b(), m445a.f452a, m445a.f453b);
                                } catch (Exception e) {
                                } finally {
                                    c0205a.close();
                                }
                            }
                        }
                    }
                }
                m223c();
                for (int i2 = 0; i2 < m412a.size(); i2++) {
                    if (m412a.get(i2).f429a == EnumC0201a.WapPay) {
                        return m216a(m412a.get(i2));
                    }
                }
                m223c();
                enumC0157o = null;
            } catch (IOException e2) {
                EnumC0157o m235a = EnumC0157o.m235a(EnumC0157o.NETWORK_ERROR.m238a());
                C0158a.m244a(C0160c.f235a, e2);
                m223c();
                enumC0157o = m235a;
            } catch (Throwable th) {
                C0158a.m243a(C0160c.f236b, C0160c.f242h, th);
                m223c();
                enumC0157o = null;
            }
            if (enumC0157o == null) {
                enumC0157o = EnumC0157o.m235a(EnumC0157o.FAILED.m238a());
            }
            return C0156n.m230a(enumC0157o.m238a(), enumC0157o.m239b(), "");
        } finally {
            m223c();
        }
    }

    /* renamed from: a */
    private String m216a(C0202b c0202b) {
        String[] strArr = c0202b.f430b;
        Intent intent = new Intent(this.f196b, (Class<?>) H5PayActivity.class);
        Bundle bundle = new Bundle();
        bundle.putString("url", strArr[0]);
        if (strArr.length == 2) {
            bundle.putString("cookie", strArr[1]);
        }
        intent.putExtras(bundle);
        this.f196b.startActivity(intent);
        synchronized (f194a) {
            try {
                f194a.wait();
            } catch (InterruptedException e) {
                return C0156n.m229a();
            }
        }
        String str = C0156n.f220a;
        if (TextUtils.isEmpty(str)) {
            return C0156n.m229a();
        }
        return str;
    }
}
