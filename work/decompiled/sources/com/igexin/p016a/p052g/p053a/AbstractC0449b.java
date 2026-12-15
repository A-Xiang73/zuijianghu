package com.igexin.p016a.p052g.p053a;

import com.igexin.p056b.p057a.p063d.AbstractC0477a;
import java.io.InputStream;

/* renamed from: com.igexin.a.g.a.b */
/* loaded from: classes.dex */
public abstract class AbstractC0449b extends AbstractC0477a {

    /* renamed from: b */
    String f1156b;

    /* renamed from: c */
    byte[] f1157c;

    /* renamed from: d */
    InputStream f1158d;

    /* renamed from: e */
    long f1159e;

    /* renamed from: f */
    public boolean f1160f;

    public AbstractC0449b(String str) {
        this.f1156b = str;
    }

    /* renamed from: a */
    public void mo973a(Exception exc) {
    }

    /* renamed from: a */
    public void mo974a(byte[] bArr) {
        this.f1160f = false;
        if (bArr != null && bArr.length >= 7 && bArr[5] == 111 && bArr[6] == 107) {
            this.f1160f = true;
        }
    }

    /* renamed from: b */
    public void m1329b(byte[] bArr) {
        this.f1157c = bArr;
    }

    /* renamed from: c */
    public String m1330c() {
        return this.f1156b;
    }

    /* renamed from: d */
    public byte[] m1331d() {
        return this.f1157c;
    }

    /* renamed from: e */
    public InputStream m1332e() {
        return this.f1158d;
    }

    /* renamed from: f */
    public long m1333f() {
        return this.f1159e;
    }
}
