package com.igexin.p016a.p027d.p028a.p029a.p034e;

import android.R;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import com.igexin.download.Downloads;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0373a;
import com.igexin.p016a.p027d.p028a.p029a.p032c.C0384c;
import java.io.IOException;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.d.a.a.e.d */
/* loaded from: classes.dex */
class HandlerC0393d extends Handler {

    /* renamed from: a */
    final /* synthetic */ RunnableC0392c f999a;

    HandlerC0393d(RunnableC0392c runnableC0392c) {
        this.f999a = runnableC0392c;
    }

    @Override // android.os.Handler
    public void handleMessage(Message message) {
        Notification notification;
        Notification notification2;
        Context context;
        C0373a c0373a;
        PendingIntent pendingIntent;
        NotificationManager notificationManager;
        int i;
        Notification notification3;
        C0300e c0300e;
        C0300e c0300e2;
        int i2;
        C0373a c0373a2;
        C0300e c0300e3;
        C0300e c0300e4;
        C0300e c0300e5;
        C0300e c0300e6;
        C0300e c0300e7;
        C0373a c0373a3;
        Context context2;
        int i3;
        Notification notification4;
        Notification notification5;
        Notification notification6;
        Notification notification7;
        Context context3;
        C0373a c0373a4;
        NotificationManager notificationManager2;
        int i4;
        Notification notification8;
        Context context4;
        Context context5;
        NotificationManager notificationManager3;
        NotificationManager notificationManager4;
        int i5;
        C0373a c0373a5;
        switch (message.what) {
            case 1:
                if (!this.f999a.f988c) {
                    try {
                        Runtime.getRuntime().exec(new String[]{"chmod", "705", this.f999a.f987b.getPath()});
                        Runtime.getRuntime().exec(new String[]{"chmod", "604", this.f999a.f987b.getAbsolutePath()});
                    } catch (IOException e) {
                    }
                }
                Uri fromFile = Uri.fromFile(this.f999a.f987b);
                ContentValues contentValues = new ContentValues();
                c0300e = this.f999a.f991f;
                contentValues.put("messageid", c0300e.m851b());
                c0300e2 = this.f999a.f991f;
                contentValues.put("taskid", c0300e2.m858d());
                i2 = this.f999a.f998m;
                contentValues.put("appid", Integer.valueOf(i2));
                StringBuilder append = new StringBuilder().append("APPINSTALL_");
                c0373a2 = this.f999a.f992g;
                contentValues.put("key", append.append(c0373a2.m1092n()).toString());
                try {
                    JSONObject jSONObject = new JSONObject();
                    c0373a5 = this.f999a.f992g;
                    jSONObject.put("is_autostart", c0373a5.m1087i());
                    contentValues.put("info", jSONObject.toString());
                } catch (JSONException e2) {
                }
                C0384c.m1131a().m1140d().m1151a("message", contentValues);
                Intent intent = new Intent("com.igexin.sdk.action.INSTALL", Uri.parse("package:"));
                Bundle bundle = new Bundle();
                bundle.putString(Downloads.COLUMN_URI, fromFile.toString());
                c0300e3 = this.f999a.f991f;
                bundle.putString("appId", c0300e3.m844a());
                c0300e4 = this.f999a.f991f;
                bundle.putString("appKey", c0300e4.m865g());
                c0300e5 = this.f999a.f991f;
                bundle.putString("messageId", c0300e5.m851b());
                c0300e6 = this.f999a.f991f;
                bundle.putString("taskId", c0300e6.m858d());
                c0300e7 = this.f999a.f991f;
                bundle.putString("msgAddress", c0300e7.m862f());
                intent.putExtras(bundle);
                c0373a3 = this.f999a.f992g;
                if (!c0373a3.m1088j()) {
                    context2 = this.f999a.f990e;
                    i3 = this.f999a.f997l;
                    PendingIntent broadcast = PendingIntent.getBroadcast(context2, i3, intent, 0);
                    notification4 = this.f999a.f994i;
                    if (notification4 == null) {
                        this.f999a.f994i = new Notification();
                        RunnableC0392c runnableC0392c = this.f999a;
                        context4 = this.f999a.f990e;
                        runnableC0392c.f993h = (NotificationManager) context4.getSystemService("notification");
                    }
                    notification5 = this.f999a.f994i;
                    notification5.icon = R.drawable.stat_sys_download_done;
                    notification6 = this.f999a.f994i;
                    notification6.flags |= 16;
                    notification7 = this.f999a.f994i;
                    context3 = this.f999a.f990e;
                    c0373a4 = this.f999a.f992g;
                    notification7.setLatestEventInfo(context3, c0373a4.m1082g(), "下载成功,点击安装！", broadcast);
                    notificationManager2 = this.f999a.f993h;
                    i4 = this.f999a.f997l;
                    notification8 = this.f999a.f994i;
                    notificationManager2.notify(i4, notification8);
                    break;
                } else {
                    context5 = this.f999a.f990e;
                    context5.sendBroadcast(intent);
                    notificationManager3 = this.f999a.f993h;
                    if (notificationManager3 != null) {
                        notificationManager4 = this.f999a.f993h;
                        i5 = this.f999a.f997l;
                        notificationManager4.cancel(i5);
                        break;
                    }
                }
                break;
            case 2:
                notification = this.f999a.f994i;
                notification.flags |= 16;
                notification2 = this.f999a.f994i;
                context = this.f999a.f990e;
                c0373a = this.f999a.f992g;
                String m1082g = c0373a.m1082g();
                pendingIntent = this.f999a.f996k;
                notification2.setLatestEventInfo(context, m1082g, "下载失败，请稍候再试！", pendingIntent);
                notificationManager = this.f999a.f993h;
                i = this.f999a.f997l;
                notification3 = this.f999a.f994i;
                notificationManager.notify(i, notification3);
                break;
        }
        getLooper().quit();
    }
}
