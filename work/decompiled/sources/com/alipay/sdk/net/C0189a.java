package com.alipay.sdk.net;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Proxy;
import android.os.Build;
import android.text.TextUtils;
import com.alipay.sdk.cons.C0179b;
import com.alipay.sdk.sys.C0203a;
import com.igexin.sdk.PushConfig;
import java.net.URL;
import java.util.Iterator;
import java.util.List;
import org.apache.http.Header;
import org.apache.http.HttpHost;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.entity.ByteArrayEntity;
import org.apache.http.params.HttpParams;

/* renamed from: com.alipay.sdk.net.a */
/* loaded from: classes.dex */
public final class C0189a {

    /* renamed from: a */
    public static final String f391a = "application/octet-stream;binary/octet-stream";

    /* renamed from: b */
    public String f392b;

    /* renamed from: c */
    private Context f393c;

    private C0189a(Context context) {
        this(context, null);
    }

    public C0189a(Context context, String str) {
        this.f393c = context;
        this.f392b = str;
    }

    /* renamed from: a */
    private void m348a(String str) {
        this.f392b = str;
    }

    /* renamed from: a */
    private String m347a() {
        return this.f392b;
    }

    /* renamed from: b */
    private URL m349b() {
        try {
            return new URL(this.f392b);
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: a */
    public final HttpResponse m355a(byte[] bArr, List<Header> list) throws Throwable {
        HttpHost httpHost;
        HttpUriRequest httpGet;
        String str = "requestUrl : " + this.f392b;
        C0190b m356a = C0190b.m356a();
        if (m356a == null) {
            return null;
        }
        try {
            HttpParams params = m356a.f396c.getParams();
            if (Build.VERSION.SDK_INT >= 11) {
                String m354g = m354g();
                if (m354g == null || m354g.contains("wap")) {
                    URL m349b = m349b();
                    if (m349b != null) {
                        C0179b.f335a.equalsIgnoreCase(m349b.getProtocol());
                        String property = System.getProperty("https.proxyHost");
                        String property2 = System.getProperty("https.proxyPort");
                        if (!TextUtils.isEmpty(property)) {
                            httpHost = new HttpHost(property, Integer.parseInt(property2));
                        }
                    }
                    httpHost = null;
                } else {
                    httpHost = null;
                }
            } else {
                NetworkInfo m353f = m353f();
                if (m353f != null && m353f.isAvailable() && m353f.getType() == 0) {
                    String defaultHost = Proxy.getDefaultHost();
                    int defaultPort = Proxy.getDefaultPort();
                    if (defaultHost != null) {
                        httpHost = new HttpHost(defaultHost, defaultPort);
                    }
                }
                httpHost = null;
            }
            if (httpHost != null) {
                params.setParameter("http.route.default-proxy", httpHost);
            }
            if (bArr == null || bArr.length == 0) {
                httpGet = new HttpGet(this.f392b);
            } else {
                httpGet = new HttpPost(this.f392b);
                ByteArrayEntity byteArrayEntity = new ByteArrayEntity(bArr);
                byteArrayEntity.setContentType(f391a);
                ((HttpPost) httpGet).setEntity(byteArrayEntity);
                httpGet.addHeader("Accept-Charset", C0203a.f443l);
                httpGet.addHeader("Connection", "Keep-Alive");
                httpGet.addHeader("Keep-Alive", "timeout=180, max=100");
            }
            if (list != null) {
                Iterator<Header> it = list.iterator();
                while (it.hasNext()) {
                    httpGet.addHeader(it.next());
                }
            }
            HttpResponse m370a = m356a.m370a(httpGet);
            Header[] headers = m370a.getHeaders("X-Hostname");
            if (headers != null && headers.length > 0 && headers[0] != null) {
                m370a.getHeaders("X-Hostname")[0].toString();
            }
            Header[] headers2 = m370a.getHeaders("X-ExecuteTime");
            if (headers2 != null && headers2.length > 0 && headers2[0] != null) {
                m370a.getHeaders("X-ExecuteTime")[0].toString();
                return m370a;
            }
            return m370a;
        } catch (Throwable th) {
            if (m356a != null) {
                try {
                    ClientConnectionManager connectionManager = m356a.f396c.getConnectionManager();
                    if (connectionManager != null) {
                        connectionManager.shutdown();
                        C0190b.f395b = null;
                    }
                } catch (Throwable th2) {
                }
            }
            throw th;
        }
    }

    /* renamed from: c */
    private HttpHost m350c() {
        if (Build.VERSION.SDK_INT >= 11) {
            String m354g = m354g();
            if (m354g != null && !m354g.contains("wap")) {
                return null;
            }
            URL m349b = m349b();
            if (m349b != null) {
                C0179b.f335a.equalsIgnoreCase(m349b.getProtocol());
                String property = System.getProperty("https.proxyHost");
                String property2 = System.getProperty("https.proxyPort");
                if (!TextUtils.isEmpty(property)) {
                    return new HttpHost(property, Integer.parseInt(property2));
                }
            }
            return null;
        }
        NetworkInfo m353f = m353f();
        if (m353f != null && m353f.isAvailable() && m353f.getType() == 0) {
            String defaultHost = Proxy.getDefaultHost();
            int defaultPort = Proxy.getDefaultPort();
            if (defaultHost != null) {
                return new HttpHost(defaultHost, defaultPort);
            }
        }
        return null;
    }

    /* renamed from: d */
    private HttpHost m351d() {
        NetworkInfo m353f = m353f();
        if (m353f == null || !m353f.isAvailable() || m353f.getType() != 0) {
            return null;
        }
        String defaultHost = Proxy.getDefaultHost();
        int defaultPort = Proxy.getDefaultPort();
        if (defaultHost == null) {
            return null;
        }
        return new HttpHost(defaultHost, defaultPort);
    }

    /* renamed from: e */
    private HttpHost m352e() {
        String m354g = m354g();
        if (m354g != null && !m354g.contains("wap")) {
            return null;
        }
        URL m349b = m349b();
        if (m349b != null) {
            C0179b.f335a.equalsIgnoreCase(m349b.getProtocol());
            String property = System.getProperty("https.proxyHost");
            String property2 = System.getProperty("https.proxyPort");
            if (!TextUtils.isEmpty(property)) {
                return new HttpHost(property, Integer.parseInt(property2));
            }
        }
        return null;
    }

    /* renamed from: f */
    private NetworkInfo m353f() {
        try {
            return ((ConnectivityManager) this.f393c.getSystemService("connectivity")).getActiveNetworkInfo();
        } catch (Exception e) {
            return null;
        }
    }

    /* renamed from: g */
    private String m354g() {
        try {
            NetworkInfo m353f = m353f();
            if (m353f == null || !m353f.isAvailable()) {
                return PushConfig.sdk_conf_debug_level;
            }
            if (m353f.getType() == 1) {
                return "wifi";
            }
            return m353f.getExtraInfo().toLowerCase();
        } catch (Exception e) {
            return PushConfig.sdk_conf_debug_level;
        }
    }
}
