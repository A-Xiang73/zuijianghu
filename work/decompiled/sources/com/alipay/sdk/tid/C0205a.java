package com.alipay.sdk.tid;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.text.TextUtils;
import com.alipay.sdk.encrypt.C0185b;
import com.alipay.sdk.util.C0207a;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/* renamed from: com.alipay.sdk.tid.a */
/* loaded from: classes.dex */
public final class C0205a extends SQLiteOpenHelper {

    /* renamed from: a */
    private static final String f448a = "msp.db";

    /* renamed from: b */
    private static final int f449b = 1;

    /* renamed from: c */
    private WeakReference<Context> f450c;

    public C0205a(Context context) {
        super(context, f448a, (SQLiteDatabase.CursorFactory) null, 1);
        this.f450c = new WeakReference<>(context);
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public final void onCreate(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.execSQL("create table if not exists tb_tid (name text primary key, tid text, key_tid text, dt datetime);");
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public final void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) {
        sQLiteDatabase.execSQL("drop table if exists tb_tid");
        sQLiteDatabase.execSQL("create table if not exists tb_tid (name text primary key, tid text, key_tid text, dt datetime);");
    }

    /* renamed from: a */
    public final void m442a(String str, String str2, String str3, String str4) {
        SQLiteDatabase sQLiteDatabase;
        SQLiteDatabase writableDatabase;
        SQLiteDatabase sQLiteDatabase2 = null;
        try {
            try {
                writableDatabase = getWritableDatabase();
            } catch (Exception e) {
                sQLiteDatabase = null;
            }
            try {
                if (m437a(writableDatabase, str, str2)) {
                    m438b(writableDatabase, str, str2, str3, str4);
                } else {
                    writableDatabase.execSQL("insert into tb_tid (name, tid, key_tid, dt) values (?, ?, ?, datetime('now', 'localtime'))", new Object[]{m440e(str, str2), C0185b.m336a(1, str3, C0207a.m458c(this.f450c.get())), str4});
                    Cursor rawQuery = writableDatabase.rawQuery("select name from tb_tid where tid!='' order by dt asc", null);
                    if (rawQuery.getCount() <= 14) {
                        rawQuery.close();
                    } else {
                        int count = rawQuery.getCount() - 14;
                        String[] strArr = new String[count];
                        if (rawQuery.moveToFirst()) {
                            int i = 0;
                            do {
                                strArr[i] = rawQuery.getString(0);
                                i++;
                                if (!rawQuery.moveToNext()) {
                                    break;
                                }
                            } while (count > i);
                        }
                        rawQuery.close();
                        for (int i2 = 0; i2 < strArr.length; i2++) {
                            if (!TextUtils.isEmpty(strArr[i2])) {
                                m435a(writableDatabase, strArr[i2]);
                            }
                        }
                    }
                }
                if (writableDatabase != null && writableDatabase.isOpen()) {
                    writableDatabase.close();
                }
            } catch (Exception e2) {
                sQLiteDatabase = writableDatabase;
                if (sQLiteDatabase != null && sQLiteDatabase.isOpen()) {
                    sQLiteDatabase.close();
                }
            }
        } catch (Throwable th) {
            if (0 != 0 && sQLiteDatabase2.isOpen()) {
                sQLiteDatabase2.close();
            }
            throw th;
        }
    }

    /* renamed from: a */
    public final void m441a(String str, String str2) {
        SQLiteDatabase sQLiteDatabase;
        Throwable th;
        SQLiteDatabase sQLiteDatabase2 = null;
        try {
            sQLiteDatabase = getWritableDatabase();
            try {
                m438b(sQLiteDatabase, str, str2, "", "");
                m435a(sQLiteDatabase, m440e(str, str2));
                if (sQLiteDatabase == null || !sQLiteDatabase.isOpen()) {
                    return;
                }
                sQLiteDatabase.close();
            } catch (Exception e) {
                sQLiteDatabase2 = sQLiteDatabase;
                if (sQLiteDatabase2 == null || !sQLiteDatabase2.isOpen()) {
                    return;
                }
                sQLiteDatabase2.close();
            } catch (Throwable th2) {
                th = th2;
                if (sQLiteDatabase != null && sQLiteDatabase.isOpen()) {
                    sQLiteDatabase.close();
                }
                throw th;
            }
        } catch (Exception e2) {
        } catch (Throwable th3) {
            sQLiteDatabase = null;
            th = th3;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:19:0x0037  */
    /* JADX WARN: Removed duplicated region for block: B:22:? A[RETURN, SYNTHETIC] */
    /* renamed from: b */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final java.lang.String m443b(java.lang.String r8, java.lang.String r9) {
        /*
            r7 = this;
            r5 = 0
            java.lang.String r0 = "select tid from tb_tid where name=?"
            android.database.sqlite.SQLiteDatabase r1 = r7.getReadableDatabase()     // Catch: java.lang.Exception -> L49 java.lang.Throwable -> L5e
            r2 = 1
            java.lang.String[] r2 = new java.lang.String[r2]     // Catch: java.lang.Throwable -> L72 java.lang.Exception -> L7c
            r3 = 0
            java.lang.String r4 = m440e(r8, r9)     // Catch: java.lang.Throwable -> L72 java.lang.Exception -> L7c
            r2[r3] = r4     // Catch: java.lang.Throwable -> L72 java.lang.Exception -> L7c
            android.database.Cursor r0 = r1.rawQuery(r0, r2)     // Catch: java.lang.Throwable -> L72 java.lang.Exception -> L7c
            boolean r2 = r0.moveToFirst()     // Catch: java.lang.Throwable -> L76 java.lang.Exception -> L7f
            if (r2 == 0) goto L85
            r2 = 0
            java.lang.String r2 = r0.getString(r2)     // Catch: java.lang.Throwable -> L76 java.lang.Exception -> L7f
        L20:
            if (r0 == 0) goto L25
            r0.close()
        L25:
            if (r1 == 0) goto L83
            boolean r0 = r1.isOpen()
            if (r0 == 0) goto L83
            r1.close()
            r0 = r2
        L31:
            boolean r1 = android.text.TextUtils.isEmpty(r0)
            if (r1 != 0) goto L48
            java.lang.ref.WeakReference<android.content.Context> r1 = r7.f450c
            java.lang.Object r7 = r1.get()
            android.content.Context r7 = (android.content.Context) r7
            java.lang.String r1 = com.alipay.sdk.util.C0207a.m458c(r7)
            r2 = 2
            java.lang.String r0 = com.alipay.sdk.encrypt.C0185b.m336a(r2, r0, r1)
        L48:
            return r0
        L49:
            r0 = move-exception
            r0 = r5
            r1 = r5
        L4c:
            if (r0 == 0) goto L51
            r0.close()
        L51:
            if (r1 == 0) goto L81
            boolean r0 = r1.isOpen()
            if (r0 == 0) goto L81
            r1.close()
            r0 = r5
            goto L31
        L5e:
            r0 = move-exception
            r1 = r5
            r2 = r5
        L61:
            if (r1 == 0) goto L66
            r1.close()
        L66:
            if (r2 == 0) goto L71
            boolean r1 = r2.isOpen()
            if (r1 == 0) goto L71
            r2.close()
        L71:
            throw r0
        L72:
            r0 = move-exception
            r2 = r1
            r1 = r5
            goto L61
        L76:
            r2 = move-exception
            r6 = r2
            r2 = r1
            r1 = r0
            r0 = r6
            goto L61
        L7c:
            r0 = move-exception
            r0 = r5
            goto L4c
        L7f:
            r2 = move-exception
            goto L4c
        L81:
            r0 = r5
            goto L31
        L83:
            r0 = r2
            goto L31
        L85:
            r2 = r5
            goto L20
        */
        throw new UnsupportedOperationException("Method not decompiled: com.alipay.sdk.tid.C0205a.m443b(java.lang.String, java.lang.String):java.lang.String");
    }

    /* renamed from: d */
    private long m439d(String str, String str2) {
        Cursor cursor;
        SQLiteDatabase sQLiteDatabase;
        Cursor cursor2;
        SQLiteDatabase sQLiteDatabase2;
        try {
            sQLiteDatabase2 = getReadableDatabase();
            try {
                cursor2 = sQLiteDatabase2.rawQuery("select dt from tb_tid where name=?", new String[]{m440e(str, str2)});
                try {
                    r0 = cursor2.moveToFirst() ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).parse(cursor2.getString(0)).getTime() : 0L;
                    if (cursor2 != null) {
                        cursor2.close();
                    }
                    if (sQLiteDatabase2 != null && sQLiteDatabase2.isOpen()) {
                        sQLiteDatabase2.close();
                    }
                } catch (Exception e) {
                    if (cursor2 != null) {
                        cursor2.close();
                    }
                    if (sQLiteDatabase2 != null && sQLiteDatabase2.isOpen()) {
                        sQLiteDatabase2.close();
                    }
                    return r0;
                } catch (Throwable th) {
                    th = th;
                    cursor = cursor2;
                    sQLiteDatabase = sQLiteDatabase2;
                    if (cursor != null) {
                        cursor.close();
                    }
                    if (sQLiteDatabase != null && sQLiteDatabase.isOpen()) {
                        sQLiteDatabase.close();
                    }
                    throw th;
                }
            } catch (Exception e2) {
                cursor2 = null;
            } catch (Throwable th2) {
                th = th2;
                cursor = null;
                sQLiteDatabase = sQLiteDatabase2;
            }
        } catch (Exception e3) {
            cursor2 = null;
            sQLiteDatabase2 = null;
        } catch (Throwable th3) {
            th = th3;
            cursor = null;
            sQLiteDatabase = null;
        }
        return r0;
    }

    /* renamed from: a */
    private List<String> m433a() {
        Cursor cursor;
        SQLiteDatabase sQLiteDatabase;
        Cursor cursor2;
        ArrayList arrayList = new ArrayList();
        try {
            sQLiteDatabase = getReadableDatabase();
            try {
                Cursor rawQuery = sQLiteDatabase.rawQuery("select tid from tb_tid", null);
                while (rawQuery.moveToNext()) {
                    try {
                        String string = rawQuery.getString(0);
                        if (!TextUtils.isEmpty(string)) {
                            arrayList.add(C0185b.m336a(2, string, C0207a.m458c(this.f450c.get())));
                        }
                    } catch (Exception e) {
                        cursor2 = rawQuery;
                        if (cursor2 != null) {
                            cursor2.close();
                        }
                        if (sQLiteDatabase != null && sQLiteDatabase.isOpen()) {
                            sQLiteDatabase.close();
                        }
                        return arrayList;
                    } catch (Throwable th) {
                        th = th;
                        cursor = rawQuery;
                        if (cursor != null) {
                            cursor.close();
                        }
                        if (sQLiteDatabase != null && sQLiteDatabase.isOpen()) {
                            sQLiteDatabase.close();
                        }
                        throw th;
                    }
                }
                if (rawQuery != null) {
                    rawQuery.close();
                }
                if (sQLiteDatabase != null && sQLiteDatabase.isOpen()) {
                    sQLiteDatabase.close();
                }
            } catch (Exception e2) {
                cursor2 = null;
            } catch (Throwable th2) {
                th = th2;
                cursor = null;
            }
        } catch (Exception e3) {
            cursor2 = null;
            sQLiteDatabase = null;
        } catch (Throwable th3) {
            th = th3;
            cursor = null;
            sQLiteDatabase = null;
        }
        return arrayList;
    }

    /* renamed from: c */
    public final String m444c(String str, String str2) {
        Cursor cursor;
        SQLiteDatabase sQLiteDatabase;
        Cursor cursor2;
        SQLiteDatabase sQLiteDatabase2;
        try {
            sQLiteDatabase2 = getReadableDatabase();
            try {
                cursor2 = sQLiteDatabase2.rawQuery("select key_tid from tb_tid where name=?", new String[]{m440e(str, str2)});
                try {
                    String string = cursor2.moveToFirst() ? cursor2.getString(0) : null;
                    if (cursor2 != null) {
                        cursor2.close();
                    }
                    if (sQLiteDatabase2 == null || !sQLiteDatabase2.isOpen()) {
                        return string;
                    }
                    sQLiteDatabase2.close();
                    return string;
                } catch (Exception e) {
                    if (cursor2 != null) {
                        cursor2.close();
                    }
                    if (sQLiteDatabase2 == null || !sQLiteDatabase2.isOpen()) {
                        return null;
                    }
                    sQLiteDatabase2.close();
                    return null;
                } catch (Throwable th) {
                    sQLiteDatabase = sQLiteDatabase2;
                    cursor = cursor2;
                    th = th;
                    if (cursor != null) {
                        cursor.close();
                    }
                    if (sQLiteDatabase != null && sQLiteDatabase.isOpen()) {
                        sQLiteDatabase.close();
                    }
                    throw th;
                }
            } catch (Exception e2) {
                cursor2 = null;
            } catch (Throwable th2) {
                th = th2;
                sQLiteDatabase = sQLiteDatabase2;
                cursor = null;
            }
        } catch (Exception e3) {
            cursor2 = null;
            sQLiteDatabase2 = null;
        } catch (Throwable th3) {
            th = th3;
            cursor = null;
            sQLiteDatabase = null;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:11:0x0026  */
    /* JADX WARN: Removed duplicated region for block: B:14:0x0038  */
    /* renamed from: a */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static boolean m437a(android.database.sqlite.SQLiteDatabase r8, java.lang.String r9, java.lang.String r10) {
        /*
            r6 = 1
            r5 = 0
            java.lang.String r0 = "select count(*) from tb_tid where name=?"
            r1 = 0
            r2 = 1
            java.lang.String[] r2 = new java.lang.String[r2]     // Catch: java.lang.Exception -> L28 java.lang.Throwable -> L31
            r3 = 0
            java.lang.String r4 = m440e(r9, r10)     // Catch: java.lang.Exception -> L28 java.lang.Throwable -> L31
            r2[r3] = r4     // Catch: java.lang.Exception -> L28 java.lang.Throwable -> L31
            android.database.Cursor r0 = r8.rawQuery(r0, r2)     // Catch: java.lang.Exception -> L28 java.lang.Throwable -> L31
            boolean r1 = r0.moveToFirst()     // Catch: java.lang.Throwable -> L3a java.lang.Exception -> L3f
            if (r1 == 0) goto L45
            r1 = 0
            int r1 = r0.getInt(r1)     // Catch: java.lang.Throwable -> L3a java.lang.Exception -> L3f
        L1e:
            if (r0 == 0) goto L43
            r0.close()
            r0 = r1
        L24:
            if (r0 <= 0) goto L38
            r0 = r6
        L27:
            return r0
        L28:
            r0 = move-exception
            r0 = r1
        L2a:
            if (r0 == 0) goto L41
            r0.close()
            r0 = r5
            goto L24
        L31:
            r0 = move-exception
        L32:
            if (r1 == 0) goto L37
            r1.close()
        L37:
            throw r0
        L38:
            r0 = r5
            goto L27
        L3a:
            r1 = move-exception
            r7 = r1
            r1 = r0
            r0 = r7
            goto L32
        L3f:
            r1 = move-exception
            goto L2a
        L41:
            r0 = r5
            goto L24
        L43:
            r0 = r1
            goto L24
        L45:
            r1 = r5
            goto L1e
        */
        throw new UnsupportedOperationException("Method not decompiled: com.alipay.sdk.tid.C0205a.m437a(android.database.sqlite.SQLiteDatabase, java.lang.String, java.lang.String):boolean");
    }

    /* renamed from: e */
    private static String m440e(String str, String str2) {
        return str + str2;
    }

    /* renamed from: a */
    private void m436a(SQLiteDatabase sQLiteDatabase, String str, String str2, String str3, String str4) {
        sQLiteDatabase.execSQL("insert into tb_tid (name, tid, key_tid, dt) values (?, ?, ?, datetime('now', 'localtime'))", new Object[]{m440e(str, str2), C0185b.m336a(1, str3, C0207a.m458c(this.f450c.get())), str4});
        Cursor rawQuery = sQLiteDatabase.rawQuery("select name from tb_tid where tid!='' order by dt asc", null);
        if (rawQuery.getCount() > 14) {
            int count = rawQuery.getCount() - 14;
            String[] strArr = new String[count];
            if (rawQuery.moveToFirst()) {
                int i = 0;
                do {
                    strArr[i] = rawQuery.getString(0);
                    i++;
                    if (!rawQuery.moveToNext()) {
                        break;
                    }
                } while (count > i);
            }
            rawQuery.close();
            for (int i2 = 0; i2 < strArr.length; i2++) {
                if (!TextUtils.isEmpty(strArr[i2])) {
                    m435a(sQLiteDatabase, strArr[i2]);
                }
            }
            return;
        }
        rawQuery.close();
    }

    /* renamed from: b */
    private void m438b(SQLiteDatabase sQLiteDatabase, String str, String str2, String str3, String str4) {
        sQLiteDatabase.execSQL("update tb_tid set tid=?, key_tid=?, dt=datetime('now', 'localtime') where name=?", new Object[]{C0185b.m336a(1, str3, C0207a.m458c(this.f450c.get())), str4, m440e(str, str2)});
    }

    /* renamed from: a */
    private static void m435a(SQLiteDatabase sQLiteDatabase, String str) {
        try {
            sQLiteDatabase.delete("tb_tid", "name=?", new String[]{str});
        } catch (Exception e) {
        }
    }

    /* renamed from: a */
    private static void m434a(SQLiteDatabase sQLiteDatabase) {
        Cursor rawQuery = sQLiteDatabase.rawQuery("select name from tb_tid where tid!='' order by dt asc", null);
        if (rawQuery.getCount() <= 14) {
            rawQuery.close();
            return;
        }
        int count = rawQuery.getCount() - 14;
        String[] strArr = new String[count];
        if (rawQuery.moveToFirst()) {
            int i = 0;
            do {
                strArr[i] = rawQuery.getString(0);
                i++;
                if (!rawQuery.moveToNext()) {
                    break;
                }
            } while (count > i);
        }
        rawQuery.close();
        for (int i2 = 0; i2 < strArr.length; i2++) {
            if (!TextUtils.isEmpty(strArr[i2])) {
                m435a(sQLiteDatabase, strArr[i2]);
            }
        }
    }
}
