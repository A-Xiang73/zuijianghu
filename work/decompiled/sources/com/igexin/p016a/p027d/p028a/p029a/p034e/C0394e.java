package com.igexin.p016a.p027d.p028a.p029a.p034e;

import android.R;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioManager;
import android.widget.RemoteViews;
import com.igexin.download.DownloadInfo;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0373a;

/* renamed from: com.igexin.a.d.a.a.e.e */
/* loaded from: classes.dex */
public class C0394e {
    /* renamed from: a */
    public static int m1182a(int i) {
        return i << 11;
    }

    /* renamed from: a */
    private static int m1183a(Context context, String str, String str2) {
        return context.getResources().getIdentifier(str, str2, context.getApplicationInfo().packageName);
    }

    /* renamed from: a */
    public static Notification m1184a(Context context, Notification notification, DownloadInfo downloadInfo, C0373a c0373a) {
        Bitmap decodeFile;
        boolean z;
        int m1183a;
        if (downloadInfo.mTotalBytes <= 0) {
            downloadInfo.mCurrentBytes = 0;
            downloadInfo.mTotalBytes = 1;
        }
        Notification notification2 = notification == null ? new Notification() : notification;
        if (downloadInfo.mNotify) {
            downloadInfo.mNotify = false;
            Notification notification3 = new Notification();
            int ringerMode = ((AudioManager) context.getSystemService("audio")).getRingerMode();
            if (ringerMode == 1) {
                notification3.sound = null;
                notification3.defaults |= 2;
            } else if (ringerMode == 2) {
                notification3.defaults |= 2;
                notification3.defaults |= 1;
            }
            notification2 = notification3;
        } else {
            notification2.defaults = 0;
            notification2.sound = null;
            notification2.vibrate = null;
        }
        PendingIntent activity = PendingIntent.getActivity(context, 0, new Intent("com.igexin.download.action.pause"), 0);
        notification2.icon = R.drawable.stat_sys_download;
        notification2.tickerText = "正在下载";
        notification2.flags |= 32;
        notification2.contentIntent = activity;
        int m1183a2 = m1183a(context, "app_download_notification", "layout");
        if (m1183a2 == 0) {
            return null;
        }
        notification2.contentView = new RemoteViews(context.getPackageName(), m1183a2);
        String m1076e = c0373a.m1076e();
        if (m1076e == null || !m1076e.startsWith("file://")) {
            if (c0373a != null && c0373a.m1079f() != null && (decodeFile = BitmapFactory.decodeFile(c0373a.m1079f())) != null) {
                notification2.contentView.setImageViewBitmap(m1183a(context, "download_icon", "id"), decodeFile);
                z = true;
            }
            z = false;
        } else {
            String substring = m1076e.substring(7, m1076e.indexOf("."));
            if (substring != null && substring.length() > 0 && (m1183a = m1183a(context, substring, "drawable")) != 0) {
                notification2.contentView.setImageViewResource(m1183a(context, "download_icon", "id"), m1183a);
                z = true;
            }
            z = false;
        }
        if (!z) {
            int m1183a3 = m1183a(context, "push", "drawable");
            if (m1183a3 != 0) {
                notification2.contentView.setImageViewResource(m1183a(context, "download_icon", "id"), m1183a3);
            } else {
                notification2.contentView.setImageViewResource(m1183a(context, "download_icon", "id"), R.drawable.sym_def_app_icon);
            }
        }
        if (downloadInfo.mTotalBytes <= 0) {
            downloadInfo.mTotalBytes = 1;
        }
        int i = (int) ((downloadInfo.mCurrentBytes * 100) / downloadInfo.mTotalBytes);
        notification2.contentView.setTextViewText(m1183a(context, "download_name", "id"), downloadInfo.mHint);
        notification2.contentView.setProgressBar(m1183a(context, "update_notification_progressbar", "id"), 100, i, false);
        notification2.contentView.setTextViewText(m1183a(context, "update_notification_progresstext", "id"), i + "%");
        return notification2;
    }

    /* renamed from: a */
    public static Notification m1185a(Context context, DownloadInfo downloadInfo, Intent intent) {
        PendingIntent broadcast = PendingIntent.getBroadcast(context, downloadInfo.mId, intent, 0);
        Notification notification = new Notification();
        notification.flags |= 16;
        notification.icon = R.drawable.stat_sys_download_done;
        notification.tickerText = "下载成功";
        notification.setLatestEventInfo(context, downloadInfo.mHint, "下载成功,点击安装！", broadcast);
        return notification;
    }

    /* renamed from: a */
    public static Notification m1186a(Context context, String str) {
        PendingIntent activity = PendingIntent.getActivity(context, 0, new Intent(), 0);
        Notification notification = new Notification();
        notification.flags |= 16;
        notification.icon = R.drawable.stat_sys_warning;
        notification.setLatestEventInfo(context, str, "下载失败！", activity);
        return notification;
    }
}
