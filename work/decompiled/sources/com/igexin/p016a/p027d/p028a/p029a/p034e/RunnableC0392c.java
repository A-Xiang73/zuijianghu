package com.igexin.p016a.p027d.p028a.p029a.p034e;

import android.R;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioManager;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Process;
import android.webkit.MimeTypeMap;
import android.widget.RemoteViews;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0373a;
import com.igexin.p016a.p027d.p028a.p029a.p032c.C0382a;
import com.igexin.p016a.p027d.p028a.p029a.p032c.C0384c;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;

/* renamed from: com.igexin.a.d.a.a.e.c */
/* loaded from: classes.dex */
public class RunnableC0392c implements Runnable {

    /* renamed from: b */
    public File f987b;

    /* renamed from: c */
    boolean f988c;

    /* renamed from: e */
    private Context f990e;

    /* renamed from: f */
    private C0300e f991f;

    /* renamed from: g */
    private C0373a f992g;

    /* renamed from: m */
    private int f998m;

    /* renamed from: h */
    private NotificationManager f993h = null;

    /* renamed from: i */
    private Notification f994i = null;

    /* renamed from: j */
    private Intent f995j = null;

    /* renamed from: k */
    private PendingIntent f996k = null;

    /* renamed from: a */
    Message f986a = new Message();

    /* renamed from: d */
    public Handler f989d = null;

    /* renamed from: l */
    private int f997l = (int) System.currentTimeMillis();

    public RunnableC0392c(C0373a c0373a, Context context) {
        this.f990e = context;
        this.f992g = c0373a;
        this.f991f = c0373a.m1091m();
    }

    /* renamed from: a */
    private String m1168a(String str) {
        try {
            String lowerCase = str.trim().toLowerCase(Locale.ENGLISH);
            int indexOf = lowerCase.indexOf(59);
            return indexOf != -1 ? lowerCase.substring(0, indexOf) : lowerCase;
        } catch (NullPointerException e) {
            return null;
        }
    }

    /* renamed from: a */
    private void m1169a(int i, int i2, Notification notification) {
        notification.contentView.setProgressBar(m1178a("update_notification_progressbar", "id"), 100, i2, false);
        notification.contentView.setTextViewText(m1178a("update_notification_progresstext", "id"), i2 + "%");
        this.f993h.notify(i, notification);
    }

    /* renamed from: b */
    private Notification m1171b() {
        Bitmap decodeFile;
        boolean z;
        int m1178a;
        int m1178a2 = m1178a("app_download_notification", "layout");
        if (m1178a2 == 0) {
            return null;
        }
        this.f993h = (NotificationManager) this.f990e.getSystemService("notification");
        Notification notification = new Notification();
        this.f995j = new Intent();
        this.f996k = PendingIntent.getActivity(this.f990e, 0, this.f995j, 0);
        notification.icon = R.drawable.stat_sys_download;
        notification.tickerText = "正在下载";
        notification.flags |= 2;
        notification.flags |= 32;
        int ringerMode = ((AudioManager) this.f990e.getSystemService("audio")).getRingerMode();
        if (ringerMode == 1) {
            notification.sound = null;
            notification.defaults |= 2;
        } else if (ringerMode == 2) {
            notification.defaults |= 2;
            notification.defaults |= 1;
        }
        notification.contentIntent = this.f996k;
        notification.contentView = new RemoteViews(this.f990e.getPackageName(), m1178a2);
        if (this.f992g.m1076e() == null || !this.f992g.m1076e().startsWith("file://")) {
            if (this.f992g.m1079f() != null && (decodeFile = BitmapFactory.decodeFile(this.f992g.m1079f())) != null) {
                notification.contentView.setImageViewBitmap(m1178a("download_icon", "id"), decodeFile);
                z = true;
            }
            z = false;
        } else {
            String substring = this.f992g.m1076e().substring(7, this.f992g.m1076e().indexOf("."));
            if (substring != null && substring.length() > 0 && (m1178a = m1178a(substring, "drawable")) != 0) {
                notification.contentView.setImageViewResource(m1178a("download_icon", "id"), m1178a);
                z = true;
            }
            z = false;
        }
        if (!z) {
            int m1178a3 = m1178a("push", "drawable");
            if (m1178a3 != 0) {
                notification.contentView.setImageViewResource(m1178a("download_icon", "id"), m1178a3);
            } else {
                notification.contentView.setImageViewResource(m1178a("download_icon", "id"), R.drawable.sym_def_app_icon);
            }
        }
        notification.contentView.setTextViewText(m1178a("download_name", "id"), this.f992g.m1082g());
        notification.contentView.setProgressBar(m1178a("update_notification_progressbar", "id"), 100, 0, false);
        notification.contentView.setTextViewText(m1178a("update_notification_progresstext", "id"), "0%");
        return notification;
    }

