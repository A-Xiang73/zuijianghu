package com.alipay.android.phone.mrpc.core;

import android.net.SSLCertificateSocketFactory;
import android.util.Log;
import com.alipay.sdk.cons.C0179b;
import com.alipay.sdk.data.C0181a;
import com.alipay.sdk.packet.AbstractC0194d;
import com.t4game.ChiefBoardSnapshot;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.security.Security;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import javax.net.ssl.HttpsURLConnection;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.HttpRequestInterceptor;
import org.apache.http.HttpResponse;
import org.apache.http.HttpVersion;
import org.apache.http.client.HttpClient;
import org.apache.http.client.HttpRequestRetryHandler;
import org.apache.http.client.ResponseHandler;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.client.params.HttpClientParams;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.params.ConnManagerParams;
import org.apache.http.conn.params.ConnPerRouteBean;
import org.apache.http.conn.scheme.PlainSocketFactory;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.scheme.SchemeRegistry;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.entity.AbstractHttpEntity;
import org.apache.http.entity.ByteArrayEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.conn.tsccm.ThreadSafeClientConnManager;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;
import org.apache.http.params.HttpProtocolParams;
import org.apache.http.protocol.HttpContext;

/* renamed from: com.alipay.android.phone.mrpc.core.i */
/* loaded from: classes.dex */
public final class C0089i implements HttpClient {

    /* renamed from: a */
    public static long f54a = 160;

    /* renamed from: b */
    private static String[] f55b = {"text/", "application/xml", "application/json"};

    /* renamed from: c */
    private static final HttpRequestInterceptor f56c = new C0090j();

    /* renamed from: d */
    private final HttpClient f57d;

    /* renamed from: e */
    private RuntimeException f58e = new IllegalStateException("AndroidHttpClient created and never closed");

    /* renamed from: f */
    private volatile b f59f;

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: com.alipay.android.phone.mrpc.core.i$a */
    class a implements HttpRequestInterceptor {
        private a() {
        }

        /* synthetic */ a(C0089i c0089i, byte b) {
            this();
        }

        @Override // org.apache.http.HttpRequestInterceptor
        public final void process(HttpRequest httpRequest, HttpContext httpContext) {
            b bVar = C0089i.this.f59f;
            if (bVar != null && Log.isLoggable(bVar.f61a, bVar.f62b) && (httpRequest instanceof HttpUriRequest)) {
                Log.println(bVar.f62b, bVar.f61a, C0089i.m47a((HttpUriRequest) httpRequest));
            }
        }
    }

    /* renamed from: com.alipay.android.phone.mrpc.core.i$b */
    private static class b {

        /* renamed from: a */
        final String f61a;

        /* renamed from: b */
        final int f62b;
    }

    private C0089i(ClientConnectionManager clientConnectionManager, HttpParams httpParams) {
        this.f57d = new C0091k(this, clientConnectionManager, httpParams);
    }

    /* renamed from: a */
    public static C0089i m45a(String str) {
        BasicHttpParams basicHttpParams = new BasicHttpParams();
        HttpProtocolParams.setVersion(basicHttpParams, HttpVersion.HTTP_1_1);
        HttpProtocolParams.setUseExpectContinue(basicHttpParams, false);
        HttpConnectionParams.setStaleCheckingEnabled(basicHttpParams, false);
        HttpConnectionParams.setConnectionTimeout(basicHttpParams, C0181a.f362d);
        HttpConnectionParams.setSoTimeout(basicHttpParams, ChiefBoardSnapshot.MAX_FRAME);
        HttpConnectionParams.setSocketBufferSize(basicHttpParams, 8192);
        HttpClientParams.setRedirecting(basicHttpParams, true);
        HttpClientParams.setAuthenticating(basicHttpParams, false);
        HttpProtocolParams.setUserAgent(basicHttpParams, str);
        SchemeRegistry schemeRegistry = new SchemeRegistry();
        schemeRegistry.register(new Scheme("http", PlainSocketFactory.getSocketFactory(), 80));
        schemeRegistry.register(new Scheme(C0179b.f335a, SSLCertificateSocketFactory.getHttpSocketFactory(ChiefBoardSnapshot.MAX_FRAME, null), MessageCommands.HEFU_MODIFY_CLAN_NAME_MESSAGE));
        ThreadSafeClientConnManager threadSafeClientConnManager = new ThreadSafeClientConnManager(basicHttpParams, schemeRegistry);
        ConnManagerParams.setTimeout(basicHttpParams, 60000L);
        ConnManagerParams.setMaxConnectionsPerRoute(basicHttpParams, new ConnPerRouteBean(10));
        ConnManagerParams.setMaxTotalConnections(basicHttpParams, 50);
        Security.setProperty("networkaddress.cache.ttl", "-1");
        HttpsURLConnection.setDefaultHostnameVerifier(SSLSocketFactory.STRICT_HOSTNAME_VERIFIER);
        return new C0089i(threadSafeClientConnManager, basicHttpParams);
    }

