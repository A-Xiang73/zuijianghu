package com.igexin.download;

import android.app.Service;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Intent;
import android.database.CharArrayBuffer;
import android.database.Cursor;
import android.os.IBinder;
import com.alipay.sdk.packet.AbstractC0194d;
import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class DownloadService extends Service {

    /* renamed from: a */
    static boolean f1327a = false;

    /* renamed from: b */
    private C0497d f1328b;

    /* renamed from: c */
    private ArrayList f1329c;

    /* renamed from: d */
    private C0499f f1330d;

    /* renamed from: e */
    private boolean f1331e;

    /* renamed from: f */
    private ServiceConnectionC0498e f1332f;

    /* renamed from: g */
    private boolean f1333g;

    /* renamed from: h */
    private Object f1334h;

    /* renamed from: i */
    private CharArrayBuffer f1335i;

    /* renamed from: j */
    private CharArrayBuffer f1336j;

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: a */
    public long m1476a(int i, long j) {
        DownloadInfo downloadInfo = (DownloadInfo) this.f1329c.get(i);
        if (Downloads.isStatusCompleted(downloadInfo.mStatus)) {
            return -1L;
        }
        if (downloadInfo.mStatus == 193 && downloadInfo.mNumFailed != 0) {
            long restartTime = downloadInfo.restartTime();
            if (restartTime <= j) {
                return 0L;
            }
            return restartTime - j;
        }
        return 0L;
    }

    /* renamed from: a */
    private String m1481a(String str, Cursor cursor, String str2) {
        int columnIndexOrThrow = cursor.getColumnIndexOrThrow(str2);
        if (str == null) {
            return cursor.getString(columnIndexOrThrow);
        }
        if (this.f1336j == null) {
            this.f1336j = new CharArrayBuffer(128);
        }
        cursor.copyStringToBuffer(columnIndexOrThrow, this.f1336j);
        int i = this.f1336j.sizeCopied;
        if (i != str.length()) {
            return cursor.getString(columnIndexOrThrow);
        }
        if (this.f1335i == null || this.f1335i.sizeCopied < i) {
            this.f1335i = new CharArrayBuffer(i);
        }
        char[] cArr = this.f1335i.data;
        char[] cArr2 = this.f1336j.data;
        str.getChars(0, i, cArr, 0);
        for (int i2 = i - 1; i2 >= 0; i2--) {
            if (cArr[i2] != cArr2[i2]) {
                return new String(cArr2, 0, i);
            }
        }
        return str;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: a */
    public void m1482a() {
        synchronized (this) {
            this.f1331e = true;
            if (this.f1330d == null) {
                this.f1330d = new C0499f(this);
                this.f1330d.start();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: a */
    public void m1483a(Cursor cursor, int i, boolean z, boolean z2, long j) {
        int columnIndexOrThrow = cursor.getColumnIndexOrThrow("status");
        int columnIndexOrThrow2 = cursor.getColumnIndexOrThrow("numfailed");
        int i2 = cursor.getInt(cursor.getColumnIndexOrThrow(AbstractC0194d.f417q));
        DownloadInfo downloadInfo = new DownloadInfo(cursor.getInt(cursor.getColumnIndexOrThrow("_id")), cursor.getString(cursor.getColumnIndexOrThrow(Downloads.COLUMN_URI)), cursor.getInt(cursor.getColumnIndexOrThrow(Downloads.COLUMN_NO_INTEGRITY)) == 1, cursor.getString(cursor.getColumnIndexOrThrow(Downloads.COLUMN_FILE_NAME_HINT)), cursor.getString(cursor.getColumnIndexOrThrow(Downloads._DATA)), cursor.getString(cursor.getColumnIndexOrThrow(Downloads.COLUMN_MIME_TYPE)), cursor.getInt(cursor.getColumnIndexOrThrow(Downloads.COLUMN_DESTINATION)), cursor.getInt(cursor.getColumnIndexOrThrow(Downloads.COLUMN_VISIBILITY)), cursor.getInt(cursor.getColumnIndexOrThrow(Downloads.COLUMN_CONTROL)), cursor.getInt(columnIndexOrThrow), cursor.getInt(columnIndexOrThrow2), 268435455 & i2, i2 >> 28, cursor.getLong(cursor.getColumnIndexOrThrow(Downloads.COLUMN_LAST_MODIFICATION)), cursor.getLong(cursor.getColumnIndexOrThrow(Downloads.COLUMN_CREATE_MODIFICATION)), cursor.getString(cursor.getColumnIndexOrThrow(Downloads.COLUMN_EXTRAS)), cursor.getString(cursor.getColumnIndexOrThrow(Downloads.COLUMN_COOKIE_DATA)), cursor.getString(cursor.getColumnIndexOrThrow(Downloads.COLUMN_USER_AGENT)), cursor.getString(cursor.getColumnIndexOrThrow(Downloads.COLUMN_REFERER)), cursor.getInt(cursor.getColumnIndexOrThrow(Downloads.COLUMN_TOTAL_BYTES)), cursor.getInt(cursor.getColumnIndexOrThrow(Downloads.COLUMN_CURRENT_BYTES)), cursor.getString(cursor.getColumnIndexOrThrow("etag")), cursor.getString(cursor.getColumnIndexOrThrow(Downloads.COLUMN_DATA1)), cursor.getString(cursor.getColumnIndexOrThrow(Downloads.COLUMN_DATA2)), cursor.getString(cursor.getColumnIndexOrThrow(Downloads.COLUMN_DATA3)), cursor.getString(cursor.getColumnIndexOrThrow(Downloads.COLUMN_DATA4)), cursor.getString(cursor.getColumnIndexOrThrow(Downloads.COLUMN_DATA5)), cursor.getString(cursor.getColumnIndexOrThrow(Downloads.COLUMN_DATA6)), cursor.getString(cursor.getColumnIndexOrThrow(Downloads.COLUMN_DATA7)), cursor.getString(cursor.getColumnIndexOrThrow(Downloads.COLUMN_DATA8)), cursor.getString(cursor.getColumnIndexOrThrow(Downloads.COLUMN_DATA9)), cursor.getLong(cursor.getColumnIndexOrThrow(Downloads.COLUMN_DATA10)), cursor.getInt(cursor.getColumnIndexOrThrow(Downloads.COLUMN_IS_WEB_ICON)), cursor.getInt(cursor.getColumnIndexOrThrow("scanned")) == 1);
        this.f1329c.add(i, downloadInfo);
        if (downloadInfo.canUseNetwork(z, z2)) {
            if ((!"wifi".equals(downloadInfo.mData9) || C0501h.m1532b(this)) && downloadInfo.isReadyToStart(j)) {
                if (!m1487a(SdkDownLoader.f1339a)) {
                    if (downloadInfo.mStatus != 190) {
                        downloadInfo.mStatus = 190;
                        ContentValues contentValues = new ContentValues();
                        contentValues.put("status", Integer.valueOf(downloadInfo.mStatus));
                        getContentResolver().update(ContentUris.withAppendedId(Downloads.f1337a, downloadInfo.mId), contentValues, null, null);
                        return;
                    }
                    return;
                }
                if (downloadInfo.mHasActiveThread) {
                    return;
                }
                if (downloadInfo.mStatus != 192) {
                    downloadInfo.mStatus = 192;
                    ContentValues contentValues2 = new ContentValues();
                    contentValues2.put("status", Integer.valueOf(downloadInfo.mStatus));
                    getContentResolver().update(ContentUris.withAppendedId(Downloads.f1337a, downloadInfo.mId), contentValues2, null, null);
                }
                C0500g c0500g = new C0500g(this, downloadInfo);
                downloadInfo.mHasActiveThread = true;
                c0500g.start();
                downloadInfo.mNotice = false;
            }
        }
    }

    /* renamed from: a */
    private boolean m1487a(int i) {
        Cursor query = getContentResolver().query(Downloads.f1337a, new String[]{"_id"}, "status == '192'", null, null);
        if (query == null) {
            return false;
        }
        boolean z = query.getCount() < i;
        query.close();
        return z;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: a */
    public boolean m1488a(Cursor cursor, int i) {
        DownloadInfo downloadInfo = (DownloadInfo) this.f1329c.get(i);
        synchronized (this) {
            if (this.f1334h != null) {
                try {
                    this.f1334h.getClass().getMethod("scanFile", String.class, String.class).invoke(this.f1334h, downloadInfo.mFileName, downloadInfo.mMimeType);
                    downloadInfo.mMediaScanned = true;
                    if (cursor != null) {
                        ContentValues contentValues = new ContentValues();
                        contentValues.put("scanned", (Integer) 1);
                        getContentResolver().update(ContentUris.withAppendedId(Downloads.f1337a, cursor.getLong(cursor.getColumnIndexOrThrow("_id"))), contentValues, null, null);
                    }
                    return true;
                } catch (IllegalAccessException e) {
                } catch (IllegalArgumentException e2) {
                } catch (NoSuchMethodException e3) {
                } catch (SecurityException e4) {
                } catch (InvocationTargetException e5) {
                } catch (Exception e6) {
                }
            }
            return false;
        }
    }

    /* renamed from: a */
    private boolean m1491a(String str) {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: b */
    public void m1494b(int i) {
        DownloadInfo downloadInfo = (DownloadInfo) this.f1329c.get(i);
        if (downloadInfo.mStatus == 192) {
            downloadInfo.mStatus = 490;
        } else if (downloadInfo.mDestination != 0 && downloadInfo.mFileName != null) {
            new File(downloadInfo.mFileName).delete();
        }
        this.f1329c.remove(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: b */
    public void m1495b(Cursor cursor, int i, boolean z, boolean z2, long j) {
        DownloadInfo downloadInfo = (DownloadInfo) this.f1329c.get(i);
        int columnIndexOrThrow = cursor.getColumnIndexOrThrow("status");
        int columnIndexOrThrow2 = cursor.getColumnIndexOrThrow("numfailed");
        downloadInfo.mId = cursor.getInt(cursor.getColumnIndexOrThrow("_id"));
        downloadInfo.mUri = m1481a(downloadInfo.mUri, cursor, Downloads.COLUMN_URI);
        downloadInfo.mNoIntegrity = cursor.getInt(cursor.getColumnIndexOrThrow(Downloads.COLUMN_NO_INTEGRITY)) == 1;
        downloadInfo.mHint = m1481a(downloadInfo.mHint, cursor, Downloads.COLUMN_FILE_NAME_HINT);
        downloadInfo.mFileName = m1481a(downloadInfo.mFileName, cursor, Downloads._DATA);
        downloadInfo.mMimeType = m1481a(downloadInfo.mMimeType, cursor, Downloads.COLUMN_MIME_TYPE);
        downloadInfo.mDestination = cursor.getInt(cursor.getColumnIndexOrThrow(Downloads.COLUMN_DESTINATION));
        downloadInfo.mVisibility = cursor.getInt(cursor.getColumnIndexOrThrow(Downloads.COLUMN_VISIBILITY));
        synchronized (downloadInfo) {
            downloadInfo.mControl = cursor.getInt(cursor.getColumnIndexOrThrow(Downloads.COLUMN_CONTROL));
        }
        downloadInfo.mStatus = cursor.getInt(columnIndexOrThrow);
        downloadInfo.mNumFailed = cursor.getInt(columnIndexOrThrow2);
        int i2 = cursor.getInt(cursor.getColumnIndexOrThrow(AbstractC0194d.f417q));
        downloadInfo.mRetryAfter = 268435455 & i2;
        downloadInfo.mRedirectCount = i2 >> 28;
        downloadInfo.mLastMod = cursor.getLong(cursor.getColumnIndexOrThrow(Downloads.COLUMN_LAST_MODIFICATION));
        downloadInfo.mCreateMod = cursor.getLong(cursor.getColumnIndexOrThrow(Downloads.COLUMN_CREATE_MODIFICATION));
        downloadInfo.mCookies = m1481a(downloadInfo.mCookies, cursor, Downloads.COLUMN_COOKIE_DATA);
        downloadInfo.mExtras = m1481a(downloadInfo.mExtras, cursor, Downloads.COLUMN_EXTRAS);
        downloadInfo.mUserAgent = m1481a(downloadInfo.mUserAgent, cursor, Downloads.COLUMN_USER_AGENT);
        downloadInfo.mReferer = m1481a(downloadInfo.mReferer, cursor, Downloads.COLUMN_REFERER);
        downloadInfo.mTotalBytes = cursor.getInt(cursor.getColumnIndexOrThrow(Downloads.COLUMN_TOTAL_BYTES));
        downloadInfo.mCurrentBytes = cursor.getInt(cursor.getColumnIndexOrThrow(Downloads.COLUMN_CURRENT_BYTES));
        downloadInfo.mETag = m1481a(downloadInfo.mETag, cursor, "etag");
        if (downloadInfo.canUseNetwork(z, z2)) {
            if ((!"wifi".equals(downloadInfo.mData9) || C0501h.m1532b(this)) && downloadInfo.isReadyToRestart(j)) {
                if (!m1487a(SdkDownLoader.f1339a)) {
                    if (downloadInfo.mStatus != 190) {
                        downloadInfo.mStatus = 190;
                        ContentValues contentValues = new ContentValues();
                        contentValues.put("status", Integer.valueOf(downloadInfo.mStatus));
                        getContentResolver().update(ContentUris.withAppendedId(Downloads.f1337a, downloadInfo.mId), contentValues, null, null);
                        return;
                    }
                    return;
                }
                if (downloadInfo.mHasActiveThread) {
                    return;
                }
                downloadInfo.mStatus = 192;
                ContentValues contentValues2 = new ContentValues();
                contentValues2.put("status", Integer.valueOf(downloadInfo.mStatus));
                getContentResolver().update(ContentUris.withAppendedId(Downloads.f1337a, downloadInfo.mId), contentValues2, null, null);
                C0500g c0500g = new C0500g(this, downloadInfo);
                downloadInfo.mHasActiveThread = true;
                c0500g.start();
                downloadInfo.mNotice = false;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: b */
    public boolean m1497b() {
        return this.f1334h != null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: c */
    public boolean m1501c(int i) {
        return ((DownloadInfo) this.f1329c.get(i)).hasCompletionNotification();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: d */
    public boolean m1503d(int i) {
        DownloadInfo downloadInfo = (DownloadInfo) this.f1329c.get(i);
        return !downloadInfo.mMediaScanned && downloadInfo.mDestination == 0 && Downloads.isStatusSuccess(downloadInfo.mStatus) && !m1491a(downloadInfo.mMimeType);
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        throw new UnsupportedOperationException("Cannot bind to Download Manager Service");
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        try {
            this.f1329c = (ArrayList) Class.forName("com.google.android.collect.Lists").getMethod("newArrayList", null).invoke(null, new Object[0]);
        } catch (ClassNotFoundException e) {
        } catch (IllegalAccessException e2) {
        } catch (IllegalArgumentException e3) {
        } catch (NoSuchMethodException e4) {
        } catch (SecurityException e5) {
        } catch (InvocationTargetException e6) {
        }
        this.f1328b = new C0497d(this);
        getContentResolver().registerContentObserver(Downloads.f1337a, true, this.f1328b);
        this.f1334h = null;
        this.f1333g = false;
        this.f1332f = new ServiceConnectionC0498e(this);
    }

    @Override // android.app.Service
    public void onDestroy() {
        getContentResolver().unregisterContentObserver(this.f1328b);
        super.onDestroy();
    }

    @Override // android.app.Service
    public void onStart(Intent intent, int i) {
        super.onStart(intent, i);
        m1482a();
    }
}
