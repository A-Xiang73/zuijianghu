package com.igexin.p016a.p051f;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import com.alipay.sdk.packet.AbstractC0194d;
import com.igexin.getuiext.data.Consts;
import com.igexin.p016a.p017a.C0267i;
import com.igexin.p016a.p018b.C0340f;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.C0345i;
import com.igexin.p016a.p018b.EnumC0305c;
import com.igexin.p016a.p018b.EnumC0347k;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p023d.C0329n;
import com.igexin.p016a.p047e.C0419b;
import com.igexin.p016a.p047e.p049b.C0421b;
import com.igexin.p016a.p047e.p050c.AbstractC0426e;
import com.igexin.p016a.p047e.p050c.C0422a;
import com.igexin.p016a.p047e.p050c.C0424c;
import com.igexin.p016a.p047e.p050c.C0425d;
import com.igexin.p016a.p047e.p050c.C0427f;
import com.igexin.p016a.p047e.p050c.C0430i;
import com.igexin.p016a.p047e.p050c.C0432k;
import com.igexin.p016a.p047e.p050c.C0433l;
import com.igexin.p016a.p047e.p050c.C0434m;
import com.igexin.p016a.p047e.p050c.C0435n;
import com.igexin.p016a.p047e.p050c.C0436o;
import com.igexin.p016a.p052g.p054b.C0456f;
import com.igexin.p056b.p057a.p059b.AbstractC0471c;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import com.t4game.Defaults;
import java.text.SimpleDateFormat;
import java.util.Date;

/* renamed from: com.igexin.a.f.j */
/* loaded from: classes.dex */
public class C0446j {

    /* renamed from: a */
    private static String f1145a = "SNL";

    /* renamed from: b */
    private Context f1146b;

    /* renamed from: c */
    private C0472d f1147c;

    /* renamed from: d */
    private InterfaceC0447k f1148d;

    /* renamed from: e */
    private boolean f1149e = false;

    /* renamed from: f */
    private long f1150f = 0;

    /* renamed from: g */
    private long f1151g = 0;

    /* renamed from: h */
    private boolean f1152h = false;

    /* renamed from: a */
    private long m1316a(long j) {
        long j2 = j / 10;
        return ((long) (((Math.random() * j2) * 2.0d) - j2)) + j;
    }

    /* renamed from: b */
    private String m1317b(AbstractC0426e abstractC0426e) {
        if (abstractC0426e instanceof C0427f) {
            return "R-" + ((C0427f) abstractC0426e).m1265b();
        }
        if (abstractC0426e instanceof C0436o) {
            return "R-" + ((C0436o) abstractC0426e).f1118b;
        }
        if (abstractC0426e instanceof C0430i) {
            return "S-" + String.valueOf(((C0430i) abstractC0426e).f1092a);
        }
        if (abstractC0426e instanceof C0432k) {
            if (((C0432k) abstractC0426e).f1102e != 0) {
                return "S-" + String.valueOf(((C0432k) abstractC0426e).f1102e);
            }
        } else {
            if (abstractC0426e instanceof C0433l) {
                return "S-" + String.valueOf(((C0433l) abstractC0426e).f1103a);
            }
            if (abstractC0426e instanceof C0434m) {
                return "S-" + String.valueOf(((C0434m) abstractC0426e).f1108e);
            }
            if (abstractC0426e instanceof C0425d) {
                return "C-" + ((C0425d) abstractC0426e).f1075g;
            }
            if (abstractC0426e instanceof C0435n) {
                return "C-" + ((C0435n) abstractC0426e).f1115g;
            }
            if (abstractC0426e instanceof C0422a) {
                return "C-" + ((C0422a) abstractC0426e).f1054d;
            }
            if (abstractC0426e instanceof C0424c) {
                return "C-" + ((C0424c) abstractC0426e).f1065d;
            }
        }
        return "";
    }

    /* renamed from: d */
    private boolean m1318d() {
        if (!C0267i.f608s || this.f1150f + this.f1151g < C0267i.f609t) {
            return false;
        }
        C0437a c0437a = new C0437a();
        c0437a.m1271a(EnumC0305c.check);
        C0340f.m977a().m993g().m1303a(c0437a);
        return false;
    }

