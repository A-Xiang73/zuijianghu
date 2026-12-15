package com.alipay.sdk.app;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.webkit.SslErrorHandler;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import com.alipay.sdk.app.statistic.C0158a;
import com.alipay.sdk.app.statistic.C0160c;
import com.alipay.sdk.cons.C0178a;
import com.alipay.sdk.util.C0215i;
import com.alipay.sdk.widget.C0216a;
import java.lang.reflect.Method;
import java.net.URLDecoder;

/* loaded from: classes.dex */
public class H5AuthActivity extends Activity {

    /* renamed from: a */
    private WebView f180a;

    /* renamed from: b */
    private C0216a f181b;

    /* renamed from: c */
    private Handler f182c;

    /* renamed from: d */
    private boolean f183d;

    /* renamed from: e */
    private boolean f184e;

    /* renamed from: f */
    private Runnable f185f = new RunnableC0145c(this);

    /* renamed from: a */
    static /* synthetic */ boolean m196a(H5AuthActivity h5AuthActivity) {
        h5AuthActivity.f184e = true;
        return true;
    }

    /* renamed from: c */
    static /* synthetic */ void m201c(H5AuthActivity h5AuthActivity) {
        if (h5AuthActivity.f181b == null) {
            h5AuthActivity.f181b = new C0216a(h5AuthActivity, C0216a.f494a);
        }
        try {
            h5AuthActivity.f181b.m517a();
        } catch (Exception e) {
            h5AuthActivity.f181b = null;
        }
    }

    /* renamed from: f */
    static /* synthetic */ void m204f(H5AuthActivity h5AuthActivity) {
        if (h5AuthActivity.f181b != null) {
            h5AuthActivity.f181b.m518b();
        }
        h5AuthActivity.f181b = null;
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        byte b = 0;
        super.onCreate(bundle);
        try {
            Bundle extras = getIntent().getExtras();
            if (extras == null) {
                finish();
                return;
            }
            try {
                String string = extras.getString("url");
                if (!C0215i.m499b(string)) {
                    finish();
                    return;
                }
                super.requestWindowFeature(1);
                this.f182c = new Handler(getMainLooper());
                LinearLayout linearLayout = new LinearLayout(getApplicationContext());
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -1);
                linearLayout.setOrientation(1);
                setContentView(linearLayout, layoutParams);
                this.f180a = new WebView(getApplicationContext());
                layoutParams.weight = 1.0f;
                this.f180a.setVisibility(0);
                linearLayout.addView(this.f180a, layoutParams);
                WebSettings settings = this.f180a.getSettings();
                settings.setUserAgentString(settings.getUserAgentString() + C0215i.m501c(getApplicationContext()));
                settings.setRenderPriority(WebSettings.RenderPriority.HIGH);
                settings.setSupportMultipleWindows(true);
                settings.setJavaScriptEnabled(true);
                settings.setSavePassword(false);
                settings.setJavaScriptCanOpenWindowsAutomatically(true);
                settings.setMinimumFontSize(settings.getMinimumFontSize() + 8);
                settings.setAllowFileAccess(false);
                settings.setTextSize(WebSettings.TextSize.NORMAL);
                this.f180a.setVerticalScrollbarOverlay(true);
                this.f180a.setWebViewClient(new C0140a(this, b));
                this.f180a.setDownloadListener(new C0144b(this));
                this.f180a.loadUrl(string);
                if (Build.VERSION.SDK_INT >= 7) {
                    try {
                        Method method = this.f180a.getSettings().getClass().getMethod("setDomStorageEnabled", Boolean.TYPE);
                        if (method != null) {
                            method.invoke(this.f180a.getSettings(), true);
                        }
                    } catch (Exception e) {
                    }
                }
                try {
                    Method method2 = this.f180a.getClass().getMethod("removeJavascriptInterface", new Class[0]);
                    if (method2 != null) {
                        method2.invoke(this.f180a, "searchBoxJavaBridge_");
                        method2.invoke(this.f180a, "accessibility");
                        method2.invoke(this.f180a, "accessibilityTraversal");
                    }
                } catch (Exception e2) {
                }
            } catch (Exception e3) {
                finish();
            }
        } catch (Exception e4) {
            finish();
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (this.f180a.canGoBack()) {
            if (this.f184e) {
                EnumC0157o m235a = EnumC0157o.m235a(EnumC0157o.NETWORK_ERROR.m238a());
                C0156n.f220a = C0156n.m230a(m235a.m238a(), m235a.m239b(), "");
                finish();
                return;
            }
            return;
        }
        C0156n.f220a = C0156n.m229a();
        finish();
    }

