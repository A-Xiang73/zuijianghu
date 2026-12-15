package com.alipay.sdk.auth;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.webkit.ConsoleMessage;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import com.alipay.sdk.authjs.C0172a;
import com.alipay.sdk.authjs.C0175d;
import com.alipay.sdk.util.C0215i;
import com.alipay.sdk.widget.C0216a;
import java.lang.reflect.Method;
import javax.microedition.midlet.MIDlet;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class AuthActivity extends Activity {

    /* renamed from: a */
    static final String f266a = "params";

    /* renamed from: b */
    static final String f267b = "redirectUri";

    /* renamed from: c */
    private WebView f268c;

    /* renamed from: d */
    private String f269d;

    /* renamed from: e */
    private C0216a f270e;

    /* renamed from: f */
    private Handler f271f;

    /* renamed from: g */
    private boolean f272g;

    /* renamed from: h */
    private boolean f273h;

    /* renamed from: i */
    private Runnable f274i = new RunnableC0166d(this);

    /* renamed from: a */
    static /* synthetic */ void m259a(AuthActivity authActivity, C0172a c0172a) {
        if (authActivity.f268c == null || c0172a == null) {
            return;
        }
        try {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put(C0172a.f297e, c0172a.f301i);
            jSONObject.put(C0172a.f299g, c0172a.f303k);
            jSONObject.put(C0172a.f298f, c0172a.f305m);
            jSONObject.put(C0172a.f300h, c0172a.f304l);
            authActivity.runOnUiThread(new RunnableC0165c(authActivity, String.format("AlipayJSBridge._invokeJS(%s)", jSONObject.toString())));
        } catch (JSONException e) {
        }
    }

    /* renamed from: a */
    static /* synthetic */ boolean m261a(AuthActivity authActivity) {
        authActivity.f273h = true;
        return true;
    }

    /* renamed from: a */
    static /* synthetic */ boolean m262a(AuthActivity authActivity, String str) {
        if (TextUtils.isEmpty(str)) {
            return false;
        }
        if (str.startsWith(MIDlet.PROTOCOL_HTTP) || str.startsWith(MIDlet.PROTOCOL_HTTPS)) {
            return false;
        }
        if (!"SDKLite://h5quit".equalsIgnoreCase(str)) {
            C0170h.m279a(authActivity, TextUtils.equals(str, authActivity.f269d) ? str + "?resultCode=150" : str);
        }
        authActivity.finish();
        return true;
    }

    /* renamed from: b */
    static /* synthetic */ void m266b(AuthActivity authActivity, String str) {
        String str2;
        C0175d c0175d = new C0175d(authActivity.getApplicationContext(), new C0164b(authActivity));
        try {
            JSONObject jSONObject = new JSONObject(str);
            String string = jSONObject.getString(C0172a.f297e);
            try {
                if (TextUtils.isEmpty(string)) {
                    return;
                }
                JSONObject jSONObject2 = jSONObject.getJSONObject(C0172a.f298f);
                JSONObject jSONObject3 = jSONObject2 instanceof JSONObject ? jSONObject2 : null;
                String string2 = jSONObject.getString(C0172a.f299g);
                String string3 = jSONObject.getString(C0172a.f296d);
                C0172a c0172a = new C0172a(C0172a.f294b);
                c0172a.f302j = string3;
                c0172a.f303k = string2;
                c0172a.f305m = jSONObject3;
                c0172a.f301i = string;
                c0175d.m306a(c0172a);
            } catch (Exception e) {
                str2 = string;
                if (TextUtils.isEmpty(str2)) {
                    return;
                }
                try {
                    c0175d.m307a(str2, C0172a.a.RUNTIME_ERROR);
                } catch (JSONException e2) {
                }
            }
        } catch (Exception e3) {
            str2 = null;
        }
    }

    /* renamed from: d */
    static /* synthetic */ void m270d(AuthActivity authActivity) {
        try {
            if (authActivity.f270e == null) {
                authActivity.f270e = new C0216a(authActivity, C0216a.f494a);
            }
            authActivity.f270e.m517a();
        } catch (Exception e) {
            authActivity.f270e = null;
        }
    }

    /* renamed from: g */
    static /* synthetic */ void m273g(AuthActivity authActivity) {
        if (authActivity.f270e != null) {
            authActivity.f270e.m518b();
        }
        authActivity.f270e = null;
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
                this.f269d = extras.getString(f267b);
                String string = extras.getString("params");
                if (!C0215i.m499b(string)) {
                    finish();
                    return;
                }
                super.requestWindowFeature(1);
                this.f271f = new Handler(getMainLooper());
                LinearLayout linearLayout = new LinearLayout(getApplicationContext());
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -1);
                linearLayout.setOrientation(1);
                setContentView(linearLayout, layoutParams);
                this.f268c = new WebView(getApplicationContext());
                layoutParams.weight = 1.0f;
                this.f268c.setVisibility(0);
                linearLayout.addView(this.f268c, layoutParams);
                WebSettings settings = this.f268c.getSettings();
                settings.setUserAgentString(settings.getUserAgentString() + C0215i.m501c(getApplicationContext()));
                settings.setRenderPriority(WebSettings.RenderPriority.HIGH);
                settings.setSupportMultipleWindows(true);
                settings.setJavaScriptEnabled(true);
                settings.setSavePassword(false);
                settings.setJavaScriptCanOpenWindowsAutomatically(true);
                settings.setMinimumFontSize(settings.getMinimumFontSize() + 8);
                settings.setAllowFileAccess(false);
                settings.setTextSize(WebSettings.TextSize.NORMAL);
                this.f268c.setVerticalScrollbarOverlay(true);
                this.f268c.setWebViewClient(new C0162b(this, b));
                this.f268c.setWebChromeClient(new C0161a(this, b));
                this.f268c.setDownloadListener(new C0163a(this));
                this.f268c.loadUrl(string);
                if (Build.VERSION.SDK_INT >= 7) {
                    try {
                        Method method = this.f268c.getSettings().getClass().getMethod("setDomStorageEnabled", Boolean.TYPE);
                        if (method != null) {
                            method.invoke(this.f268c.getSettings(), true);
                        }
                    } catch (Exception e) {
                    }
                }
                try {
                    Method method2 = this.f268c.getClass().getMethod("removeJavascriptInterface", new Class[0]);
                    if (method2 != null) {
                        method2.invoke(this.f268c, "searchBoxJavaBridge_");
                        method2.invoke(this.f268c, "accessibility");
                        method2.invoke(this.f268c, "accessibilityTraversal");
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
        if (this.f268c.canGoBack()) {
            if (this.f273h) {
                C0170h.m279a(this, this.f269d + "?resultCode=150");
                finish();
                return;
            }
            return;
        }
        C0170h.m279a(this, this.f269d + "?resultCode=150");
        finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: com.alipay.sdk.auth.AuthActivity$b */
    class C0162b extends WebViewClient {
        private C0162b() {
        }

        /* synthetic */ C0162b(AuthActivity authActivity, byte b) {
            this();
        }

        @Override // android.webkit.WebViewClient
        public final void onReceivedError(WebView webView, int i, String str, String str2) {
            AuthActivity.m261a(AuthActivity.this);
            super.onReceivedError(webView, i, str, str2);
        }

        @Override // android.webkit.WebViewClient
        public final void onReceivedSslError(WebView webView, SslErrorHandler sslErrorHandler, SslError sslError) {
            if (AuthActivity.this.f272g) {
                sslErrorHandler.proceed();
                AuthActivity.this.f272g = false;
            } else {
                AuthActivity.this.runOnUiThread(new RunnableC0167e(this, sslErrorHandler));
            }
        }

        @Override // android.webkit.WebViewClient
        public final boolean shouldOverrideUrlLoading(WebView webView, String str) {
            if (!AuthActivity.m262a(AuthActivity.this, str)) {
                return super.shouldOverrideUrlLoading(webView, str);
            }
            webView.stopLoading();
            return true;
        }

        @Override // android.webkit.WebViewClient
        public final void onPageStarted(WebView webView, String str, Bitmap bitmap) {
            AuthActivity.m270d(AuthActivity.this);
            AuthActivity.this.f271f.postDelayed(AuthActivity.this.f274i, 30000L);
            super.onPageStarted(webView, str, bitmap);
        }

        @Override // android.webkit.WebViewClient
        public final void onPageFinished(WebView webView, String str) {
            AuthActivity.m273g(AuthActivity.this);
            AuthActivity.this.f271f.removeCallbacks(AuthActivity.this.f274i);
        }
    }

    /* renamed from: com.alipay.sdk.auth.AuthActivity$a */
    private class C0161a extends WebChromeClient {
        private C0161a() {
        }

        /* synthetic */ C0161a(AuthActivity authActivity, byte b) {
            this();
        }

        @Override // android.webkit.WebChromeClient
        public final boolean onConsoleMessage(ConsoleMessage consoleMessage) {
            String message = consoleMessage.message();
            if (TextUtils.isEmpty(message)) {
                return super.onConsoleMessage(consoleMessage);
            }
            String replaceFirst = message.startsWith("h5container.message: ") ? message.replaceFirst("h5container.message: ", "") : null;
            if (TextUtils.isEmpty(replaceFirst)) {
                return super.onConsoleMessage(consoleMessage);
            }
            AuthActivity.m266b(AuthActivity.this, replaceFirst);
            return super.onConsoleMessage(consoleMessage);
        }
    }

    /* renamed from: a */
    private boolean m264a(String str) {
        if (TextUtils.isEmpty(str)) {
            return false;
        }
        if (str.startsWith(MIDlet.PROTOCOL_HTTP) || str.startsWith(MIDlet.PROTOCOL_HTTPS)) {
            return false;
        }
        if (!"SDKLite://h5quit".equalsIgnoreCase(str)) {
            C0170h.m279a(this, TextUtils.equals(str, this.f269d) ? str + "?resultCode=150" : str);
        }
        finish();
        return true;
    }

    /* renamed from: b */
    private void m267b(String str) {
        String str2;
        C0175d c0175d = new C0175d(getApplicationContext(), new C0164b(this));
        try {
            JSONObject jSONObject = new JSONObject(str);
            String string = jSONObject.getString(C0172a.f297e);
            try {
                if (!TextUtils.isEmpty(string)) {
                    JSONObject jSONObject2 = jSONObject.getJSONObject(C0172a.f298f);
                    JSONObject jSONObject3 = jSONObject2 instanceof JSONObject ? jSONObject2 : null;
                    String string2 = jSONObject.getString(C0172a.f299g);
                    String string3 = jSONObject.getString(C0172a.f296d);
                    C0172a c0172a = new C0172a(C0172a.f294b);
                    c0172a.f302j = string3;
                    c0172a.f303k = string2;
                    c0172a.f305m = jSONObject3;
                    c0172a.f301i = string;
                    c0175d.m306a(c0172a);
                }
            } catch (Exception e) {
                str2 = string;
                if (!TextUtils.isEmpty(str2)) {
                    try {
                        c0175d.m307a(str2, C0172a.a.RUNTIME_ERROR);
                    } catch (JSONException e2) {
                    }
                }
            }
        } catch (Exception e3) {
            str2 = null;
        }
    }

    /* renamed from: a */
    private void m260a(C0172a c0172a) {
        if (this.f268c != null && c0172a != null) {
            try {
                JSONObject jSONObject = new JSONObject();
                jSONObject.put(C0172a.f297e, c0172a.f301i);
                jSONObject.put(C0172a.f299g, c0172a.f303k);
                jSONObject.put(C0172a.f298f, c0172a.f305m);
                jSONObject.put(C0172a.f300h, c0172a.f304l);
                runOnUiThread(new RunnableC0165c(this, String.format("AlipayJSBridge._invokeJS(%s)", jSONObject.toString())));
            } catch (JSONException e) {
            }
        }
    }

    /* renamed from: a */
    private void m258a() {
        try {
            if (this.f270e == null) {
                this.f270e = new C0216a(this, C0216a.f494a);
            }
            this.f270e.m517a();
        } catch (Exception e) {
            this.f270e = null;
        }
    }

    /* renamed from: b */
    private void m265b() {
        if (this.f270e != null) {
            this.f270e.m518b();
        }
        this.f270e = null;
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        if (this.f268c != null) {
            this.f268c.removeAllViews();
            try {
                this.f268c.destroy();
            } catch (Throwable th) {
            }
            this.f268c = null;
        }
    }
}
