package com.alipay.sdk.app.statistic;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.text.TextUtils;
import com.alipay.sdk.cons.C0178a;
import com.alipay.sdk.sys.C0203a;
import com.alipay.sdk.sys.C0204b;
import com.alipay.sdk.tid.C0206b;
import com.alipay.sdk.util.C0207a;
import com.alipay.security.mobile.module.deviceinfo.constant.C0249a;
import java.text.SimpleDateFormat;
import java.util.Date;

/* renamed from: com.alipay.sdk.app.statistic.c */
/* loaded from: classes.dex */
public final class C0160c {

    /* renamed from: a */
    public static final String f235a = "net";

    /* renamed from: b */
    public static final String f236b = "biz";

    /* renamed from: c */
    public static final String f237c = "cp";

    /* renamed from: d */
    public static final String f238d = "H5PayNetworkError";

    /* renamed from: e */
    public static final String f239e = "H5AuthNetworkError";

    /* renamed from: f */
    public static final String f240f = "SSLPayError";

    /* renamed from: g */
    public static final String f241g = "SSLAUTHError";

    /* renamed from: h */
    public static final String f242h = "H5PayDataAnalysisError";

    /* renamed from: i */
    public static final String f243i = "H5AuthDataAnalysisError";

    /* renamed from: j */
    public static final String f244j = "ClientSignError";

    /* renamed from: k */
    public static final String f245k = "ClientBindFailed";

    /* renamed from: l */
    public static final String f246l = "TriDesEncryptError";

    /* renamed from: m */
    public static final String f247m = "TriDesDecryptError";

    /* renamed from: n */
    public static final String f248n = "ClientBindException";

    /* renamed from: o */
    public static final String f249o = "partner";

    /* renamed from: p */
    public static final String f250p = "out_trade_no";

    /* renamed from: q */
    public static final String f251q = "trade_no";

    /* renamed from: s */
    String f254s;

    /* renamed from: t */
    String f255t;

    /* renamed from: w */
    String f258w;

    /* renamed from: z */
    String f261z = "";

    /* renamed from: r */
    String f253r = String.format("123456789,%s", new SimpleDateFormat("yyyy-MM-dd-HH:mm:ss").format(new Date()));

    /* renamed from: u */
    String f256u = String.format("android,3,%s,%s,com.alipay.mcpay,5.0,-,-,-", m247a("15.0.4"), m247a(C0178a.f325f));

    /* renamed from: v */
    String f257v = String.format("%s,%s,-,-,-", m247a(C0206b.m445a().f452a), m247a(C0204b.m426a().m432c()));

    /* renamed from: x */
    String f259x = "-";

    /* renamed from: y */
    String f260y = "-";

    /* renamed from: A */
    String f252A = "-";

    public C0160c(Context context) {
        this.f255t = m246a(context);
        this.f258w = String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,-", m247a(C0207a.m460d(context)), C0249a.f563a, m247a(Build.VERSION.RELEASE), m247a(Build.MODEL), "-", m247a(C0207a.m454a(context).m461a()), m247a(C0207a.m456b(context).m477a()), "gw", m247a(C0207a.m454a(context).m462b()));
    }

    /* renamed from: a */
    private boolean m249a() {
        return TextUtils.isEmpty(this.f261z);
    }

    /* renamed from: a */
    public final void m257a(String str, String str2, Throwable th) {
        m256a(str, str2, m248a(th));
    }

    /* renamed from: a */
    public final void m256a(String str, String str2, String str3) {
        this.f261z += ((TextUtils.isEmpty(this.f261z) ? "" : "^") + String.format("%s,%s,%s,-", str, str2, m247a(str3)));
    }

    /* renamed from: a */
    static String m247a(String str) {
        if (TextUtils.isEmpty(str)) {
            return "";
        }
        return str.replace("[", "【").replace("]", "】").replace("(", "（").replace(")", "）").replace(",", "，").replace("-", "=").replace("^", "~");
    }

    /* renamed from: a */
    private static String m248a(Throwable th) {
        if (th == null) {
            return "";
        }
        StringBuffer stringBuffer = new StringBuffer();
        try {
            stringBuffer.append(th.getClass().getName()).append(":");
            stringBuffer.append(th.getMessage());
            stringBuffer.append(" 》 ");
            StackTraceElement[] stackTrace = th.getStackTrace();
            if (stackTrace != null) {
                for (StackTraceElement stackTraceElement : stackTrace) {
                    stringBuffer.append(stackTraceElement.toString() + " 》 ");
                }
            }
        } catch (Throwable th2) {
        }
        return stringBuffer.toString();
    }

