package com.alipay.android.phone.mrpc.core;

import android.content.Context;
import android.text.TextUtils;
import android.webkit.CookieManager;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URL;
import java.util.HashMap;
import java.util.concurrent.Callable;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.HttpResponse;
import org.apache.http.client.CookieStore;
import org.apache.http.client.HttpRequestRetryHandler;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.entity.AbstractHttpEntity;
import org.apache.http.entity.ByteArrayEntity;
import org.apache.http.impl.client.BasicCookieStore;
import org.apache.http.protocol.BasicHttpContext;
import org.apache.http.protocol.HttpContext;

/* renamed from: com.alipay.android.phone.mrpc.core.x */
/* loaded from: classes.dex */
public final class CallableC0104x implements Callable<C0076ab> {

    /* renamed from: e */
    private static final HttpRequestRetryHandler f100e = new C0088h();

    /* renamed from: a */
    protected C0099s f101a;

    /* renamed from: b */
    protected Context f102b;

    /* renamed from: c */
    protected C0102v f103c;

    /* renamed from: d */
    String f104d;

    /* renamed from: f */
    private HttpUriRequest f105f;

    /* renamed from: i */
    private CookieManager f108i;

    /* renamed from: j */
    private AbstractHttpEntity f109j;

    /* renamed from: k */
    private HttpHost f110k;

    /* renamed from: l */
    private URL f111l;

    /* renamed from: q */
    private String f116q;

    /* renamed from: g */
    private HttpContext f106g = new BasicHttpContext();

    /* renamed from: h */
    private CookieStore f107h = new BasicCookieStore();

    /* renamed from: m */
    private int f112m = 0;

    /* renamed from: n */
    private boolean f113n = false;

    /* renamed from: o */
    private boolean f114o = false;

    /* renamed from: p */
    private String f115p = null;

    public CallableC0104x(C0099s c0099s, C0102v c0102v) {
        this.f101a = c0099s;
        this.f102b = this.f101a.f78a;
        this.f103c = c0102v;
    }

    /* renamed from: a */
    private static long m88a(String[] strArr) {
        for (int i = 0; i < strArr.length; i++) {
            if ("max-age".equalsIgnoreCase(strArr[i]) && strArr[i + 1] != null) {
                try {
                    return Long.parseLong(strArr[i + 1]);
                } catch (Exception e) {
                }
            }
        }
        return 0L;
    }

    /* renamed from: a */
    private C0076ab m89a(HttpResponse httpResponse, int i, String str) {
        ByteArrayOutputStream byteArrayOutputStream;
        String str2;
        String str3;
        new StringBuilder("开始handle，handleResponse-1,").append(Thread.currentThread().getId());
        HttpEntity entity = httpResponse.getEntity();
        if (entity == null || httpResponse.getStatusLine().getStatusCode() != 200) {
            if (entity == null) {
                httpResponse.getStatusLine().getStatusCode();
            }
            return null;
        }
        new StringBuilder("200，开始处理，handleResponse-2,threadid = ").append(Thread.currentThread().getId());
        try {
            byteArrayOutputStream = new ByteArrayOutputStream();
            try {
                long currentTimeMillis = System.currentTimeMillis();
                m92a(entity, byteArrayOutputStream);
                byte[] byteArray = byteArrayOutputStream.toByteArray();
                this.f114o = false;
                this.f101a.m72c(System.currentTimeMillis() - currentTimeMillis);
                this.f101a.m70a(byteArray.length);
                new StringBuilder("res:").append(byteArray.length);
                C0103w c0103w = new C0103w(m90a(httpResponse), i, str, byteArray);
                long m93b = m93b(httpResponse);
                Header contentType = httpResponse.getEntity().getContentType();
                if (contentType != null) {
                    HashMap<String, String> m91a = m91a(contentType.getValue());
                    String str4 = m91a.get("charset");
                    str2 = m91a.get("Content-Type");
                    str3 = str4;
                } else {
                    str2 = null;
                    str3 = null;
                }
                c0103w.m23a(str2);
                c0103w.f96c = str3;
                c0103w.f94a = System.currentTimeMillis();
                c0103w.f95b = m93b;
                try {
                    byteArrayOutputStream.close();
                    return c0103w;
                } catch (IOException e) {
                    throw new RuntimeException("ArrayOutputStream close error!", e.getCause());
                }
            } catch (Throwable th) {
                th = th;
                if (byteArrayOutputStream != null) {
                    try {
                        byteArrayOutputStream.close();
                    } catch (IOException e2) {
                        throw new RuntimeException("ArrayOutputStream close error!", e2.getCause());
                    }
                }
                throw th;
            }
        } catch (Throwable th2) {
            th = th2;
            byteArrayOutputStream = null;
        }
    }

