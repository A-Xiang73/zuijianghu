package com.zjh.update;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.webkit.WebView;
import com.alipay.sdk.cons.C0179b;
import com.t4game.Defaults;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.URL;
import java.security.PublicKey;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.net.ssl.HttpsURLConnection;

/* loaded from: classes.dex */
public final class OnlineUpdate {
    private static final String PUBLIC_KEY = "MIIBojANBgkqhkiG9w0BAQEFAAOCAY8AMIIBigKCAYEAsHDSvrvtyPXlGVd/B0EWf8bsc9M8QDbE+dpx/BK0dEXNEntM9VwHEMwwAbVpVaoyUVsjOQXgMxK4KMh+HTdK/Qy7m5nv0t84Nm7xd1AaMl4goZrja1REq6n869yvcPt0cV1d70DPwwN1Anj6N7xalcFPu2i7gIrC8QbYJkPCHOx5tZdszYMP0d2BDfLCCGJTUmERORg+63ocWMI6UiS3TwrnmsMWsyJs2a1zxSTLPaTLc5wd7kGQBnHFIC0ww67wkBZ0U6O1TgQkc3T87m1305z6JBP6Cm7Mm5QM0jGJI3eIhtHfVIeCsaKc5TKmvscDzhM9VbSFQUsAUy8PL0FMv4LrkwDqrizIqDcNtEXWEETFcKOgOzWAYtKqKhab+FEy0HMNlISFXk/0rutXo4LafcQdT1O59/sEnNXmPh+d5O22JpifvU3LXY1OesCbjBvtaspEyhlmiVUUlqX9N9dS/7gstha6LQEYwR8RKMAoQaRWAdBgmce856/CKQ61mzfBAgMBAAE=";
    private static final String TAG = "ZjhUpdate";
    private static volatile ClassLoader loader;
    private static volatile boolean patchRunning;
    private static volatile SharedPreferences state;
    private static final Object BOOT_LOCK = new Object();
    private static final Object START_LOCK = new Object();
    private static volatile long runningRelease = 350;
    private static final AtomicBoolean healthy = new AtomicBoolean(false);
    private static WeakReference<Activity> starting = new WeakReference<>(null);

    private OnlineUpdate() {
    }

