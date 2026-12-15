package com.igexin.getuiext.service;

import android.app.Notification;
import android.app.NotificationManager;
import com.igexin.download.DownloadInfo;
import com.igexin.getuiext.util.C0518b;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

/* renamed from: com.igexin.getuiext.service.b */
/* loaded from: classes.dex */
class C0510b extends TimerTask {

    /* renamed from: a */
    final /* synthetic */ NotificationManager f1417a;

    /* renamed from: b */
    final /* synthetic */ C0509a f1418b;

    C0510b(C0509a c0509a, NotificationManager notificationManager) {
        this.f1418b = c0509a;
        this.f1417a = notificationManager;
    }

    @Override // java.util.TimerTask, java.lang.Runnable
    public void run() {
        Map map;
        Map map2;
        List list;
        List<Integer> list2;
        List list3;
        Map map3;
        DownloadInfo m1606a;
        Notification m1603a;
        long j;
        List list4;
        Timer timer;
        map = this.f1418b.f1412e;
        if (map.size() == 0) {
            timer = this.f1418b.f1414g;
            timer.cancel();
            this.f1418b.f1414g = null;
            return;
        }
        map2 = this.f1418b.f1412e;
        for (Map.Entry entry : map2.entrySet()) {
            int intValue = ((Integer) entry.getKey()).intValue();
            long currentTimeMillis = System.currentTimeMillis() - ((Long) entry.getValue()).longValue();
            j = this.f1418b.f1411d;
            if (currentTimeMillis > j) {
                list4 = this.f1418b.f1413f;
                list4.add(Integer.valueOf(intValue));
            }
        }
        list = this.f1418b.f1413f;
        if (list.size() > 0) {
            list2 = this.f1418b.f1413f;
            for (Integer num : list2) {
                map3 = this.f1418b.f1412e;
                map3.remove(num);
                m1606a = this.f1418b.m1606a(num.intValue());
                if (m1606a != null) {
                    m1603a = this.f1418b.m1603a(this.f1417a, m1606a);
                    this.f1417a.notify(C0518b.m1619a(num.intValue()), m1603a);
                }
            }
            list3 = this.f1418b.f1413f;
            list3.clear();
        }
    }
}