    /* renamed from: e */
    private void m1319e() {
        Cursor cursor;
        Cursor cursor2;
        try {
            String format = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            cursor2 = C0340f.m977a().m996j().m1051a("bi", new String[]{AbstractC0194d.f416p}, new String[]{"1"}, null, null);
            if (cursor2 != null) {
                try {
                    if (cursor2.getCount() == 0) {
                        ContentValues contentValues = new ContentValues();
                        contentValues.put("loginerror_connecterror_count", Integer.valueOf(0 + 1));
                        contentValues.put("create_time", format);
                        contentValues.put(AbstractC0194d.f416p, "1");
                        C0340f.m977a().m996j().m1052a("bi", contentValues);
                    } else {
                        int i = 0;
                        while (cursor2.moveToNext()) {
                            String string = cursor2.getString(cursor2.getColumnIndexOrThrow("create_time"));
                            String string2 = cursor2.getString(cursor2.getColumnIndexOrThrow("id"));
                            if (format.equals(string)) {
                                i = cursor2.getInt(cursor2.getColumnIndexOrThrow("loginerror_connecterror_count"));
                                ContentValues contentValues2 = new ContentValues();
                                contentValues2.put("loginerror_connecterror_count", Integer.valueOf(i + 1));
                                C0340f.m977a().m996j().m1053a("bi", contentValues2, new String[]{"id"}, new String[]{string2});
                            } else {
                                ContentValues contentValues3 = new ContentValues();
                                contentValues3.put(AbstractC0194d.f416p, Consts.BITYPE_UPDATE);
                                C0340f.m977a().m996j().m1053a("bi", contentValues3, new String[]{"id"}, new String[]{string2});
                                ContentValues contentValues4 = new ContentValues();
                                contentValues4.put("loginerror_connecterror_count", Integer.valueOf(i + 1));
                                contentValues4.put("create_time", format);
                                contentValues4.put(AbstractC0194d.f416p, "1");
                                C0340f.m977a().m996j().m1052a("bi", contentValues4);
                            }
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
    public int m1320a(String str, AbstractC0426e abstractC0426e) {
        if (str == null || abstractC0426e == null) {
            return -1;
        }
        if (!this.f1149e) {
            return C0340f.m977a().m993g().m1298a(str, abstractC0426e);
        }
        if (abstractC0426e.f1077i == 6 || abstractC0426e.f1077i == 4 || abstractC0426e.f1077i == 36 || abstractC0426e.f1077i == 0) {
            if (this.f1147c.m1377a(C0343g.f836a, 3, C0340f.m977a().m991e(), abstractC0426e, true, C0267i.f598i > 0 ? C0267i.f598i : 15, new C0419b()) == null) {
                return -2;
            }
        } else if (this.f1147c.m1374a(C0343g.f836a, 3, C0340f.m977a().m991e(), abstractC0426e, true) == null) {
            return -2;
        }
        if (abstractC0426e.mo1254d() != null) {
            this.f1151g += r0.length + 8;
        } else {
            this.f1151g += 8;
        }
        m1318d();
        return 0;
    }

    /* renamed from: a */
    public void m1321a(Context context, C0472d c0472d, InterfaceC0447k interfaceC0447k) {
        this.f1146b = context;
        this.f1147c = c0472d;
        this.f1148d = interfaceC0447k;
    }

    /* renamed from: a */
    public void m1322a(AbstractC0426e abstractC0426e) {
        if (abstractC0426e == null) {
            return;
        }
        if (!this.f1149e) {
            if (this.f1148d != null) {
                this.f1148d.mo768a(abstractC0426e);
                return;
            }
            return;
        }
        String m1317b = m1317b(abstractC0426e);
        if (m1317b.equals("S-") || m1317b.equals("R-")) {
            return;
        }
        if (m1317b.length() > 0 && !m1317b.equals("C-") && !m1317b.equals("C-" + C0343g.f860t) && !m1317b.equals("R-" + C0343g.f811B) && !m1317b.equals("S-" + C0343g.f859s)) {
            C0340f.m977a().m993g().m1305b(m1317b, abstractC0426e);
        } else if (this.f1148d != null) {
            this.f1148d.mo768a(abstractC0426e);
        }
        if (abstractC0426e.mo1254d() != null) {
            this.f1150f += r0.length + 8;
        } else {
            this.f1150f += 8;
        }
        m1318d();
    }

    /* renamed from: a */
    public void m1323a(boolean z) {
        if (this.f1149e != z) {
            this.f1149e = z;
            this.f1152h = false;
            if (!z) {
                this.f1147c.m1373a(C0343g.f836a.replaceFirst("socket", "disConnect"), 0, (AbstractC0471c) null);
                return;
            }
            this.f1151g = 0L;
            this.f1150f = 0L;
            this.f1147c.m1446a(new C0421b());
            this.f1147c.m1383d();
        }
    }

    /* renamed from: a */
    public boolean m1324a() {
        return this.f1149e;
    }

    /* renamed from: b */
    public void m1325b() {
        C0343g.f814E = 0L;
        if (this.f1149e || this.f1148d == null) {
            return;
        }
        this.f1148d.mo773b();
    }

    /* renamed from: b */
    public void m1326b(boolean z) {
        if (z) {
            ActivityC0476a.m1405a("disconnected|user");
            C0329n.m964d();
            if (C0343g.f854n) {
                C0343g.f854n = false;
                C0282f.m743a().m794m();
            }
        } else {
            ActivityC0476a.m1405a("disconnected|network");
            C0345i.m1028a().m1031a(EnumC0347k.NETWORK_ERROR);
            C0329n.m964d();
            C0329n.m959a();
            m1319e();
            if (C0343g.f854n) {
                C0343g.f854n = false;
                C0282f.m743a().m794m();
            }
            m1328c(true);
        }
        if (this.f1149e) {
            C0340f.m977a().m993g().m1307b();
        } else if (this.f1148d != null) {
            this.f1148d.mo765a(z);
        }
    }

    /* renamed from: c */
    public long m1327c() {
        return C0343g.f814E;
    }

    /* renamed from: c */
    public void m1328c(boolean z) {
        if (z) {
            C0343g.f814E = 0L;
        }
        boolean m767a = C0282f.m743a().m767a(System.currentTimeMillis());
        boolean m795n = C0282f.m743a().m795n();
        if (C0343g.f851k && C0343g.f852l && !m767a && m795n) {
            if (C0343g.f814E <= 0) {
                C0343g.f814E = 1000L;
            } else if (C0343g.f814E <= 60000) {
                C0343g.f814E += Defaults.chatLimitTime;
            } else {
                C0343g.f814E += 120000;
            }
            if (C0343g.f814E > 3600000) {
                C0343g.f814E = 3600000L;
            }
            C0343g.f814E = m1316a(C0343g.f814E);
        } else {
            C0343g.f814E = 3600000L;
        }
        C0456f.m1343g().m1344h();
    }
}
