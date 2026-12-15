package com.alipay.security.mobile.module.p012a.p015c;

import android.content.Context;
import com.alipay.security.mobile.module.commonutils.C0232a;
import com.alipay.security.mobile.module.p012a.C0223b;
import com.alipay.security.mobile.module.p012a.InterfaceC0221a;
import com.alipay.security.mobile.module.p012a.p014b.C0224a;
import com.alipay.security.mobile.module.p012a.p014b.C0226c;
import com.alipay.security.mobile.module.p012a.p014b.C0227d;
import com.alipay.tscenter.biz.rpc.vkeydfp.request.DeviceDataReportRequest;
import com.alipay.tscenter.biz.rpc.vkeydfp.result.AppListResult;
import com.alipay.tscenter.biz.rpc.vkeydfp.result.DeviceDataReportResult;
import java.util.HashMap;

/* renamed from: com.alipay.security.mobile.module.a.c.b */
/* loaded from: classes.dex */
public final class C0230b implements InterfaceC0229a {

    /* renamed from: a */
    private static InterfaceC0229a f535a = null;

    /* renamed from: b */
    private static InterfaceC0221a f536b = null;

    /* renamed from: a */
    public static InterfaceC0229a m553a(Context context) {
        if (context == null) {
            return null;
        }
        if (f535a == null) {
            f536b = context == null ? null : C0223b.m529a(context);
            f535a = new C0230b();
        }
        return f535a;
    }

    @Override // com.alipay.security.mobile.module.p012a.p015c.InterfaceC0229a
    /* renamed from: a */
    public final C0224a mo550a(String str, String str2, String str3, String str4) {
        AppListResult mo524a = f536b.mo524a(str, str2, str3, str4);
        if (mo524a == null) {
            return null;
        }
        C0224a c0224a = new C0224a(mo524a.appListData, mo524a.appListVer);
        c0224a.f515c = mo524a.success;
        c0224a.f516d = mo524a.resultCode;
        return c0224a;
    }

    @Override // com.alipay.security.mobile.module.p012a.p015c.InterfaceC0229a
    /* renamed from: a */
    public final C0226c mo551a(C0227d c0227d) {
        DeviceDataReportRequest deviceDataReportRequest = new DeviceDataReportRequest();
        deviceDataReportRequest.f581os = C0232a.m560c(c0227d.f524a);
        deviceDataReportRequest.apdid = C0232a.m560c(c0227d.f525b);
        deviceDataReportRequest.pubApdid = C0232a.m560c(c0227d.f526c);
        deviceDataReportRequest.priApdid = C0232a.m560c(c0227d.f527d);
        deviceDataReportRequest.token = C0232a.m560c(c0227d.f528e);
        deviceDataReportRequest.umidToken = C0232a.m560c(c0227d.f529f);
        deviceDataReportRequest.version = C0232a.m560c(c0227d.f530g);
        deviceDataReportRequest.lastTime = C0232a.m560c(c0227d.f531h);
        deviceDataReportRequest.dataMap = c0227d.f532i == null ? new HashMap<>() : c0227d.f532i;
        DeviceDataReportResult mo525a = f536b.mo525a(deviceDataReportRequest);
        C0226c c0226c = new C0226c();
        if (mo525a == null) {
            return null;
        }
        c0226c.f515c = mo525a.success;
        c0226c.f516d = mo525a.resultCode;
        c0226c.f517a = mo525a.apdid;
        c0226c.f518b = mo525a.token;
        c0226c.f519e = mo525a.currentTime;
        c0226c.f520f = mo525a.version;
        c0226c.f521g = mo525a.vkeySwitch;
        c0226c.f522h = mo525a.bugTrackSwitch;
        c0226c.f523i = mo525a.appListVer;
        return c0226c;
    }

    @Override // com.alipay.security.mobile.module.p012a.p015c.InterfaceC0229a
    /* renamed from: a */
    public final boolean mo552a(String str) {
        return f536b.mo526a(str);
    }
}