    @Override // android.app.Activity
    public void finish() {
        Object obj = AuthTask.f176a;
        synchronized (obj) {
            try {
                obj.notify();
            } catch (Exception e) {
            }
        }
        super.finish();
    }

    /* renamed from: a */
    private static void m195a() {
        Object obj = AuthTask.f176a;
        synchronized (obj) {
            try {
                obj.notify();
            } catch (Exception e) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: com.alipay.sdk.app.H5AuthActivity$a */
    class C0140a extends WebViewClient {
        private C0140a() {
        }

        /* synthetic */ C0140a(H5AuthActivity h5AuthActivity, byte b) {
            this();
        }

        @Override // android.webkit.WebViewClient
        public final void onReceivedError(WebView webView, int i, String str, String str2) {
            H5AuthActivity.m196a(H5AuthActivity.this);
            super.onReceivedError(webView, i, str, str2);
        }

        @Override // android.webkit.WebViewClient
        public final void onReceivedSslError(WebView webView, SslErrorHandler sslErrorHandler, SslError sslError) {
            C0158a.m242a(C0160c.f235a, C0160c.f241g, "证书错误");
            if (H5AuthActivity.this.f183d) {
                sslErrorHandler.proceed();
                H5AuthActivity.this.f183d = false;
            } else {
                H5AuthActivity.this.runOnUiThread(new RunnableC0146d(this, sslErrorHandler));
            }
        }

        @Override // android.webkit.WebViewClient
        public final boolean shouldOverrideUrlLoading(WebView webView, String str) {
            if (TextUtils.equals(str, C0178a.f330k) || TextUtils.equals(str, C0178a.f331l)) {
                C0156n.f220a = C0156n.m229a();
                H5AuthActivity.this.finish();
                return true;
            }
            if (str.startsWith(C0178a.f329j)) {
                try {
                    String substring = str.substring(str.indexOf(C0178a.f329j) + 24);
                    int parseInt = Integer.parseInt(substring.substring(substring.lastIndexOf(C0178a.f332m) + 10));
                    if (parseInt == EnumC0157o.SUCCEEDED.m238a()) {
                        String decode = URLDecoder.decode(str);
                        String substring2 = decode.substring(decode.indexOf(C0178a.f329j) + 24, decode.lastIndexOf(C0178a.f332m));
                        EnumC0157o m235a = EnumC0157o.m235a(parseInt);
                        C0156n.f220a = C0156n.m230a(m235a.m238a(), m235a.m239b(), substring2);
                    } else {
                        EnumC0157o m235a2 = EnumC0157o.m235a(EnumC0157o.FAILED.m238a());
                        C0156n.f220a = C0156n.m230a(m235a2.m238a(), m235a2.m239b(), "");
                    }
                } catch (Exception e) {
                    C0156n.f220a = C0156n.m232b();
                }
                H5AuthActivity.this.runOnUiThread(new RunnableC0149g(this));
                return true;
            }
            webView.loadUrl(str);
            return true;
        }

        @Override // android.webkit.WebViewClient
        public final void onPageStarted(WebView webView, String str, Bitmap bitmap) {
            H5AuthActivity.m201c(H5AuthActivity.this);
            H5AuthActivity.this.f182c.postDelayed(H5AuthActivity.this.f185f, 30000L);
            super.onPageStarted(webView, str, bitmap);
        }

        @Override // android.webkit.WebViewClient
        public final void onPageFinished(WebView webView, String str) {
            H5AuthActivity.m204f(H5AuthActivity.this);
            H5AuthActivity.this.f182c.removeCallbacks(H5AuthActivity.this.f185f);
        }
    }

    /* renamed from: b */
    private void m198b() {
        if (this.f181b == null) {
            this.f181b = new C0216a(this, C0216a.f494a);
        }
        try {
            this.f181b.m517a();
        } catch (Exception e) {
            this.f181b = null;
        }
    }

    /* renamed from: c */
    private void m200c() {
        if (this.f181b != null) {
            this.f181b.m518b();
        }
        this.f181b = null;
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        if (this.f180a != null) {
            this.f180a.removeAllViews();
            try {
                this.f180a.destroy();
            } catch (Throwable th) {
            }
            this.f180a = null;
            this.f180a = null;
        }
    }
}
