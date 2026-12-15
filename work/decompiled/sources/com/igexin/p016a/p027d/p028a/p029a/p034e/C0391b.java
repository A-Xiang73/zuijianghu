package com.igexin.p016a.p027d.p028a.p029a.p034e;

import android.app.Notification;
import android.app.NotificationManager;
import com.igexin.download.DownloadInfo;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

/* renamed from: com.igexin.a.d.a.a.e.b */
/* loaded from: classes.dex */
class C0391b extends TimerTask {

    /* renamed from: a */
    final /* synthetic */ C0390a f985a;

    C0391b(C0390a c0390a) {
        this.f985a = c0390a;
    }

    @Override // java.util.TimerTask, java.lang.Runnable
    public void run() {
        Map map;
        Map map2;
        List list;
        List<Integer> list2;
        List list3;
        Map map3;
        DownloadInfo m1156a;
        NotificationManager notificationManager;
        Notification m1153a;
        NotificationManager notificationManager2;
        long j;
        List list4;
        Timer timer;
        map = this.f985a.f980f;
        if (map.size() == 0) {
            timer = this.f985a.f982h;
            timer.cancel();
            this.f985a.f982h = null;
            return;
        }
        map2 = this.f985a.f980f;
        for (Map.Entry entry : map2.entrySet()) {
            int intValue = ((Integer) entry.getKey()).intValue();
            long currentTimeMillis = System.currentTimeMillis() - ((Long) entry.getValue()).longValue();
            j = this.f985a.f977c;
            if (currentTimeMillis > j) {
                list4 = this.f985a.f981g;
                list4.add(Integer.valueOf(intValue));
            }
        }
        list = this.f985a.f981g;
        if (list.size() > 0) {
            list2 = this.f985a.f981g;
            for (Integer num : list2) {
                map3 = this.f985a.f980f;
                map3.remove(num);
                m1156a = this.f985a.m1156a(num.intValue());
                if (m1156a != null) {
                    C0390a c0390a = this.f985a;
                    notificationManager = this.f985a.f984j;
                    m1153a = c0390a.m1153a(notificationManager, m1156a);
                    notificationManager2 = this.f985a.f984j;
                    notificationManager2.notify(C0394e.m1182a(num.intValue()), m1153a);
                }
            }
            list3 = this.f985a.f981g;
            list3.clear();
        }
    }
}
