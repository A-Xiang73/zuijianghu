package com.igexin.p016a.p027d.p028a.p029a.p031b;

import com.igexin.p016a.p018b.C0340f;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.p021b.C0297b;

/* renamed from: com.igexin.a.d.a.a.b.g */
/* loaded from: classes.dex */
public class C0379g extends C0297b {

    /* renamed from: a */
    private String f952a;

    /* renamed from: b */
    private boolean f953b;

    /* renamed from: c */
    private boolean f954c;

    /* renamed from: d */
    private String f955d;

    /* renamed from: a */
    public void m1120a(boolean z) {
        this.f953b = z;
    }

    /* renamed from: b */
    public void m1121b(boolean z) {
        this.f954c = z;
    }

    /* renamed from: d */
    public String m1122d() {
        return this.f952a;
    }

    /* renamed from: d */
    public void m1123d(String str) {
        this.f952a = str;
    }

    /* renamed from: e */
    public String m1124e() {
        return this.f955d;
    }

    /* renamed from: e */
    public void m1125e(String str) {
        this.f955d = str;
    }

    /* renamed from: f */
    public String m1126f() {
        String m998l;
        String str = this.f952a;
        if (this.f953b) {
            str = str.indexOf("?") > 0 ? str + "&cid=" + C0343g.f860t : str + "?cid=" + C0343g.f860t;
        }
        return (!this.f954c || (m998l = C0340f.m977a().m998l()) == null) ? str : str.indexOf("?") > 0 ? str + "&nettype=" + m998l : str + "?nettype=" + m998l;
    }
}
