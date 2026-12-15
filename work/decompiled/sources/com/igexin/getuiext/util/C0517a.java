package com.igexin.getuiext.util;

import java.io.OutputStream;

/* renamed from: com.igexin.getuiext.util.a */
/* loaded from: classes.dex */
public class C0517a extends OutputStream {

    /* renamed from: a */
    private OutputStream f1427a;

    /* renamed from: b */
    private int f1428b = 0;

    /* renamed from: c */
    private int f1429c = 0;

    /* renamed from: d */
    private int f1430d = 0;

    /* renamed from: e */
    private int f1431e;

    public C0517a(OutputStream outputStream, int i) {
        this.f1427a = null;
        this.f1431e = 0;
        this.f1427a = outputStream;
        this.f1431e = i;
    }

    /* renamed from: a */
    protected void m1618a() {
        if (this.f1429c > 0) {
            if (this.f1431e > 0 && this.f1430d == this.f1431e) {
                this.f1427a.write("\r\n".getBytes());
                this.f1430d = 0;
            }
            char charAt = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".charAt((this.f1428b << 8) >>> 26);
            char charAt2 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".charAt((this.f1428b << 14) >>> 26);
            char charAt3 = this.f1429c < 2 ? '=' : "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".charAt((this.f1428b << 20) >>> 26);
            char charAt4 = this.f1429c < 3 ? '=' : "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".charAt((this.f1428b << 26) >>> 26);
            this.f1427a.write(charAt);
            this.f1427a.write(charAt2);
            this.f1427a.write(charAt3);
            this.f1427a.write(charAt4);
            this.f1430d += 4;
            this.f1429c = 0;
            this.f1428b = 0;
        }
    }

    @Override // java.io.OutputStream, java.io.Closeable, java.lang.AutoCloseable
    public void close() {
        m1618a();
        this.f1427a.close();
    }

    @Override // java.io.OutputStream
    public void write(int i) {
        this.f1428b = ((i & 255) << (16 - (this.f1429c * 8))) | this.f1428b;
        this.f1429c++;
        if (this.f1429c == 3) {
            m1618a();
        }
    }
}
