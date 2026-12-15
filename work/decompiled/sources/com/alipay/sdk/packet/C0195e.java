package com.alipay.sdk.packet;

import com.alipay.sdk.cons.C0178a;
import com.alipay.sdk.encrypt.C0186c;
import com.alipay.sdk.encrypt.C0187d;
import com.alipay.sdk.encrypt.C0188e;
import com.alipay.sdk.util.C0215i;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.Locale;

/* renamed from: com.alipay.sdk.packet.e */
/* loaded from: classes.dex */
public final class C0195e {

    /* renamed from: a */
    private boolean f421a;

    /* renamed from: b */
    private String f422b = C0215i.m500c();

    public C0195e(boolean z) {
        this.f421a = z;
    }

    /* renamed from: a */
    public final C0193c m409a(C0192b c0192b, boolean z) {
        byte[] bArr;
        boolean z2;
        byte[] m406a;
        if (c0192b == null) {
            return null;
        }
        byte[] bytes = c0192b.f397a.getBytes();
        byte[] bytes2 = c0192b.f398b.getBytes();
        if (z) {
            try {
                bArr = C0186c.m339a(bytes2);
                z2 = z;
            } catch (Exception e) {
                bArr = bytes2;
                z2 = false;
            }
        } else {
            bArr = bytes2;
            z2 = z;
        }
        if (this.f421a) {
            m406a = m406a(bytes, C0187d.m341a(this.f422b, C0178a.f321b), C0188e.m344a(this.f422b, bArr));
        } else {
            m406a = m406a(bytes, bArr);
        }
        return new C0193c(z2, m406a);
    }

    /* renamed from: a */
    public final C0192b m408a(C0193c c0193c) {
        ByteArrayInputStream byteArrayInputStream;
        ByteArrayInputStream byteArrayInputStream2;
        String str;
        String str2;
        String str3;
        try {
            byteArrayInputStream2 = new ByteArrayInputStream(c0193c.f400b);
            try {
                try {
                    byte[] bArr = new byte[5];
                    byteArrayInputStream2.read(bArr);
                    byte[] bArr2 = new byte[Integer.parseInt(new String(bArr))];
                    byteArrayInputStream2.read(bArr2);
                    String str4 = new String(bArr2);
                    try {
                        byte[] bArr3 = new byte[5];
                        byteArrayInputStream2.read(bArr3);
                        int parseInt = Integer.parseInt(new String(bArr3));
                        if (parseInt > 0) {
                            byte[] bArr4 = new byte[parseInt];
                            byteArrayInputStream2.read(bArr4);
                            if (this.f421a) {
                                bArr4 = C0188e.m346b(this.f422b, bArr4);
                            }
                            if (c0193c.f399a) {
                                bArr4 = C0186c.m340b(bArr4);
                            }
                            str3 = new String(bArr4);
                        } else {
                            str3 = null;
                        }
                        try {
                            byteArrayInputStream2.close();
                            str2 = str3;
                            str = str4;
                        } catch (Exception e) {
                            str2 = str3;
                            str = str4;
                        }
                    } catch (Exception e2) {
                        str = str4;
                        if (byteArrayInputStream2 != null) {
                            try {
                                byteArrayInputStream2.close();
                                str2 = null;
                            } catch (Exception e3) {
                                str2 = null;
                            }
                        } else {
                            str2 = null;
                        }
                        if (str == null) {
                        }
                        return new C0192b(str, str2);
                    }
                } catch (Throwable th) {
                    byteArrayInputStream = byteArrayInputStream2;
                    th = th;
                    if (byteArrayInputStream != null) {
                        try {
                            byteArrayInputStream.close();
                        } catch (Exception e4) {
                        }
                    }
                    throw th;
                }
            } catch (Exception e5) {
                str = null;
            }
        } catch (Exception e6) {
            byteArrayInputStream2 = null;
            str = null;
        } catch (Throwable th2) {
            th = th2;
            byteArrayInputStream = null;
        }
        if (str == null || str2 != null) {
            return new C0192b(str, str2);
        }
        return null;
    }

    /* renamed from: a */
    private static byte[] m404a(String str, String str2) {
        return C0187d.m341a(str, str2);
    }

    /* renamed from: a */
    private static byte[] m405a(String str, byte[] bArr) {
        return C0188e.m344a(str, bArr);
    }

    /* renamed from: b */
    private static byte[] m407b(String str, byte[] bArr) {
        return C0188e.m346b(str, bArr);
    }

    /* renamed from: a */
    private static byte[] m406a(byte[]... bArr) {
        DataOutputStream dataOutputStream;
        ByteArrayOutputStream byteArrayOutputStream;
        DataOutputStream dataOutputStream2;
        ByteArrayOutputStream byteArrayOutputStream2;
        if (bArr == null || bArr.length == 0) {
            return null;
        }
        try {
            ByteArrayOutputStream byteArrayOutputStream3 = new ByteArrayOutputStream();
            try {
                dataOutputStream = new DataOutputStream(byteArrayOutputStream3);
                for (int i = 0; i < bArr.length; i++) {
                    try {
                        dataOutputStream.write(String.format(Locale.getDefault(), "%05d", Integer.valueOf(bArr[i].length)).getBytes());
                        dataOutputStream.write(bArr[i]);
                    } catch (Exception e) {
                        byteArrayOutputStream2 = byteArrayOutputStream3;
                        dataOutputStream2 = dataOutputStream;
                        if (byteArrayOutputStream2 != null) {
                            try {
                                byteArrayOutputStream2.close();
                            } catch (Exception e2) {
                            }
                        }
                        if (dataOutputStream2 == null) {
                            return null;
                        }
                        try {
                            dataOutputStream2.close();
                            return null;
                        } catch (Exception e3) {
                            return null;
                        }
                    } catch (Throwable th) {
                        byteArrayOutputStream = byteArrayOutputStream3;
                        th = th;
                        if (byteArrayOutputStream != null) {
                            try {
                                byteArrayOutputStream.close();
                            } catch (Exception e4) {
                            }
                        }
                        if (dataOutputStream != null) {
                            try {
                                dataOutputStream.close();
                                throw th;
                            } catch (Exception e5) {
                                throw th;
                            }
                        }
                        throw th;
                    }
                }
                dataOutputStream.flush();
                byte[] byteArray = byteArrayOutputStream3.toByteArray();
                try {
                    byteArrayOutputStream3.close();
                } catch (Exception e6) {
                }
                try {
                    dataOutputStream.close();
                    return byteArray;
                } catch (Exception e7) {
                    return byteArray;
                }
            } catch (Exception e8) {
                byteArrayOutputStream2 = byteArrayOutputStream3;
                dataOutputStream2 = null;
            } catch (Throwable th2) {
                byteArrayOutputStream = byteArrayOutputStream3;
                th = th2;
                dataOutputStream = null;
            }
        } catch (Exception e9) {
            dataOutputStream2 = null;
            byteArrayOutputStream2 = null;
        } catch (Throwable th3) {
            th = th3;
            dataOutputStream = null;
            byteArrayOutputStream = null;
        }
    }

    /* renamed from: a */
    private static String m403a(int i) {
        return String.format(Locale.getDefault(), "%05d", Integer.valueOf(i));
    }

    /* renamed from: a */
    private static int m402a(String str) {
        return Integer.parseInt(str);
    }
}
