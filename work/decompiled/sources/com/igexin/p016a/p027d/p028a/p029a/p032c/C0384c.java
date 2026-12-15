package com.igexin.p016a.p027d.p028a.p029a.p032c;

import android.content.Context;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.database.Cursor;
import android.os.Handler;
import android.os.Message;
import com.igexin.p016a.p018b.C0270a;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p027d.p028a.p029a.p033d.C0389a;
import com.igexin.p016a.p027d.p028a.p029a.p035f.C0398d;
import com.igexin.p016a.p052g.p053a.C0450c;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import com.t4game.Defaults;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

/* renamed from: com.igexin.a.d.a.a.c.c */
/* loaded from: classes.dex */
public class C0384c {

    /* renamed from: c */
    private static C0384c f961c;

    /* renamed from: a */
    private C0389a f962a;

    /* renamed from: b */
    private Context f963b;

    /* renamed from: d */
    private ConcurrentLinkedQueue f964d = new ConcurrentLinkedQueue();

    /* renamed from: e */
    private Handler f965e;

    /* renamed from: f */
    private C0388g f966f;

    private C0384c(Context context) {
        this.f963b = context;
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addDataScheme("package");
        intentFilter.addAction("com.igexin.sdk.action.INSTALL");
        intentFilter.addAction("android.intent.action.PACKAGE_ADDED");
        intentFilter.addAction("android.intent.action.PACKAGE_REMOVED");
        this.f963b.registerReceiver(C0386e.m1146a(), intentFilter);
        this.f966f = new C0388g();
    }

    /* renamed from: a */
    public static C0384c m1131a() {
        if (f961c == null) {
            f961c = new C0384c(C0387f.f971a);
        }
        return f961c;
    }

    /* renamed from: a */
    private void m1132a(File file) {
        for (File file2 : file.listFiles()) {
            while (file2.exists()) {
                if (file2.isFile()) {
                    file2.delete();
                } else if (!file2.delete()) {
                    m1132a(file2);
                }
            }
        }
        file.delete();
    }

    /* JADX WARN: Code restructure failed: missing block: B:18:0x005c, code lost:
    
        r1 = "";
     */
    /* JADX WARN: Code restructure failed: missing block: B:19:0x005d, code lost:
    
        if (r0 != null) goto L16;
     */
    /* JADX WARN: Code restructure failed: missing block: B:20:0x005f, code lost:
    
        r0.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:21:0x0063, code lost:
    
        return r1;
     */
    /* renamed from: a */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public java.lang.String m1133a(java.lang.String r10) {
        /*
            r9 = this;
            r6 = 0
            java.lang.String r0 = "image"
            java.lang.String r7 = ""
            java.lang.String r0 = ""
            com.igexin.a.d.a.a.d.a r0 = r9.m1140d()
            r9.f962a = r0
            com.igexin.a.d.a.a.d.a r0 = r9.f962a     // Catch: java.lang.Throwable -> L6c java.lang.Exception -> L79
            java.lang.String r1 = "image"
            r2 = 1
            java.lang.String[] r2 = new java.lang.String[r2]     // Catch: java.lang.Throwable -> L6c java.lang.Exception -> L79
            r3 = 0
            java.lang.String r4 = "imageurl"
            r2[r3] = r4     // Catch: java.lang.Throwable -> L6c java.lang.Exception -> L79
            r3 = 1
            java.lang.String[] r3 = new java.lang.String[r3]     // Catch: java.lang.Throwable -> L6c java.lang.Exception -> L79
            r4 = 0
            r3[r4] = r10     // Catch: java.lang.Throwable -> L6c java.lang.Exception -> L79
            r4 = 0
            r5 = 0
            android.database.Cursor r0 = r0.m1150a(r1, r2, r3, r4, r5)     // Catch: java.lang.Throwable -> L6c java.lang.Exception -> L79
            if (r0 == 0) goto L64
        L27:
            r1 = r7
        L28:
            boolean r2 = r0.moveToNext()     // Catch: java.lang.Throwable -> L74 java.lang.Exception -> L7d
            if (r2 == 0) goto L65
            java.lang.String r2 = "imagesrc"
            int r2 = r0.getColumnIndexOrThrow(r2)     // Catch: java.lang.Throwable -> L74 java.lang.Exception -> L7d
            java.lang.String r1 = r0.getString(r2)     // Catch: java.lang.Throwable -> L74 java.lang.Exception -> L7d
            java.io.File r2 = new java.io.File     // Catch: java.lang.Throwable -> L74 java.lang.Exception -> L7d
            r2.<init>(r1)     // Catch: java.lang.Throwable -> L74 java.lang.Exception -> L7d
            boolean r2 = r2.exists()     // Catch: java.lang.Throwable -> L74 java.lang.Exception -> L7d
            if (r2 != 0) goto L28
            java.lang.String r1 = ""
            com.igexin.a.d.a.a.d.a r1 = r9.f962a     // Catch: java.lang.Exception -> L5b java.lang.Throwable -> L74
            java.lang.String r2 = "image"
            r3 = 1
            java.lang.String[] r3 = new java.lang.String[r3]     // Catch: java.lang.Exception -> L5b java.lang.Throwable -> L74
            r4 = 0
            java.lang.String r5 = "imageurl"
            r3[r4] = r5     // Catch: java.lang.Exception -> L5b java.lang.Throwable -> L74
            r4 = 1
            java.lang.String[] r4 = new java.lang.String[r4]     // Catch: java.lang.Exception -> L5b java.lang.Throwable -> L74
            r5 = 0
            r4[r5] = r10     // Catch: java.lang.Exception -> L5b java.lang.Throwable -> L74
            r1.m1152a(r2, r3, r4)     // Catch: java.lang.Exception -> L5b java.lang.Throwable -> L74
            goto L27
        L5b:
            r1 = move-exception
            r1 = r7
        L5d:
            if (r0 == 0) goto L7f
            r0.close()
            r0 = r1
        L63:
            return r0
        L64:
            r1 = r7
        L65:
            if (r0 == 0) goto L7f
            r0.close()
            r0 = r1
            goto L63
        L6c:
            r0 = move-exception
            r1 = r6
        L6e:
            if (r1 == 0) goto L73
            r1.close()
        L73:
            throw r0
        L74:
            r1 = move-exception
            r8 = r1
            r1 = r0
            r0 = r8
            goto L6e
        L79:
            r0 = move-exception
            r0 = r6
            r1 = r7
            goto L5d
        L7d:
            r2 = move-exception
            goto L5d
        L7f:
            r0 = r1
            goto L63
        */
        throw new UnsupportedOperationException("Method not decompiled: com.igexin.p016a.p027d.p028a.p029a.p032c.C0384c.m1133a(java.lang.String):java.lang.String");
    }