    /* renamed from: a */
    private static C0082b m90a(HttpResponse httpResponse) {
        C0082b c0082b = new C0082b();
        for (Header header : httpResponse.getAllHeaders()) {
            c0082b.m33a(header.getName(), header.getValue());
        }
        return c0082b;
    }

    /* renamed from: a */
    private static HashMap<String, String> m91a(String str) {
        HashMap<String, String> hashMap = new HashMap<>();
        for (String str2 : str.split(";")) {
            String[] split = str2.indexOf(61) == -1 ? new String[]{"Content-Type", str2} : str2.split("=");
            hashMap.put(split[0], split[1]);
        }
        return hashMap;
    }

    /* renamed from: a */
    private void m92a(HttpEntity httpEntity, OutputStream outputStream) {
        InputStream m46a = C0089i.m46a(httpEntity);
        long contentLength = httpEntity.getContentLength();
        try {
            try {
                byte[] bArr = new byte[2048];
                while (true) {
                    int read = m46a.read(bArr);
                    if (read == -1 || this.f103c.f24f) {
                        break;
                    }
                    outputStream.write(bArr, 0, read);
                    if (this.f103c.m22a() != null && contentLength > 0) {
                        this.f103c.m22a();
                        C0102v c0102v = this.f103c;
                    }
                }
                outputStream.flush();
            } catch (Exception e) {
                e.getCause();
                throw new IOException("HttpWorker Request Error!" + e.getLocalizedMessage());
            }
        } finally {
            C0105y.m103a(m46a);
        }
    }

    /* renamed from: b */
    private static long m93b(HttpResponse httpResponse) {
        Header firstHeader = httpResponse.getFirstHeader("Cache-Control");
        if (firstHeader != null) {
            String[] split = firstHeader.getValue().split("=");
            if (split.length >= 2) {
                try {
                    return m88a(split);
                } catch (NumberFormatException e) {
                }
            }
        }
        Header firstHeader2 = httpResponse.getFirstHeader("Expires");
        if (firstHeader2 != null) {
            return C0089i.m51b(firstHeader2.getValue()) - System.currentTimeMillis();
        }
        return 0L;
    }

    /* renamed from: b */
    private URI m94b() {
        String str = this.f103c.f88a;
        if (this.f104d != null) {
            str = this.f104d;
        }
        if (str == null) {
            throw new RuntimeException("url should not be null");
        }
        return new URI(str);
    }

