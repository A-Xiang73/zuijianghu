package com.igexin.p016a.p026c;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/* renamed from: com.igexin.a.c.b */
/* loaded from: classes.dex */
public class C0356b extends SQLiteOpenHelper {

    /* renamed from: a */
    SQLiteDatabase f894a;

    public C0356b(Context context) {
        super(context, "pushsdk.db", (SQLiteDatabase.CursorFactory) null, 1);
        this.f894a = null;
    }

    /* renamed from: a */
    private String m1050a(String[] strArr, String[] strArr2, int i) {
        StringBuffer stringBuffer = new StringBuffer(" ");
        if (strArr.length == 1) {
            for (int i2 = 0; i2 < i; i2++) {
                stringBuffer.append(strArr[0] + " = '" + strArr2[i2] + "'");
                if (i2 < i - 1) {
                    stringBuffer.append(" or ");
                }
            }
        } else {
            for (int i3 = 0; i3 < i; i3++) {
                stringBuffer.append(strArr[i3] + " = '" + strArr2[i3] + "'");
                if (i3 < i - 1) {
                    stringBuffer.append(" and ");
                }
            }
        }
        return stringBuffer.toString();
    }

    /* renamed from: a */
    public Cursor m1051a(String str, String[] strArr, String[] strArr2, String[] strArr3, String str2) {
        Cursor cursor;
        this.f894a = getReadableDatabase();
        this.f894a.beginTransaction();
        try {
            try {
                cursor = strArr == null ? this.f894a.query(str, strArr3, null, null, null, null, str2) : strArr.length == 1 ? strArr2.length == 1 ? this.f894a.query(str, strArr3, strArr[0] + "= ?", strArr2, null, null, str2) : this.f894a.query(str, strArr3, m1050a(strArr, strArr2, strArr2.length), null, null, null, str2) : this.f894a.query(str, strArr3, m1050a(strArr, strArr2, strArr.length), null, null, null, str2);
            } finally {
                this.f894a.endTransaction();
            }
        } catch (Exception e) {
            cursor = null;
        }
        try {
            this.f894a.setTransactionSuccessful();
        } catch (Exception e2) {
            return cursor;
        }
        return cursor;
    }

    /* renamed from: a */
    public void m1052a(String str, ContentValues contentValues) {
        this.f894a = getWritableDatabase();
        this.f894a.beginTransaction();
        try {
            this.f894a.insert(str, null, contentValues);
            this.f894a.setTransactionSuccessful();
        } catch (Exception e) {
        } finally {
            this.f894a.endTransaction();
        }
    }

    /* renamed from: a */
    public void m1053a(String str, ContentValues contentValues, String[] strArr, String[] strArr2) {
        this.f894a = getWritableDatabase();
        this.f894a.beginTransaction();
        try {
            if (strArr == null) {
                this.f894a.update(str, contentValues, null, null);
            } else if (strArr.length != 1) {
                this.f894a.update(str, contentValues, m1050a(strArr, strArr2, strArr.length), null);
            } else if (strArr2.length == 1) {
                this.f894a.update(str, contentValues, strArr[0] + "='" + strArr2[0] + "'", null);
            } else {
                this.f894a.update(str, contentValues, m1050a(strArr, strArr2, strArr2.length), null);
            }
            this.f894a.setTransactionSuccessful();
        } catch (Exception e) {
        } finally {
            this.f894a.endTransaction();
        }
    }

    /* renamed from: a */
    public void m1054a(String str, String str2) {
        this.f894a = getWritableDatabase();
        this.f894a.delete(str, str2, null);
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.beginTransaction();
        try {
            sQLiteDatabase.execSQL("create table if not exists config (id integer primary key,name text,value text)");
            sQLiteDatabase.execSQL("create table if not exists runtime (id integer primary key,name text,value text)");
            sQLiteDatabase.execSQL("create table if not exists message (id integer primary key autoincrement,messageid text,taskid text,appid text,info text,msgextra blob,key text,status integer,createtime integer)");
            sQLiteDatabase.execSQL("create table if not exists ral (id integer primary key,data text,type integer,time integer)");
            sQLiteDatabase.execSQL("create table if not exists ca (pkgname text primary key,signature text,permissions text, accesstoken blob, expire integer)");
            sQLiteDatabase.execSQL("create table if not exists bi(id integer primary key autoincrement, start_service_count integer, login_count integer, loginerror_nonetwork_count integer, loginerror_timeout_count integer, loginerror_connecterror_count integer, loginerror_other_count integer, online_time long, network_time long, running_time long, create_time text, type integer)");
            sQLiteDatabase.setTransactionSuccessful();
        } catch (Exception e) {
        } finally {
            sQLiteDatabase.endTransaction();
        }
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) {
        sQLiteDatabase.execSQL("drop table if exists config");
        sQLiteDatabase.execSQL("drop table if exists runtime");
        sQLiteDatabase.execSQL("drop table if exists message");
        sQLiteDatabase.execSQL("drop table if exists ral");
        sQLiteDatabase.execSQL("drop table if exists ca");
        sQLiteDatabase.execSQL("drop table if exists bi");
        onCreate(sQLiteDatabase);
    }
}