    /* renamed from: a */
    public void m1134a(HandlerC0383b handlerC0383b) {
        this.f965e = handlerC0383b;
    }

    /* renamed from: a */
    public boolean m1135a(Message message) {
        if (this.f965e == null) {
            this.f964d.add(message);
            return false;
        }
        this.f965e.sendMessage(message);
        return true;
    }

    /* renamed from: b */
    public String m1136b(String str) {
        boolean z;
        boolean z2;
        List<PackageInfo> installedPackages = C0343g.f849i.getPackageManager().getInstalledPackages(MessageCommands.SPRITE_VIEW_MESSAGE);
        String str2 = null;
        for (int i = 0; i < installedPackages.size(); i++) {
            boolean z3 = false;
            PackageInfo packageInfo = installedPackages.get(i);
            ServiceInfo[] serviceInfoArr = packageInfo.services;
            String str3 = packageInfo.packageName;
            if (serviceInfoArr != null) {
                boolean z4 = false;
                boolean z5 = false;
                boolean z6 = false;
                for (ServiceInfo serviceInfo : serviceInfoArr) {
                    String str4 = serviceInfo.name;
                    if (str4.equals("com.baidu.android.pushservice.PushService")) {
                        z4 = true;
                    } else if (str4.equals("cn.jpush.android.service.PushService")) {
                        z6 = true;
                    } else if (str4.equals("com.jnt.pushmedium.JntPushService")) {
                        z5 = true;
                    }
                }
                z2 = z5;
                z3 = z6;
                z = z4;
            } else {
                z = false;
                z2 = false;
            }
            boolean containsKey = packageInfo.applicationInfo.metaData != null ? packageInfo.applicationInfo.metaData.containsKey("UMENG_APPKEY") : false;
            if (z || containsKey || z3 || z2) {
                str2 = (str2 != null ? str2 + Defaults.CUTSTRING + C0282f.m743a().m751a(false, 4) : C0282f.m743a().m751a(false, 4)) + str + "|" + str3 + "|" + z + "|" + containsKey + "|" + z2 + "|" + z3;
            }
        }
        return str2;
    }

    /* renamed from: b */
    public boolean m1137b() {
        this.f966f.start();
        return true;
    }

    /* renamed from: c */
    public void m1138c() {
        Iterator it = this.f964d.iterator();
        while (it.hasNext()) {
            Message message = (Message) it.next();
            if (this.f965e != null) {
                this.f965e.sendMessage(message);
            }
        }
    }

