package com.igexin.p016a.p027d.p028a.p039b.p042c;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/* renamed from: com.igexin.a.d.a.b.c.a */
/* loaded from: classes.dex */
public class C0410a extends SQLiteOpenHelper {

    /* renamed from: a */
    SQLiteDatabase f1035a;

    public C0410a(Context context) {
        super(context, "gbd.db", (SQLiteDatabase.CursorFactory) null, 1);
        this.f1035a = null;
    }

    /* renamed from: a */
    private String m1227a(String[] strArr, String[] strArr2, int i) {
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
    public Cursor m1228a(String str, String[] strArr, String[] strArr2, String[] strArr3, String str2) {
        Cursor cursor;
        this.f1035a = getReadableDatabase();
        this.f1035a.beginTransaction();
        try {
            try {
                cursor = strArr == null ? this.f1035a.query(str, strArr3, null, null, null, null, str2) : strArr.length == 1 ? strArr2.length == 1 ? this.f1035a.query(str, strArr3, strArr[0] + " = ? ", strArr2, null, null, str2) : this.f1035a.query(str, strArr3, m1227a(strArr, strArr2, strArr2.length), null, null, null, str2) : this.f1035a.query(str, strArr3, m1227a(strArr, strArr2, strArr.length), null, null, null, str2);
            } finally {
                this.f1035a.endTransaction();
            }
        } catch (Exception e) {
            cursor = null;
        }
        try {
            this.f1035a.setTransactionSuccessful();
        } catch (Exception e2) {
            return cursor;
        }
        return cursor;
    }

    /* renamed from: a */
    public void m1229a(String str, ContentValues contentValues) {
        this.f1035a = getWritableDatabase();
        this.f1035a.beginTransaction();
        try {
            this.f1035a.insert(str, null, contentValues);
            this.f1035a.setTransactionSuccessful();
        } catch (Exception e) {
        } finally {
            this.f1035a.endTransaction();
        }
    }

    @Override // android.database.sqlite.SQLiteOpenHelper, java.lang.AutoCloseable
    public void close() {
        try {
            this.f1035a.close();
        } catch (Exception e) {
        }
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.beginTransaction();
        try {
            sQLiteDatabase.execSQL("create table if not exists runtime(id integer primary key autoincrement, key text, value blob)");
            sQLiteDatabase.setTransactionSuccessful();
        } catch (Exception e) {
        } finally {
            sQLiteDatabase.endTransaction();
        }
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) {
        sQLiteDatabase.execSQL("drop table if exists runtime");
        onCreate(sQLiteDatabase);
    }
}