    /* renamed from: b */
    private String m252b(String str) {
        String str2;
        String str3;
        if (TextUtils.isEmpty(this.f261z)) {
            return "";
        }
        String str4 = null;
        String[] split = str.split(C0203a.f433b);
        if (split != null) {
            String str5 = null;
            for (String str6 : split) {
                String[] split2 = str6.split("=");
                if (split2 != null && split2.length == 2) {
                    if (split2[0].equalsIgnoreCase(f249o)) {
                        split2[1].replace(C0203a.f436e, "");
                    } else if (split2[0].equalsIgnoreCase(f250p)) {
                        str5 = split2[1].replace(C0203a.f436e, "");
                    } else if (split2[0].equalsIgnoreCase(f251q)) {
                        str4 = split2[1].replace(C0203a.f436e, "");
                    }
                }
            }
            str3 = str4;
            str2 = str5;
        } else {
            str2 = null;
            str3 = null;
        }
        String m247a = m247a(str3);
        String m247a2 = m247a(str2);
        this.f254s = String.format("%s,%s,-,%s,-,-,-", m247a, m247a2, m247a(m247a2));
        return String.format("[(%s),(%s),(%s),(%s),(%s),(%s),(%s),(%s),(%s),(%s)]", this.f253r, this.f254s, this.f255t, this.f256u, this.f257v, this.f258w, this.f259x, this.f260y, this.f261z, this.f252A);
    }

    @SuppressLint({"SimpleDateFormat"})
    /* renamed from: b */
    private static String m250b() {
        return String.format("123456789,%s", new SimpleDateFormat("yyyy-MM-dd-HH:mm:ss").format(new Date()));
    }

    /* renamed from: c */
    private static String m254c(String str) {
        String str2;
        String str3;
        String str4 = null;
        String[] split = str.split(C0203a.f433b);
        if (split == null) {
            str2 = null;
            str3 = null;
        } else {
            String str5 = null;
            for (String str6 : split) {
                String[] split2 = str6.split("=");
                if (split2 != null && split2.length == 2) {
                    if (split2[0].equalsIgnoreCase(f249o)) {
                        split2[1].replace(C0203a.f436e, "");
                    } else if (split2[0].equalsIgnoreCase(f250p)) {
                        str5 = split2[1].replace(C0203a.f436e, "");
                    } else if (split2[0].equalsIgnoreCase(f251q)) {
                        str4 = split2[1].replace(C0203a.f436e, "");
                    }
                }
            }
            str3 = str4;
            str2 = str5;
        }
        String m247a = m247a(str3);
        String m247a2 = m247a(str2);
        return String.format("%s,%s,-,%s,-,-,-", m247a, m247a2, m247a(m247a2));
    }

    /* renamed from: a */
    private static String m246a(Context context) {
        String str;
        String str2;
        String str3;
        Context applicationContext;
        if (context != null) {
            try {
                applicationContext = context.getApplicationContext();
                str2 = applicationContext.getPackageName();
            } catch (Throwable th) {
                str = "-";
            }
            try {
                str3 = applicationContext.getPackageManager().getPackageInfo(str2, 0).versionName;
            } catch (Throwable th2) {
                str = str2;
                str2 = str;
                str3 = "-";
                return String.format("%s,%s,-,-,-", str2, str3);
            }
        } else {
            str3 = "-";
            str2 = "-";
        }
        return String.format("%s,%s,-,-,-", str2, str3);
    }

    /* renamed from: c */
    private static String m253c() {
        return String.format("android,3,%s,%s,com.alipay.mcpay,5.0,-,-,-", m247a("15.0.4"), m247a(C0178a.f325f));
    }

    /* renamed from: d */
    private static String m255d() {
        return String.format("%s,%s,-,-,-", m247a(C0206b.m445a().f452a), m247a(C0204b.m426a().m432c()));
    }

    /* renamed from: b */
    private static String m251b(Context context) {
        return String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,-", m247a(C0207a.m460d(context)), C0249a.f563a, m247a(Build.VERSION.RELEASE), m247a(Build.MODEL), "-", m247a(C0207a.m454a(context).m461a()), m247a(C0207a.m456b(context).m477a()), "gw", m247a(C0207a.m454a(context).m462b()));
    }
}
