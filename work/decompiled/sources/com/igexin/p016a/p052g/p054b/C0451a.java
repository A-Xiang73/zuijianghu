package com.igexin.p016a.p052g.p054b;

import android.content.ContentValues;
import android.database.Cursor;
import com.alipay.sdk.packet.AbstractC0194d;
import com.igexin.getuiext.data.Consts;
import com.igexin.p016a.p018b.C0340f;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p024e.C0339f;
import com.igexin.p016a.p052g.p053a.C0450c;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/* renamed from: com.igexin.a.g.b.a */
/* loaded from: classes.dex */
public class C0451a extends AbstractC0458h {

    /* renamed from: a */
    private static C0451a f1164a;

    public C0451a() {
        super(1800000L);
        this.f1253A = true;
    }

    /* renamed from: g */
    public static C0451a m1334g() {
        if (f1164a == null) {
            f1164a = new C0451a();
        }
        return f1164a;
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public int mo968a_() {
        return 0;
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: c */
    public void mo1047c() {
        super.mo1047c();
        if (this.f1277x) {
            return;
        }
        m1335h();
    }

    /* renamed from: h */
    public void m1335h() {
        m1421a(1800000L, TimeUnit.MILLISECONDS);
    }

    @Override // com.igexin.p016a.p052g.p054b.AbstractC0458h
    /* renamed from: i */
    protected void mo1198i() {
        Cursor cursor;
        Cursor cursor2;
        String m751a;
        try {
            long j = C0343g.f854n ? 1800000L : 0L;
            long j2 = C0343g.f851k ? 1800000L : 0L;
            String format = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            cursor2 = C0340f.m977a().m996j().m1051a("bi", new String[]{AbstractC0194d.f416p}, new String[]{"1"}, null, null);
            if (cursor2 != null) {
                try {
                    if (cursor2.getCount() == 0) {
                        ContentValues contentValues = new ContentValues();
                        if (j != 0) {
                            contentValues.put("online_time", Long.valueOf(j));
                        }
                        if (j2 != 0) {
                            contentValues.put("network_time", Long.valueOf(j2));
                        }
                        contentValues.put("running_time", (Long) 1800000L);
                        contentValues.put("create_time", format);
                        contentValues.put(AbstractC0194d.f416p, "1");
                        C0340f.m977a().m996j().m1052a("bi", contentValues);
                    } else {
                        long j3 = 1800000;
                        long j4 = j2;
                        long j5 = j;
                        while (cursor2.moveToNext()) {
                            String string = cursor2.getString(cursor2.getColumnIndexOrThrow("create_time"));
                            String string2 = cursor2.getString(cursor2.getColumnIndexOrThrow("id"));
                            if (format.equals(string)) {
                                ContentValues contentValues2 = new ContentValues();
                                if (j5 != 0) {
                                    j5 += cursor2.getInt(cursor2.getColumnIndexOrThrow("online_time"));
                                    contentValues2.put("online_time", Long.valueOf(j5));
                                }
                                if (j4 != 0) {
                                    j4 += cursor2.getInt(cursor2.getColumnIndexOrThrow("network_time"));
                                    contentValues2.put("network_time", Long.valueOf(j4));
                                }
                                j3 += cursor2.getInt(cursor2.getColumnIndexOrThrow("running_time"));
                                contentValues2.put("running_time", Long.valueOf(j3));
                                C0340f.m977a().m996j().m1053a("bi", contentValues2, new String[]{"id"}, new String[]{string2});
                            } else {
                                ContentValues contentValues3 = new ContentValues();
                                contentValues3.put(AbstractC0194d.f416p, Consts.BITYPE_UPDATE);
                                C0340f.m977a().m996j().m1053a("bi", contentValues3, new String[]{"id"}, new String[]{string2});
                                ContentValues contentValues4 = new ContentValues();
                                if (j5 != 0) {
                                    contentValues4.put("online_time", Long.valueOf(j5));
                                }
                                if (j4 != 0) {
                                    contentValues4.put("network_time", Long.valueOf(j4));
                                }
                                contentValues4.put("running_time", Long.valueOf(j3));
                                contentValues4.put("create_time", format);
                                contentValues4.put(AbstractC0194d.f416p, "1");
                                C0340f.m977a().m996j().m1052a("bi", contentValues4);
                            }
                        }
                    }
                } catch (Exception e) {
                    if (cursor2 != null) {
                        cursor2.close();
                    }
                    if ((System.currentTimeMillis() - C0343g.f822M) - Consts.TIME_24HOUR > 0) {
                        return;
                    } else {
                        return;
                    }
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
            if (cursor2 != null) {
                cursor2.close();
            }
        } catch (Exception e2) {
            cursor2 = null;
        } catch (Throwable th2) {
            th = th2;
            cursor = null;
        }
        if ((System.currentTimeMillis() - C0343g.f822M) - Consts.TIME_24HOUR > 0 || (m751a = C0282f.m743a().m751a(false, 0)) == null || m751a.equals("")) {
            return;
        }
        C0472d.m1371c().m1445a((AbstractC0487d) new C0450c(new C0339f(C0343g.m1023a(), m751a.getBytes(), 0, true)), false, true);
    }
}
