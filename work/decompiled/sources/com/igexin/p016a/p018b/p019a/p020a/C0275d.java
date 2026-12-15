package com.igexin.p016a.p018b.p019a.p020a;

import android.R;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.widget.RemoteViews;
import com.igexin.download.Downloads;
import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.EnumC0295b;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0299d;
import com.igexin.p016a.p018b.p021b.C0300e;
import java.util.HashMap;
import java.util.Random;
import javax.wireless.messaging.MessageConnection;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.a.a.d */
/* loaded from: classes.dex */
public class C0275d implements InterfaceC0272a {

    /* renamed from: b */
    private static final String f637b = C0266h.f589a;

    /* renamed from: a */
    public static HashMap f636a = new HashMap();

    /* renamed from: a */
    private PendingIntent m737a(String str, String str2, String str3) {
        Intent intent = new Intent("com.igexin.sdk.action.doaction");
        intent.putExtra("taskid", str);
        intent.putExtra("messageid", str2);
        intent.putExtra("appid", C0343g.f843c);
        intent.putExtra("actionid", str3);
        intent.putExtra("accesstoken", C0343g.f839ac);
        return PendingIntent.getBroadcast(C0343g.f849i, new Random().nextInt(1000), intent, 134217728);
    }

    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public C0297b mo734a(JSONObject jSONObject) {
        try {
            C0299d c0299d = new C0299d();
            c0299d.m813b("notification");
            c0299d.mo811a(jSONObject.getString("actionid"));
            c0299d.m815c(jSONObject.getString("do"));
            String string = jSONObject.getString(Downloads.COLUMN_TITLE);
            String string2 = jSONObject.getString(MessageConnection.TEXT_MESSAGE);
            c0299d.m822d(string);
            c0299d.m825e(string2);
            if (jSONObject.has("logo")) {
                if (jSONObject.getString("logo").lastIndexOf(".png") == -1 && jSONObject.getString("logo").lastIndexOf(".jpeg") == -1) {
                    c0299d.m827f("null");
                } else {
                    int indexOf = jSONObject.getString("logo").indexOf(".png");
                    if (indexOf == -1) {
                        indexOf = jSONObject.getString("logo").indexOf(".jpeg");
                    }
                    c0299d.m827f(jSONObject.getString("logo").substring(0, indexOf));
                }
            }
            if (jSONObject.has("is_noclear")) {
                c0299d.m817a(jSONObject.getBoolean("is_noclear"));
            }
            if (jSONObject.has("is_novibrate")) {
                c0299d.m819b(jSONObject.getBoolean("is_novibrate"));
            }
            if (!jSONObject.has("is_noring")) {
                return c0299d;
            }
            c0299d.m820c(jSONObject.getBoolean("is_noring"));
            return c0299d;
        } catch (JSONException e) {
            return null;
        }
    }

    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public EnumC0295b mo735a(C0300e c0300e, C0297b c0297b) {
        return EnumC0295b.success;
    }

    /* renamed from: a */
    public void m738a(String str, String str2, C0299d c0299d) {
        int currentTimeMillis = (int) System.currentTimeMillis();
        C0343g.f834Y.put(str, Integer.valueOf(currentTimeMillis));
        PendingIntent m737a = m737a(str, str2, c0299d.m814c());
        NotificationManager notificationManager = (NotificationManager) C0343g.f849i.getSystemService("notification");
        Notification notification = new Notification();
        notification.tickerText = c0299d.m824e();
        notification.defaults = 4;
        notification.ledARGB = -16711936;
        notification.ledOnMS = 1000;
        notification.ledOffMS = 3000;
        notification.flags = 1;
        if (c0299d.m828f()) {
            notification.flags |= 32;
        } else {
            notification.flags |= 16;
        }
        if (!c0299d.m832h()) {
            notification.defaults |= 1;
        }
        if (!c0299d.m830g()) {
            notification.defaults |= 2;
        }
        int identifier = C0343g.f849i.getResources().getIdentifier("push", "drawable", C0343g.f847g);
        if ("null".equals(c0299d.m833i())) {
            if (identifier != 0) {
                notification.icon = identifier;
            } else {
                notification.icon = R.drawable.sym_def_app_icon;
            }
        } else if (c0299d.m833i().startsWith("@")) {
            String m833i = c0299d.m833i();
            if (m833i.substring(1, m833i.length()).endsWith("email")) {
                notification.icon = R.drawable.sym_action_email;
            } else if (identifier != 0) {
                notification.icon = identifier;
            } else {
                notification.icon = R.drawable.sym_def_app_icon;
            }
        } else {
            int identifier2 = C0343g.f849i.getResources().getIdentifier(c0299d.m833i(), "drawable", C0343g.f847g);
            if (identifier2 != 0) {
                notification.icon = identifier2;
            } else if (identifier != 0) {
                notification.icon = identifier;
            } else {
                notification.icon = R.drawable.sym_def_app_icon;
            }
        }
        int identifier3 = C0343g.f849i.getResources().getIdentifier("notification", "layout", C0343g.f847g);
        if (identifier3 != 0) {
            notification.contentView = new RemoteViews(C0343g.f847g, identifier3);
            notification.contentView.setImageViewResource(C0343g.f849i.getResources().getIdentifier("notification_icon", "id", C0343g.f847g), notification.icon);
            notification.contentView.setTextViewText(C0343g.f849i.getResources().getIdentifier("notification_title", "id", C0343g.f847g), c0299d.m821d());
            notification.contentView.setTextViewText(C0343g.f849i.getResources().getIdentifier("notification_name", "id", C0343g.f847g), c0299d.m824e());
        }
        if ((c0299d.m837k() == null && c0299d.m835j() == null) || identifier3 == 0) {
            notification.setLatestEventInfo(C0343g.f849i, c0299d.m821d(), c0299d.m824e(), m737a);
        } else {
            notification.contentIntent = m737a;
        }
        notificationManager.notify(currentTimeMillis, notification);
    }

    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: b */
    public boolean mo736b(C0300e c0300e, C0297b c0297b) {
        if (c0300e == null || c0297b == null || !(c0297b instanceof C0299d)) {
            return true;
        }
        m738a(c0300e.m858d(), c0300e.m851b(), (C0299d) c0297b);
        return true;
    }
}
