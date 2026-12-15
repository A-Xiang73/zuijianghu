package com.igexin.p016a.p027d.p028a.p029a.p034e;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Message;
import android.text.format.Time;
import com.alipay.security.mobile.module.deviceinfo.constant.C0249a;
import com.igexin.download.DownloadInfo;
import com.igexin.download.Downloads;
import com.igexin.download.IDownloadCallback;
import com.igexin.download.SdkDownLoader;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0373a;
import com.igexin.p016a.p027d.p028a.p029a.p032c.C0382a;
import com.igexin.p016a.p027d.p028a.p029a.p032c.C0384c;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.d.a.a.e.a */
/* loaded from: classes.dex */
public class C0390a implements IDownloadCallback {

    /* renamed from: a */
    private Context f975a;

    /* renamed from: b */
    private String f976b;

    /* renamed from: c */
    private long f977c = C0249a.f564b;

    /* renamed from: d */
    private Map f978d = new HashMap();

    /* renamed from: e */
    private Map f979e = new HashMap();

    /* renamed from: f */
    private Map f980f = new HashMap();

    /* renamed from: g */
    private List f981g = new ArrayList();

    /* renamed from: h */
    private Timer f982h = null;

    /* renamed from: i */
    private Collection f983i = null;

    /* renamed from: j */
    private NotificationManager f984j;

    public C0390a(Context context, String str) {
        this.f984j = null;
        this.f975a = context;
        this.f976b = str;
        this.f984j = (NotificationManager) context.getSystemService("notification");
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: a */
    public Notification m1153a(NotificationManager notificationManager, DownloadInfo downloadInfo) {
        downloadInfo.mNotice = true;
        Notification m1186a = C0394e.m1186a(this.f975a, downloadInfo.mHint);
        SdkDownLoader.getInstantiate(this.f975a).deleteTask(downloadInfo.mId);
        notificationManager.cancel(C0394e.m1182a(downloadInfo.mId));
        return m1186a;
    }

    /* renamed from: a */
    private Notification m1155a(DownloadInfo downloadInfo, C0373a c0373a, NotificationManager notificationManager) {
        if (downloadInfo.mNotice) {
            return null;
        }
        Uri fromFile = Uri.fromFile(new File(downloadInfo.mFileName));
        downloadInfo.mNotice = true;
        Intent intent = new Intent("com.igexin.sdk.action.INSTALL", Uri.parse("package:"));
        Bundle bundle = new Bundle();
        bundle.putString(Downloads.COLUMN_URI, fromFile.toString());
        if (c0373a == null) {
            return C0394e.m1185a(this.f975a, downloadInfo, intent);
        }
        C0300e m1091m = c0373a.m1091m();
        if (m1091m == null) {
            return null;
        }
        ContentValues contentValues = new ContentValues();
        contentValues.put("messageid", m1091m.m851b());
        contentValues.put("taskid", m1091m.m858d());
        contentValues.put("appid", m1091m.m844a());
        contentValues.put("key", "APPINSTALL_" + c0373a.m1092n());
        try {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("is_autostart", c0373a.m1087i());
            contentValues.put("info", jSONObject.toString());
        } catch (JSONException e) {
        }
        Time time = new Time();
        time.setToNow();
        contentValues.put("createtime", time.format2445().substring(0, 8));
        C0384c.m1131a().m1140d().m1151a("message", contentValues);
        bundle.putString("appId", m1091m.m844a());
        bundle.putString("appKey", m1091m.m865g());
        bundle.putString("messageId", m1091m.m851b());
        bundle.putString("taskId", m1091m.m858d());
        bundle.putString("msgAddress", m1091m.m862f());
        intent.putExtras(bundle);
        notificationManager.cancel(C0394e.m1182a(downloadInfo.mId));
        this.f979e.remove(Integer.valueOf(downloadInfo.mId));
        C0282f.m743a().m758a(m1091m, "10060");
        if (!c0373a.m1088j()) {
            return C0394e.m1185a(this.f975a, downloadInfo, intent);
        }
        Message message = new Message();
        message.what = C0382a.f958a;
        message.obj = intent;
        C0384c.m1131a().m1135a(message);
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: a */
    public DownloadInfo m1156a(int i) {
        if (this.f983i == null) {
            return null;
        }
        for (DownloadInfo downloadInfo : this.f983i) {
            if (downloadInfo.mId == i) {
                return downloadInfo;
            }
        }
        return null;
    }

    /* renamed from: a */
    public void m1164a(int i, C0373a c0373a) {
        this.f978d.put(Integer.valueOf(i), c0373a);
    }

    @Override // com.igexin.download.IDownloadCallback
    public String getName() {
        return this.f976b;
    }

    /* JADX WARN: Removed duplicated region for block: B:12:0x019b  */
    /* JADX WARN: Removed duplicated region for block: B:14:0x01a0  */
    /* JADX WARN: Removed duplicated region for block: B:16:0x01a6  */
    /* JADX WARN: Removed duplicated region for block: B:17:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:18:0x03e8  */
    /* JADX WARN: Removed duplicated region for block: B:36:0x023a  */
    /* JADX WARN: Removed duplicated region for block: B:38:0x023f  */
    /* JADX WARN: Removed duplicated region for block: B:39:0x03e5  */
    /* JADX WARN: Removed duplicated region for block: B:44:0x024a  */
    /* JADX WARN: Removed duplicated region for block: B:46:0x024f  */
    @Override // com.igexin.download.IDownloadCallback
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void update(com.igexin.download.DownloadInfo r19) {
        /*
            Method dump skipped, instructions count: 1030
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.igexin.p016a.p027d.p028a.p029a.p034e.C0390a.update(com.igexin.download.DownloadInfo):void");
    }
}