    /* renamed from: a */
    public int m1178a(String str, String str2) {
        return this.f990e.getResources().getIdentifier(str, str2, this.f990e.getApplicationInfo().packageName);
    }

    /* renamed from: a */
    public void m1179a(int i) {
        this.f998m = i;
    }

    /* renamed from: a */
    public boolean m1180a() {
        return Environment.getExternalStorageState().equals("mounted");
    }

    /* renamed from: a */
    protected boolean m1181a(String str, String str2, String str3) {
        File filesDir;
        File file;
        HttpResponse execute;
        Header firstHeader;
        boolean m1089k = this.f992g.m1089k();
        this.f994i = m1171b();
        if (!m1089k) {
            Message message = new Message();
            message.what = C0382a.f959b;
            C0384c.m1131a().m1135a(message);
        } else if (this.f994i != null) {
            this.f993h.notify(this.f997l, this.f994i);
            this.f994i.defaults = 0;
            this.f994i.sound = null;
            this.f994i.vibrate = null;
        }
        String substring = (str3 == null || str3.length() == 0) ? str.substring(str.lastIndexOf("/") + 1) : str3;
        if (substring == null || substring.length() == 0) {
            return false;
        }
        boolean m1180a = m1180a();
        this.f988c = m1180a;
        if (m1180a) {
            ActivityC0476a.m1406a("DOWN", "SDCard is ok");
            filesDir = new File(Environment.getExternalStorageDirectory() + "/sdk/Downloads");
            if (!filesDir.exists() && !filesDir.mkdirs()) {
                filesDir = this.f990e.getFilesDir();
            }
        } else {
            filesDir = this.f990e.getFilesDir();
        }
        Process.setThreadPriority(10);
        try {
            execute = new DefaultHttpClient().execute(new HttpGet(str));
        } catch (ClientProtocolException e) {
            file = null;
        } catch (IOException e2) {
            file = null;
        }
        if (execute.getStatusLine().getStatusCode() != 200) {
            return false;
        }
        HttpEntity entity = execute.getEntity();
        long contentLength = entity.getContentLength();
        InputStream content = entity.getContent();
        if (substring.indexOf(".") == -1 && (firstHeader = execute.getFirstHeader("Content-Type")) != null) {
            String m1168a = m1168a(firstHeader.getValue());
            String str4 = null;
            if (m1168a != null && (str4 = MimeTypeMap.getSingleton().getExtensionFromMimeType(m1168a)) != null) {
                str4 = "." + str4;
            }
            substring = substring + (str4 == null ? (m1168a == null || !m1168a.toLowerCase().startsWith("text/")) ? ".bin" : m1168a.equalsIgnoreCase("text/html") ? ".html" : ".txt" : str4);
        }
        File file2 = new File(filesDir.getAbsolutePath() + "/" + substring);
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            byte[] bArr = new byte[1024];
            long j = 0;
            long currentTimeMillis = System.currentTimeMillis();
            while (true) {
                int read = content.read(bArr);
                if (read == -1) {
                    break;
                }
                fileOutputStream.write(bArr, 0, read);
                if (m1089k && this.f994i != null) {
                    j += read;
                    if (j == contentLength) {
                        m1169a(this.f997l, (int) ((100 * j) / contentLength), this.f994i);
                    } else if (System.currentTimeMillis() - currentTimeMillis > 2000) {
                        currentTimeMillis = System.currentTimeMillis();
                        m1169a(this.f997l, (int) ((100 * j) / contentLength), this.f994i);
                    }
                }
            }
            fileOutputStream.close();
            content.close();
            file = file2;
        } catch (ClientProtocolException e3) {
            file = file2;
        } catch (IOException e4) {
            file = file2;
        }
        this.f987b = file;
        return true;
    }

    @Override // java.lang.Runnable
    public void run() {
        Looper.prepare();
        this.f989d = new HandlerC0393d(this);
        if (this.f992g.m1073d() != null) {
            try {
                C0282f.m743a().m758a(this.f991f, "10050");
                if (m1181a(this.f992g.m1073d(), this.f992g.m1076e(), this.f992g.m1082g())) {
                    C0282f.m743a().m758a(this.f991f, "10060");
                    this.f986a.what = 1;
                    this.f989d.sendMessage(this.f986a);
                } else {
                    this.f986a.what = 2;
                    this.f989d.sendMessage(this.f986a);
                }
            } catch (Exception e) {
                this.f986a.what = 2;
                this.f989d.sendMessage(this.f986a);
            }
        }
        Looper.loop();
    }
}
