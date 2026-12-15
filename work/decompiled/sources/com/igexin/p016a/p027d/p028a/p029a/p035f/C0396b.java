package com.igexin.p016a.p027d.p028a.p029a.p035f;

import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import com.igexin.p016a.p018b.C0270a;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0299d;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0373a;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0377e;
import com.igexin.p016a.p027d.p028a.p029a.p032c.C0384c;
import com.igexin.p016a.p052g.p053a.AbstractC0449b;
import java.io.File;
import java.io.FileOutputStream;

/* renamed from: com.igexin.a.d.a.a.f.b */
/* loaded from: classes.dex */
public class C0396b extends AbstractC0449b {

    /* renamed from: a */
    public static boolean f1003a = false;

    /* renamed from: g */
    private String f1004g;

    /* renamed from: h */
    private C0297b f1005h;

    /* renamed from: i */
    private int f1006i;

    /* renamed from: j */
    private InterfaceC0397c f1007j;

    public C0396b(String str, String str2, C0297b c0297b, int i, InterfaceC0397c interfaceC0397c) {
        super(str);
        this.f1005h = c0297b;
        this.f1004g = str2;
        this.f1006i = i;
        this.f1007j = interfaceC0397c;
    }

    /* renamed from: a */
    private void m1188a(String str) {
        File file = new File(C0270a.f622f);
        if (!file.exists()) {
            file.mkdirs();
        }
        File file2 = new File(C0270a.f622f + str + "/");
        if (file2.exists()) {
            return;
        }
        file2.mkdirs();
    }

    @Override // com.igexin.p016a.p052g.p053a.AbstractC0449b
    /* renamed from: a */
    public void mo973a(Exception exc) {
        if (this.f1007j != null) {
            this.f1007j.mo1061a(exc);
        }
    }

    @Override // com.igexin.p016a.p052g.p053a.AbstractC0449b
    /* renamed from: a */
    public void mo974a(byte[] bArr) {
        C0299d c0299d;
        C0373a c0373a;
        C0377e c0377e = null;
        f1003a = false;
        int parseInt = Integer.parseInt(this.f1005h.mo810a());
        if (this.f1006i == 1) {
            c0299d = null;
            c0377e = (C0377e) this.f1005h;
            c0373a = null;
        } else if (this.f1006i == 2 || this.f1006i == 3) {
            c0299d = (C0299d) this.f1005h;
            c0373a = null;
        } else if (this.f1006i == 4) {
            c0373a = (C0373a) this.f1005h;
            c0299d = null;
        } else {
            c0373a = null;
            c0299d = null;
        }
        m1188a(this.f1004g);
        String str = C0270a.f622f + this.f1004g + "/" + parseInt + (this.f1006i == 1 ? "" : "_" + this.f1006i) + ".bin";
        FileOutputStream fileOutputStream = new FileOutputStream(str);
        Bitmap.CompressFormat compressFormat = Bitmap.CompressFormat.PNG;
        Bitmap decodeByteArray = BitmapFactory.decodeByteArray(bArr, 0, bArr.length);
        if (decodeByteArray != null) {
            decodeByteArray.compress(compressFormat, 100, fileOutputStream);
            fileOutputStream.close();
            f1003a = true;
            ContentValues contentValues = new ContentValues();
            contentValues.put("imageurl", m1330c());
            contentValues.put("imagesrc", str);
            contentValues.put("taskid", this.f1004g);
            contentValues.put("createtime", Long.valueOf(System.currentTimeMillis()));
            if (this.f1006i == 1) {
                c0377e.m1115g(str);
            } else if (this.f1006i == 2) {
                c0299d.m834i(str);
            } else if (this.f1006i == 3) {
                c0299d.m836j(str);
            } else if (this.f1006i == 4) {
                c0373a.m1080f(str);
            }
            C0384c.m1131a().m1140d().m1151a("image", contentValues);
        } else {
            fileOutputStream.close();
            f1003a = false;
        }
        if (this.f1007j != null) {
            if (f1003a) {
                this.f1007j.mo1060a(this.f1005h);
            } else {
                this.f1007j.mo1061a(new Exception("no target existed or downloading bitmap failed!"));
            }
        }
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public final int mo968a_() {
        return 65557;
    }
}
