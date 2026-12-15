package com.alipay.security.mobile.module.p012a;

import com.alipay.security.mobile.module.commonutils.C0245d;
import com.alipay.tscenter.biz.rpc.vkeydfp.DeviceDataReportService;
import com.alipay.tscenter.biz.rpc.vkeydfp.request.DeviceDataReportRequest;
import com.alipay.tscenter.biz.rpc.vkeydfp.result.DeviceDataReportResult;

/* renamed from: com.alipay.security.mobile.module.a.c */
/* loaded from: classes.dex */
final class RunnableC0228c implements Runnable {

    /* renamed from: a */
    final /* synthetic */ DeviceDataReportRequest f533a;

    /* renamed from: b */
    final /* synthetic */ C0223b f534b;

    RunnableC0228c(C0223b c0223b, DeviceDataReportRequest deviceDataReportRequest) {
        this.f534b = c0223b;
        this.f533a = deviceDataReportRequest;
    }

    @Override // java.lang.Runnable
    public final void run() {
        DeviceDataReportResult deviceDataReportResult;
        DeviceDataReportResult deviceDataReportResult2;
        DeviceDataReportService deviceDataReportService;
        try {
            deviceDataReportService = this.f534b.f511d;
            DeviceDataReportResult unused = C0223b.f507g = deviceDataReportService.reportStaticData(this.f533a);
        } catch (Throwable th) {
            DeviceDataReportResult unused2 = C0223b.f507g = new DeviceDataReportResult();
            deviceDataReportResult = C0223b.f507g;
            deviceDataReportResult.success = false;
            deviceDataReportResult2 = C0223b.f507g;
            deviceDataReportResult2.resultCode = "static data rpc upload error, " + C0245d.m612b(th);
            C0245d.m612b(th);
        }
    }
}
