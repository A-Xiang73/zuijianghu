package com.igexin.p016a.p047e.p050c;

import com.igexin.p056b.p057a.p059b.C0475g;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;

/* renamed from: com.igexin.a.e.c.i */
/* loaded from: classes.dex */
public class C0430i extends AbstractC0426e {

    /* renamed from: a */
    public long f1092a;

    /* renamed from: b */
    public byte f1093b;

    /* renamed from: c */
    public int f1094c;

    /* renamed from: d */
    public List f1095d;

    public C0430i() {
        this.f1077i = 4;
        this.f1078j = (byte) 52;
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: a */
    public void mo1250a(byte[] bArr) {
        this.f1092a = C0475g.m1403d(bArr, 0);
        this.f1093b = bArr[8];
        this.f1094c = C0475g.m1402c(bArr, 8) & 16777215;
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: d */
    public byte[] mo1254d() {
        byte[] bArr;
        int i;
        int i2;
        byte[] bArr2;
        byte[] bArr3;
        ByteArrayOutputStream byteArrayOutputStream;
        if (this.f1095d == null || this.f1095d.size() <= 0) {
            bArr = null;
        } else {
            ByteArrayOutputStream byteArrayOutputStream2 = new ByteArrayOutputStream();
            Iterator it = this.f1095d.iterator();
            ByteArrayOutputStream byteArrayOutputStream3 = byteArrayOutputStream2;
            byte[] bArr4 = null;
            while (it.hasNext()) {
                try {
                    byteArrayOutputStream3.write(((C0431j) it.next()).mo1254d());
                    bArr2 = byteArrayOutputStream3.toByteArray();
                } catch (IOException e) {
                    bArr2 = bArr4;
                }
                try {
                    byteArrayOutputStream3.close();
                    bArr3 = bArr2;
                    byteArrayOutputStream = null;
                } catch (IOException e2) {
                    if (byteArrayOutputStream3 != null) {
                        try {
                            byteArrayOutputStream3.close();
                            bArr3 = bArr2;
                            byteArrayOutputStream = null;
                        } catch (IOException e3) {
                            ByteArrayOutputStream byteArrayOutputStream4 = byteArrayOutputStream3;
                            bArr3 = bArr2;
                            byteArrayOutputStream = byteArrayOutputStream4;
                        }
                    } else {
                        ByteArrayOutputStream byteArrayOutputStream5 = byteArrayOutputStream3;
                        bArr3 = bArr2;
                        byteArrayOutputStream = byteArrayOutputStream5;
                    }
                    bArr4 = bArr3;
                    byteArrayOutputStream3 = byteArrayOutputStream;
                }
                bArr4 = bArr3;
                byteArrayOutputStream3 = byteArrayOutputStream;
            }
            bArr = bArr4;
        }
        if (bArr != null) {
            i = bArr.length;
            i2 = i + 1;
        } else {
            i = 0;
            i2 = 0;
        }
        byte[] bArr5 = new byte[i2 + 12];
        int m1389a = C0475g.m1389a(this.f1092a, bArr5, 0);
        int m1388a = m1389a + C0475g.m1388a(((this.f1093b & 255) << 24) | this.f1094c, bArr5, m1389a);
        if (i > 0) {
            int m1401c = m1388a + C0475g.m1401c(i, bArr5, m1388a);
            int m1391a = C0475g.m1391a(bArr, 0, bArr5, m1401c, i) + m1401c;
        }
        return bArr5;
    }
}
