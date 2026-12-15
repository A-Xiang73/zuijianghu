package com.alipay.security.mobile.module.commonutils.crypto;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/* renamed from: com.alipay.security.mobile.module.commonutils.crypto.e */
/* loaded from: classes.dex */
public final class C0240e {

    /* renamed from: a */
    private static final C0241f f547a = new C0241f();

    /* renamed from: a */
    private static int m584a(String str, OutputStream outputStream) {
        return f547a.m593a(str, outputStream);
    }

    /* renamed from: a */
    private static int m585a(byte[] bArr, int i, int i2, OutputStream outputStream) {
        return f547a.m594a(bArr, i, i2, outputStream);
    }

    /* renamed from: a */
    private static int m586a(byte[] bArr, OutputStream outputStream) {
        return f547a.m594a(bArr, 0, bArr.length, outputStream);
    }

    /* renamed from: a */
    public static byte[] m587a(String str) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try {
            f547a.m593a(str, byteArrayOutputStream);
            return byteArrayOutputStream.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("exception decoding Hex string: " + e);
        }
    }

    /* renamed from: a */
    private static byte[] m588a(byte[] bArr) {
        return m589a(bArr, bArr.length);
    }

    /* renamed from: a */
    private static byte[] m589a(byte[] bArr, int i) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try {
            f547a.m594a(bArr, 0, i, byteArrayOutputStream);
            return byteArrayOutputStream.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("exception encoding Hex string: " + e);
        }
    }

    /* renamed from: b */
    private static byte[] m590b(byte[] bArr) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try {
            f547a.m595a(bArr, bArr.length, byteArrayOutputStream);
            return byteArrayOutputStream.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("exception decoding Hex string: " + e);
        }
    }
}
