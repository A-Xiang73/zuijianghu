package com.igexin.p056b.p057a.p059b;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/* renamed from: com.igexin.b.a.b.g */
/* loaded from: classes.dex */
public final class C0475g {
    /* renamed from: a */
    public static final int m1388a(int i, byte[] bArr, int i2) {
        bArr[i2] = (byte) ((i >> 24) & 255);
        bArr[i2 + 1] = (byte) ((i >> 16) & 255);
        bArr[i2 + 2] = (byte) ((i >> 8) & 255);
        bArr[i2 + 3] = (byte) (i & 255);
        return 4;
    }

    /* renamed from: a */
    public static final int m1389a(long j, byte[] bArr, int i) {
        bArr[i] = (byte) ((j >> 56) & 255);
        bArr[i + 1] = (byte) ((j >> 48) & 255);
        bArr[i + 2] = (byte) ((j >> 40) & 255);
        bArr[i + 3] = (byte) ((j >> 32) & 255);
        bArr[i + 4] = (byte) ((j >> 24) & 255);
        bArr[i + 5] = (byte) ((j >> 16) & 255);
        bArr[i + 6] = (byte) ((j >> 8) & 255);
        bArr[i + 7] = (byte) (255 & j);
        return 8;
    }

    /* renamed from: a */
    public static final int m1390a(byte[] bArr, int i) {
        return bArr[i] & 255;
    }

    /* renamed from: a */
    public static final int m1391a(byte[] bArr, int i, byte[] bArr2, int i2, int i3) {
        System.arraycopy(bArr, i, bArr2, i2, i3);
        return i3;
    }

    /* renamed from: a */
    public static final String m1392a(String[] strArr) {
        StringBuffer stringBuffer = new StringBuffer();
        if (!strArr[0].equals("")) {
            stringBuffer.append(strArr[0]).append("://");
        }
        if (!strArr[1].equals("")) {
            stringBuffer.append(strArr[1]);
        }
        if (!strArr[2].equals("")) {
            stringBuffer.append(':').append(strArr[2]);
        }
        if (!strArr[3].equals("")) {
            stringBuffer.append(strArr[3]);
            if (!strArr[3].equals("/")) {
                stringBuffer.append('/');
            }
        }
        if (!strArr[4].equals("")) {
            stringBuffer.append(strArr[4]);
        }
        if (!strArr[5].equals("")) {
            stringBuffer.append('?').append(strArr[5]);
        }
        return stringBuffer.toString();
    }

    /* renamed from: a */
    private static void m1393a(InputStream inputStream, OutputStream outputStream) {
        byte[] bArr = new byte[1024];
        while (true) {
            int read = inputStream.read(bArr);
            if (read == -1) {
                return;
            } else {
                outputStream.write(bArr, 0, read);
            }
        }
    }

    /* renamed from: a */
    public static void m1394a(InputStream inputStream, OutputStream outputStream, int i) {
        C0462a c0462a = new C0462a(outputStream, i);
        m1393a(inputStream, c0462a);
        c0462a.m1353a();
    }

    /* renamed from: a */
    public static final byte[] m1395a(int i) {
        int i2 = 0;
        int i3 = 0;
        int i4 = i;
        do {
            i2 |= (i4 & 127) << 24;
            i4 >>>= 7;
            i3++;
            if (i4 > 0) {
                i2 = (i2 >>> 8) | Integer.MIN_VALUE;
            }
        } while (i4 > 0);
        byte[] bArr = new byte[i3];
        int i5 = 24;
        for (int i6 = 0; i6 < i3; i6++) {
            bArr[i6] = (byte) (i2 >>> i5);
            i5 -= 8;
        }
        return bArr;
    }