    /* renamed from: a */
    public static InputStream m46a(HttpEntity httpEntity) {
        Header contentEncoding;
        String value;
        InputStream content = httpEntity.getContent();
        return (content == null || (contentEncoding = httpEntity.getContentEncoding()) == null || (value = contentEncoding.getValue()) == null || !value.contains("gzip")) ? content : new GZIPInputStream(content);
    }

    /* JADX WARN: Removed duplicated region for block: B:26:0x008c  */
    /* JADX WARN: Removed duplicated region for block: B:30:0x00d9  */
    /* renamed from: a */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    static /* synthetic */ java.lang.String m47a(org.apache.http.client.methods.HttpUriRequest r10) {
        /*
            r9 = 0
            java.lang.String r8 = "\""
            java.lang.StringBuilder r2 = new java.lang.StringBuilder
            r2.<init>()
            java.lang.String r1 = "curl "
            r2.append(r1)
            org.apache.http.Header[] r1 = r10.getAllHeaders()
            int r3 = r1.length
            r4 = r9
        L13:
            if (r4 >= r3) goto L47
            r5 = r1[r4]
            java.lang.String r6 = r5.getName()
            java.lang.String r7 = "Authorization"
            boolean r6 = r6.equals(r7)
            if (r6 != 0) goto L44
            java.lang.String r6 = r5.getName()
            java.lang.String r7 = "Cookie"
            boolean r6 = r6.equals(r7)
            if (r6 != 0) goto L44
            java.lang.String r6 = "--header \""
            r2.append(r6)
            java.lang.String r5 = r5.toString()
            java.lang.String r5 = r5.trim()
            r2.append(r5)
            java.lang.String r5 = "\" "
            r2.append(r5)
        L44:
            int r4 = r4 + 1
            goto L13
        L47:
            java.net.URI r3 = r10.getURI()
            boolean r1 = r10 instanceof org.apache.http.impl.client.RequestWrapper
            if (r1 == 0) goto Ldf
            r0 = r10
            org.apache.http.impl.client.RequestWrapper r0 = (org.apache.http.impl.client.RequestWrapper) r0
            r1 = r0
            org.apache.http.HttpRequest r1 = r1.getOriginal()
            boolean r4 = r1 instanceof org.apache.http.client.methods.HttpUriRequest
            if (r4 == 0) goto Ldf
            org.apache.http.client.methods.HttpUriRequest r1 = (org.apache.http.client.methods.HttpUriRequest) r1
            java.net.URI r1 = r1.getURI()
        L61:
            java.lang.String r3 = "\""
            r2.append(r8)
            r2.append(r1)
            java.lang.String r1 = "\""
            r2.append(r8)
            boolean r1 = r10 instanceof org.apache.http.HttpEntityEnclosingRequest
            if (r1 == 0) goto Lc0
            r0 = r10
            org.apache.http.HttpEntityEnclosingRequest r0 = (org.apache.http.HttpEntityEnclosingRequest) r0
            r1 = r0
            org.apache.http.HttpEntity r1 = r1.getEntity()
            if (r1 == 0) goto Lc0
            boolean r3 = r1.isRepeatable()
            if (r3 == 0) goto Lc0
            long r3 = r1.getContentLength()
            r5 = 1024(0x400, double:5.06E-321)
            int r3 = (r3 > r5 ? 1 : (r3 == r5 ? 0 : -1))
            if (r3 >= 0) goto Ld9
            java.io.ByteArrayOutputStream r3 = new java.io.ByteArrayOutputStream
            r3.<init>()
            r1.writeTo(r3)
            boolean r1 = m53b(r10)
            if (r1 == 0) goto Lc5
            byte[] r1 = r3.toByteArray()
            r3 = 2
            java.lang.String r1 = android.util.Base64.encodeToString(r1, r3)
            java.lang.StringBuilder r3 = new java.lang.StringBuilder
            java.lang.String r4 = "echo '"
            r3.<init>(r4)
            java.lang.StringBuilder r1 = r3.append(r1)
            java.lang.String r3 = "' | base64 -d > /tmp/$$.bin; "
            java.lang.StringBuilder r1 = r1.append(r3)
            java.lang.String r1 = r1.toString()
            r2.insert(r9, r1)
            java.lang.String r1 = " --data-binary @/tmp/$$.bin"
            r2.append(r1)
        Lc0:
            java.lang.String r1 = r2.toString()
            return r1
        Lc5:
            java.lang.String r1 = r3.toString()
            java.lang.String r3 = " --data-ascii \""
            java.lang.StringBuilder r3 = r2.append(r3)
            java.lang.StringBuilder r1 = r3.append(r1)
            java.lang.String r3 = "\""
            r1.append(r8)
            goto Lc0
        Ld9:
            java.lang.String r1 = " [TOO MUCH DATA TO INCLUDE]"
            r2.append(r1)
            goto Lc0
        Ldf:
            r1 = r3
            goto L61
        */
        throw new UnsupportedOperationException("Method not decompiled: com.alipay.android.phone.mrpc.core.C0089i.m47a(org.apache.http.client.methods.HttpUriRequest):java.lang.String");
    }

