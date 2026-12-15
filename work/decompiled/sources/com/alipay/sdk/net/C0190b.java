package com.alipay.sdk.net;

import android.os.Build;
import com.alipay.sdk.cons.C0179b;
import com.alipay.sdk.data.C0181a;
import com.t4game.ChiefBoardSnapshot;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.util.concurrent.TimeUnit;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.HttpResponse;
import org.apache.http.HttpVersion;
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
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.conn.tsccm.ThreadSafeClientConnManager;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;
import org.apache.http.params.HttpProtocolParams;
import org.apache.http.protocol.HttpContext;

/* renamed from: com.alipay.sdk.net.b */
/* loaded from: classes.dex */
public final class C0190b {

    /* renamed from: a */
    public static final String f394a = "msp";

    /* renamed from: b */
    static C0190b f395b;

    /* renamed from: c */
    final DefaultHttpClient f396c;

    /* renamed from: b */
    private static C0190b m364b() {
        return f395b;
    }

    /* renamed from: c */
    private static void m365c() {
        f395b = null;
    }

    private C0190b(HttpParams httpParams) {
        this.f396c = new DefaultHttpClient(httpParams);
    }

    private C0190b(ClientConnectionManager clientConnectionManager, HttpParams httpParams) {
        this.f396c = new DefaultHttpClient(clientConnectionManager, httpParams);
    }

    /* renamed from: a */
    public static C0190b m356a() {
        if (f395b == null) {
            BasicHttpParams basicHttpParams = new BasicHttpParams();
            HttpProtocolParams.setVersion(basicHttpParams, HttpVersion.HTTP_1_1);
            HttpConnectionParams.setStaleCheckingEnabled(basicHttpParams, true);
            basicHttpParams.setBooleanParameter("http.protocol.expect-continue", false);
            ConnManagerParams.setMaxTotalConnections(basicHttpParams, 50);
            ConnManagerParams.setMaxConnectionsPerRoute(basicHttpParams, new ConnPerRouteBean(30));
            ConnManagerParams.setTimeout(basicHttpParams, 1000L);
            HttpConnectionParams.setConnectionTimeout(basicHttpParams, C0181a.f362d);
            HttpConnectionParams.setSoTimeout(basicHttpParams, ChiefBoardSnapshot.MAX_FRAME);
            HttpConnectionParams.setSocketBufferSize(basicHttpParams, 16384);
            HttpProtocolParams.setUseExpectContinue(basicHttpParams, false);
            HttpClientParams.setRedirecting(basicHttpParams, true);
            HttpClientParams.setAuthenticating(basicHttpParams, false);
            HttpProtocolParams.setUserAgent(basicHttpParams, f394a);
            try {
                SSLSocketFactory socketFactory = SSLSocketFactory.getSocketFactory();
                socketFactory.setHostnameVerifier(SSLSocketFactory.STRICT_HOSTNAME_VERIFIER);
                Scheme scheme = new Scheme(C0179b.f335a, socketFactory, MessageCommands.HEFU_MODIFY_CLAN_NAME_MESSAGE);
                Scheme scheme2 = new Scheme("http", PlainSocketFactory.getSocketFactory(), 80);
                SchemeRegistry schemeRegistry = new SchemeRegistry();
                schemeRegistry.register(scheme);
                schemeRegistry.register(scheme2);
                f395b = new C0190b(new ThreadSafeClientConnManager(basicHttpParams, schemeRegistry), basicHttpParams);
            } catch (Exception e) {
                f395b = new C0190b(basicHttpParams);
            }
        }
        return f395b;
    }

    /* renamed from: d */
    private void m366d() {
        ClientConnectionManager connectionManager = this.f396c.getConnectionManager();
        if (connectionManager != null) {
            connectionManager.closeExpiredConnections();
            if (Build.VERSION.SDK_INT >= 9) {
                connectionManager.closeIdleConnections(30L, TimeUnit.MINUTES);
            }
        }
    }

    /* renamed from: e */
    private void m367e() {
        ClientConnectionManager connectionManager = this.f396c.getConnectionManager();
        if (connectionManager != null) {
            connectionManager.shutdown();
            f395b = null;
        }
    }

    /* renamed from: f */
    private HttpParams m368f() {
        return this.f396c.getParams();
    }

    /* renamed from: g */
    private ClientConnectionManager m369g() {
        return this.f396c.getConnectionManager();
    }

    /* renamed from: a */
    public final HttpResponse m370a(HttpUriRequest httpUriRequest) throws Exception {
        try {
            return this.f396c.execute(httpUriRequest);
        } catch (Exception e) {
            throw e;
        }
    }

    /* renamed from: a */
    private HttpResponse m363a(HttpUriRequest httpUriRequest, HttpContext httpContext) throws Exception {
        try {
            return this.f396c.execute(httpUriRequest, httpContext);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /* renamed from: a */
    private HttpResponse m361a(HttpHost httpHost, HttpRequest httpRequest) throws Exception {
        try {
            return this.f396c.execute(httpHost, httpRequest);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /* renamed from: a */
    private HttpResponse m362a(HttpHost httpHost, HttpRequest httpRequest, HttpContext httpContext) throws Exception {
        try {
            return this.f396c.execute(httpHost, httpRequest, httpContext);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /* renamed from: a */
    private <T> T m359a(HttpUriRequest httpUriRequest, ResponseHandler<? extends T> responseHandler) throws Exception {
        try {
            return (T) this.f396c.execute(httpUriRequest, responseHandler);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /* renamed from: a */
    private <T> T m360a(HttpUriRequest httpUriRequest, ResponseHandler<? extends T> responseHandler, HttpContext httpContext) throws Exception {
        try {
            return (T) this.f396c.execute(httpUriRequest, responseHandler, httpContext);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /* renamed from: a */
    private <T> T m357a(HttpHost httpHost, HttpRequest httpRequest, ResponseHandler<? extends T> responseHandler) throws Exception {
        try {
            return (T) this.f396c.execute(httpHost, httpRequest, responseHandler);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /* renamed from: a */
    private <T> T m358a(HttpHost httpHost, HttpRequest httpRequest, ResponseHandler<? extends T> responseHandler, HttpContext httpContext) throws Exception {
        try {
            return (T) this.f396c.execute(httpHost, httpRequest, responseHandler, httpContext);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }
}
