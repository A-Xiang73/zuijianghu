package com.igexin.download;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Message;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public class SdkDownLoader {

    /* renamed from: a */
    static int f1339a = 3;

    /* renamed from: b */
    static String f1340b = "/libs/tmp";

    /* renamed from: c */
    static SdkDownLoader f1341c;

    /* renamed from: d */
    Handler f1342d;

    /* renamed from: f */
    private Context f1344f;

    /* renamed from: g */
    private List f1345g = new ArrayList();
    public Map updateData = new HashMap();

    /* renamed from: h */
    private Object f1346h = new Object();

    /* renamed from: e */
    String[] f1343e = {"_id", Downloads._DATA, Downloads.COLUMN_FILE_NAME_HINT, "status", Downloads.COLUMN_TOTAL_BYTES, Downloads.COLUMN_CURRENT_BYTES};

    private SdkDownLoader(Context context) {
        this.f1344f = context;
        this.f1342d = new HandlerC0503j(this, context.getMainLooper());
        context.startService(new Intent(context, (Class<?>) DownloadService.class));
    }

    /* renamed from: a */
    private int m1509a(ContentValues contentValues) {
        ContentResolver contentResolver = this.f1344f.getContentResolver();
        contentValues.put(Downloads.COLUMN_DATA10, String.valueOf(System.currentTimeMillis()));
        Uri insert = contentResolver.insert(Downloads.f1337a, contentValues);
        if (insert != null) {
            return Integer.parseInt(insert.getPathSegments().get(1));
        }
        return -1;
    }

    /* renamed from: a */
    private int m1510a(String str, String str2, ContentValues contentValues, String str3) {
        ContentValues contentValues2 = new ContentValues();
        if (contentValues != null) {
            contentValues2.putAll(contentValues);
        }
        contentValues2.put(Downloads.COLUMN_DESTINATION, (Integer) 0);
        if (str != null) {
            contentValues2.put(Downloads.COLUMN_URI, str);
        }
        if (str2 != null) {
            contentValues2.put(Downloads.COLUMN_FILE_NAME_HINT, str2.replaceAll("\\*", ""));
        }
        if (str3 != null) {
            contentValues2.put(Downloads.COLUMN_DESCRIPTION, str3);
        }
        return m1509a(contentValues2);
    }

    public static SdkDownLoader getInstantiate(Context context) {
        if (f1341c == null) {
            f1341c = new SdkDownLoader(context);
        }
        return f1341c;
    }

    /* renamed from: a */
    IDownloadCallback m1513a(String str) {
        if (str == null) {
            return null;
        }
        for (IDownloadCallback iDownloadCallback : this.f1345g) {
            if (str.equals(iDownloadCallback.getName())) {
                return iDownloadCallback;
            }
        }
        return null;
    }

    /* renamed from: a */
    protected void m1514a(Collection collection) {
        synchronized (this.f1346h) {
            if (collection != null) {
                if (collection.size() > 0) {
                    HashMap hashMap = new HashMap();
                    Iterator it = collection.iterator();
                    while (it.hasNext()) {
                        DownloadInfo downloadInfo = (DownloadInfo) it.next();
                        if (this.updateData.containsKey(Integer.valueOf(downloadInfo.mId))) {
                            DownloadInfo downloadInfo2 = (DownloadInfo) this.updateData.get(Integer.valueOf(downloadInfo.mId));
                            if (downloadInfo2 != null) {
                                downloadInfo2.copyFrom(downloadInfo);
                                hashMap.put(Integer.valueOf(downloadInfo2.mId), downloadInfo2);
                            }
                        } else {
                            DownloadInfo m1676clone = downloadInfo.m1676clone();
                            if (m1676clone != null) {
                                hashMap.put(Integer.valueOf(downloadInfo.mId), m1676clone);
                            }
                        }
                    }
                    this.updateData = hashMap;
                } else {
                    this.updateData.clear();
                }
            }
        }
    }

    public boolean deleteTask(int i) {
        this.f1344f.getContentResolver().delete(ContentUris.withAppendedId(Downloads.f1337a, i), null, null);
        return true;
    }

    public boolean deleteTask(int[] iArr) {
        ContentResolver contentResolver = this.f1344f.getContentResolver();
        String[] strArr = new String[iArr.length];
        for (int i = 0; i < strArr.length; i++) {
            strArr[i] = String.valueOf(iArr[i]);
        }
        contentResolver.delete(Downloads.f1337a, "_id=?", strArr);
        return true;
    }

    public IDownloadCallback getCallback(String str) {
        if (str == null) {
            return null;
        }
        for (IDownloadCallback iDownloadCallback : this.f1345g) {
            if (str.equals(iDownloadCallback.getName())) {
                return iDownloadCallback;
            }
        }
        return null;
    }

    public boolean isRegistered(String str) {
        Iterator it = this.f1345g.iterator();
        while (it.hasNext()) {
            String name = ((IDownloadCallback) it.next()).getName();
            if (name != null && name.equals(str)) {
                return true;
            }
        }
        return false;
    }

    public int newTask(String str, String str2, String str3, boolean z, String str4) {
        ContentValues contentValues = new ContentValues();
        if (str3 != null) {
            contentValues.put(Downloads.COLUMN_DATA6, str3);
        }
        if (z) {
            contentValues.put(Downloads.COLUMN_DATA9, "wifi");
        }
        contentValues.put(Downloads.COLUMN_DATA8, str4);
        return m1510a(str, str2, contentValues, null);
    }

    public boolean pauseAllTask() {
        ContentValues contentValues = new ContentValues();
        contentValues.put(Downloads.COLUMN_CONTROL, (Integer) 1);
        contentValues.put("status", (Integer) 193);
        this.f1344f.getContentResolver().update(Downloads.f1337a, contentValues, "status=? OR status=? OR(status=? AND control<>?)", new String[]{String.valueOf(192), String.valueOf(190), String.valueOf(193), String.valueOf(1)});
        return true;
    }

    public boolean pauseTask(int i) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(Downloads.COLUMN_CONTROL, (Integer) 1);
        this.f1344f.getContentResolver().update(ContentUris.withAppendedId(Downloads.f1337a, i), contentValues, null, null);
        return true;
    }

    public boolean queryTask(String str) {
        Cursor query = this.f1344f.getContentResolver().query(Downloads.f1337a, null, "data_8 = ? ", new String[]{str}, null);
        if (query == null) {
            return false;
        }
        int count = query.getCount();
        query.close();
        return count > 0;
    }

    public void refreshList() {
        Message message = new Message();
        message.what = 2;
        this.f1342d.sendMessage(message);
    }

    public void registerDownloadCallback(IDownloadCallback iDownloadCallback) {
        if (this.f1345g.contains(iDownloadCallback)) {
            return;
        }
        this.f1345g.add(iDownloadCallback);
    }

    public void setDownloadDir(String str) {
        f1340b = str;
    }

    public boolean startTask(int i) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(Downloads.COLUMN_CONTROL, (Integer) 0);
        contentValues.put("numfailed", (Integer) 0);
        this.f1344f.getContentResolver().update(ContentUris.withAppendedId(Downloads.f1337a, i), contentValues, null, null);
        return true;
    }

    public void unregisterDownloadCallback(IDownloadCallback iDownloadCallback) {
        this.f1345g.remove(iDownloadCallback);
    }

    public boolean updateTask(int i, String str, String str2) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(str, str2);
        this.f1344f.getContentResolver().update(ContentUris.withAppendedId(Downloads.f1337a, i), contentValues, null, null);
        return true;
    }
}
