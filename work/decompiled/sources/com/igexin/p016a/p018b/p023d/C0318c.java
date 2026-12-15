package com.igexin.p016a.p018b.p023d;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.alipay.sdk.packet.AbstractC0194d;
import com.igexin.getuiext.data.Consts;
import com.igexin.p016a.p018b.p021b.C0301f;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/* renamed from: com.igexin.a.b.d.c */
/* loaded from: classes.dex */
public class C0318c implements InterfaceC0316a {

    /* renamed from: a */
    private static C0318c f756a;

    /* renamed from: b */
    private List f757b = new CopyOnWriteArrayList();

    private C0318c() {
    }

    /* renamed from: a */
    private int m933a(int i) {
        int i2 = 0;
        Iterator it = this.f757b.iterator();
        while (it.hasNext()) {
            if (((C0301f) it.next()).m873c() == i) {
                i2++;
            }
        }
        return i2;
    }

    /* renamed from: a */
    public static C0318c m934a() {
        if (f756a == null) {
            f756a = new C0318c();
        }
        return f756a;
    }

    /* renamed from: b */
    private static ContentValues m935b(C0301f c0301f) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("id", Long.valueOf(c0301f.m871a()));
        contentValues.put(AbstractC0194d.f411k, c0301f.m872b());
        contentValues.put(AbstractC0194d.f416p, Byte.valueOf(c0301f.m873c()));
        contentValues.put("time", Long.valueOf(c0301f.m874d()));
        return contentValues;
    }

    /* renamed from: b */
    private C0301f m936b(long j) {
        for (C0301f c0301f : this.f757b) {
            if (c0301f.m871a() == j) {
                return c0301f;
            }
        }
        return null;
    }

    @Override // com.igexin.p016a.p018b.p023d.InterfaceC0316a
    /* renamed from: a */
    public void mo719a(SQLiteDatabase sQLiteDatabase) {
    }

    /* renamed from: a */
    public void m937a(C0301f c0301f) {
        if (c0301f == null || this.f757b.size() >= 15) {
            return;
        }
        switch (c0301f.m873c()) {
            case 1:
                if (m933a(1) >= 1) {
                    return;
                }
                break;
            case 2:
                if (m933a(2) >= 3) {
                    return;
                }
                break;
            case 3:
                if (m933a(3) >= 15) {
                    return;
                }
                break;
            case 5:
                if (m933a(5) >= 3) {
                    return;
                }
                break;
            case 6:
                if (m933a(6) >= 10) {
                    return;
                }
                break;
        }
        this.f757b.add(c0301f);
        C0472d.m1371c().m1445a((AbstractC0487d) new C0319d(this, m935b(c0301f)), false, true);
    }

    /* renamed from: a */
    public boolean m938a(long j) {
        C0301f m936b = m936b(j);
        if (m936b == null) {
            return false;
        }
        this.f757b.remove(m936b);
        C0472d.m1371c().m1445a((AbstractC0487d) new C0320e(this, m935b(m936b), j), true, false);
        return true;
    }

    /* renamed from: b */
    public List m939b() {
        return this.f757b;
    }

    @Override // com.igexin.p016a.p018b.p023d.InterfaceC0316a
    /* renamed from: b */
    public void mo721b(SQLiteDatabase sQLiteDatabase) {
        Cursor cursor;
        Cursor cursor2;
        try {
            Cursor rawQuery = sQLiteDatabase.rawQuery("select id,data,type,time from ral", null);
            try {
                long currentTimeMillis = System.currentTimeMillis();
                if (rawQuery != null) {
                    while (rawQuery.moveToNext()) {
                        long j = rawQuery.getLong(0);
                        String string = rawQuery.getString(1);
                        byte b = (byte) rawQuery.getInt(2);
                        long j2 = rawQuery.getLong(3);
                        this.f757b.add(new C0301f(j, string, b, j2));
                        if (currentTimeMillis - j2 > Consts.TIME_24HOUR) {
                            m938a(j);
                        }
                    }
                }
                if (rawQuery != null) {
                    rawQuery.close();
                }
            } catch (Exception e) {
                cursor2 = rawQuery;
                if (cursor2 != null) {
                    cursor2.close();
                }
            } catch (Throwable th) {
                th = th;
                cursor = rawQuery;
                if (cursor != null) {
                    cursor.close();
                }
                throw th;
            }
        } catch (Exception e2) {
            cursor2 = null;
        } catch (Throwable th2) {
            th = th2;
            cursor = null;
        }
    }

    @Override // com.igexin.p016a.p018b.p023d.InterfaceC0316a
    /* renamed from: c */
    public void mo723c(SQLiteDatabase sQLiteDatabase) {
    }
}