    /* renamed from: a */
    public static byte[] m1396a(byte[] bArr) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try {
            GZIPOutputStream gZIPOutputStream = new GZIPOutputStream(byteArrayOutputStream);
            gZIPOutputStream.write(bArr);
            gZIPOutputStream.close();
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            try {
                byteArrayOutputStream.close();
                return byteArray;
            } catch (IOException e) {
                return byteArray;
            }
        } catch (IOException e2) {
            return null;
        }
    }

    /* renamed from: a */
    public static final String[] m1397a(String str) {
        StringBuffer stringBuffer = new StringBuffer(str.toLowerCase());
        String[] strArr = new String[6];
        for (int i = 0; i < 6; i++) {
            strArr[i] = "";
        }
        int indexOf = str.indexOf(":");
        if (indexOf > 0) {
            strArr[0] = str.substring(0, indexOf);
            stringBuffer.delete(0, indexOf + 1);
        } else if (indexOf == 0) {
            throw new IllegalArgumentException("url format error - protocol");
        }
        if (stringBuffer.length() >= 2 && stringBuffer.charAt(0) == '/' && stringBuffer.charAt(1) == '/') {
            stringBuffer.delete(0, 2);
            int indexOf2 = stringBuffer.toString().indexOf(47);
            if (indexOf2 < 0) {
                indexOf2 = stringBuffer.length();
            }
            if (indexOf2 != 0) {
                int indexOf3 = stringBuffer.toString().indexOf(58);
                if (indexOf3 < 0) {
                    indexOf3 = indexOf2;
                } else {
                    if (indexOf3 > indexOf2) {
                        throw new IllegalArgumentException("url format error - port");
                    }
                    strArr[2] = stringBuffer.toString().substring(indexOf3 + 1, indexOf2);
                }
                strArr[1] = stringBuffer.toString().substring(0, indexOf3);
                stringBuffer.delete(0, indexOf2);
            }
        }
        if (stringBuffer.length() > 0) {
            String stringBuffer2 = stringBuffer.toString();
            int lastIndexOf = stringBuffer2.lastIndexOf(47);
            if (lastIndexOf > 0) {
                strArr[3] = stringBuffer2.substring(0, lastIndexOf);
            } else if (lastIndexOf == 0) {
                if (stringBuffer2.indexOf(63) > 0) {
                    throw new IllegalArgumentException("url format error - path");
                }
                strArr[3] = stringBuffer2;
                return strArr;
            }
            if (lastIndexOf < stringBuffer2.length() - 1) {
                String substring = stringBuffer2.substring(lastIndexOf + 1, stringBuffer2.length());
                int indexOf4 = substring.indexOf(63);
                if (indexOf4 >= 0) {
                    strArr[4] = substring.substring(0, indexOf4);
                    strArr[5] = substring.substring(indexOf4 + 1);
                } else {
                    strArr[4] = substring;
                }
            }
        } else {
            strArr[3] = "/";
        }
        return strArr;
    }

    /* renamed from: b */
    public static final int m1398b(int i, byte[] bArr, int i2) {
        bArr[i2] = (byte) ((i >> 8) & 255);
        bArr[i2 + 1] = (byte) (i & 255);
        return 2;
    }

    /* renamed from: b */
    public static final int m1399b(byte[] bArr, int i) {
        return ((bArr[i] & 255) << 8) | (bArr[i + 1] & 255);
    }

    /* renamed from: b */
    public static byte[] m1400b(byte[] bArr) {
        try {
            GZIPInputStream gZIPInputStream = new GZIPInputStream(new ByteArrayInputStream(bArr));
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            while (true) {
                int read = gZIPInputStream.read();
                if (read == -1) {
                    byte[] byteArray = byteArrayOutputStream.toByteArray();
                    try {
                        byteArrayOutputStream.close();
                        gZIPInputStream.close();
                        return byteArray;
                    } catch (IOException e) {
                        return byteArray;
                    }
                }
                byteArrayOutputStream.write(read);
            }
        } catch (IOException e2) {
            return null;
        }
    }

    /* renamed from: c */
    public static final int m1401c(int i, byte[] bArr, int i2) {
        bArr[i2] = (byte) i;
        return 1;
    }

    /* renamed from: c */
    public static final int m1402c(byte[] bArr, int i) {
        return ((bArr[i] & 255) << 24) | ((bArr[i + 1] & 255) << 16) | ((bArr[i + 2] & 255) << 8) | (bArr[i + 3] & 255);
    }

    /* renamed from: d */
    public static final long m1403d(byte[] bArr, int i) {
        return ((bArr[i] & 255) << 56) | ((bArr[i + 1] & 255) << 48) | ((bArr[i + 2] & 255) << 40) | ((bArr[i + 3] & 255) << 32) | ((bArr[i + 4] & 255) << 24) | ((bArr[i + 5] & 255) << 16) | ((bArr[i + 6] & 255) << 8) | (bArr[i + 7] & 255);
    }

    /* renamed from: e */
    public static byte[] m1404e(byte[] bArr, int i) {
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bArr);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try {
            try {
                m1394a(byteArrayInputStream, byteArrayOutputStream, i);
                try {
                    byteArrayInputStream.close();
                } catch (Throwable th) {
                }
                try {
                    byteArrayOutputStream.close();
                } catch (Throwable th2) {
                }
                return byteArrayOutputStream.toByteArray();
            } catch (Throwable th3) {
                try {
                    byteArrayInputStream.close();
                } catch (Throwable th4) {
                }
                try {
                    byteArrayOutputStream.close();
                    throw th3;
                } catch (Throwable th5) {
                    throw th3;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Unexpected I/O error", e);
        }
    }
}
