package com.igexin.getuiext.p066a;

import android.content.ContentValues;
import android.database.Cursor;
import com.alipay.sdk.cons.C0180c;
import com.igexin.getuiext.data.C0506b;
import com.igexin.getuiext.data.C0507c;

/* renamed from: com.igexin.getuiext.a.a */
/* loaded from: classes.dex */
public class C0504a {

    /* renamed from: a */
    private C0507c f1366a;

    public C0504a(C0507c c0507c) {
        this.f1366a = c0507c;
    }

    /* renamed from: a */
    public C0506b m1538a(int i) {
        C0506b c0506b;
        Cursor m1581a = this.f1366a.m1581a("appinfo", null, "download_id = ?", new String[]{String.valueOf(i)}, null, null, null);
        if (m1581a == null) {
            return null;
        }
        if (m1581a.moveToFirst()) {
            c0506b = new C0506b();
            c0506b.m1547a(m1581a.getString(m1581a.getColumnIndexOrThrow(C0180c.f349e)));
            c0506b.m1565h(m1581a.getString(m1581a.getColumnIndexOrThrow("pkgName")));
            c0506b.m1545a(m1581a.getInt(m1581a.getColumnIndexOrThrow("versionCode")));
            c0506b.m1552b(m1581a.getString(m1581a.getColumnIndexOrThrow("versionName")));
            c0506b.m1551b(m1581a.getLong(m1581a.getColumnIndexOrThrow("diffSize")));
            c0506b.m1546a(m1581a.getLong(m1581a.getColumnIndexOrThrow("fullSize")));
            c0506b.m1555c(m1581a.getString(m1581a.getColumnIndexOrThrow("logo")));
            c0506b.m1561f(m1581a.getString(m1581a.getColumnIndexOrThrow("url")));
            c0506b.m1563g(m1581a.getString(m1581a.getColumnIndexOrThrow("updateType")));
            c0506b.m1557d(m1581a.getString(m1581a.getColumnIndexOrThrow("diffChecksum")));
            c0506b.m1559e(m1581a.getString(m1581a.getColumnIndexOrThrow("fullChecksum")));
        } else {
            c0506b = null;
        }
        m1581a.close();
        return c0506b;
    }

    /* renamed from: a */
    public void m1539a(int i, C0506b c0506b) {
        if (c0506b != null) {
            ContentValues contentValues = new ContentValues();
            contentValues.put("download_id", Integer.valueOf(i));
            if (c0506b.m1544a() != null) {
                contentValues.put(C0180c.f349e, c0506b.m1544a());
            }
            if (c0506b.m1570k() != null) {
                contentValues.put("pkgName", c0506b.m1570k());
            }
            contentValues.put("versionCode", Integer.valueOf(c0506b.m1549b()));
            if (c0506b.m1553c() != null) {
                contentValues.put("versionName", c0506b.m1553c());
            }
            if (c0506b.m1556d() != null) {
                contentValues.put("logo", c0506b.m1556d());
            }
            contentValues.put("fullSize", Long.valueOf(c0506b.m1558e()));
            contentValues.put("diffSize", Long.valueOf(c0506b.m1560f()));
            if (c0506b.m1566i() != null) {
                contentValues.put("url", c0506b.m1566i());
            }
            if (c0506b.m1568j() != null) {
                contentValues.put("updateType", c0506b.m1568j());
            }
            if (c0506b.m1562g() != null) {
                contentValues.put("diffChecksum", c0506b.m1562g());
            }
            if (c0506b.m1564h() != null) {
                contentValues.put("fullChecksum", c0506b.m1564h());
            }
            this.f1366a.m1583a("appinfo", contentValues);
        }
    }

    /* renamed from: b */
    public void m1540b(int i) {
        this.f1366a.m1584a("appinfo", "download_id = ?", new String[]{String.valueOf(i)});
    }
}
