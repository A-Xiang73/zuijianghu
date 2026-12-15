package com.igexin.p016a.p018b.p022c;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.igexin.getuiext.data.Consts;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.p023d.InterfaceC0316a;
import com.igexin.p056b.p057a.p058a.C0461a;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* renamed from: com.igexin.a.b.c.e */
/* loaded from: classes.dex */
public class C0310e implements InterfaceC0316a {

    /* renamed from: a */
    private static C0310e f733a;

    /* renamed from: b */
    private Map f734b = new HashMap();

    /* renamed from: c */
    private Map f735c = new HashMap();

    /* renamed from: a */
    private ContentValues m907a(C0313h c0313h) {
        if (c0313h == null) {
            return null;
        }
        ContentValues contentValues = new ContentValues();
        contentValues.put("pkgname", c0313h.m921a());
        contentValues.put("signature", c0313h.m929d());
        contentValues.put("permissions", m914a(c0313h.m930e()));
        if (c0313h.m925b() == null || c0313h.m925b().equals("")) {
            contentValues.put("accesstoken", "");
        } else {
            contentValues.put("accesstoken", C0461a.m1352b(c0313h.m925b().getBytes(), C0343g.f812C));
            m911b(c0313h.m925b(), c0313h.m921a());
        }
        contentValues.put("expire", Long.valueOf(c0313h.m927c()));
        return contentValues;
    }

    /* renamed from: a */
    public static C0310e m908a() {
        if (f733a == null) {
            f733a = new C0310e();
        }
        return f733a;
    }

    /* renamed from: a */
    private void m909a(ContentValues contentValues) {
        if (contentValues != null) {
            C0472d.m1371c().m1445a((AbstractC0487d) new C0311f(this, contentValues), false, true);
        }
    }

    /* renamed from: b */
    private void m910b() {
        C0472d.m1371c().m1445a((AbstractC0487d) new C0312g(this), false, true);
    }

    /* renamed from: b */
    private void m911b(String str, String str2) {
        this.f735c.put(str, str2);
    }

    /* renamed from: c */
    private List m912c() {
        ArrayList arrayList = new ArrayList();
        C0313h c0313h = new C0313h();
        ArrayList arrayList2 = new ArrayList();
        arrayList2.add(EnumC0314i.START_SERVICE);
        arrayList2.add(EnumC0314i.STOP_SERVICE);
        arrayList2.add(EnumC0314i.IS_STARTED);
        arrayList2.add(EnumC0314i.SET_SILENTTIME);
        c0313h.m923a("com.igexin.pushmanager");
        c0313h.m928c("308202133082017ca00302010202045080e7f1300d06092a864886f70d0101050500304e310b300906035504061302636e310b300906035504081302636e310b300906035504071302636e310b3009060355040a1302636e310b3009060355040b1302636e310b300906035504031302636e301e170d3132313031393035343130355a170d3232313031373035343130355a304e310b300906035504061302636e310b300906035504081302636e310b300906035504071302636e310b3009060355040a1302636e310b3009060355040b1302636e310b300906035504031302636e30819f300d06092a864886f70d010101050003818d0030818902818100805aee69ca3415ca32130b233fc07ad6eb666dcfe119efad8e5d0e4d51e175c6468a3869a5c131c342e5261a93f3bc30303ae0f23a3824d28df692092f8cf72ba7f2251f005ebfb1c1b210dc377aacf2168809f07e8d6756e6214c0288314388a2ead4a4453d358aa8cb1e2f02d1604c63cd0d075a558c718c43e3922f5198b50203010001300d06092a864886f70d0101050500038181004a4dc5634909f61710cf35229a63d7b8d2bfd89891d6ada1704b6c614d694cce35383cfb1fd8fed192dea23552413e74a9e1ff6e280246a6e30178a9b221b2dfee032cfc6acf660d62b514df92bbcf23e992a0543003705c679ba2fbae5acad0d89c6e44ee1cb05085d300ae60b7318472579007bde0e09ad75675a26a2f1c85");
        c0313h.m924a(arrayList2);
        arrayList.add(c0313h);
        return arrayList;
    }

    /* renamed from: a */
    public C0313h m913a(String str) {
        return (C0313h) this.f734b.get(str);
    }

