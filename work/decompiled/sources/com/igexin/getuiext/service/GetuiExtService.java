package com.igexin.getuiext.service;

import android.R;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.widget.RemoteViews;
import com.alipay.sdk.cons.C0180c;
import com.alipay.sdk.packet.AbstractC0194d;
import com.alipay.sdk.sys.C0203a;
import com.igexin.download.Downloads;
import com.igexin.download.SdkDownLoader;
import com.igexin.getuiext.data.C0506b;
import com.igexin.getuiext.data.C0507c;
import com.igexin.getuiext.data.C0508d;
import com.igexin.getuiext.data.Consts;
import com.igexin.getuiext.util.C0518b;
import com.igexin.getuiext.util.C0523g;
import com.igexin.getuiext.util.C0524h;
import com.igexin.getuiext.view.GetuiExtDialogView;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.zip.GZIPOutputStream;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.InputStreamEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class GetuiExtService extends Service {

    /* renamed from: a */
    private static GetuiExtReceiver f1404a;
    public static Context context;
    public static Handler msgLooperHandler;

    /* renamed from: b */
    private C0516h f1407b;
    public static int DEFAULT_RETRY_TIMES = 3;

    /* renamed from: c */
    private static volatile byte f1405c = 0;

    /* renamed from: d */
    private static GetuiExtService f1406d = null;
    public static C0524h updateUtil = new C0524h();
    public static C0506b appInfo = new C0506b();
    public static HashMap notificationInfoMap = new HashMap();
    public static HashMap appInfoMap = new HashMap();
    public static Map logoMaps = new HashMap();
    public static C0507c basicDataHelper = null;

    public static void DownLoadFormOriginalUrl(C0506b c0506b) {
        new AsyncTaskC0511c(c0506b).execute(new Void[0]);
    }

    /* renamed from: a */
    private static List m1596a(String str, String str2, String str3, String str4) {
        boolean z;
        try {
            JSONArray jSONArray = new JSONArray(str);
            ArrayList arrayList = new ArrayList();
            for (int i = 0; i < jSONArray.length(); i++) {
                JSONObject jSONObject = jSONArray.getJSONObject(i);
                String string = jSONObject.getString("pkgname");
                List<PackageInfo> installedPackages = context.getPackageManager().getInstalledPackages(0);
                int i2 = 0;
                while (true) {
                    if (i2 >= installedPackages.size()) {
                        z = false;
                        break;
                    }
                    if (string.equals(installedPackages.get(i2).packageName)) {
                        z = true;
                        break;
                    }
                    i2++;
                }
                if (!z) {
                    C0506b c0506b = new C0506b();
                    c0506b.m1565h(string);
                    c0506b.m1547a(jSONObject.getString(C0180c.f349e));
                    c0506b.m1555c(jSONObject.getString("logo_url"));
                    c0506b.m1561f(jSONObject.getString("url"));
                    c0506b.m1546a(jSONObject.getLong("size"));
                    c0506b.m1569j(str3);
                    c0506b.m1571k(str4);
                    arrayList.add(c0506b);
                }
            }
            return arrayList;
        } catch (JSONException e) {
            return null;
        }
    }

    /* renamed from: a */
    protected static void m1598a(String str, String str2, String str3, String str4, boolean z) {
        try {
            JSONObject jSONObject = new JSONObject(str);
            int i = jSONObject.getInt("result");
            if (z) {
                if (Consts.APPID == null) {
                    Consts.APPID = C0524h.m1642a(context);
                }
                if (Consts.APPID != null) {
                    Intent intent = new Intent("com.igexin.sdk.action." + Consts.APPID);
                    intent.putExtra("action", Consts.UPDATE_RESULT);
                    intent.putExtra("result", i);
                    context.sendBroadcast(intent);
                }
            }
            if (i == 0) {
                return;
            }
            Intent intent2 = new Intent(context, (Class<?>) GetuiExtService.class);
            intent2.putExtra("action", Consts.INCREMENT_ACTION_SEND);
            intent2.putExtra(C0180c.f349e, jSONObject.getString(C0180c.f349e));
            intent2.putExtra("logo", jSONObject.getString("logo"));
            intent2.putExtra("versionCode", jSONObject.getString("versionCode"));
            intent2.putExtra("versionName", jSONObject.getString("versionName"));
            intent2.putExtra("fullSize", jSONObject.getLong("fullsize"));
            intent2.putExtra("diffSize", jSONObject.getLong("diffsize"));
            intent2.putExtra("updateType", jSONObject.getString("updateType"));
            intent2.putExtra("diffFileurl", jSONObject.getString("diffFileurl"));
            intent2.putExtra("fullFileurl", jSONObject.getString("fullFileurl"));
            intent2.putExtra("originalUrl", jSONObject.getString("originalUrl"));
            intent2.putExtra("diffChecksum", jSONObject.getString("diffChecksum"));
            intent2.putExtra("fullChecksum", jSONObject.getString("fullChecksum"));
            intent2.putExtra(Downloads.COLUMN_DESCRIPTION, jSONObject.getString(Downloads.COLUMN_DESCRIPTION));
            if (jSONObject.has("recommendApps")) {
                intent2.putExtra("recommendApps", jSONObject.getString("recommendApps"));
            }
            intent2.putExtra("pkgName", str2);
            intent2.putExtra("taskid", str3);
            intent2.putExtra("sendId", str4);
            Message message = new Message();
            message.what = Consts.SERVICE_ONRECEIVE;
            message.obj = intent2;
            sendMessage(message);
        } catch (JSONException e) {
        }
    }

    /* renamed from: a */
    private static void m1599a(List list) {
        C0512d c0512d = new C0512d();
        List<PackageInfo> installedPackages = context.getPackageManager().getInstalledPackages(0);
        int size = installedPackages.size();
        for (int i = 0; i < size; i++) {
            try {
                PackageInfo packageInfo = installedPackages.get(i);
                ApplicationInfo applicationInfo = packageInfo.applicationInfo;
                if ((applicationInfo.flags & 1) <= 0) {
                    C0508d c0508d = new C0508d();
                    c0508d.m1588a(applicationInfo.packageName);
                    c0508d.m1590b(String.valueOf(packageInfo.versionCode));
                    c0508d.m1592c(C0524h.m1644c(context, applicationInfo.packageName, applicationInfo.sourceDir));
                    list.add(c0508d);
                }
            } catch (Exception e) {
            }
        }
        Collections.sort(list, c0512d);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: c */
    public static void m1601c(long j) {
        C0507c.f1395b = j;
        basicDataHelper.m1586c();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: d */
    public static void m1602d(long j) {
        ArrayList arrayList = new ArrayList();
        m1599a(arrayList);
        int size = arrayList.size();
        if (size <= 0) {
            return;
        }
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put("action", "reportApps");
            jSONObject.put("cid", Consts.CID);
            jSONObject.put("app_id", Consts.APPID);
            jSONObject.put("selfpkg", context.getPackageName());
            JSONArray jSONArray = new JSONArray();
            for (int i = 0; i < size; i++) {
                JSONObject jSONObject2 = new JSONObject();
                jSONObject2.put("pkgname", ((C0508d) arrayList.get(i)).m1587a());
                jSONObject2.put("versionCode", ((C0508d) arrayList.get(i)).m1589b());
                jSONObject2.put("checksum", ((C0508d) arrayList.get(i)).m1591c());
                jSONArray.put(jSONObject2);
            }
            String m1639a = C0523g.m1639a(String.valueOf(System.currentTimeMillis()));
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            GZIPOutputStream gZIPOutputStream = new GZIPOutputStream(byteArrayOutputStream);
            gZIPOutputStream.write(jSONArray.toString().getBytes());
            gZIPOutputStream.close();
            int size2 = byteArrayOutputStream.size();
            byte[] bArr = new byte[size2 + 16];
            byte[] bytes = m1639a.substring(0, 8).getBytes();
            byte[] bytes2 = m1639a.substring(24, 32).getBytes();
            System.arraycopy(bytes, 0, bArr, 0, 8);
            System.arraycopy(byteArrayOutputStream.toByteArray(), 0, bArr, 8, size2);
            System.arraycopy(bytes2, 0, bArr, size2 + 8, 8);
            byteArrayOutputStream.close();
            jSONObject.put("apps", new String(bArr, "ISO-8859-1"));
            String sendData = sendData(Consts.DELIVER_URL, jSONObject.toString(), DEFAULT_RETRY_TIMES);
            if (sendData == null || !"1".equals(new JSONObject(sendData).getString("result"))) {
                return;
            }
            C0507c.f1394a = j;
            basicDataHelper.m1582a();
        } catch (Exception e) {
        }
    }

    public static String getBIData(C0506b c0506b, int i, boolean z) {
        String format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        return z ? format + "|" + Consts.VERSION + "|" + Consts.CID + "|" + Consts.APPID + "|" + c0506b.m1574m() + "|" + c0506b.m1575n() + "|" + i + "|" + c0506b.m1570k() + "|" + c0506b.m1568j() + "|" + c0506b.m1577p() + "|" + c0506b.m1549b() : format + "|" + Consts.VERSION + "|" + Consts.CID + "|" + Consts.APPID + "|" + c0506b.m1574m() + "|" + c0506b.m1575n() + "|" + i + "|" + c0506b.m1570k() + "|" + c0506b.m1578q();
    }

    public static GetuiExtService getInstance() {
        return f1406d;
    }

    public static void notifyDownloadSuccess(String str) {
        C0506b c0506b = (C0506b) appInfoMap.get(str);
        if (c0506b != null) {
            if (c0506b.m1572l() == null) {
                uploadBIData(c0506b, 3, false);
            } else {
                uploadBIData(c0506b, 4, true);
            }
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:22:0x0171  */
    /* JADX WARN: Removed duplicated region for block: B:25:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:29:0x0179  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static void sendBIData(java.lang.String r13, java.lang.String r14) {
        /*
            Method dump skipped, instructions count: 398
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.igexin.getuiext.service.GetuiExtService.sendBIData(java.lang.String, java.lang.String):void");
    }

    public static void sendBIMessage(String str, String str2) {
        if (str.equals("") || str2.equals("")) {
            return;
        }
        Message message = new Message();
        message.what = Consts.SEND_BI;
        Bundle bundle = new Bundle();
        bundle.putString("BIData", str);
        bundle.putString(AbstractC0194d.f416p, str2);
        message.setData(bundle);
        sendMessage(message);
    }

    public static String sendData(String str, int i) {
        try {
            HttpResponse execute = new DefaultHttpClient().execute(new HttpPost(str));
            if (execute.getStatusLine().getStatusCode() == 200) {
                return EntityUtils.toString(execute.getEntity(), C0203a.f443l);
            }
            return null;
        } catch (UnsupportedEncodingException | ClientProtocolException | IOException e) {
            if (i == 0) {
                return null;
            }
            return sendData(str, i - 1);
        }
    }

    public static String sendData(String str, String str2, int i) {
        HttpPost httpPost = new HttpPost(str);
        try {
            httpPost.setEntity(new InputStreamEntity(new ByteArrayInputStream(str2.getBytes(C0203a.f443l)), r1.length));
            HttpResponse execute = new DefaultHttpClient().execute(httpPost);
            if (execute.getStatusLine().getStatusCode() == 200) {
                return EntityUtils.toString(execute.getEntity(), C0203a.f443l);
            }
        } catch (UnsupportedEncodingException e) {
        } catch (ClientProtocolException e2) {
        } catch (IOException e3) {
        }
        if (i == 0) {
            return null;
        }
        return sendData(str, str2, i - 1);
    }

    public static void sendMessage(Message message) {
        if (msgLooperHandler != null) {
            msgLooperHandler.sendMessage(message);
        }
    }

    public static void uploadBIData(C0506b c0506b, int i, boolean z) {
        String bIData = getBIData(c0506b, i, z);
        if (z) {
            sendBIMessage(bIData, Consts.BITYPE_UPDATE);
        } else {
            sendBIMessage(bIData, Consts.BITYPE_RECOMMEND);
        }
    }

    public Bitmap getImageFromAssetsFile(String str) {
        Bitmap bitmap = null;
        try {
            InputStream open = getResources().getAssets().open(str);
            bitmap = BitmapFactory.decodeStream(open);
            open.close();
            return bitmap;
        } catch (IOException e) {
            return bitmap;
        }
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        context = this;
        f1406d = this;
        f1404a = new GetuiExtReceiver();
        this.f1407b = new C0516h(this);
        f1405c = (byte) 0;
        String m1642a = C0524h.m1642a(context);
        if (m1642a != null) {
            Consts.APPID = m1642a;
        }
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(Consts.INCREMENT_ACTION);
        intentFilter.addAction(Consts.INCREMENT_ACTION_DOWNLOAD_NOTI_CLICK);
        intentFilter.addAction("android.intent.action.USER_PRESENT");
        registerReceiver(f1404a, intentFilter);
        IntentFilter intentFilter2 = new IntentFilter();
        intentFilter2.addAction("android.intent.action.PACKAGE_ADDED");
        intentFilter2.addDataScheme("package");
        registerReceiver(this.f1407b, intentFilter2);
        basicDataHelper = new C0507c(context);
        Consts.verifyCode = new Random().nextInt(1000);
        SdkDownLoader instantiate = SdkDownLoader.getInstantiate(context);
        C0509a c0509a = (C0509a) instantiate.getCallback(Consts.DOWNLOAD_HANDLER_OWNER);
        instantiate.registerDownloadCallback(c0509a == null ? new C0509a(context, Consts.DOWNLOAD_HANDLER_OWNER) : c0509a);
    }

    @Override // android.app.Service
    public void onDestroy() {
        if (f1404a != null) {
            unregisterReceiver(f1404a);
        }
        if (this.f1407b != null) {
            unregisterReceiver(this.f1407b);
        }
        if (basicDataHelper != null) {
            basicDataHelper.m1585b();
            basicDataHelper.close();
        }
        super.onDestroy();
    }

    @Override // android.app.Service
    public void onStart(Intent intent, int i) {
        super.onStart(intent, i);
        if (f1405c == 1) {
            Message message = new Message();
            message.what = Consts.SERVICE_ONRECEIVE;
            message.obj = intent;
            sendMessage(message);
            return;
        }
        new C0513e(intent).start();
        try {
            Thread.sleep(200L);
            Message message2 = new Message();
            message2.what = Consts.SERVICE_ONRECEIVE;
            message2.obj = intent;
            sendMessage(message2);
        } catch (InterruptedException e) {
        }
    }

    public void showMessageWarn(Context context2, Intent intent) {
        boolean z;
        if (Consts.FULL.equals(intent.getStringExtra("updateType"))) {
            appInfo.m1561f(intent.getStringExtra("fullFileurl"));
            intent.getStringExtra("fullFileurl");
            z = true;
        } else {
            appInfo.m1561f(intent.getStringExtra("diffFileurl"));
            intent.getStringExtra("diffFileurl");
            z = false;
        }
        String stringExtra = intent.getStringExtra(C0180c.f349e);
        String str = (stringExtra == null || !stringExtra.equals("null")) ? stringExtra : "未知应用";
        String stringExtra2 = intent.getStringExtra("logo");
        String str2 = (stringExtra2 == null || !stringExtra2.equals("null")) ? stringExtra2 : null;
        String stringExtra3 = intent.getStringExtra("pkgName");
        String stringExtra4 = intent.getStringExtra("versionName");
        int parseInt = Integer.parseInt(intent.getStringExtra("versionCode"));
        long longExtra = intent.getLongExtra("fullSize", 0L);
        long longExtra2 = intent.getLongExtra("diffSize", 0L);
        String stringExtra5 = intent.getStringExtra("diffChecksum");
        String stringExtra6 = intent.getStringExtra("fullChecksum");
        String stringExtra7 = intent.getStringExtra("taskid");
        String stringExtra8 = intent.getStringExtra("originalUrl");
        int m1645a = updateUtil.m1645a(context2, stringExtra3);
        String stringExtra9 = intent.getStringExtra("sendId");
        GetuiExtDialogView.applists.clear();
        if (intent.hasExtra("recommendApps")) {
            GetuiExtDialogView.applists = m1596a(intent.getStringExtra("recommendApps"), stringExtra3, stringExtra7, stringExtra9);
        }
        appInfo.m1547a(str);
        appInfo.m1552b(stringExtra4);
        appInfo.m1551b(longExtra2);
        appInfo.m1546a(longExtra);
        appInfo.m1557d(stringExtra5);
        appInfo.m1559e(stringExtra6);
        appInfo.m1555c(str2);
        appInfo.m1563g(intent.getStringExtra("updateType"));
        appInfo.m1567i(intent.getStringExtra(Downloads.COLUMN_DESCRIPTION));
        appInfo.m1565h(stringExtra3);
        appInfo.m1569j(stringExtra7);
        appInfo.m1573l(stringExtra8);
        appInfo.m1571k(stringExtra9);
        appInfo.m1545a(parseInt);
        appInfo.m1550b(m1645a);
        appInfoMap.put(stringExtra3, appInfo);
        int currentTimeMillis = (int) System.currentTimeMillis();
        PendingIntent m1593a = f1404a.m1593a(context2, appInfo, currentTimeMillis);
        NotificationManager notificationManager = (NotificationManager) context2.getSystemService("notification");
        Notification notification = new Notification();
        notification.icon = R.drawable.stat_sys_download;
        notification.tickerText = str + "有更新";
        notification.defaults = 4;
        notification.flags = 16;
        int ringerMode = ((AudioManager) context2.getSystemService("audio")).getRingerMode();
        if (ringerMode == 1) {
            notification.sound = null;
            notification.defaults |= 2;
        } else if (ringerMode == 2) {
            notification.defaults |= 2;
            notification.defaults |= 1;
        }
        ApplicationInfo applicationInfo = context2.getApplicationInfo();
        int identifier = context2.getResources().getIdentifier("notification_inc", "layout", applicationInfo.packageName);
        if (identifier != 0) {
            notification.contentView = new RemoteViews(applicationInfo.packageName, identifier);
            int identifier2 = context2.getResources().getIdentifier("notification_icon", "id", applicationInfo.packageName);
            int identifier3 = context2.getResources().getIdentifier("notification_update_icon", "id", applicationInfo.packageName);
            Bitmap imageFromAssetsFile = getImageFromAssetsFile("inc-default.png");
            if (str2 != null) {
                Bitmap m1624a = C0518b.m1624a(str2);
                if (m1624a != null) {
                    notification.contentView.setImageViewBitmap(identifier2, m1624a);
                } else if (imageFromAssetsFile != null) {
                    notification.contentView.setImageViewBitmap(identifier2, imageFromAssetsFile);
                } else {
                    notification.contentView.setImageViewResource(identifier2, R.drawable.sym_def_app_icon);
                }
            } else if (imageFromAssetsFile != null) {
                notification.contentView.setImageViewBitmap(identifier2, imageFromAssetsFile);
            } else {
                notification.contentView.setImageViewResource(identifier2, R.drawable.sym_def_app_icon);
            }
            notification.contentView.setOnClickPendingIntent(identifier3, m1593a);
            try {
                notification.contentView.setImageViewBitmap(identifier3, BitmapFactory.decodeStream(context2.getAssets().open("inc_update.png")));
            } catch (IOException e) {
            }
            notification.contentView.setTextViewText(context2.getResources().getIdentifier("notification_name", "id", applicationInfo.packageName), str);
            notification.contentView.setTextViewText(context2.getResources().getIdentifier("notification_version", "id", applicationInfo.packageName), "V" + stringExtra4);
            notification.contentView.setTextViewText(context2.getResources().getIdentifier("notification_fullsize", "id", applicationInfo.packageName), String.format("%.2f", Float.valueOf(longExtra / 1048576.0f)) + "M");
            if (!z) {
                notification.contentView.setTextViewText(context2.getResources().getIdentifier("notification_diffsize", "id", applicationInfo.packageName), "只需:" + String.format("%.2f", Float.valueOf(longExtra2 / 1048576.0f)) + "M");
            }
            notification.contentView.setTextViewText(context2.getResources().getIdentifier("notification_update_text", "id", applicationInfo.packageName), "更新");
        }
        if (identifier == 0) {
            notification.setLatestEventInfo(context2, "", "", m1593a);
        } else {
            notification.contentIntent = m1593a;
        }
        C0524h c0524h = new C0524h();
        if (System.currentTimeMillis() - c0524h.m1649b() < Consts.TIME_24HOUR) {
            return;
        }
        notificationManager.notify(currentTimeMillis, notification);
        c0524h.m1647a();
        uploadBIData(appInfo, 1, true);
    }
}
