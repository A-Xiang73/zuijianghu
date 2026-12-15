package com.igexin.getuiext.util;

import android.R;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Environment;
import android.widget.RemoteViews;
import com.igexin.download.DownloadInfo;
import com.igexin.getuiext.data.C0506b;
import com.igexin.getuiext.data.Consts;
import com.igexin.getuiext.p066a.C0504a;
import com.igexin.getuiext.service.GetuiExtService;
import com.igexin.getuiext.view.GetuiExtDialogView;
import java.io.IOException;
import java.util.Random;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.util.EntityUtils;

/* renamed from: com.igexin.getuiext.util.b */
/* loaded from: classes.dex */
public class C0518b {
    /* renamed from: a */
    public static int m1619a(int i) {
        return i << 11;
    }

    /* renamed from: a */
    public static int m1620a(Context context, String str, String str2) {
        return context.getResources().getIdentifier(str, str2, context.getApplicationInfo().packageName);
    }

    /* renamed from: a */
    public static Notification m1621a(Context context, Notification notification, DownloadInfo downloadInfo) {
        int i;
        Bitmap bitmap;
        if (downloadInfo.mTotalBytes <= 0) {
            downloadInfo.mCurrentBytes = 0;
            downloadInfo.mTotalBytes = 1;
        }
        Notification notification2 = notification == null ? new Notification() : notification;
        int m1620a = m1620a(context, "notification_inc", "layout");
        if (m1620a == 0) {
            return null;
        }
        if (notification != null) {
            notification2.contentView = notification.contentView;
        } else {
            notification2.contentView = new RemoteViews(context.getPackageName(), m1620a);
        }
        C0506b c0506b = (C0506b) GetuiExtService.notificationInfoMap.get(Integer.valueOf(downloadInfo.mId));
        if (c0506b == null) {
            c0506b = new C0504a(GetuiExtService.basicDataHelper).m1538a(downloadInfo.mId);
            if (c0506b == null) {
                return null;
            }
            GetuiExtService.notificationInfoMap.put(Integer.valueOf(downloadInfo.mId), c0506b);
        }
        C0506b c0506b2 = c0506b;
        notification2.contentView.setViewVisibility(context.getResources().getIdentifier("notification_right", "id", context.getPackageName()), 8);
        notification2.contentView.setViewVisibility(context.getResources().getIdentifier("download_layout", "id", context.getPackageName()), 0);
        if (downloadInfo.mNotify) {
            downloadInfo.mNotify = false;
            int ringerMode = ((AudioManager) context.getSystemService("audio")).getRingerMode();
            if (ringerMode == 1) {
                notification2.sound = null;
                notification2.defaults |= 2;
            } else if (ringerMode == 2) {
                notification2.defaults |= 2;
                notification2.defaults |= 1;
            }
            Bitmap bitmap2 = (Bitmap) GetuiExtService.logoMaps.get(c0506b2.m1570k());
            if (bitmap2 == null) {
                m1625a(c0506b2.m1556d(), c0506b2.m1570k());
            }
            if (bitmap2 != null) {
                notification2.contentView.setImageViewBitmap(m1620a(context, "notification_icon", "id"), bitmap2);
            } else {
                notification2.contentView.setImageViewResource(m1620a(context, "notification_icon", "id"), context.getApplicationInfo().icon);
            }
            if (c0506b2 != null) {
                notification2.contentView.setTextViewText(m1620a(context, "download_app_name", "id"), c0506b2.m1544a());
                notification2.contentView.setTextViewText(m1620a(context, "download_app_version", "id"), c0506b2.m1553c());
            }
        } else {
            notification2.defaults = 0;
            notification2.sound = null;
            notification2.vibrate = null;
        }
        if (!c0506b2.f1392r && (bitmap = (Bitmap) GetuiExtService.logoMaps.get(c0506b2.m1570k())) != null) {
            c0506b2.m1548a(true);
            notification2.contentView.setImageViewBitmap(m1620a(context, "notification_icon", "id"), bitmap);
        }
        PendingIntent broadcast = PendingIntent.getBroadcast(context, 0, new Intent(), 134217728);
        notification2.icon = R.drawable.stat_sys_download;
        notification2.tickerText = "正在下载";
        notification2.flags |= 32;
        notification2.contentIntent = broadcast;
        if (c0506b2 != null) {
            if (Consts.DIFF.equals(c0506b2.m1568j())) {
                long m1558e = c0506b2.m1558e();
                i = (int) ((((m1558e - c0506b2.m1560f()) + downloadInfo.mCurrentBytes) * 100) / m1558e);
            } else {
                i = (int) ((downloadInfo.mCurrentBytes * 100) / downloadInfo.mTotalBytes);
            }
            notification2.contentView.setProgressBar(m1620a(context, "downlaod_progress_horizontal", "id"), 100, i, false);
            GetuiExtDialogView.updateProcessBarStatus(downloadInfo.mId, i, "");
        }
        return notification2;
    }