    /* renamed from: c */
    private HttpUriRequest m95c() {
        if (this.f105f != null) {
            return this.f105f;
        }
        if (this.f109j == null) {
            byte[] bArr = this.f103c.f89b;
            String m81a = this.f103c.m81a("gzip");
            if (bArr != null) {
                if (TextUtils.equals(m81a, "true")) {
                    this.f109j = C0089i.m49a(bArr);
                } else {
                    this.f109j = new ByteArrayEntity(bArr);
                }
                this.f109j.setContentType(this.f103c.f90c);
            }
        }
        AbstractHttpEntity abstractHttpEntity = this.f109j;
        if (abstractHttpEntity != null) {
            HttpPost httpPost = new HttpPost(m94b());
            httpPost.setEntity(abstractHttpEntity);
            this.f105f = httpPost;
        } else {
            this.f105f = new HttpGet(m94b());
        }
        return this.f105f;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:37:0x014e A[Catch: a -> 0x0025, URISyntaxException -> 0x0093, SSLHandshakeException -> 0x01f9, SSLPeerUnverifiedException -> 0x027f, SSLException -> 0x0306, ConnectionPoolTimeoutException -> 0x0337, ConnectTimeoutException -> 0x0368, SocketTimeoutException -> 0x0399, NoHttpResponseException -> 0x03cb, HttpHostConnectException -> 0x03fd, UnknownHostException -> 0x0428, IOException -> 0x045b, NullPointerException -> 0x048c, Exception -> 0x04b2, TryCatch #7 {Exception -> 0x04b2, blocks: (B:3:0x0005, B:7:0x0018, B:8:0x0024, B:10:0x0060, B:12:0x0068, B:13:0x006f, B:15:0x0075, B:17:0x007b, B:18:0x007f, B:20:0x0085, B:22:0x00a0, B:24:0x011a, B:26:0x0120, B:28:0x012a, B:30:0x0132, B:32:0x013e, B:35:0x0147, B:37:0x014e, B:38:0x0150, B:40:0x0158, B:41:0x0165, B:43:0x018a, B:44:0x0191, B:46:0x0197, B:47:0x019b, B:49:0x01a1, B:52:0x01ad, B:55:0x01de, B:61:0x0248, B:67:0x0265, B:68:0x027e, B:70:0x02b2, B:72:0x02ba, B:74:0x02c0, B:77:0x02cc, B:79:0x02d0, B:84:0x02df, B:86:0x02e5, B:88:0x02ef, B:90:0x022a, B:92:0x0047, B:94:0x004b, B:96:0x004f, B:98:0x0055, B:103:0x005d), top: B:2:0x0005 }] */
    /* JADX WARN: Removed duplicated region for block: B:40:0x0158 A[Catch: a -> 0x0025, URISyntaxException -> 0x0093, SSLHandshakeException -> 0x01f9, SSLPeerUnverifiedException -> 0x027f, SSLException -> 0x0306, ConnectionPoolTimeoutException -> 0x0337, ConnectTimeoutException -> 0x0368, SocketTimeoutException -> 0x0399, NoHttpResponseException -> 0x03cb, HttpHostConnectException -> 0x03fd, UnknownHostException -> 0x0428, IOException -> 0x045b, NullPointerException -> 0x048c, Exception -> 0x04b2, TryCatch #7 {Exception -> 0x04b2, blocks: (B:3:0x0005, B:7:0x0018, B:8:0x0024, B:10:0x0060, B:12:0x0068, B:13:0x006f, B:15:0x0075, B:17:0x007b, B:18:0x007f, B:20:0x0085, B:22:0x00a0, B:24:0x011a, B:26:0x0120, B:28:0x012a, B:30:0x0132, B:32:0x013e, B:35:0x0147, B:37:0x014e, B:38:0x0150, B:40:0x0158, B:41:0x0165, B:43:0x018a, B:44:0x0191, B:46:0x0197, B:47:0x019b, B:49:0x01a1, B:52:0x01ad, B:55:0x01de, B:61:0x0248, B:67:0x0265, B:68:0x027e, B:70:0x02b2, B:72:0x02ba, B:74:0x02c0, B:77:0x02cc, B:79:0x02d0, B:84:0x02df, B:86:0x02e5, B:88:0x02ef, B:90:0x022a, B:92:0x0047, B:94:0x004b, B:96:0x004f, B:98:0x0055, B:103:0x005d), top: B:2:0x0005 }] */
    /* JADX WARN: Removed duplicated region for block: B:43:0x018a A[Catch: a -> 0x0025, URISyntaxException -> 0x0093, SSLHandshakeException -> 0x01f9, SSLPeerUnverifiedException -> 0x027f, SSLException -> 0x0306, ConnectionPoolTimeoutException -> 0x0337, ConnectTimeoutException -> 0x0368, SocketTimeoutException -> 0x0399, NoHttpResponseException -> 0x03cb, HttpHostConnectException -> 0x03fd, UnknownHostException -> 0x0428, IOException -> 0x045b, NullPointerException -> 0x048c, Exception -> 0x04b2, TryCatch #7 {Exception -> 0x04b2, blocks: (B:3:0x0005, B:7:0x0018, B:8:0x0024, B:10:0x0060, B:12:0x0068, B:13:0x006f, B:15:0x0075, B:17:0x007b, B:18:0x007f, B:20:0x0085, B:22:0x00a0, B:24:0x011a, B:26:0x0120, B:28:0x012a, B:30:0x0132, B:32:0x013e, B:35:0x0147, B:37:0x014e, B:38:0x0150, B:40:0x0158, B:41:0x0165, B:43:0x018a, B:44:0x0191, B:46:0x0197, B:47:0x019b, B:49:0x01a1, B:52:0x01ad, B:55:0x01de, B:61:0x0248, B:67:0x0265, B:68:0x027e, B:70:0x02b2, B:72:0x02ba, B:74:0x02c0, B:77:0x02cc, B:79:0x02d0, B:84:0x02df, B:86:0x02e5, B:88:0x02ef, B:90:0x022a, B:92:0x0047, B:94:0x004b, B:96:0x004f, B:98:0x0055, B:103:0x005d), top: B:2:0x0005 }] */
    /* JADX WARN: Removed duplicated region for block: B:46:0x0197 A[Catch: a -> 0x0025, URISyntaxException -> 0x0093, SSLHandshakeException -> 0x01f9, SSLPeerUnverifiedException -> 0x027f, SSLException -> 0x0306, ConnectionPoolTimeoutException -> 0x0337, ConnectTimeoutException -> 0x0368, SocketTimeoutException -> 0x0399, NoHttpResponseException -> 0x03cb, HttpHostConnectException -> 0x03fd, UnknownHostException -> 0x0428, IOException -> 0x045b, NullPointerException -> 0x048c, Exception -> 0x04b2, TryCatch #7 {Exception -> 0x04b2, blocks: (B:3:0x0005, B:7:0x0018, B:8:0x0024, B:10:0x0060, B:12:0x0068, B:13:0x006f, B:15:0x0075, B:17:0x007b, B:18:0x007f, B:20:0x0085, B:22:0x00a0, B:24:0x011a, B:26:0x0120, B:28:0x012a, B:30:0x0132, B:32:0x013e, B:35:0x0147, B:37:0x014e, B:38:0x0150, B:40:0x0158, B:41:0x0165, B:43:0x018a, B:44:0x0191, B:46:0x0197, B:47:0x019b, B:49:0x01a1, B:52:0x01ad, B:55:0x01de, B:61:0x0248, B:67:0x0265, B:68:0x027e, B:70:0x02b2, B:72:0x02ba, B:74:0x02c0, B:77:0x02cc, B:79:0x02d0, B:84:0x02df, B:86:0x02e5, B:88:0x02ef, B:90:0x022a, B:92:0x0047, B:94:0x004b, B:96:0x004f, B:98:0x0055, B:103:0x005d), top: B:2:0x0005 }] */
    /* JADX WARN: Removed duplicated region for block: B:63:0x025e  */
    /* JADX WARN: Removed duplicated region for block: B:90:0x022a A[Catch: a -> 0x0025, URISyntaxException -> 0x0093, SSLHandshakeException -> 0x01f9, SSLPeerUnverifiedException -> 0x027f, SSLException -> 0x0306, ConnectionPoolTimeoutException -> 0x0337, ConnectTimeoutException -> 0x0368, SocketTimeoutException -> 0x0399, NoHttpResponseException -> 0x03cb, HttpHostConnectException -> 0x03fd, UnknownHostException -> 0x0428, IOException -> 0x045b, NullPointerException -> 0x048c, Exception -> 0x04b2, TRY_ENTER, TryCatch #7 {Exception -> 0x04b2, blocks: (B:3:0x0005, B:7:0x0018, B:8:0x0024, B:10:0x0060, B:12:0x0068, B:13:0x006f, B:15:0x0075, B:17:0x007b, B:18:0x007f, B:20:0x0085, B:22:0x00a0, B:24:0x011a, B:26:0x0120, B:28:0x012a, B:30:0x0132, B:32:0x013e, B:35:0x0147, B:37:0x014e, B:38:0x0150, B:40:0x0158, B:41:0x0165, B:43:0x018a, B:44:0x0191, B:46:0x0197, B:47:0x019b, B:49:0x01a1, B:52:0x01ad, B:55:0x01de, B:61:0x0248, B:67:0x0265, B:68:0x027e, B:70:0x02b2, B:72:0x02ba, B:74:0x02c0, B:77:0x02cc, B:79:0x02d0, B:84:0x02df, B:86:0x02e5, B:88:0x02ef, B:90:0x022a, B:92:0x0047, B:94:0x004b, B:96:0x004f, B:98:0x0055, B:103:0x005d), top: B:2:0x0005 }] */
    @Override // java.util.concurrent.Callable
    /* renamed from: d, reason: merged with bridge method [inline-methods] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public com.alipay.android.phone.mrpc.core.C0076ab call() {
        /*
            Method dump skipped, instructions count: 1252
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.alipay.android.phone.mrpc.core.CallableC0104x.call():com.alipay.android.phone.mrpc.core.ab");
    }

    /* renamed from: e */
    private void m97e() {
        if (this.f105f != null) {
            this.f105f.abort();
        }
    }

    /* renamed from: f */
    private String m98f() {
        if (!TextUtils.isEmpty(this.f116q)) {
            return this.f116q;
        }
        this.f116q = this.f103c.m81a("operationType");
        return this.f116q;
    }

    /* renamed from: g */
    private int m99g() {
        URL m100h = m100h();
        return m100h.getPort() == -1 ? m100h.getDefaultPort() : m100h.getPort();
    }

    /* renamed from: h */
    private URL m100h() {
        if (this.f111l != null) {
            return this.f111l;
        }
        this.f111l = new URL(this.f103c.f88a);
        return this.f111l;
    }

    /* renamed from: i */
    private CookieManager m101i() {
        if (this.f108i != null) {
            return this.f108i;
        }
        this.f108i = CookieManager.getInstance();
        return this.f108i;
    }

    /* renamed from: a */
    public final C0102v m102a() {
        return this.f103c;
    }
}
