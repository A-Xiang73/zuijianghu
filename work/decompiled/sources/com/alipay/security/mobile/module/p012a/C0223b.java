package com.alipay.security.mobile.module.p012a;

import android.content.Context;
import com.alipay.android.phone.mrpc.core.AbstractC0078ad;
import com.alipay.android.phone.mrpc.core.C0085e;
import com.alipay.android.phone.mrpc.core.C0095o;
import com.alipay.security.mobile.module.commonutils.C0232a;
import com.alipay.security.mobile.module.commonutils.C0245d;
import com.alipay.security.mobile.module.p012a.p013a.C0222a;
import com.alipay.tscenter.biz.rpc.deviceFp.BugTrackMessageService;
import com.alipay.tscenter.biz.rpc.vkeydfp.AppListCmdService;
import com.alipay.tscenter.biz.rpc.vkeydfp.DeviceDataReportService;
import com.alipay.tscenter.biz.rpc.vkeydfp.request.AppListCmdRequest;
import com.alipay.tscenter.biz.rpc.vkeydfp.request.DeviceDataReportRequest;
import com.alipay.tscenter.biz.rpc.vkeydfp.result.AppListResult;
import com.alipay.tscenter.biz.rpc.vkeydfp.result.DeviceDataReportResult;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.alipay.security.mobile.module.a.b */
/* loaded from: classes.dex */
public final class C0223b implements InterfaceC0221a {

    /* renamed from: f */
    private static C0223b f506f = null;

    /* renamed from: g */
    private static DeviceDataReportResult f507g;

    /* renamed from: a */
    private Context f508a;

    /* renamed from: b */
    private AbstractC0078ad f509b;

    /* renamed from: c */
    private BugTrackMessageService f510c;

    /* renamed from: d */
    private DeviceDataReportService f511d;

    /* renamed from: e */
    private AppListCmdService f512e;

    private C0223b(Context context) {
        this.f508a = null;
        this.f509b = null;
        this.f510c = null;
        this.f511d = null;
        this.f512e = null;
        this.f508a = context;
        try {
            C0085e c0085e = new C0085e();
            c0085e.f50a = C0222a.m527a();
            this.f509b = new C0095o(context);
            this.f510c = (BugTrackMessageService) this.f509b.mo26a(BugTrackMessageService.class, c0085e);
            this.f511d = (DeviceDataReportService) this.f509b.mo26a(DeviceDataReportService.class, c0085e);
            this.f512e = (AppListCmdService) this.f509b.mo26a(AppListCmdService.class, c0085e);
        } catch (Exception e) {
            C0245d.m610a(e);
        }
    }

    /* renamed from: a */
    public static synchronized C0223b m529a(Context context) {
        C0223b c0223b;
        synchronized (C0223b.class) {
            if (f506f == null) {
                f506f = new C0223b(context);
            }
            c0223b = f506f;
        }
        return c0223b;
    }

    @Override // com.alipay.security.mobile.module.p012a.InterfaceC0221a
    /* renamed from: a */
    public final AppListResult mo524a(String str, String str2, String str3, String str4) {
        try {
            AppListCmdRequest appListCmdRequest = new AppListCmdRequest();
            appListCmdRequest.f580os = str;
            appListCmdRequest.apdid = str4;
            appListCmdRequest.userId = str2;
            appListCmdRequest.token = str3;
            return this.f512e.getAppListCmd(appListCmdRequest);
        } catch (Exception e) {
            return null;
        }
    }

    @Override // com.alipay.security.mobile.module.p012a.InterfaceC0221a
    /* renamed from: a */
    public final DeviceDataReportResult mo525a(DeviceDataReportRequest deviceDataReportRequest) {
        if (this.f511d != null) {
            try {
                f507g = null;
                new Thread(new RunnableC0228c(this, deviceDataReportRequest)).start();
                for (int i = 300000; f507g == null && i >= 0; i -= 50) {
                    Thread.sleep(50L);
                }
            } catch (Exception e) {
                C0245d.m610a(e);
            }
        }
        return f507g;
    }

    @Override // com.alipay.security.mobile.module.p012a.InterfaceC0221a
    /* renamed from: a */
    public final boolean mo526a(String str) {
        if (C0232a.m556a(str)) {
            return false;
        }
        if (this.f510c != null) {
            String str2 = null;
            try {
                str2 = this.f510c.logCollect(C0232a.m562e(str));
            } catch (Exception e) {
            }
            if (!C0232a.m556a(str2)) {
                try {
                    return ((Boolean) new JSONObject(str2).get("success")).booleanValue();
                } catch (JSONException e2) {
                    C0245d.m610a(e2);
                }
            }
        }
        return false;
    }
}