    /* renamed from: a */
    public static AbstractHttpEntity m49a(byte[] bArr) {
        if (bArr.length < f54a) {
            return new ByteArrayEntity(bArr);
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        GZIPOutputStream gZIPOutputStream = new GZIPOutputStream(byteArrayOutputStream);
        gZIPOutputStream.write(bArr);
        gZIPOutputStream.close();
        ByteArrayEntity byteArrayEntity = new ByteArrayEntity(byteArrayOutputStream.toByteArray());
        byteArrayEntity.setContentEncoding("gzip");
        new StringBuilder("gzip size:").append(bArr.length).append("->").append(byteArrayEntity.getContentLength());
        return byteArrayEntity;
    }

    /* renamed from: a */
    public static void m50a(HttpRequest httpRequest) {
        httpRequest.addHeader("Accept-Encoding", "gzip");
    }

    /* renamed from: b */
    public static long m51b(String str) {
        return C0098r.m62a(str);
    }

    /* renamed from: b */
    public static void m52b(HttpRequest httpRequest) {
        httpRequest.addHeader("Connection", "Keep-Alive");
    }

    /* renamed from: b */
    private static boolean m53b(HttpUriRequest httpUriRequest) {
        Header[] headers = httpUriRequest.getHeaders("content-encoding");
        if (headers != null) {
            for (Header header : headers) {
                if ("gzip".equalsIgnoreCase(header.getValue())) {
                    return true;
                }
            }
        }
        Header[] headers2 = httpUriRequest.getHeaders(AbstractC0194d.f404d);
        if (headers2 != null) {
            for (Header header2 : headers2) {
                for (String str : f55b) {
                    if (header2.getValue().startsWith(str)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /* renamed from: a */
    public final void m54a(HttpRequestRetryHandler httpRequestRetryHandler) {
        ((DefaultHttpClient) this.f57d).setHttpRequestRetryHandler(httpRequestRetryHandler);
    }

    @Override // org.apache.http.client.HttpClient
    public final <T> T execute(HttpHost httpHost, HttpRequest httpRequest, ResponseHandler<? extends T> responseHandler) {
        return (T) this.f57d.execute(httpHost, httpRequest, responseHandler);
    }

    @Override // org.apache.http.client.HttpClient
    public final <T> T execute(HttpHost httpHost, HttpRequest httpRequest, ResponseHandler<? extends T> responseHandler, HttpContext httpContext) {
        return (T) this.f57d.execute(httpHost, httpRequest, responseHandler, httpContext);
    }

    @Override // org.apache.http.client.HttpClient
    public final <T> T execute(HttpUriRequest httpUriRequest, ResponseHandler<? extends T> responseHandler) {
        return (T) this.f57d.execute(httpUriRequest, responseHandler);
    }

    @Override // org.apache.http.client.HttpClient
    public final <T> T execute(HttpUriRequest httpUriRequest, ResponseHandler<? extends T> responseHandler, HttpContext httpContext) {
        return (T) this.f57d.execute(httpUriRequest, responseHandler, httpContext);
    }

    @Override // org.apache.http.client.HttpClient
    public final HttpResponse execute(HttpHost httpHost, HttpRequest httpRequest) {
        return this.f57d.execute(httpHost, httpRequest);
    }

    @Override // org.apache.http.client.HttpClient
    public final HttpResponse execute(HttpHost httpHost, HttpRequest httpRequest, HttpContext httpContext) {
        return this.f57d.execute(httpHost, httpRequest, httpContext);
    }

    @Override // org.apache.http.client.HttpClient
    public final HttpResponse execute(HttpUriRequest httpUriRequest) {
        return this.f57d.execute(httpUriRequest);
    }

    @Override // org.apache.http.client.HttpClient
    public final HttpResponse execute(HttpUriRequest httpUriRequest, HttpContext httpContext) {
        return this.f57d.execute(httpUriRequest, httpContext);
    }

    @Override // org.apache.http.client.HttpClient
    public final ClientConnectionManager getConnectionManager() {
        return this.f57d.getConnectionManager();
    }

    @Override // org.apache.http.client.HttpClient
    public final HttpParams getParams() {
        return this.f57d.getParams();
    }
}
