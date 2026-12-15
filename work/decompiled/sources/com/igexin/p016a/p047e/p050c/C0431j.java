package com.igexin.p016a.p047e.p050c;

/* renamed from: com.igexin.a.e.c.j */
/* loaded from: classes.dex */
public class C0431j extends AbstractC0426e {

    /* renamed from: a */
    public byte f1096a;

    /* renamed from: b */
    public Object f1097b;

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: a */
    public void mo1250a(byte[] bArr) {
    }

    @Override // com.igexin.p016a.p047e.p050c.AbstractC0426e
    /* renamed from: d */
    public byte[] mo1254d() {
        byte[] bArr = null;
        if (this.f1096a == 1) {
            bArr = ((String) this.f1097b).getBytes();
        } else if (this.f1096a == 2 || this.f1096a == 3) {
        }
        byte[] bArr2 = new byte[bArr.length + 2];
        bArr2[0] = this.f1096a;
        bArr2[1] = (byte) bArr.length;
        System.arraycopy(bArr, 0, bArr2, 2, bArr.length);
        return bArr2;
    }
}
