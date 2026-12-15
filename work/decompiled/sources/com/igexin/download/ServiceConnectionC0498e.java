package com.igexin.download;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;
import java.lang.reflect.InvocationTargetException;

/* renamed from: com.igexin.download.e */
/* loaded from: classes.dex */
public class ServiceConnectionC0498e implements ServiceConnection {

    /* renamed from: a */
    final /* synthetic */ DownloadService f1354a;

    public ServiceConnectionC0498e(DownloadService downloadService) {
        this.f1354a = downloadService;
    }

    /* renamed from: a */
    public void m1515a() {
        Object obj;
        synchronized (this.f1354a) {
            obj = this.f1354a.f1334h;
            if (obj != null) {
                this.f1354a.f1334h = null;
                try {
                    this.f1354a.unbindService(this);
                } catch (IllegalArgumentException e) {
                }
            }
        }
    }

    @Override // android.content.ServiceConnection
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        Object obj;
        this.f1354a.f1333g = false;
        synchronized (this.f1354a) {
            try {
                this.f1354a.f1334h = Class.forName("android.media.IMediaScannerService").getField("Stub").getType().getMethod("asInterface", IBinder.class).invoke(null, iBinder);
                obj = this.f1354a.f1334h;
                if (obj != null) {
                    this.f1354a.m1482a();
                }
            } catch (ClassNotFoundException e) {
            } catch (IllegalAccessException e2) {
            } catch (IllegalArgumentException e3) {
            } catch (NoSuchFieldException e4) {
            } catch (NoSuchMethodException e5) {
            } catch (SecurityException e6) {
            } catch (InvocationTargetException e7) {
            }
        }
    }

    @Override // android.content.ServiceConnection
    public void onServiceDisconnected(ComponentName componentName) {
        synchronized (this.f1354a) {
            this.f1354a.f1334h = null;
        }
    }
}
