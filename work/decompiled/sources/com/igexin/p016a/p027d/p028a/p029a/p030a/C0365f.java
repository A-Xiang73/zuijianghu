package com.igexin.p016a.p027d.p028a.p029a.p030a;

import android.R;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.RemoteViews;
import com.igexin.download.Downloads;
import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0299d;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p027d.p028a.p029a.p035f.C0395a;
import com.igexin.p016a.p027d.p028a.p029a.p035f.C0396b;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import java.util.HashMap;
import java.util.Random;
import javax.wireless.messaging.MessageConnection;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.d.a.a.a.f */
/* loaded from: classes.dex */
public class C0365f implements InterfaceC0272a {

    /* renamed from: b */
    private static final String f911b = C0266h.f589a;

    /* renamed from: a */
    public static HashMap f910a = new HashMap();

    /* renamed from: a */
    private PendingIntent m1063a(String str, String str2, String str3) {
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
            int identifier = C0343g.f849i.getResources().getIdentifier("notification", "layout", C0343g.f847g);
            int identifier2 = C0343g.f849i.getResources().getIdentifier("push", "drawable", C0343g.f847g);
            int identifier3 = C0343g.f849i.getResources().getIdentifier("notification_icon", "id", C0343g.f847g);
            int identifier4 = C0343g.f849i.getResources().getIdentifier("notification_background", "id", C0343g.f847g);
            int identifier5 = C0343g.f849i.getResources().getIdentifier("notification_title", "id", C0343g.f847g);
            int identifier6 = C0343g.f849i.getResources().getIdentifier("notification_name", "id", C0343g.f847g);
            if (identifier == 0 || identifier2 == 0 || identifier3 == 0 || identifier4 == 0 || identifier5 == 0 || identifier6 == 0) {
                return null;
            }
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
            if (jSONObject.has("logo_url") && jSONObject.getString("logo_url").startsWith("http")) {
                c0299d.m829g(jSONObject.getString("logo_url"));
            }
            if (jSONObject.has("banner_url") && jSONObject.getString("banner_url").startsWith("http")) {
                c0299d.m831h(jSONObject.getString("banner_url"));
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

    /* JADX WARN: Removed duplicated region for block: B:11:0x0046 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:16:0x004a  */
    /* JADX WARN: Removed duplicated region for block: B:18:0x0052  */
    /* JADX WARN: Removed duplicated region for block: B:7:0x0030  */
    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public com.igexin.p016a.p018b.EnumC0295b mo735a(com.igexin.p016a.p018b.p021b.C0300e r13, com.igexin.p016a.p018b.p021b.C0297b r14) {
        /*
            r12 = this;
            r10 = 1
            r9 = 0
            java.lang.String r11 = ""
            r0 = r14
            com.igexin.a.b.b.d r0 = (com.igexin.p016a.p018b.p021b.C0299d) r0
            r1 = r0
            java.lang.String r2 = r1.m835j()
            java.lang.String r7 = r1.m837k()
            java.lang.String r3 = r13.m858d()
            java.lang.String r4 = r13.m851b()
            if (r2 == 0) goto L5f
            com.igexin.a.d.a.a.c.c r5 = com.igexin.p016a.p027d.p028a.p029a.p032c.C0384c.m1131a()
            java.lang.String r5 = r5.m1133a(r2)
            java.lang.String r6 = ""
            boolean r6 = r5.equals(r11)
            if (r6 == 0) goto L5c
            r1.m823d(r9)
            r5 = r10
        L2e:
            if (r7 == 0) goto L64
            com.igexin.a.d.a.a.c.c r6 = com.igexin.p016a.p027d.p028a.p029a.p032c.C0384c.m1131a()
            java.lang.String r6 = r6.m1133a(r7)
            java.lang.String r8 = ""
            boolean r8 = r6.equals(r11)
            if (r8 == 0) goto L61
            r1.m826e(r9)
            r8 = r10
        L44:
            if (r5 != 0) goto L48
            if (r8 == 0) goto L66
        L48:
            if (r5 == 0) goto L50
            r6 = 2
            r1 = r12
            r5 = r14
            r1.m1065a(r2, r3, r4, r5, r6)
        L50:
            if (r8 == 0) goto L59
            r6 = 3
            r1 = r12
            r2 = r7
            r5 = r14
            r1.m1065a(r2, r3, r4, r5, r6)
        L59:
            com.igexin.a.b.b r1 = com.igexin.p016a.p018b.EnumC0295b.wait
        L5b:
            return r1
        L5c:
            r1.m834i(r5)
        L5f:
            r5 = r9
            goto L2e
        L61:
            r1.m836j(r6)
        L64:
            r8 = r9
            goto L44
        L66:
            com.igexin.a.b.b r1 = com.igexin.p016a.p018b.EnumC0295b.success
            goto L5b
        */
        throw new UnsupportedOperationException("Method not decompiled: com.igexin.p016a.p027d.p028a.p029a.p030a.C0365f.mo735a(com.igexin.a.b.b.e, com.igexin.a.b.b.b):com.igexin.a.b.b");
    }

    /* renamed from: a */
    public void m1064a(String str, String str2, C0299d c0299d) {
        boolean z;
        Bitmap decodeFile;
        Bitmap decodeFile2;
        int currentTimeMillis = (int) System.currentTimeMillis();
        C0343g.f834Y.put(str, Integer.valueOf(currentTimeMillis));
        PendingIntent m1063a = m1063a(str, str2, c0299d.m814c());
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
            int identifier4 = C0343g.f849i.getResources().getIdentifier("notification_icon", "id", C0343g.f847g);
            int identifier5 = C0343g.f849i.getResources().getIdentifier("notification_background", "id", C0343g.f847g);
            String m838l = c0299d.m838l();
            String m839m = c0299d.m839m();
            if (m838l == null || (decodeFile2 = BitmapFactory.decodeFile(m838l)) == null) {
                z = false;
            } else {
                notification.contentView.setImageViewBitmap(identifier4, decodeFile2);
                z = true;
            }
            if (!z) {
                notification.contentView.setImageViewResource(identifier4, notification.icon);
            }
            if (m839m != null && (decodeFile = BitmapFactory.decodeFile(m839m)) != null) {
                notification.contentView.setImageViewBitmap(identifier5, decodeFile);
            }
            notification.contentView.setTextViewText(C0343g.f849i.getResources().getIdentifier("notification_title", "id", C0343g.f847g), c0299d.m821d());
            notification.contentView.setTextViewText(C0343g.f849i.getResources().getIdentifier("notification_name", "id", C0343g.f847g), c0299d.m824e());
        }
        if ((c0299d.m837k() == null && c0299d.m835j() == null) || identifier3 == 0) {
            notification.setLatestEventInfo(C0343g.f849i, c0299d.m821d(), c0299d.m824e(), m1063a);
        } else {
            notification.contentIntent = m1063a;
        }
        notificationManager.notify(currentTimeMillis, notification);
    }

    /* renamed from: a */
    public void m1065a(String str, String str2, String str3, C0297b c0297b, int i) {
        C0395a c0395a = new C0395a(new C0396b(str, str2, c0297b, i, new C0366g(this, c0297b, str2, str3, str, i)));
        if (i == 2) {
            ((C0299d) c0297b).m816a(((C0299d) c0297b).m842p() + 1);
        } else if (i == 3) {
            ((C0299d) c0297b).m818b(((C0299d) c0297b).m843q() + 1);
        }
        C0472d.m1371c().m1445a((AbstractC0487d) c0395a, false, true);
    }

    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: b */
    public boolean mo736b(C0300e c0300e, C0297b c0297b) {
        if (c0300e == null || c0297b == null || !(c0297b instanceof C0299d)) {
            return true;
        }
        m1064a(c0300e.m858d(), c0300e.m851b(), (C0299d) c0297b);
        c0300e.m852b(Integer.parseInt(c0297b.mo810a()));
        c0300e.m845a(Integer.parseInt(c0297b.m814c()));
        return true;
    }
}
