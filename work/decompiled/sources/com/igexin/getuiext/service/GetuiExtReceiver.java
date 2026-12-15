package com.igexin.getuiext.service;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Message;
import com.alipay.sdk.cons.C0180c;
import com.igexin.download.Downloads;
import com.igexin.download.SdkDownLoader;
import com.igexin.getuiext.activity.GetuiExtActivity;
import com.igexin.getuiext.data.C0506b;
import com.igexin.getuiext.data.Consts;
import com.igexin.getuiext.util.C0518b;
import com.igexin.getuiext.util.C0521e;
import com.igexin.getuiext.util.C0524h;
import com.igexin.getuiext.view.GetuiExtDialogView;
import java.util.Random;

/* loaded from: classes.dex */
public class GetuiExtReceiver extends BroadcastReceiver {

    /* renamed from: a */
    public Context f1401a;

    /* renamed from: b */
    public C0524h f1402b = new C0524h();

    /* renamed from: c */
    public C0506b f1403c = new C0506b();

    /* renamed from: a */
    PendingIntent m1593a(Context context, C0506b c0506b, int i) {
        Intent intent = new Intent(Consts.INCREMENT_ACTION);
        intent.addFlags(268435456);
        intent.putExtra("action", Consts.INCREMENT_ACTION_DOWNLOAD);
        intent.putExtra(C0180c.f349e, c0506b.m1544a());
        intent.putExtra("diffSize", c0506b.m1560f());
        intent.putExtra("fullSize", c0506b.m1558e());
        intent.putExtra("versionName", c0506b.m1553c());
        intent.putExtra(Downloads.COLUMN_DESCRIPTION, c0506b.m1572l());
        intent.putExtra("url", c0506b.m1566i());
        intent.putExtra("appIcon", c0506b.m1556d());
        intent.putExtra("notifID", i);
        intent.putExtra("updateType", c0506b.m1568j());
        intent.putExtra("pkgname", c0506b.m1570k());
        intent.putExtra("versionCode", c0506b.m1549b());
        intent.putExtra("verifyCode", Consts.verifyCode);
        intent.putExtra("originalUrl", c0506b.m1576o());
        return PendingIntent.getBroadcast(context, new Random().nextInt(1000), intent, 134217728);
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        this.f1401a = context;
        if (intent != null) {
            String action = intent.getAction();
            if ("android.intent.action.USER_PRESENT".equals(action)) {
                return;
            }
            if (Consts.INCREMENT_ACTION_DOWNLOAD_NOTI_CLICK.equals(action)) {
                String stringExtra = intent.getStringExtra("action");
                int intExtra = intent.getIntExtra("id", -1);
                if (intExtra != -1) {
                    try {
                        if ("run".equals(stringExtra)) {
                            SdkDownLoader.getInstantiate(context).updateTask(intExtra, Downloads.COLUMN_CONTROL, String.valueOf(0));
                        } else {
                            SdkDownLoader.getInstantiate(context).pauseTask(intExtra);
                        }
                        GetuiExtDialogView.refreshDownloadSatus(intExtra, stringExtra);
                        return;
                    } catch (Exception e) {
                        return;
                    }
                }
                return;
            }
            if (Consts.INCREMENT_ACTION.equals(action)) {
                String stringExtra2 = intent.getStringExtra("action");
                if (Consts.INCREMENT_ACTION_DOWNLOAD.equals(stringExtra2)) {
                    if (Consts.verifyCode == intent.getIntExtra("verifyCode", -1)) {
                        int intExtra2 = intent.getIntExtra("notifID", 0);
                        if (intExtra2 != 0) {
                            ((NotificationManager) context.getSystemService("notification")).cancel(intExtra2);
                        }
                        boolean m1627a = C0518b.m1627a(this.f1401a);
                        Intent intent2 = new Intent(context, (Class<?>) GetuiExtActivity.class);
                        intent2.setFlags(268435456);
                        intent2.putExtras(intent);
                        intent2.putExtra("isWifi", m1627a);
                        context.startActivity(intent2);
                        return;
                    }
                    return;
                }
                if (Consts.INCREMENT_ACTION_INSTALL.equals(stringExtra2) && Consts.verifyCode == intent.getIntExtra("verifyCode", -1)) {
                    int intExtra3 = intent.getIntExtra("downloadId", 0);
                    String stringExtra3 = intent.getStringExtra("filepath");
                    C0506b c0506b = (C0506b) GetuiExtService.notificationInfoMap.get(Integer.valueOf(intExtra3));
                    String m1568j = c0506b.m1568j();
                    String m1544a = c0506b.m1544a();
                    String m1553c = c0506b.m1553c();
                    if (m1544a == null) {
                        m1544a = "new";
                    }
                    if (m1553c != null) {
                        m1544a = m1544a + m1553c;
                    }
                    String str = C0521e.f1433a + (m1544a + ".apk");
                    if (Consts.DIFF.equals(m1568j)) {
                        C0521e.m1634a(context, stringExtra3, str, c0506b.m1570k());
                    } else if (Consts.FULL.equals(m1568j)) {
                        C0521e.m1635b(context, stringExtra3);
                    }
                    Message message = new Message();
                    message.what = Consts.INSTALL_APP;
                    Bundle bundle = new Bundle();
                    bundle.putString("pkgName", c0506b.m1570k());
                    message.setData(bundle);
                    GetuiExtService.sendMessage(message);
                }
            }
        }
    }
}
