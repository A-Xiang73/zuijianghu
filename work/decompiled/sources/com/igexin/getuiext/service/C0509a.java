package com.igexin.getuiext.service;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;
import com.alipay.security.mobile.module.deviceinfo.constant.C0249a;
import com.igexin.download.DownloadInfo;
import com.igexin.download.IDownloadCallback;
import com.igexin.download.SdkDownLoader;
import com.igexin.getuiext.data.C0506b;
import com.igexin.getuiext.data.Consts;
import com.igexin.getuiext.p066a.C0504a;
import com.igexin.getuiext.util.C0518b;
import com.igexin.getuiext.view.GetuiExtDialogView;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;

/* renamed from: com.igexin.getuiext.service.a */
/* loaded from: classes.dex */
public class C0509a implements IDownloadCallback {

    /* renamed from: a */
    public static Map f1408a = new HashMap();

    /* renamed from: b */
    private Context f1409b;

    /* renamed from: c */
    private String f1410c;

    /* renamed from: d */
    private long f1411d = C0249a.f564b;

    /* renamed from: e */
    private Map f1412e = new HashMap();

    /* renamed from: f */
    private List f1413f = new ArrayList();

    /* renamed from: g */
    private Timer f1414g = null;

    /* renamed from: h */
    private Collection f1415h = null;

    /* renamed from: i */
    private boolean f1416i = true;

    public C0509a(Context context, String str) {
        this.f1409b = context;
        this.f1410c = str;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: a */
    public Notification m1603a(NotificationManager notificationManager, DownloadInfo downloadInfo) {
        downloadInfo.mNotice = true;
        Notification m1623a = C0518b.m1623a(this.f1409b, downloadInfo.mHint);
        SdkDownLoader.getInstantiate(this.f1409b).deleteTask(downloadInfo.mId);
        notificationManager.cancel(C0518b.m1619a(downloadInfo.mId));
        return m1623a;
    }

    /* renamed from: a */
    private Notification m1604a(DownloadInfo downloadInfo, NotificationManager notificationManager, Notification notification) {
        if (downloadInfo.mNotice) {
            return null;
        }
        downloadInfo.mNotice = true;
        Intent intent = new Intent(Consts.INCREMENT_ACTION);
        intent.putExtra("action", Consts.INCREMENT_ACTION_INSTALL);
        intent.putExtra("filepath", downloadInfo.mFileName);
        intent.putExtra("downloadId", downloadInfo.mId);
        intent.putExtra("verifyCode", Consts.verifyCode);
        GetuiExtDialogView.updateProcessBarStatus(downloadInfo.mId, 100, downloadInfo.mFileName);
        return C0518b.m1622a(this.f1409b, downloadInfo, intent, notification);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: a */
    public DownloadInfo m1606a(int i) {
        if (this.f1415h == null) {
            return null;
        }
        for (DownloadInfo downloadInfo : this.f1415h) {
            if (downloadInfo.mId == i) {
                return downloadInfo;
            }
        }
        return null;
    }

    @Override // com.igexin.download.IDownloadCallback
    public String getName() {
        return this.f1410c;
    }

    @Override // com.igexin.download.IDownloadCallback
    public void update(DownloadInfo downloadInfo) {
        Notification notification;
        boolean m1626a = C0518b.m1626a();
        if (m1626a || this.f1416i) {
            if (m1626a) {
                this.f1416i = true;
            } else {
                Toast.makeText(this.f1409b, "当前SD卡不可用，请检查设置。", 0).show();
                this.f1416i = false;
            }
            NotificationManager notificationManager = (NotificationManager) this.f1409b.getSystemService("notification");
            downloadInfo.refreshSpeed();
            if (downloadInfo.mStatus == 200) {
                this.f1412e.remove(Integer.valueOf(downloadInfo.mId));
            } else {
                if (this.f1412e.get(Integer.valueOf(downloadInfo.mId)) == null) {
                    this.f1412e.put(Integer.valueOf(downloadInfo.mId), Long.valueOf(System.currentTimeMillis()));
                }
                if (downloadInfo.mDownSpeed != 0) {
                    this.f1412e.put(Integer.valueOf(downloadInfo.mId), Long.valueOf(System.currentTimeMillis()));
                }
            }
            if (this.f1414g == null) {
                this.f1414g = new Timer();
                this.f1414g.schedule(new C0510b(this, notificationManager), 100L, 5000L);
            }
            Notification notification2 = (Notification) f1408a.get(Integer.valueOf(downloadInfo.mId));
            switch (downloadInfo.mStatus) {
                case 192:
                    notification = C0518b.m1621a(this.f1409b, notification2, downloadInfo);
                    break;
                case 193:
                    if (downloadInfo.mControl == 1) {
                        notificationManager.cancel(C0518b.m1619a(downloadInfo.mId));
                        f1408a.remove(Integer.valueOf(downloadInfo.mId));
                        downloadInfo.mNotify = true;
                        notification = null;
                        break;
                    }
                    notification = null;
                    break;
                case 200:
                    notification = m1604a(downloadInfo, notificationManager, notification2);
                    SdkDownLoader.getInstantiate(this.f1409b).deleteTask(downloadInfo.mId);
                    new C0504a(GetuiExtService.basicDataHelper).m1540b(downloadInfo.mId);
                    C0506b c0506b = (C0506b) GetuiExtService.notificationInfoMap.get(Integer.valueOf(downloadInfo.mId));
                    if (c0506b != null && c0506b.m1570k() != null && !c0506b.m1570k().equals("")) {
                        GetuiExtService.notifyDownloadSuccess(c0506b.m1570k());
                        break;
                    }
                    break;
                default:
                    if (!downloadInfo.mNotice) {
                        notification = m1603a(notificationManager, downloadInfo);
                        this.f1412e.remove(Integer.valueOf(downloadInfo.mId));
                        break;
                    }
                    notification = null;
                    break;
            }
            if (notification != null) {
                f1408a.put(Integer.valueOf(downloadInfo.mId), notification);
                notificationManager.notify(C0518b.m1619a(downloadInfo.mId), notification);
            }
        }
    }
}
