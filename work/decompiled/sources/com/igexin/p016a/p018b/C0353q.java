package com.igexin.p016a.p018b;

import android.content.Context;
import java.io.File;
import java.io.IOException;

/* renamed from: com.igexin.a.b.q */
/* loaded from: classes.dex */
public class C0353q {

    /* renamed from: a */
    private Context f887a;

    /* renamed from: b */
    private String f888b;

    public C0353q(Context context) {
        this.f887a = context;
        context.getFilesDir();
        if (this.f887a != null) {
            this.f888b = "/data/data/" + this.f887a.getPackageName() + "/files/run.pid";
        }
    }

    /* renamed from: a */
    public void m1040a() {
        if (m1042c() || this.f888b == null) {
            return;
        }
        try {
            new File(this.f888b).createNewFile();
        } catch (IOException e) {
        }
    }

    /* renamed from: b */
    public void m1041b() {
        if (!m1042c() || this.f888b == null) {
            return;
        }
        new File(this.f888b).delete();
    }

    /* renamed from: c */
    public boolean m1042c() {
        if (this.f888b != null) {
            return new File(this.f888b).exists();
        }
        return false;
    }
}
