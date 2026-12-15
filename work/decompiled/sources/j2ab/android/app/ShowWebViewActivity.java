package j2ab.android.app;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import com.zjh.update.OnlineUpdate;

/* loaded from: classes.dex */
public class ShowWebViewActivity extends Activity {
    public String Url;

    /* renamed from: wv */
    public WebView f1707wv;

    @Override // android.app.Activity
    public void onBackPressed() {
        WebView webView = this.f1707wv;
        if (webView == null || !webView.canGoBack()) {
            super.onBackPressed();
        } else {
            this.f1707wv.goBack();
        }
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.Url = getIntent().getExtras().getString("url");
        if (this.Url == null) {
            finish();
            return;
        }
        System.out.println("Url = bundle.getString" + this.Url);
        this.f1707wv = new WebView(this);
        this.f1707wv.getSettings().setJavaScriptEnabled(true);
        if ("https://catfk.com/shop/LGKJUTVC".equals(this.Url)) {
            this.f1707wv.getSettings().setDomStorageEnabled(true);
            this.f1707wv.setWebViewClient(new WebViewClient());
        }
        WebView webView = this.f1707wv;
        String str = this.Url;
        OnlineUpdate.secureShop(this, webView, str);
        webView.loadUrl(str);
        WebView webView2 = this.f1707wv;
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        OnlineUpdate.release(this.f1707wv, this.Url);
        super.onDestroy();
    }
}
