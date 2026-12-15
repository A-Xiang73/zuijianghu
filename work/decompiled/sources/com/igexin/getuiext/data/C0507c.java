package com.igexin.getuiext.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.alipay.sdk.cons.C0180c;

/* renamed from: com.igexin.getuiext.data.c */
/* loaded from: classes.dex */
public class C0507c extends SQLiteOpenHelper {

    /* renamed from: a */
    public static long f1394a = 0;

    /* renamed from: b */
    public static long f1395b = 0;

    /* renamed from: c */
    public static C0507c f1396c;

    /* renamed from: d */
    SQLiteDatabase f1397d;

    public C0507c(Context context) {
        super(context, "increment.db", (SQLiteDatabase.CursorFactory) null, 2);
        this.f1397d = null;
        f1396c = this;
        m1580d();
    }

    /* renamed from: a */
    private void m1579a(String str, int i, String str2, long j) {
        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put("id", Integer.valueOf(i));
            contentValues.put(C0180c.f349e, str2);
            contentValues.put("value", Long.valueOf(j));
            this.f1397d.replace(str, null, contentValues);
        } catch (Exception e) {
        }
    }

    /* renamed from: d */
    private void m1580d() {
        Cursor cursor;
        Cursor cursor2;
        this.f1397d = getReadableDatabase();
        try {
            cursor2 = this.f1397d.rawQuery("select id, value from config order by id", null);
            if (cursor2 != null) {
                while (cursor2.moveToNext()) {
                    try {
                        int i = 0 + 1;
                        switch (cursor2.getInt(0)) {
                            case 1:
                                f1394a = cursor2.getLong(i);
                                break;
                            case 3:
                                f1395b = cursor2.getLong(i);
                                break;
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
                        if (cursor == null) {
                            throw th;
                        }
                        cursor.close();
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

    /* renamed from: a */
    public Cursor m1581a(String str, String[] strArr, String str2, String[] strArr2, String str3, String str4, String str5) {
        this.f1397d = getReadableDatabase();
        try {
            return this.f1397d.query(str, strArr, str2, strArr2, str3, str4, str5);
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: a */
    public void m1582a() {
        this.f1397d = getWritableDatabase();
        m1579a("config", 1, "lastUploadAppListTime", f1394a);
    }

    /* renamed from: a */
    public void m1583a(String str, ContentValues contentValues) {
        this.f1397d = getWritableDatabase();
        try {
            this.f1397d.insert(str, null, contentValues);
        } catch (Exception e) {
        }
    }

    /* renamed from: a */
    public void m1584a(String str, String str2, String[] strArr) {
        this.f1397d = getWritableDatabase();
        try {
            this.f1397d.delete(str, str2, strArr);
        } catch (Exception e) {
        }
    }

    /* renamed from: b */
    public void m1585b() {
        if (this.f1397d != null) {
            this.f1397d.close();
            this.f1397d = null;
        }
    }

    /* renamed from: c */
    public void m1586c() {
        this.f1397d = getWritableDatabase();
        m1579a("config", 3, "lastBindCIDTime", f1395b);
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase sQLiteDatabase) {
        try {
            sQLiteDatabase.execSQL("create table if not exists config (id integer primary key,name text,value text)");
            sQLiteDatabase.execSQL("create table if not exists appinfo(download_id integer primary key, name text, pkgName text,  versionCode integer, versionName text, logo text, fullSize long, diffSize long, url text, updateType text, diffChecksum text, fullChecksum text)");
            sQLiteDatabase.execSQL("create table if not exists biinfo (id integer primary key, value text)");
        } catch (Exception e) {
        }
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) {
        try {
            sQLiteDatabase.execSQL("DROP TABLE IF EXISTS config");
            sQLiteDatabase.execSQL("DROP TABLE IF EXISTS appinfo");
            sQLiteDatabase.execSQL("DROP TABLE IF EXISTS biinfo");
        } catch (Exception e) {
            e.printStackTrace();
        }
        onCreate(sQLiteDatabase);
    }
}