    /* renamed from: c */
    public void m1139c(String str) {
        String str2 = C0343g.f847g + "." + str + ".log";
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        File file = new File("/sdcard/libs/");
        if (file.exists()) {
            for (String str3 : file.list()) {
                if (str3.equals(str2)) {
                    try {
                        BufferedInputStream bufferedInputStream = new BufferedInputStream(new FileInputStream(new File("/sdcard/libs/" + str2)));
                        for (int read = bufferedInputStream.read(); read != -1; read = bufferedInputStream.read()) {
                            byteArrayOutputStream.write(read);
                            if (byteArrayOutputStream.size() >= 51200) {
                                C0472d.m1371c().m1445a((AbstractC0487d) new C0450c(new C0398d(C0343g.m1023a(), byteArrayOutputStream.toByteArray())), false, true);
                                byteArrayOutputStream.reset();
                                bufferedInputStream.mark(read);
                                bufferedInputStream.reset();
                            }
                        }
                        if (byteArrayOutputStream.size() < 51200) {
                            C0472d.m1371c().m1445a((AbstractC0487d) new C0450c(new C0398d(C0343g.m1023a(), byteArrayOutputStream.toByteArray())), false, true);
                        }
                        bufferedInputStream.close();
                    } catch (Exception e) {
                    }
                }
            }
        }
    }

    /* renamed from: d */
    public C0389a m1140d() {
        if (this.f962a == null) {
            this.f962a = new C0389a(this.f963b);
        }
        return this.f962a;
    }

    /* renamed from: e */
    public boolean m1141e() {
        try {
            ActivityInfo[] activityInfoArr = this.f963b.getPackageManager().getPackageInfo(this.f963b.getApplicationContext().getPackageName(), 1).activities;
            if (activityInfoArr != null) {
                for (ActivityInfo activityInfo : activityInfoArr) {
                    if (activityInfo.name.indexOf("PushActivity") != -1) {
                        return true;
                    }
                }
            }
        } catch (PackageManager.NameNotFoundException e) {
        }
        return false;
    }

    /* renamed from: f */
    public void m1142f() {
        Cursor cursor;
        Cursor cursor2;
        try {
            cursor2 = m1140d().m1149a("image", new String[]{"taskid"}, "createtime <= " + String.valueOf(System.currentTimeMillis() - 604800000));
            if (cursor2 != null) {
                while (cursor2.moveToNext()) {
                    try {
                        String string = cursor2.getString(cursor2.getColumnIndexOrThrow("taskid"));
                        m1140d().m1152a("image", new String[]{"taskid"}, new String[]{string});
                        File file = new File(C0270a.f622f + string);
                        if (file.exists()) {
                            m1132a(file);
                        }
                    } catch (Exception e) {
                        if (cursor2 != null) {
                            cursor2.close();
                            return;
                        }
                        return;
                    } catch (Throwable th) {
                        cursor = cursor2;
                        th = th;
                        if (cursor != null) {
                            cursor.close();
                        }
                        throw th;
                    }
                }
            }
            if (cursor2 != null) {
                cursor2.close();
            }
        } catch (Exception e2) {
            cursor2 = null;
        } catch (Throwable th2) {
            th = th2;
            cursor = null;
        }
    }

    /* renamed from: g */
    public void m1143g() {
        File file = new File(C0270a.f623g);
        if (file.exists()) {
            for (File file2 : file.listFiles(new C0385d(this))) {
                if (file2.exists()) {
                    m1132a(file2);
                }
            }
        }
    }

    /* renamed from: h */
    public String m1144h() {
        List<PackageInfo> installedPackages = C0343g.f849i.getPackageManager().getInstalledPackages(4);
        if (installedPackages.size() == 0) {
            return null;
        }
        String m751a = C0282f.m743a().m751a(false, 5);
        String str = "";
        int i = 0;
        for (PackageInfo packageInfo : installedPackages) {
            i++;
            if ((packageInfo.applicationInfo.flags & 1) != 1) {
                ServiceInfo[] serviceInfoArr = packageInfo.services;
                String str2 = packageInfo.packageName;
                if (serviceInfoArr != null && serviceInfoArr.length > 0) {
                    String str3 = serviceInfoArr[0].name;
                    for (int i2 = 1; i2 < serviceInfoArr.length; i2++) {
                        str3 = str3 + "," + serviceInfoArr[i2].name;
                    }
                    str = ((str + m751a) + "|" + str2) + "|" + str3 + Defaults.CUTSTRING;
                }
            }
        }
        return str;
    }

    /* renamed from: i */
    public void m1145i() {
        this.f963b.unregisterReceiver(C0386e.m1146a());
    }
}
