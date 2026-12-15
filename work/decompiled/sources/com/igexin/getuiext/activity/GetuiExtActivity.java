package com.igexin.getuiext.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import com.alipay.sdk.cons.C0180c;
import com.igexin.download.Downloads;
import com.igexin.download.SdkDownLoader;
import com.igexin.getuiext.data.C0505a;
import com.igexin.getuiext.data.C0506b;
import com.igexin.getuiext.data.Consts;
import com.igexin.getuiext.p066a.C0504a;
import com.igexin.getuiext.service.GetuiExtService;
import com.igexin.getuiext.view.GetuiExtDialogView;
import com.t4game.Defaults;

/* loaded from: classes.dex */
public class GetuiExtActivity extends Activity {

    /* renamed from: a */
    private C0506b f1367a;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Intent intent = getIntent();
        boolean booleanExtra = intent.getBooleanExtra("isWifi", false);
        int i = -1;
        if (booleanExtra) {
            String stringExtra = intent.getStringExtra("appIcon");
            String stringExtra2 = intent.getStringExtra("url");
            String stringExtra3 = intent.getStringExtra(C0180c.f349e);
            C0506b c0506b = new C0506b();
            c0506b.m1547a(stringExtra3);
            c0506b.m1555c(stringExtra);
            c0506b.m1551b(intent.getLongExtra("diffSize", 0L));
            c0506b.m1546a(intent.getLongExtra("fullSize", 0L));
            c0506b.m1552b(intent.getStringExtra("versionName"));
            c0506b.m1567i(intent.getStringExtra(Downloads.COLUMN_DESCRIPTION));
            c0506b.m1545a(intent.getIntExtra("versionCode", 0));
            c0506b.m1565h(intent.getStringExtra("pkgname"));
            c0506b.m1563g(intent.getStringExtra("updateType"));
            SdkDownLoader instantiate = SdkDownLoader.getInstantiate(this);
            instantiate.setDownloadDir("/libs/tmp/");
            C0505a c0505a = new C0505a(stringExtra2, stringExtra3, stringExtra);
            i = instantiate.newTask(c0505a.m1541a(), c0505a.m1542b(), c0505a.m1543c(), false, Consts.DOWNLOAD_HANDLER_OWNER);
            if (GetuiExtService.basicDataHelper != null) {
                new C0504a(GetuiExtService.basicDataHelper).m1539a(i, c0506b);
            }
            GetuiExtService.DownLoadFormOriginalUrl((C0506b) GetuiExtService.appInfoMap.get(intent.getStringExtra("pkgname")));
        }
        this.f1367a = (C0506b) GetuiExtService.appInfoMap.get(intent.getStringExtra("pkgname"));
        if (this.f1367a != null) {
            GetuiExtService.sendBIMessage(booleanExtra ? GetuiExtService.getBIData(this.f1367a, 2, true) + Defaults.CUTSTRING + GetuiExtService.getBIData(this.f1367a, 3, true) : GetuiExtService.getBIData(this.f1367a, 2, true), Consts.BITYPE_UPDATE);
        }
        setContentView(GetuiExtDialogView.ShowDialogView(intent, booleanExtra, this, i));
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (i == 4 && keyEvent.getRepeatCount() == 0 && this.f1367a != null) {
            GetuiExtService.uploadBIData(this.f1367a, 7, true);
        }
        return super.onKeyDown(i, keyEvent);
    }
}
