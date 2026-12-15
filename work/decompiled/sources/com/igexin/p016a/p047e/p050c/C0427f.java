package com.igexin.p016a.p047e.p050c;

import com.igexin.p056b.p057a.p059b.C0475g;
import java.io.UnsupportedEncodingException;

/* renamed from: com.igexin.a.e.c.f */
/* loaded from: classes.dex */
public class C0427f extends AbstractC0426e {

    /* renamed from: a */
    String f1079a;

    /* renamed from: b */
    String f1080b;

    /* renamed from: c */
    String f1081c;

    /* renamed from: d */
    String f1082d;

    public C0427f() {
        this.f1077i = 6;
        this.f1078j = (byte) 52;
        this.f1079a = "";
        this.f1080b = "";
        this.f1081c = "";
        this.f1082d = "";
    }

    public C0427f(String str, String str2, String str3, String str4) {
        this.f1077i = 6;
        this.f1078j = (byte) 52;
        this.f1079a = str == null ? "" : str;
        this.f1080b = str2 == null ? "" : str2;
        this.f1081c = str3 == null ? "" : str3;
        this.f1082d = str4 == null ? "" : str4;
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: a */
    public void mo1250a(byte[] bArr) {
        try {
            int m1390a = C0475g.m1390a(bArr, 0);
            this.f1079a = new String(bArr, 0 + 1, m1390a, "utf-8");
            int i = m1390a + 1;
            int m1390a2 = C0475g.m1390a(bArr, i);
            int i2 = i + 1;
            this.f1080b = new String(bArr, i2, m1390a2, "utf-8");
            int i3 = i2 + m1390a2;
            int m1390a3 = C0475g.m1390a(bArr, i3);
            int i4 = i3 + 1;
            this.f1081c = new String(bArr, i4, m1390a3, "utf-8");
            int i5 = i4 + m1390a3;
            int m1390a4 = C0475g.m1390a(bArr, i5);
            int i6 = i5 + 1;
            this.f1082d = new String(bArr, i6, m1390a4, "utf-8");
            int i7 = i6 + m1390a4;
        } catch (UnsupportedEncodingException e) {
        }
    }

    /* renamed from: b */
    public String m1265b() {
        return this.f1081c;
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: d */
    public byte[] mo1254d() {
        byte[] bytes = this.f1080b.getBytes();
        byte[] bytes2 = this.f1079a.getBytes();
        byte[] bytes3 = this.f1081c.getBytes();
        byte[] bytes4 = this.f1082d.getBytes();
        byte[] bArr = new byte[bytes.length + bytes2.length + bytes3.length + bytes4.length + 4];
        C0475g.m1401c(bytes.length, bArr, 0);
        System.arraycopy(bytes, 0, bArr, 0 + 1, bytes.length);
        int length = bytes.length + 1;
        int i = length + 1;
        C0475g.m1401c(bytes2.length, bArr, length);
        System.arraycopy(bytes2, 0, bArr, i, bytes2.length);
        int length2 = bytes2.length + i;
        int i2 = length2 + 1;
        C0475g.m1401c(bytes3.length, bArr, length2);
        System.arraycopy(bytes3, 0, bArr, i2, bytes3.length);
        int length3 = bytes3.length + i2;
        int i3 = length3 + 1;
        C0475g.m1401c(bytes4.length, bArr, length3);
        System.arraycopy(bytes4, 0, bArr, i3, bytes4.length);
        int length4 = bytes4.length + i3;
        return bArr;
    }
}
