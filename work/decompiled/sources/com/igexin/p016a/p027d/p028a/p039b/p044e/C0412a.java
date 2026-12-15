package com.igexin.p016a.p027d.p028a.p039b.p044e;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import com.igexin.p016a.p018b.EnumC0295b;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p027d.p028a.p039b.p041b.C0409a;
import com.igexin.p016a.p027d.p028a.p039b.p042c.C0410a;
import com.igexin.p016a.p027d.p028a.p039b.p045f.C0413a;
import com.igexin.p016a.p027d.p046b.InterfaceC0414a;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import org.json.JSONObject;

/* renamed from: com.igexin.a.d.a.b.e.a */
/* loaded from: classes.dex */
public class C0412a implements InterfaceC0414a {
    /* renamed from: b */
    private void m1231b() {
        Cursor cursor;
        Cursor cursor2;
        C0409a.f1034c = (long) (Math.random() * 24.0d * 3600.0d);
        try {
            cursor2 = C0409a.f1033b.m1228a("runtime", new String[]{"key"}, new String[]{"102"}, null, null);
            if (cursor2 != null) {
                try {
                    if (cursor2.getCount() == 0) {
                        ContentValues contentValues = new ContentValues();
                        contentValues.put("key", "102");
                        contentValues.put("value", Long.valueOf(C0409a.f1034c));
                        C0409a.f1033b.m1229a("runtime", contentValues);
                    } else {
                        cursor2.moveToFirst();
                        C0409a.f1034c = cursor2.getLong(cursor2.getColumnIndex("value"));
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
                    if (cursor != null) {
                        cursor.close();
                    }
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

    @Override // com.igexin.p016a.p027d.p046b.InterfaceC0414a
    /* renamed from: a */
    public C0297b mo1190a(JSONObject jSONObject) {
        return null;
    }

    @Override // com.igexin.p016a.p027d.p046b.InterfaceC0414a
    /* renamed from: a */
    public EnumC0295b mo1191a(C0300e c0300e, C0297b c0297b) {
        return EnumC0295b.stop;
    }

    @Override // com.igexin.p016a.p027d.p046b.InterfaceC0414a
    /* renamed from: a */
    public void mo1192a() {
    }

    @Override // com.igexin.p016a.p027d.p046b.InterfaceC0414a
    /* renamed from: a */
    public boolean mo1193a(Context context) {
        C0409a.f1032a = context;
        C0409a.f1033b = new C0410a(context);
        m1231b();
        C0472d.m1371c().m1445a((AbstractC0487d) C0413a.m1233g(), false, true);
        return true;
    }

    @Override // com.igexin.p016a.p027d.p046b.InterfaceC0414a
    /* renamed from: a */
    public boolean mo1194a(String str) {
        return false;
    }

    @Override // com.igexin.p016a.p027d.p046b.InterfaceC0414a
    /* renamed from: b */
    public boolean mo1195b(C0300e c0300e, C0297b c0297b) {
        return false;
    }
}
