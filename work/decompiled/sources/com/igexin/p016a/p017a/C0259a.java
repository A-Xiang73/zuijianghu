package com.igexin.p016a.p017a;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.alipay.sdk.cons.C0180c;
import com.igexin.p016a.p018b.p023d.InterfaceC0316a;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;

/* renamed from: com.igexin.a.a.a */
/* loaded from: classes.dex */
public class C0259a implements InterfaceC0316a {

    /* renamed from: a */
    private static C0259a f582a;

    /* renamed from: a */
    public static C0259a m716a() {
        if (f582a == null) {
            f582a = new C0259a();
        }
        return f582a;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: a */
    public void m717a(SQLiteDatabase sQLiteDatabase, int i, String str, String str2) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("id", Integer.valueOf(i));
        contentValues.put(C0180c.f349e, str);
        contentValues.put("value", str2);
        sQLiteDatabase.replace("config", null, contentValues);
    }

    @Override // com.igexin.p016a.p018b.p023d.InterfaceC0316a
    /* renamed from: a */
    public void mo719a(SQLiteDatabase sQLiteDatabase) {
    }

    /* renamed from: b */
    public void m720b() {
        C0472d.m1371c().m1445a((AbstractC0487d) new C0260b(this), false, true);
    }

    @Override // com.igexin.p016a.p018b.p023d.InterfaceC0316a
    /* renamed from: b */
    public void mo721b(SQLiteDatabase sQLiteDatabase) {
        Cursor cursor;
        Cursor cursor2;
        try {
            cursor2 = sQLiteDatabase.rawQuery("select id, value from config order by id", null);
            if (cursor2 != null) {
                while (cursor2.moveToNext()) {
                    try {
                        int i = 0 + 1;
                        int i2 = cursor2.getInt(0);
                        int i3 = i + 1;
                        String string = cursor2.getString(i);
                        switch (i2) {
                            case 1:
                                C0267i.f594e = (string.equals("null") ? null : Integer.valueOf(string)).intValue();
                                break;
                            case 2:
                                C0267i.f595f = (string.equals("null") ? null : Integer.valueOf(string)).intValue();
                                break;
                            case 3:
                                C0267i.f596g = (string.equals("null") ? null : Long.valueOf(string)).longValue();
                                break;
                            case 4:
                                if (!string.equals("null")) {
                                    C0267i.f599j = Boolean.valueOf(string).booleanValue();
                                    break;
                                } else {
                                    break;
                                }
                            case 5:
                                if (!string.equals("null")) {
                                    C0267i.f600k = Boolean.valueOf(string).booleanValue();
                                    break;
                                } else {
                                    break;
                                }
                            case 6:
                                if (!string.equals("null")) {
                                    C0267i.f601l = Boolean.valueOf(string).booleanValue();
                                    break;
                                } else {
                                    break;
                                }
                            case 7:
                                if (!string.equals("null")) {
                                    C0267i.f602m = Boolean.valueOf(string).booleanValue();
                                    break;
                                } else {
                                    break;
                                }
                            case 8:
                                if (!string.equals("null")) {
                                    C0267i.f603n = Boolean.valueOf(string).booleanValue();
                                    break;
                                } else {
                                    break;
                                }
                            case 9:
                                if (!string.equals("null")) {
                                    C0267i.f604o = Boolean.valueOf(string).booleanValue();
                                    break;
                                } else {
                                    break;
                                }
                            case 10:
                                if (!string.equals("null")) {
                                    C0267i.f607r = Boolean.valueOf(string).booleanValue();
                                    break;
                                } else {
                                    break;
                                }
                            case 11:
                                if (!string.equals("null")) {
                                    C0267i.f608s = Boolean.valueOf(string).booleanValue();
                                    break;
                                } else {
                                    break;
                                }
                            case 12:
                                if (!string.equals("null")) {
                                    C0267i.f609t = Long.valueOf(string).longValue();
                                    break;
                                } else {
                                    break;
                                }
                            case 13:
                                if (!string.equals("null")) {
                                    C0267i.f605p = Boolean.valueOf(string).booleanValue();
                                    break;
                                } else {
                                    break;
                                }
                            case 14:
                                if (!string.equals("null")) {
                                    C0267i.f606q = Boolean.valueOf(string).booleanValue();
                                    break;
                                } else {
                                    break;
                                }
                            case 15:
                                if (!string.equals("null")) {
                                    C0267i.f597h = (string.equals("null") ? null : Integer.valueOf(string)).intValue();
                                    break;
                                } else {
                                    break;
                                }
                            case 16:
                                if (!string.equals("null")) {
                                    C0267i.f598i = (string.equals("null") ? null : Integer.valueOf(string)).intValue();
                                    break;
                                } else {
                                    break;
                                }
                            case 17:
                                if (!string.equals("null")) {
                                    C0267i.f610u = Boolean.valueOf(string).booleanValue();
                                    break;
                                } else {
                                    break;
                                }
                            case 18:
                                if (!string.equals("null")) {
                                    C0267i.f611v = Boolean.valueOf(string).booleanValue();
                                    break;
                                } else {
                                    break;
                                }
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

    /* renamed from: c */
    public void m722c() {
        C0472d.m1371c().m1445a((AbstractC0487d) new C0261c(this), false, true);
    }

    @Override // com.igexin.p016a.p018b.p023d.InterfaceC0316a
    /* renamed from: c */
    public void mo723c(SQLiteDatabase sQLiteDatabase) {
        m717a(sQLiteDatabase, 1, "silentBegin", String.valueOf(C0267i.f594e));
        m717a(sQLiteDatabase, 2, "silentDuration", String.valueOf(C0267i.f595f));
        m717a(sQLiteDatabase, 3, "blockEndTime", String.valueOf(C0267i.f596g));
        m717a(sQLiteDatabase, 4, "doMainBackUp", String.valueOf(C0267i.f599j));
        m717a(sQLiteDatabase, 5, "readLocalCell", String.valueOf(C0267i.f600k));
        m717a(sQLiteDatabase, 6, "uploadAppList", String.valueOf(C0267i.f601l));
        m717a(sQLiteDatabase, 7, "sendMessage", String.valueOf(C0267i.f602m));
        m717a(sQLiteDatabase, 8, "setTag", String.valueOf(C0267i.f603n));
        m717a(sQLiteDatabase, 9, "setSilentTime", String.valueOf(C0267i.f604o));
        m717a(sQLiteDatabase, 10, "ca", String.valueOf(C0267i.f607r));
        m717a(sQLiteDatabase, 11, "snl", String.valueOf(C0267i.f608s));
        m717a(sQLiteDatabase, 12, "maxActiveFlow", String.valueOf(C0267i.f609t));
        m717a(sQLiteDatabase, 13, "setHeartbeatInterval", String.valueOf(C0267i.f605p));
        m717a(sQLiteDatabase, 14, "setSocketTimeout", String.valueOf(C0267i.f606q));
        m717a(sQLiteDatabase, 15, "heartbeatInterval", String.valueOf(C0267i.f597h));
        m717a(sQLiteDatabase, 3, "blockEndTime", String.valueOf(C0267i.f596g));
        m717a(sQLiteDatabase, 17, "guard", String.valueOf(C0267i.f610u));
        m717a(sQLiteDatabase, 18, "wakeup", String.valueOf(C0267i.f611v));
    }

    /* renamed from: d */
    public void m724d() {
        C0472d.m1371c().m1445a((AbstractC0487d) new C0262d(this), false, true);
    }

    /* renamed from: e */
    public void m725e() {
        C0472d.m1371c().m1445a((AbstractC0487d) new C0263e(this), false, true);
    }

    /* renamed from: f */
    public void m726f() {
        C0472d.m1371c().m1445a((AbstractC0487d) new C0264f(this), false, true);
    }
}
