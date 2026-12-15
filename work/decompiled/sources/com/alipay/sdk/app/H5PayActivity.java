package com.alipay.sdk.app;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;
import android.webkit.SslErrorHandler;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import com.alipay.sdk.app.statistic.C0158a;
import com.alipay.sdk.app.statistic.C0160c;
import com.alipay.sdk.cons.C0178a;
import com.alipay.sdk.sys.C0203a;
import com.alipay.sdk.util.C0215i;
import com.alipay.sdk.widget.C0216a;
import java.lang.reflect.Method;
import java.net.URLDecoder;

/* loaded from: classes.dex */
public class H5PayActivity extends Activity {

    /* renamed from: a */
    private WebView f187a;

    /* renamed from: b */
    private C0216a f188b;

    /* renamed from: c */
    private Handler f189c;

    /* renamed from: d */
    private boolean f190d;

    /* renamed from: e */
    private boolean f191e;

    /* renamed from: f */
    private Runnable f192f = new RunnableC0150h(this);

    /* renamed from: a */
    static /* synthetic */ boolean m206a(H5PayActivity h5PayActivity) {
        h5PayActivity.f190d = true;
        return true;
    }

    /* renamed from: c */
    static /* synthetic */ void m211c(H5PayActivity h5PayActivity) {
        if (h5PayActivity.f188b == null) {
            h5PayActivity.f188b = new C0216a(h5PayActivity, C0216a.f494a);
        }
        h5PayActivity.f188b.m517a();
    }