    /* renamed from: a */
    public static Notification m1622a(Context context, DownloadInfo downloadInfo, Intent intent, Notification notification) {
        Notification notification2;
        int m1620a = m1620a(context, "notification_inc", "layout");
        if (m1620a == 0) {
            return null;
        }
        PendingIntent broadcast = PendingIntent.getBroadcast(context, new Random().nextInt(1000), intent, 134217728);
        if (notification == null) {
            notification2 = new Notification();
            notification2.contentView = new RemoteViews(context.getPackageName(), m1620a);
        } else {
            notification2 = notification;
        }
        notification2.flags |= 16;
        notification2.icon = R.drawable.stat_sys_download_done;
        notification2.tickerText = "下载成功";
        notification2.contentView = notification2.contentView;
        notification2.contentView.setViewVisibility(context.getResources().getIdentifier("download_layout", "id", context.getPackageName()), 8);
        notification2.contentView.setViewVisibility(context.getResources().getIdentifier("setup_layout", "id", context.getPackageName()), 0);
        C0506b c0506b = (C0506b) GetuiExtService.notificationInfoMap.get(Integer.valueOf(downloadInfo.mId));
        if (c0506b == null) {
            c0506b = new C0504a(GetuiExtService.basicDataHelper).m1538a(downloadInfo.mId);
            if (c0506b == null) {
                return null;
            }
            GetuiExtService.notificationInfoMap.put(Integer.valueOf(downloadInfo.mId), c0506b);
        }
        Bitmap bitmap = (Bitmap) GetuiExtService.logoMaps.get(c0506b.m1570k());
        if (bitmap != null) {
            notification2.contentView.setImageViewBitmap(m1620a(context, "notification_icon", "id"), bitmap);
        } else {
            notification2.contentView.setImageViewResource(m1620a(context, "notification_icon", "id"), context.getApplicationInfo().icon);
        }
        try {
            notification2.contentView.setImageViewBitmap(m1620a(context, "setup_icon", "id"), BitmapFactory.decodeStream(context.getAssets().open("inc_setup.png")));
        } catch (IOException e) {
        }
        notification2.contentView.setTextViewText(m1620a(context, "setup_app_name", "id"), ((C0506b) GetuiExtService.notificationInfoMap.get(Integer.valueOf(downloadInfo.mId))).m1544a());
        notification2.contentView.setTextViewText(m1620a(context, "setup_app_version", "id"), ((C0506b) GetuiExtService.notificationInfoMap.get(Integer.valueOf(downloadInfo.mId))).m1553c());
        notification2.contentView.setTextViewText(m1620a(context, "setup_message", "id"), "下载完成");
        notification2.contentView.setTextViewText(m1620a(context, "setup_text", "id"), "安装");
        notification2.contentIntent = broadcast;
        return notification2;
    }

    /* renamed from: a */
    public static Notification m1623a(Context context, String str) {
        PendingIntent activity = PendingIntent.getActivity(context, 0, new Intent(), 0);
        Notification notification = new Notification();
        notification.flags |= 16;
        notification.icon = R.drawable.stat_sys_warning;
        notification.setLatestEventInfo(context, str, "下载失败！", activity);
        return notification;
    }

    /* renamed from: a */
    public static Bitmap m1624a(String str) {
        byte[] byteArray;
        if (str == null || str.length() == 0) {
            return null;
        }
        try {
            HttpResponse execute = new DefaultHttpClient().execute(new HttpGet(str));
            if (execute.getStatusLine().getStatusCode() != 200 || (byteArray = EntityUtils.toByteArray(execute.getEntity())) == null || byteArray.length <= 0) {
                return null;
            }
            return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
        } catch (ClientProtocolException e) {
            return null;
        } catch (IOException e2) {
            return null;
        } catch (Exception e3) {
            return null;
        }
    }

    /* renamed from: a */
    public static void m1625a(String str, String str2) {
        if (str == null || str.length() == 0) {
            return;
        }
        new AsyncTaskC0519c().execute(str, str2);
    }

    /* renamed from: a */
    public static boolean m1626a() {
        return Environment.getExternalStorageState().equals("mounted");
    }

    /* renamed from: a */
    public static boolean m1627a(Context context) {
        NetworkInfo networkInfo;
        if (context == null || (networkInfo = ((ConnectivityManager) context.getSystemService("connectivity")).getNetworkInfo(1)) == null) {
            return false;
        }
        return networkInfo.isAvailable();
    }
}
