package com.zjh.background;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;
import java.util.concurrent.atomic.AtomicBoolean;

/* loaded from: classes.dex */
public final class SessionService extends Service {
    private static final String CHANNEL = "zjh_online_session";
    private static final long CHECK_MS = 5000;
    private static final long LEASE_MS = 30000;
    private static final int NOTICE = 24401;
    private static final String TAG = "ZjhSession";
    private static Object blocked;
    private static SessionService instance;
    private static volatile State latest;
    private static long nextStart;
    private final Runnable check = new Runnable() { // from class: com.zjh.background.SessionService.2
        @Override // java.lang.Runnable
        public void run() {
            SessionService.this.reconcile();
            if (SessionService.this.promoted) {
                SessionService.MAIN.postDelayed(this, SessionService.CHECK_MS);
            }
        }
    };
    private boolean promoted;
    private PowerManager.WakeLock wake;
    private long wakeRenewed;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean POSTED = new AtomicBoolean();
    private static final Runnable APPLY = new Runnable() { // from class: com.zjh.background.SessionService.1
        @Override // java.lang.Runnable
        public void run() {
            SessionService.POSTED.set(false);
            State state = SessionService.latest;
            if (state == null) {
                return;
            }
            if (state.foreground && state.online) {
                Object unused = SessionService.blocked = null;
            }
            if (SessionService.instance != null) {
                SessionService.instance.reconcile();
                return;
            }
            long elapsedRealtime = SystemClock.elapsedRealtime();
            if (state.online && state.foreground && state.token != SessionService.blocked && elapsedRealtime - state.received < SessionService.LEASE_MS && elapsedRealtime >= SessionService.nextStart) {
                long unused2 = SessionService.nextStart = elapsedRealtime + SessionService.LEASE_MS;
                try {
                    Intent intent = new Intent(state.context, (Class<?>) SessionService.class);
                    if (Build.VERSION.SDK_INT >= 26) {
                        state.context.startForegroundService(intent);
                    } else {
                        state.context.startService(intent);
                    }
                } catch (RuntimeException e) {
                    Log.w(SessionService.TAG, "foreground service unavailable; connection behavior unchanged", e);
                }
            }
        }
    };

    private static final class State {
        final Context context;
        final boolean foreground;
        final boolean online;
        final long received = SystemClock.elapsedRealtime();
        final Object token;

        State(Context context, Object obj, boolean z, boolean z2) {
            this.context = context.getApplicationContext();
            this.token = obj;
            this.online = z;
            this.foreground = z2;
        }
    }

    public static void update(Context context, Object obj, boolean z, boolean z2) {
        if (context == null || obj == null) {
            return;
        }
        synchronized (SessionService.class) {
            if (!z) {
                if (latest != null && obj != latest.token) {
                    return;
                }
            }
            latest = new State(context, obj, z, z2);
            if (POSTED.compareAndSet(false, true)) {
                MAIN.post(APPLY);
            }
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        instance = this;
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        try {
            startForeground(NOTICE, notification());
            this.promoted = true;
            nextStart = 0L;
            MAIN.removeCallbacks(this.check);
            reconcile();
            if (this.promoted) {
                MAIN.postDelayed(this.check, CHECK_MS);
                return 2;
            }
            return 2;
        } catch (RuntimeException e) {
            Log.w(TAG, "cannot protect game process", e);
            stopProtection();
            return 2;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reconcile() {
        State state = latest;
        if (state == null || !state.online || state.token == blocked || SystemClock.elapsedRealtime() - state.received >= LEASE_MS) {
            if (state != null && state.online) {
                blocked = state.token;
            }
            stopProtection();
            return;
        }
        if (this.promoted) {
            try {
                if (!state.foreground) {
                    if (this.wake == null) {
                        this.wake = ((PowerManager) getSystemService("power")).newWakeLock(1, "zjh:online-session");
                        this.wake.setReferenceCounted(false);
                    }
                    long elapsedRealtime = SystemClock.elapsedRealtime();
                    if (!this.wake.isHeld() || elapsedRealtime - this.wakeRenewed >= CHECK_MS) {
                        this.wake.acquire(LEASE_MS);
                        this.wakeRenewed = elapsedRealtime;
                        return;
                    }
                    return;
                }
                releaseWake();
            } catch (RuntimeException e) {
                blocked = state.token;
                Log.w(TAG, "wake protection unavailable", e);
                stopProtection();
            }
        }
    }

    private Notification notification() {
        PendingIntent activity = PendingIntent.getActivity(this, NOTICE, getPackageManager().getLaunchIntentForPackage(getPackageName()), (Build.VERSION.SDK_INT >= 23 ? 67108864 : 0) | 134217728);
        if (Build.VERSION.SDK_INT >= 26) {
            ((NotificationManager) getSystemService("notification")).createNotificationChannel(new NotificationChannel(CHANNEL, "在线连接", 2));
        }
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
        builder.setSmallIcon(getApplicationInfo().icon).setContentTitle("重生ol在线连接").setContentText("返回桌面后保持当前连接；退出游戏后断线").setContentIntent(activity).setOngoing(true).setOnlyAlertOnce(true);
        return builder.build();
    }

    private void releaseWake() {
        try {
            if (this.wake == null || !this.wake.isHeld()) {
                return;
            }
            this.wake.release();
        } catch (RuntimeException e) {
            Log.w(TAG, "wake release failed; timeout remains bounded", e);
        }
    }

    private void stopProtection() {
        this.promoted = false;
        MAIN.removeCallbacks(this.check);
        releaseWake();
        stopForeground(true);
        stopSelf();
    }

    private void endProcess() {
        State state = latest;
        if (state != null) {
            blocked = state.token;
        }
        try {
            stopProtection();
        } finally {
            Process.killProcess(Process.myPid());
        }
    }

    @Override // android.app.Service
    public void onTaskRemoved(Intent intent) {
        endProcess();
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.promoted = false;
        MAIN.removeCallbacks(this.check);
        releaseWake();
        if (instance == this) {
            instance = null;
        }
        super.onDestroy();
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }
}
