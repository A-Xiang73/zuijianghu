package com.igexin.p016a.p027d.p028a.p029a.p033d;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/* renamed from: com.igexin.a.d.a.a.d.a */
/* loaded from: classes.dex */
public class C0389a extends SQLiteOpenHelper {

    /* renamed from: a */
    SQLiteDatabase f974a;

    public C0389a(Context context) {
        super(context, "pushext.db", (SQLiteDatabase.CursorFactory) null, 1);
        this.f974a = null;
    }

    /* renamed from: a */
    private String m1147a(String str, String str2) {
        return new StringBuffer("delete from " + str + " where " + str2).toString();
    }

    /* renamed from: a */
    private String m1148a(String[] strArr, String[] strArr2, int i) {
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
    public Cursor m1149a(String str, String[] strArr, String str2) {
        this.f974a = getReadableDatabase();
        return this.f974a.query(str, strArr, str2, null, null, null, null);
    }

    /* renamed from: a */
    public Cursor m1150a(String str, String[] strArr, String[] strArr2, String[] strArr3, String str2) {
        Cursor cursor;
        this.f974a = getReadableDatabase();
        this.f974a.beginTransaction();
        try {
            try {
                cursor = strArr == null ? this.f974a.query(str, strArr3, null, null, null, null, str2) : strArr.length == 1 ? strArr2.length == 1 ? this.f974a.query(str, strArr3, strArr[0] + " = ? ", strArr2, null, null, str2) : this.f974a.query(str, strArr3, m1148a(strArr, strArr2, strArr2.length), null, null, null, str2) : this.f974a.query(str, strArr3, m1148a(strArr, strArr2, strArr.length), null, null, null, str2);
            } finally {
                this.f974a.endTransaction();
            }
        } catch (Exception e) {
            cursor = null;
        }
        try {
            this.f974a.setTransactionSuccessful();
        } catch (Exception e2) {
            return cursor;
        }
        return cursor;
    }

    /* renamed from: a */
    public void m1151a(String str, ContentValues contentValues) {
        this.f974a = getWritableDatabase();
        this.f974a.beginTransaction();
        try {
            this.f974a.insert(str, null, contentValues);
            this.f974a.setTransactionSuccessful();
        } catch (Exception e) {
        } finally {
            this.f974a.endTransaction();
        }
    }

    /* renamed from: a */
    public void m1152a(String str, String[] strArr, String[] strArr2) {
        this.f974a = getWritableDatabase();
        this.f974a.beginTransaction();
        try {
            if (strArr == null) {
                this.f974a.delete(str, null, null);
            } else if (strArr.length != 1) {
                this.f974a.execSQL(m1147a(str, m1148a(strArr, strArr2, strArr.length)));
            } else if (strArr2.length == 1) {
                this.f974a.delete(str, strArr[0] + " = ?", strArr2);
            } else {
                this.f974a.execSQL(m1147a(str, m1148a(strArr, strArr2, strArr2.length)));
            }
            this.f974a.setTransactionSuccessful();
        } catch (Exception e) {
        } finally {
            this.f974a.endTransaction();
        }
    }

    @Override // android.database.sqlite.SQLiteOpenHelper, java.lang.AutoCloseable
    public void close() {
        try {
            this.f974a.close();
        } catch (Exception e) {
        }
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.beginTransaction();
        try {
            sQLiteDatabase.execSQL("create table if not exists image(id integer primary key autoincrement, imageurl text, imagesrc text, taskid text, createtime bigint)");
            sQLiteDatabase.execSQL("create table if not exists message(id integer primary key autoincrement,messageid text,taskid text,appid text,info text,msgextra blob,key text,createtime integer)");
            sQLiteDatabase.setTransactionSuccessful();
        } catch (Exception e) {
        } finally {
            sQLiteDatabase.endTransaction();
        }
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) {
        sQLiteDatabase.execSQL("drop table if exists image");
        sQLiteDatabase.execSQL("drop table if exists message");
        onCreate(sQLiteDatabase);
    }
}
