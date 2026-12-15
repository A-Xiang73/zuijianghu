package com.igexin.p056b.p057a.p059b;

import java.io.OutputStream;

/* renamed from: com.igexin.b.a.b.a */
/* loaded from: classes.dex */
public class C0462a extends OutputStream {

    /* renamed from: a */
    private OutputStream f1179a;

    /* renamed from: b */
    private int f1180b = 0;

    /* renamed from: c */
    private int f1181c = 0;

    /* renamed from: d */
    private int f1182d = 0;

    /* renamed from: e */
    private int f1183e;

    public C0462a(OutputStream outputStream, int i) {
        this.f1179a = null;
        this.f1183e = 0;
        this.f1179a = outputStream;
        this.f1183e = i;
    }

    /* renamed from: a */
    protected void m1353a() {
        if (this.f1181c > 0) {
            if (this.f1183e > 0 && this.f1182d == this.f1183e) {
                this.f1179a.write("\r\n".getBytes());
                this.f1182d = 0;
            }
            char charAt = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".charAt((this.f1180b << 8) >>> 26);
            char charAt2 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".charAt((this.f1180b << 14) >>> 26);
            char charAt3 = this.f1181c < 2 ? '=' : "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".charAt((this.f1180b << 20) >>> 26);
            char charAt4 = this.f1181c < 3 ? '=' : "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".charAt((this.f1180b << 26) >>> 26);
            this.f1179a.write(charAt);
            this.f1179a.write(charAt2);
            this.f1179a.write(charAt3);
            this.f1179a.write(charAt4);
            this.f1182d += 4;
            this.f1181c = 0;
            this.f1180b = 0;
        }
    }

    @Override // java.io.OutputStream, java.io.Closeable, java.lang.AutoCloseable
    public void close() {
        m1353a();
        this.f1179a.close();
    }

    @Override // java.io.OutputStream
    public void write(int i) {
        this.f1180b = ((i & 255) << (16 - (this.f1181c * 8))) | this.f1180b;
        this.f1181c++;
        if (this.f1181c == 3) {
            m1353a();
        }
    }
}
