package com.igexin.p016a.p018b.p023d;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import com.alipay.sdk.cons.C0180c;
import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p056b.p057a.p058a.C0461a;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Map;

/* renamed from: com.igexin.a.b.d.f */
/* loaded from: classes.dex */
public class C0321f implements InterfaceC0316a {

    /* renamed from: a */
    private static final String f761a = C0266h.f589a;

    /* renamed from: b */
    private static C0321f f762b;

    /* renamed from: c */
    private Map f763c = new HashMap();

    private C0321f() {
    }

    /* renamed from: a */
    public static C0321f m940a() {
        if (f762b == null) {
            f762b = new C0321f();
        }
        return f762b;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: a */
    public void m941a(SQLiteDatabase sQLiteDatabase, int i, String str, String str2) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("id", Integer.valueOf(i));
        contentValues.put(C0180c.f349e, str);
        contentValues.put("value", str2);
        sQLiteDatabase.replace("runtime", null, contentValues);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: a */
    public void m942a(SQLiteDatabase sQLiteDatabase, int i, String str, byte[] bArr) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("id", Integer.valueOf(i));
        contentValues.put(C0180c.f349e, str);
        contentValues.put("value", bArr);
        sQLiteDatabase.replace("runtime", null, contentValues);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: d */
    public void m947d() {
        FileOutputStream fileOutputStream;
        Throwable th;
        FileOutputStream fileOutputStream2 = null;
        try {
            File file = new File(C0343g.f829T);
            if (!file.exists()) {
                file.createNewFile();
            }
            fileOutputStream = new FileOutputStream(C0343g.f829T);
            try {
                fileOutputStream.write(C0461a.m1352b((("v01" + C0343g.f865y) + String.valueOf(C0343g.f859s) + "|" + C0343g.f843c).getBytes(), C0343g.f812C));
                if (fileOutputStream != null) {
                    try {
                        fileOutputStream.close();
                    } catch (Exception e) {
                    }
                }
            } catch (Exception e2) {
                fileOutputStream2 = fileOutputStream;
                if (fileOutputStream2 != null) {
                    try {
                        fileOutputStream2.close();
                    } catch (Exception e3) {
                    }
                }
            } catch (Throwable th2) {
                th = th2;
                if (fileOutputStream != null) {
                    try {
                        fileOutputStream.close();
                    } catch (Exception e4) {
                    }
                }
                throw th;
            }
        } catch (Exception e5) {
        } catch (Throwable th3) {
            fileOutputStream = null;
            th = th3;
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:26:0x008e, code lost:
    
        if (r3 != 0) goto L33;
     */
    /* renamed from: e */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private long m948e() {
        /*
            Method dump skipped, instructions count: 233
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.igexin.p016a.p018b.p023d.C0321f.m948e():long");
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: f */
    public void m949f() {
        FileOutputStream fileOutputStream;
        Throwable th;
        FileOutputStream fileOutputStream2 = null;
        try {
            File file = new File(C0343g.f830U);
            if (!file.exists()) {
                file.createNewFile();
            }
            fileOutputStream = new FileOutputStream(C0343g.f830U);
            try {
                if (C0343g.f810A == null) {
                    if (fileOutputStream != null) {
                        try {
                            fileOutputStream.close();
                            return;
                        } catch (Exception e) {
                            return;
                        }
                    }
                    return;
                }
                fileOutputStream.write(C0343g.f810A.getBytes());
                if (fileOutputStream != null) {
                    try {
                        fileOutputStream.close();
                    } catch (Exception e2) {
                    }
                }
            } catch (Exception e3) {
                fileOutputStream2 = fileOutputStream;
                if (fileOutputStream2 != null) {
                    try {
                        fileOutputStream2.close();
                    } catch (Exception e4) {
                    }
                }
            } catch (Throwable th2) {
                th = th2;
                if (fileOutputStream != null) {
                    try {
                        fileOutputStream.close();
                    } catch (Exception e5) {
                    }
                }
                throw th;
            }
        } catch (Exception e6) {
        } catch (Throwable th3) {
            fileOutputStream = null;
            th = th3;
        }
    }

    /* renamed from: g */
    private String m950g() {
        ByteArrayOutputStream byteArrayOutputStream;
        FileInputStream fileInputStream;
        ByteArrayOutputStream byteArrayOutputStream2;
        if (!new File(C0343g.f830U).exists()) {
            return "";
        }
        byte[] bArr = new byte[1024];
        try {
            fileInputStream = new FileInputStream(C0343g.f830U);
            try {
                ByteArrayOutputStream byteArrayOutputStream3 = new ByteArrayOutputStream();
                while (true) {
                    try {
                        int read = fileInputStream.read(bArr);
                        if (read == -1) {
                            break;
                        }
                        byteArrayOutputStream3.write(bArr, 0, read);
                    } catch (Exception e) {
                        byteArrayOutputStream2 = byteArrayOutputStream3;
                        if (fileInputStream != null) {
                            try {
                                fileInputStream.close();
                            } catch (Exception e2) {
                            }
                        }
                        if (byteArrayOutputStream2 == null) {
                            return "";
                        }
                        try {
                            byteArrayOutputStream2.close();
                            return "";
                        } catch (Exception e3) {
                            return "";
                        }
                    } catch (Throwable th) {
                        th = th;
                        byteArrayOutputStream = byteArrayOutputStream3;
                        if (fileInputStream != null) {
                            try {
                                fileInputStream.close();
                            } catch (Exception e4) {
                            }
                        }
                        if (byteArrayOutputStream == null) {
                            throw th;
                        }
                        try {
                            byteArrayOutputStream.close();
                            throw th;
                        } catch (Exception e5) {
                            throw th;
                        }
                    }
                }
                String str = new String(byteArrayOutputStream3.toByteArray(), "utf-8");
                if (fileInputStream != null) {
                    try {
                        fileInputStream.close();
                    } catch (Exception e6) {
                    }
                }
                if (byteArrayOutputStream3 == null) {
                    return str;
                }
                try {
                    byteArrayOutputStream3.close();
                    return str;
                } catch (Exception e7) {
                    return str;
                }
            } catch (Exception e8) {
                byteArrayOutputStream2 = null;
            } catch (Throwable th2) {
                th = th2;
                byteArrayOutputStream = null;
            }
        } catch (Exception e9) {
            byteArrayOutputStream2 = null;
            fileInputStream = null;
        } catch (Throwable th3) {
            th = th3;
            byteArrayOutputStream = null;
            fileInputStream = null;
        }
    }

    @Override // com.igexin.p016a.p018b.p023d.InterfaceC0316a
    /* renamed from: a */
    public void mo719a(SQLiteDatabase sQLiteDatabase) {
    }

    /* renamed from: a */
    public boolean m951a(long j) {
        C0343g.m1024a(j);
        C0472d.m1371c().m1445a((AbstractC0487d) new C0323h(this), false, true);
        return true;
    }

    /* renamed from: b */
    public void m952b() {
        C0472d.m1371c().m1445a((AbstractC0487d) new C0322g(this), false, true);
    }

    /* JADX WARN: Removed duplicated region for block: B:17:0x00a2  */
    /* JADX WARN: Removed duplicated region for block: B:20:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:8:0x0060  */
    @Override // com.igexin.p016a.p018b.p023d.InterfaceC0316a
    /* renamed from: b */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void mo721b(android.database.sqlite.SQLiteDatabase r10) {
        /*
            Method dump skipped, instructions count: 472
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.igexin.p016a.p018b.p023d.C0321f.mo721b(android.database.sqlite.SQLiteDatabase):void");
    }

    /* renamed from: b */
    public boolean m953b(long j) {
        if (C0343g.f823N == j) {
            return false;
        }
        C0343g.f823N = j;
        C0472d.m1371c().m1445a((AbstractC0487d) new C0324i(this), false, true);
        return true;
    }

    /* renamed from: c */
    public Map m954c() {
        return this.f763c;
    }

    @Override // com.igexin.p016a.p018b.p023d.InterfaceC0316a
    /* renamed from: c */
    public void mo723c(SQLiteDatabase sQLiteDatabase) {
        m942a(sQLiteDatabase, 1, "session", C0461a.m1352b(String.valueOf(C0343g.f859s).getBytes(), C0343g.f812C));
        m941a(sQLiteDatabase, 4, "isFirstInit", String.valueOf(C0343g.f853m));
        m941a(sQLiteDatabase, 2, "deviceid", String.valueOf(C0343g.f810A));
        m941a(sQLiteDatabase, 8, "lastUploadAppsTime", String.valueOf(C0343g.f819J));
        m941a(sQLiteDatabase, 7, "lastUpdateCAPermissionTime", String.valueOf(C0343g.f818I));
        m941a(sQLiteDatabase, 6, "lastAddphoneinfoTime", String.valueOf(C0343g.f817H));
        m941a(sQLiteDatabase, 9, "lastOfflineTime", String.valueOf(C0343g.f823N));
        m941a(sQLiteDatabase, 10, "lastChange2BackupTime", String.valueOf(C0343g.f824O));
        m941a(sQLiteDatabase, 5, "lastBindAppTime", String.valueOf(C0343g.f816G));
        m941a(sQLiteDatabase, 3, "registerid", String.valueOf(C0343g.f811B));
        m941a(sQLiteDatabase, 11, "lastGetSdkConfigTime", String.valueOf(C0343g.f821L));
        m941a(sQLiteDatabase, 12, "lastUploadBITime", String.valueOf(C0343g.f822M));
    }

    /* renamed from: c */
    public boolean m955c(long j) {
        if (C0343g.f822M == j) {
            return false;
        }
        C0343g.f822M = j;
        C0472d.m1371c().m1445a((AbstractC0487d) new C0325j(this), false, true);
        return true;
    }

    /* renamed from: d */
    public boolean m956d(long j) {
        if (C0343g.f824O == j) {
            return false;
        }
        C0343g.f824O = j;
        C0472d.m1371c().m1445a((AbstractC0487d) new C0326k(this), false, true);
        return true;
    }

    /* renamed from: e */
    public boolean m957e(long j) {
        if (C0343g.f818I == j) {
            return false;
        }
        C0343g.f818I = j;
        C0472d.m1371c().m1445a((AbstractC0487d) new C0327l(this), false, true);
        return true;
    }

    /* renamed from: f */
    public boolean m958f(long j) {
        if (C0343g.f821L == j) {
            return false;
        }
        C0343g.f821L = j;
        C0472d.m1371c().m1445a((AbstractC0487d) new C0328m(this), false, true);
        return true;
    }
}
