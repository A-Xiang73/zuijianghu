package com.alipay.apmobilesecuritysdk.p007b;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import com.alipay.apmobilesecuritysdk.p010e.C0125e;
import com.alipay.sdk.packet.AbstractC0194d;
import com.alipay.security.mobile.module.commonutils.C0234c;
import com.alipay.security.mobile.module.p012a.p015c.InterfaceC0229a;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import javax.microedition.media.PlayerListener;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.alipay.apmobilesecuritysdk.b.b */
/* loaded from: classes.dex */
public final class C0112b {

    /* renamed from: a */
    private File f131a;

    /* renamed from: b */
    private InterfaceC0229a f132b;

    public C0112b(String str, InterfaceC0229a interfaceC0229a) {
        this.f131a = null;
        this.f132b = null;
        this.f131a = new File(str);
        this.f132b = interfaceC0229a;
    }

    /* renamed from: a */
    private static String m118a(String str) {
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put(AbstractC0194d.f416p, "id");
            jSONObject.put(PlayerListener.ERROR, str);
            return jSONObject.toString();
        } catch (JSONException e) {
            return "";
        }
    }

    /* renamed from: a */
    private void m119a(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService("connectivity");
        NetworkInfo activeNetworkInfo = connectivityManager == null ? null : connectivityManager.getActiveNetworkInfo();
        boolean z = activeNetworkInfo != null && activeNetworkInfo.isConnected() && activeNetworkInfo.getType() == 1;
        boolean m157a = C0125e.m157a(context);
        if (z && m157a) {
            new Thread(new RunnableC0113c(this)).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: a */
    public final synchronized void m121a() {
        String str;
        int i;
        if (this.f131a != null && this.f131a.exists() && this.f131a.isDirectory() && this.f131a.list().length != 0) {
            ArrayList arrayList = new ArrayList();
            for (String str2 : this.f131a.list()) {
                arrayList.add(str2);
            }
            Collections.sort(arrayList);
            String str3 = (String) arrayList.get(arrayList.size() - 1);
            int size = arrayList.size();
            if (!str3.equals(new SimpleDateFormat("yyyyMMdd").format(Calendar.getInstance().getTime()) + ".log")) {
                str = str3;
                i = size;
            } else if (arrayList.size() >= 2) {
                int i2 = size - 1;
                str = (String) arrayList.get(arrayList.size() - 2);
                i = i2;
            }
            int i3 = !this.f132b.mo552a(m118a(C0234c.m567a(this.f131a.getAbsolutePath(), str))) ? i - 1 : i;
            for (int i4 = 0; i4 < i3; i4++) {
                new File(this.f131a, (String) arrayList.get(i4)).delete();
            }
        }
    }
}