    /* renamed from: a */
    public String m914a(List list) {
        String str = "";
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) == EnumC0314i.START_SERVICE) {
                str = str + "0";
            } else if (list.get(i) == EnumC0314i.STOP_SERVICE) {
                str = str + "1";
            } else if (list.get(i) == EnumC0314i.IS_STARTED) {
                str = str + Consts.BITYPE_UPDATE;
            } else if (list.get(i) == EnumC0314i.SET_SILENTTIME) {
                str = str + Consts.BITYPE_RECOMMEND;
            }
            if (i != list.size() - 1) {
                str = str + ",";
            }
        }
        return str;
    }

    /* renamed from: a */
    public Map m915a(Map map, Map map2) {
        for (Map.Entry entry : map.entrySet()) {
            map2.put(entry.getKey().toString(), (C0313h) entry.getValue());
        }
        return map2;
    }

    @Override // com.igexin.p016a.p018b.p023d.InterfaceC0316a
    /* renamed from: a */
    public void mo719a(SQLiteDatabase sQLiteDatabase) {
    }

    /* renamed from: a */
    public void m916a(String str, C0313h c0313h) {
        this.f734b.put(str, c0313h);
        m909a(m907a(c0313h));
    }

    /* renamed from: a */
    public void m917a(Map map) {
        Map m915a = m915a(this.f734b, new HashMap());
        m910b();
        this.f734b.clear();
        this.f735c.clear();
        for (Map.Entry entry : map.entrySet()) {
            String obj = entry.getKey().toString();
            C0313h c0313h = (C0313h) entry.getValue();
            C0313h c0313h2 = (C0313h) m915a.get(obj);
            if (c0313h2 != null) {
                c0313h.m926b(c0313h2.m925b());
                c0313h.m922a(c0313h2.m927c());
            }
            m916a(obj, c0313h);
        }
    }

    /* renamed from: a */
    public boolean m918a(String str, String str2) {
        C0313h m913a = m913a(str);
        return m913a != null && m913a.m929d().equals(str2);
    }

    /* renamed from: b */
    public String m919b(String str) {
        return (String) this.f735c.get(str);
    }

    @Override // com.igexin.p016a.p018b.p023d.InterfaceC0316a
    /* renamed from: b */
    public void mo721b(SQLiteDatabase sQLiteDatabase) {
        Cursor cursor;
        Cursor cursor2;
        String str;
        try {
            cursor = sQLiteDatabase.rawQuery("select * from ca order by pkgname", null);
            if (cursor != null) {
                try {
                    if (cursor.getCount() <= 0) {
                        List m912c = m912c();
                        int i = 0;
                        while (true) {
                            int i2 = i;
                            if (i2 >= m912c.size()) {
                                break;
                            }
                            C0313h c0313h = (C0313h) m912c.get(i2);
                            m916a(c0313h.m921a(), c0313h);
                            i = i2 + 1;
                        }
                    } else {
                        while (cursor.moveToNext()) {
                            C0313h c0313h2 = new C0313h();
                            c0313h2.m923a(cursor.getString(cursor.getColumnIndex("pkgname")));
                            c0313h2.m928c(cursor.getString(cursor.getColumnIndex("signature")));
                            c0313h2.m924a(m920c(cursor.getString(cursor.getColumnIndex("permissions"))));
                            byte[] blob = cursor.getBlob(cursor.getColumnIndex("accesstoken"));
                            if (blob != null) {
                                String str2 = new String(C0461a.m1350a(blob, C0343g.f812C));
                                m911b(str2, c0313h2.m921a());
                                str = str2;
                            } else {
                                str = null;
                            }
                            c0313h2.m926b(str);
                            c0313h2.m922a(cursor.getLong(cursor.getColumnIndex("expire")));
                            this.f734b.put(c0313h2.m921a(), c0313h2);
                        }
                    }
                } catch (Exception e) {
                    cursor2 = cursor;
                    if (cursor2 != null) {
                        cursor2.close();
                        return;
                    }
                    return;
                } catch (Throwable th) {
                    th = th;
                    if (cursor != null) {
                        cursor.close();
                    }
                    throw th;
                }
            }
            if (cursor != null) {
                cursor.close();
            }
        } catch (Exception e2) {
            cursor2 = null;
        } catch (Throwable th2) {
            th = th2;
            cursor = null;
        }
    }

    /* renamed from: c */
    public List m920c(String str) {
        ArrayList arrayList = new ArrayList();
        String[] split = str.split(",");
        for (int i = 0; i < split.length; i++) {
            if (split[i].equals("0")) {
                arrayList.add(EnumC0314i.START_SERVICE);
            } else if (split[i].equals("1")) {
                arrayList.add(EnumC0314i.STOP_SERVICE);
            } else if (split[i].equals(Consts.BITYPE_UPDATE)) {
                arrayList.add(EnumC0314i.IS_STARTED);
            } else if (split[i].equals(Consts.BITYPE_RECOMMEND)) {
                arrayList.add(EnumC0314i.SET_SILENTTIME);
            }
        }
        return arrayList;
    }

    @Override // com.igexin.p016a.p018b.p023d.InterfaceC0316a
    /* renamed from: c */
    public void mo723c(SQLiteDatabase sQLiteDatabase) {
    }
}