    public static void start(Thread thread, Activity activity) {
        synchronized (START_LOCK) {
            if (starting.get() == activity) {
                return;
            }
            starting = new WeakReference<>(activity);
            thread.start();
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:37:0x0130 A[Catch: Exception -> 0x01e3, all -> 0x01e5, TryCatch #1 {all -> 0x01e5, blocks: (B:23:0x0049, B:25:0x006c, B:27:0x007c, B:32:0x0099, B:34:0x00b1, B:37:0x0130, B:39:0x0157, B:42:0x015e, B:43:0x0165, B:44:0x0166, B:46:0x0189, B:48:0x019b, B:49:0x01b6, B:53:0x01a4, B:54:0x01ab, B:55:0x01ac, B:56:0x01b3, B:57:0x01b4, B:59:0x00b7, B:61:0x00bc, B:63:0x00c2, B:65:0x00d0, B:68:0x00d9, B:70:0x00e1, B:73:0x00ef, B:79:0x0122, B:81:0x01e9, B:83:0x01f4, B:84:0x01f9, B:90:0x0096), top: B:22:0x0049, outer: #5 }] */
    /* JADX WARN: Removed duplicated region for block: B:57:0x01b4 A[Catch: Exception -> 0x01e3, all -> 0x01e5, TryCatch #1 {all -> 0x01e5, blocks: (B:23:0x0049, B:25:0x006c, B:27:0x007c, B:32:0x0099, B:34:0x00b1, B:37:0x0130, B:39:0x0157, B:42:0x015e, B:43:0x0165, B:44:0x0166, B:46:0x0189, B:48:0x019b, B:49:0x01b6, B:53:0x01a4, B:54:0x01ab, B:55:0x01ac, B:56:0x01b3, B:57:0x01b4, B:59:0x00b7, B:61:0x00bc, B:63:0x00c2, B:65:0x00d0, B:68:0x00d9, B:70:0x00e1, B:73:0x00ef, B:79:0x0122, B:81:0x01e9, B:83:0x01f4, B:84:0x01f9, B:90:0x0096), top: B:22:0x0049, outer: #5 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static java.lang.ClassLoader prepare(android.content.Context r17) {
        /*
            Method dump skipped, instructions count: 525
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.zjh.update.OnlineUpdate.prepare(android.content.Context):java.lang.ClassLoader");
    }

    static UpdateManifest local(String str, File file, PublicKey publicKey) {
        if (str.isEmpty()) {
            return null;
        }
        try {
            UpdateManifest verify = UpdateManifest.verify(str, publicKey);
            verify.checkFile(verify.file(file));
            return verify;
        } catch (Exception e) {
            Log.w(TAG, "local payload rejected", e);
            return null;
        }
    }

    static void activate(SharedPreferences sharedPreferences, UpdateManifest updateManifest) throws IOException {
        if (!sharedPreferences.edit().putString("previous", sharedPreferences.getString("active", "")).putString("active", updateManifest.envelope).putLong("activeRelease", updateManifest.release).putLong("highest", Math.max(updateManifest.release, sharedPreferences.getLong("highest", 1L))).putBoolean("trial", true).commit()) {
            throw new IOException("activation journal failed");
        }
    }

    static void recoverInterrupted(SharedPreferences sharedPreferences) {
        if (sharedPreferences.getBoolean("trial", false)) {
            rollback(sharedPreferences);
        }
    }

    static void rollback(SharedPreferences sharedPreferences) {
        long j = sharedPreferences.getLong("activeRelease", 0L);
        Log.w(TAG, "rollback bad=" + j + " journal=" + sharedPreferences.edit().putString("active", sharedPreferences.getString("previous", "")).putString("previous", "").putLong("bad", j).putLong("activeRelease", 0L).putBoolean("trial", false).commit());
    }

    public static void healthy() {
        if (healthy.compareAndSet(false, true)) {
            SharedPreferences sharedPreferences = state;
            if (patchRunning && sharedPreferences != null && !sharedPreferences.edit().putBoolean("trial", false).putLong("activeRelease", runningRelease).commit()) {
                Log.e(TAG, "health journal failed; next startup will retain previous version");
            } else {
                Log.i(TAG, "healthy release=" + runningRelease);
            }
        }
    }

    private static HttpsURLConnection connect(String str, int i) throws Exception {
        URL url = new URL(str);
        if (!C0179b.f335a.equals(url.getProtocol()) || !"39.109.109.38".equals(url.getHost()) || url.getPort() != -1 || url.getUserInfo() != null) {
            throw new IOException("unexpected update origin");
        }
        HttpsURLConnection httpsURLConnection = (HttpsURLConnection) url.openConnection();
        httpsURLConnection.setInstanceFollowRedirects(false);
        httpsURLConnection.setConnectTimeout(i);
        httpsURLConnection.setReadTimeout(i);
        httpsURLConnection.setUseCaches(false);
        httpsURLConnection.setRequestProperty("Accept-Encoding", "identity");
        httpsURLConnection.setRequestProperty("User-Agent", "ZJH-Updater/1");
        return httpsURLConnection;
    }

    static byte[] fetch(String str, int i) throws Exception {
        HttpsURLConnection connect = connect(str, 5000);
        try {
            if (connect.getResponseCode() != 200) {
                throw new IOException("manifest HTTP " + connect.getResponseCode());
            }
            InputStream inputStream = connect.getInputStream();
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            try {
                byte[] bArr = new byte[4096];
                long elapsedRealtime = SystemClock.elapsedRealtime() + Defaults.chatLimitTime;
                while (true) {
                    int read = inputStream.read(bArr);
                    if (read != -1) {
                        if (byteArrayOutputStream.size() + read > i || SystemClock.elapsedRealtime() > elapsedRealtime) {
                            break;
                        }
                        byteArrayOutputStream.write(bArr, 0, read);
                    } else {
                        inputStream.close();
                        return byteArrayOutputStream.toByteArray();
                    }
                }
                throw new IOException("manifest bound");
            } catch (Throwable th) {
                inputStream.close();
                throw th;
            }
        } finally {
            connect.disconnect();
        }
    }

    static void download(UpdateManifest updateManifest, File file, Progress progress) throws Exception {
        boolean exists;
        File file2 = updateManifest.file(file);
        if (file2.isFile()) {
            updateManifest.checkFile(file2);
            return;
        }
        if (file.getUsableSpace() < (updateManifest.bytes * 2) + 16777216) {
            throw new IOException("insufficient update space");
        }
        File file3 = new File(file, "download.tmp");
        if (file3.exists() && !file3.delete()) {
            throw new IOException("stale download");
        }
        HttpsURLConnection connect = connect(UpdateManifest.ORIGIN + updateManifest.path, 10000);
        try {
            if (connect.getResponseCode() != 200) {
                throw new IOException("payload HTTP " + connect.getResponseCode());
            }
            FileOutputStream fileOutputStream = new FileOutputStream(file3);
            try {
                if (!file3.setReadOnly()) {
                    throw new IOException("payload permission");
                }
                InputStream inputStream = connect.getInputStream();
                try {
                    byte[] bArr = new byte[32768];
                    long elapsedRealtime = SystemClock.elapsedRealtime() + 120000;
                    long j = 0;
                    while (true) {
                        int read = inputStream.read(bArr);
                        if (read == -1) {
                            if (j != updateManifest.bytes) {
                                throw new EOFException("incomplete update");
                            }
                            fileOutputStream.getFD().sync();
                            fileOutputStream.close();
                            updateManifest.checkFile(file3);
                            if (!file3.renameTo(file2)) {
                                throw new IOException("payload atomic rename failed");
                            }
                            if (exists) {
                                return;
                            } else {
                                return;
                            }
                        }
                        j += read;
                        if (j > updateManifest.bytes || SystemClock.elapsedRealtime() > elapsedRealtime) {
                            break;
                        }
                        fileOutputStream.write(bArr, 0, read);
                        progress.percent((100 * j) / updateManifest.bytes);
                    }
                    throw new IOException("payload bound");
                } finally {
                    inputStream.close();
                }
            } catch (Throwable th) {
                fileOutputStream.close();
                throw th;
            }
        } finally {
            connect.disconnect();
            if (file3.exists()) {
                file3.delete();
            }
        }
    }

    static void prune(File file, SharedPreferences sharedPreferences, PublicKey publicKey) {
        UpdateManifest local = local(sharedPreferences.getString("active", ""), file, publicKey);
        UpdateManifest local2 = local(sharedPreferences.getString("previous", ""), file, publicKey);
        File[] listFiles = file.listFiles();
        if (listFiles == null) {
            return;
        }
        for (File file2 : listFiles) {
            boolean z = (local != null && (file2.equals(local.file(file)) || file2.getName().equals(new StringBuilder().append("cache-").append(local.release).toString()))) || (local2 != null && (file2.equals(local2.file(file)) || file2.getName().equals(new StringBuilder().append("cache-").append(local2.release).toString())));
            if (!z && file2.isFile() && (file2.getName().matches("game-[0-9]+-[0-9a-f]{64}\\.zip") || file2.getName().equals("download.tmp"))) {
                file2.delete();
            }
            if (!z && file2.isDirectory() && file2.getName().matches("cache-[0-9]+")) {
                File[] listFiles2 = file2.listFiles();
                if (listFiles2 != null) {
                    for (File file3 : listFiles2) {
                        if (file3.isFile()) {
                            file3.delete();
                        }
                    }
                }
                file2.delete();
            }
        }
    }

    public static InputStream resource(Class<?> cls, String str) {
        ClassLoader classLoader = loader;
        if (classLoader instanceof GameLoader) {
            InputStream resourceAsStream = classLoader.getResourceAsStream(str.startsWith("/") ? str.substring(1) : cls.getName().substring(0, cls.getName().lastIndexOf(46) + 1).replace('.', '/') + str);
            if (resourceAsStream != null) {
                return resourceAsStream;
            }
        }
        return cls.getResourceAsStream(str);
    }

    private static void card(String str, Class<?>[] clsArr, Object[] objArr) {
        ClassLoader classLoader = loader;
        if (classLoader == null) {
            return;
        }
        try {
            classLoader.loadClass("com.t4game.CardRechargeUi").getMethod(str, clsArr).invoke(null, objArr);
        } catch (Exception e) {
            Log.e(TAG, "card callback " + str, e);
        }
    }

    public static void resume() {
        card("resume", new Class[0], new Object[0]);
    }

    public static void secureShop(Activity activity, WebView webView, String str) {
        card("secureShop", new Class[]{Activity.class, WebView.class, String.class}, new Object[]{activity, webView, str});
    }

    public static void release(WebView webView, String str) {
        card("release", new Class[]{WebView.class, String.class}, new Object[]{webView, str});
    }

    static final class Progress {
        final WeakReference<Activity> activity;
        boolean apk;
        volatile boolean closed;
        ProgressDialog dialog;

        /* renamed from: ui */
        final Handler f1706ui = new Handler(Looper.getMainLooper());
        long lastPercent = -1;

        Progress(Activity activity) {
            this.activity = new WeakReference<>(activity);
        }

        void percent(long j) {
            long j2 = j / 5;
            if (j2 != this.lastPercent) {
                this.lastPercent = j2;
                show("正在更新游戏 " + j + "%");
            }
        }

        void show(final String str) {
            this.f1706ui.post(new Runnable() { // from class: com.zjh.update.OnlineUpdate.Progress.1
                @Override // java.lang.Runnable
                public void run() {
                    Activity activity = Progress.this.activity.get();
                    if (Progress.this.closed || activity == null || activity.isFinishing()) {
                        return;
                    }
                    if (Progress.this.dialog == null) {
                        Progress.this.dialog = new ProgressDialog(activity);
                        Progress.this.dialog.setTitle("重生ol");
                        Progress.this.dialog.setCancelable(false);
                    }
                    Progress.this.dialog.setMessage(str);
                    if (!Progress.this.dialog.isShowing()) {
                        Progress.this.dialog.show();
                    }
                }
            });
        }

        void requireApk() {
            this.apk = true;
        }

        void close() {
            this.closed = true;
            this.f1706ui.post(new Runnable() { // from class: com.zjh.update.OnlineUpdate.Progress.2
                @Override // java.lang.Runnable
                public void run() {
                    if (Progress.this.dialog != null) {
                        Progress.this.dialog.dismiss();
                        Progress.this.dialog = null;
                    }
                    final Activity activity = Progress.this.activity.get();
                    if (Progress.this.apk && activity != null && !activity.isFinishing()) {
                        new AlertDialog.Builder(activity).setTitle("发现新的安装包").setMessage("本次更新需要覆盖安装，账号和设置会保留。").setPositiveButton("打开下载", new DialogInterface.OnClickListener() { // from class: com.zjh.update.OnlineUpdate.Progress.2.1
                            @Override // android.content.DialogInterface.OnClickListener
                            public void onClick(DialogInterface dialogInterface, int i) {
                                activity.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://39.109.109.38/client-updates/latest.apk")));
                            }
                        }).setNegativeButton("稍后", (DialogInterface.OnClickListener) null).show();
                    }
                }
            });
        }
    }
}