    /* renamed from: f */
    static /* synthetic */ void m214f(H5PayActivity h5PayActivity) {
        if (h5PayActivity.f188b != null) {
            h5PayActivity.f188b.m518b();
        }
        h5PayActivity.f188b = null;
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
                this.f189c = new Handler(getMainLooper());
                String string2 = extras.getString("cookie");
                if (!TextUtils.isEmpty(string2)) {
                    CookieSyncManager.createInstance(getApplicationContext()).sync();
                    CookieManager.getInstance().setCookie(string, string2);
                    CookieSyncManager.getInstance().sync();
                }
                LinearLayout linearLayout = new LinearLayout(getApplicationContext());
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -1);
                linearLayout.setOrientation(1);
                setContentView(linearLayout, layoutParams);
                this.f187a = new WebView(getApplicationContext());
                layoutParams.weight = 1.0f;
                this.f187a.setVisibility(0);
                linearLayout.addView(this.f187a, layoutParams);
                WebSettings settings = this.f187a.getSettings();
                settings.setUserAgentString(settings.getUserAgentString() + C0215i.m501c(getApplicationContext()));
                settings.setRenderPriority(WebSettings.RenderPriority.HIGH);
                settings.setSupportMultipleWindows(true);
                settings.setJavaScriptEnabled(true);
                settings.setSavePassword(false);
                settings.setJavaScriptCanOpenWindowsAutomatically(true);
                settings.setMinimumFontSize(settings.getMinimumFontSize() + 8);
                settings.setAllowFileAccess(false);
                settings.setTextSize(WebSettings.TextSize.NORMAL);
                this.f187a.setVerticalScrollbarOverlay(true);
                this.f187a.setWebViewClient(new C0141a(this, b));
                this.f187a.loadUrl(string);
                if (Build.VERSION.SDK_INT >= 7) {
                    try {
                        Method method = this.f187a.getSettings().getClass().getMethod("setDomStorageEnabled", Boolean.TYPE);
                        if (method != null) {
                            method.invoke(this.f187a.getSettings(), true);
                        }
                    } catch (Exception e) {
                    }
                }
                try {
                    Method method2 = this.f187a.getClass().getMethod("removeJavascriptInterface", new Class[0]);
                    if (method2 != null) {
                        method2.invoke(this.f187a, "searchBoxJavaBridge_");
                        method2.invoke(this.f187a, "accessibility");
                        method2.invoke(this.f187a, "accessibilityTraversal");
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
        if (this.f187a.canGoBack()) {
            if (this.f190d) {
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
        Object obj = PayTask.f194a;
        synchronized (obj) {
            try {
                obj.notify();
            } catch (Exception e) {
            }
        }
        super.finish();
    }

    /* renamed from: a */
    private static void m205a() {
        Object obj = PayTask.f194a;
        synchronized (obj) {
            try {
                obj.notify();
            } catch (Exception e) {
            }
        }
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: com.alipay.sdk.app.H5PayActivity$a */
    class C0141a extends WebViewClient {
        private C0141a() {
        }

        /* synthetic */ C0141a(H5PayActivity h5PayActivity, byte b) {
            this();
        }

        @Override // android.webkit.WebViewClient
        public final void onReceivedError(WebView webView, int i, String str, String str2) {
            H5PayActivity.m206a(H5PayActivity.this);
            super.onReceivedError(webView, i, str, str2);
        }

        @Override // android.webkit.WebViewClient
        public final void onReceivedSslError(WebView webView, SslErrorHandler sslErrorHandler, SslError sslError) {
            C0158a.m242a(C0160c.f235a, C0160c.f240f, "证书错误");
            if (H5PayActivity.this.f191e) {
                sslErrorHandler.proceed();
                H5PayActivity.this.f191e = false;
            } else {
                H5PayActivity.this.runOnUiThread(new RunnableC0151i(this, sslErrorHandler));
            }
        }

        @Override // android.webkit.WebViewClient
        public final boolean shouldOverrideUrlLoading(WebView webView, String str) {
            String str2;
            if (str.startsWith(C0178a.f328i)) {
                return false;
            }
            if (TextUtils.equals(str, C0178a.f330k) || TextUtils.equals(str, C0178a.f331l)) {
                C0156n.f220a = C0156n.m229a();
                H5PayActivity.this.finish();
                return true;
            }
            if (str.startsWith(C0178a.f329j)) {
                try {
                    String substring = str.substring(str.indexOf(C0178a.f329j) + 24);
                    int parseInt = Integer.parseInt(substring.substring(substring.lastIndexOf(C0178a.f332m) + 10));
                    if (parseInt == EnumC0157o.SUCCEEDED.m238a() || parseInt == EnumC0157o.PAY_WAITTING.m238a()) {
                        StringBuilder sb = new StringBuilder();
                        String decode = URLDecoder.decode(str);
                        String substring2 = decode.substring(decode.indexOf(C0178a.f329j) + 24, decode.lastIndexOf(C0178a.f332m));
                        if (substring2.contains("&return_url=")) {
                            String str3 = substring2.split("&return_url=")[0];
                            int indexOf = substring2.indexOf("&return_url=") + 12;
                            sb.append(str3).append("&return_url=").append(substring2.substring(indexOf, substring2.indexOf(C0203a.f432a, indexOf))).append(substring2.substring(substring2.indexOf(C0203a.f432a, indexOf)));
                            str2 = sb.toString();
                        } else {
                            str2 = substring2;
                        }
                        EnumC0157o m235a = EnumC0157o.m235a(parseInt);
                        C0156n.f220a = C0156n.m230a(m235a.m238a(), m235a.m239b(), str2);
                    } else {
                        EnumC0157o m235a2 = EnumC0157o.m235a(EnumC0157o.FAILED.m238a());
                        C0156n.f220a = C0156n.m230a(m235a2.m238a(), m235a2.m239b(), "");
                    }
                } catch (Exception e) {
                    C0156n.f220a = C0156n.m232b();
                }
                H5PayActivity.this.runOnUiThread(new RunnableC0154l(this));
                return true;
            }
            webView.loadUrl(str);
            return true;
        }

        @Override // android.webkit.WebViewClient
        public final void onLoadResource(WebView webView, String str) {
        }

        @Override // android.webkit.WebViewClient
        public final void onPageStarted(WebView webView, String str, Bitmap bitmap) {
            H5PayActivity.m211c(H5PayActivity.this);
            H5PayActivity.this.f189c.postDelayed(H5PayActivity.this.f192f, 30000L);
            super.onPageStarted(webView, str, bitmap);
        }

        @Override // android.webkit.WebViewClient
        public final void onPageFinished(WebView webView, String str) {
            H5PayActivity.m214f(H5PayActivity.this);
            H5PayActivity.this.f189c.removeCallbacks(H5PayActivity.this.f192f);
        }
    }

    /* renamed from: b */
    private void m208b() {
        if (this.f188b == null) {
            this.f188b = new C0216a(this, C0216a.f494a);
        }
        this.f188b.m517a();
    }

    /* renamed from: c */
    private void m210c() {
        if (this.f188b != null) {
            this.f188b.m518b();
        }
        this.f188b = null;
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        if (this.f187a != null) {
            this.f187a.removeAllViews();
            try {
                this.f187a.destroy();
            } catch (Throwable th) {
            }
            this.f187a = null;
        }
    }
}
