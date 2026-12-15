package com.t4game;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.text.InputFilter;
import android.view.View;
import android.webkit.DownloadListener;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.Toast;
import com.alipay.sdk.cons.C0179b;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import j2ab.android.app.J2ABMIDletActivity;
import java.lang.ref.WeakReference;
import java.net.URI;

/* loaded from: classes.dex */
public final class CardRechargeUi {
    private static final String SHOP = "https://catfk.com/shop/LGKJUTVC";
    private static volatile boolean returnToCard;
    private static volatile WeakReference<T4gameRecharge> last = new WeakReference<>(null);
    private static WeakReference<AlertDialog> dialog = new WeakReference<>(null);
    private static String draft = "";
    private static volatile String description = "充值金额与到账元宝以服务器充值页面为准。支付成功和元宝到账分别显示，请返回充值中心查看状态。";

    public static void secureShop(Activity activity, WebView webView, String str) {
        String str2;
        if (!SHOP.equals(str)) {
            activity.setContentView(webView);
            return;
        }
        WebSettings settings = webView.getSettings();
        settings.setBlockNetworkLoads(true);
        settings.setJavaScriptEnabled(false);
        try {
            activity.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(SHOP)));
        } catch (ActivityNotFoundException e) {
            str2 = "未找到可用浏览器，请安装或启用浏览器后重试。";
            Toast.makeText(activity, str2, 1).show();
            activity.finish();
        } catch (SecurityException e2) {
            str2 = "系统未允许打开浏览器，请检查设置后重试。";
            Toast.makeText(activity, str2, 1).show();
            activity.finish();
        }
        activity.finish();
    }

    public static void describe(String str) {
        if (str == null || str.trim().isEmpty()) {
            return;
        }
        description = str;
    }

    public static void remember(T4gameRecharge t4gameRecharge) {
        last = new WeakReference<>(t4gameRecharge);
        returnToCard = true;
    }

    public static void resume() {
        PaymentBrowser.resume();
        if (returnToCard) {
            returnToCard = false;
            T4gameRecharge t4gameRecharge = last.get();
            if (t4gameRecharge != null) {
                open(t4gameRecharge);
            }
        }
    }

    public static void open(final T4gameRecharge t4gameRecharge) {
        final J2ABMIDletActivity j2ABMIDletActivity = J2ABMIDletActivity.DEFAULT_ACTIVITY;
        if (j2ABMIDletActivity == null || j2ABMIDletActivity.isFinishing()) {
            return;
        }
        last = new WeakReference<>(t4gameRecharge);
        t4gameRecharge.RechargeType = "CARD_KEY";
        t4gameRecharge.chargeType = "CARD_KEY";
        t4gameRecharge.attct.setLoadingState((byte) 0);
        t4gameRecharge.attct.setState((byte) 3, false);
        j2ABMIDletActivity.runOnUiThread(new Runnable() { // from class: com.t4game.CardRechargeUi.1
            @Override // java.lang.Runnable
            public void run() {
                if (J2ABMIDletActivity.this.isFinishing()) {
                    return;
                }
                AlertDialog alertDialog = (AlertDialog) CardRechargeUi.dialog.get();
                if (alertDialog != null && alertDialog.isShowing()) {
                    alertDialog.dismiss();
                }
                final EditText editText = new EditText(J2ABMIDletActivity.this);
                editText.setSingleLine(true);
                editText.setHint("粘贴云猫购买的卡密");
                editText.setText(CardRechargeUi.draft);
                editText.setInputType(524289);
                editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(96)});
                final AlertDialog create = new AlertDialog.Builder(J2ABMIDletActivity.this).setTitle("卡密充值").setMessage(CardRechargeUi.description + "\n购买后复制卡密，返回此处粘贴兑换。").setView(editText).setPositiveButton("确认兑换", (DialogInterface.OnClickListener) null).setNegativeButton("返回", (DialogInterface.OnClickListener) null).setNeutralButton("打开卡网", new DialogInterface.OnClickListener() { // from class: com.t4game.CardRechargeUi.1.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        String unused = CardRechargeUi.draft = editText.getText().toString();
                        CardRechargeUi.remember(t4gameRecharge);
                        J2ABMIDletActivity.this.getWebView(CardRechargeUi.SHOP);
                    }
                }).create();
                create.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.t4game.CardRechargeUi.1.2
                    @Override // android.content.DialogInterface.OnDismissListener
                    public void onDismiss(DialogInterface dialogInterface) {
                        String unused = CardRechargeUi.draft = editText.getText().toString();
                    }
                });
                create.show();
                WeakReference unused = CardRechargeUi.dialog = new WeakReference(create);
                create.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.t4game.CardRechargeUi.1.3
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        String trim = editText.getText().toString().trim();
                        if (trim.length() == 0) {
                            editText.setError("请粘贴卡密");
                            return;
                        }
                        String unused2 = CardRechargeUi.draft = trim;
                        IoBuffer ioBuffer = new IoBuffer();
                        ioBuffer.putString("CARD_KEY");
                        ioBuffer.putString(trim);
                        if (!t4gameRecharge.attct.network.SendData(MessageCommands.RECHARGE_NEW_MOBILE_PLT_MESSAGE, ioBuffer.toBuffer())) {
                            Toast.makeText(J2ABMIDletActivity.this, "连接不可用，请重新登录后重试", 1).show();
                        } else {
                            create.getButton(-1).setEnabled(false);
                        }
                    }
                });
            }
        });
    }

    public static void result(T4gameRecharge t4gameRecharge) {
        final byte b = t4gameRecharge.attct.readBuffer.getByte();
        final String string = t4gameRecharge.attct.readBuffer.getString();
        t4gameRecharge.attct.setLoadingState((byte) 0);
        final J2ABMIDletActivity j2ABMIDletActivity = J2ABMIDletActivity.DEFAULT_ACTIVITY;
        if (j2ABMIDletActivity == null) {
            return;
        }
        j2ABMIDletActivity.runOnUiThread(new Runnable() { // from class: com.t4game.CardRechargeUi.2
            @Override // java.lang.Runnable
            public void run() {
                if (J2ABMIDletActivity.this.isFinishing()) {
                    return;
                }
                AlertDialog alertDialog = (AlertDialog) CardRechargeUi.dialog.get();
                if (alertDialog != null) {
                    if (b == 2) {
                        alertDialog.dismiss();
                        String unused = CardRechargeUi.draft = "";
                    } else if (alertDialog.isShowing()) {
                        alertDialog.getButton(-1).setEnabled(true);
                    }
                }
                new AlertDialog.Builder(J2ABMIDletActivity.this).setTitle(b == 2 ? "兑换成功" : "兑换结果").setMessage(string).setPositiveButton("确定", (DialogInterface.OnClickListener) null).show();
            }
        });
    }

    public static boolean allowed(String str) {
        try {
            URI uri = new URI(str);
            String path = uri.getPath();
            if (!C0179b.f335a.equalsIgnoreCase(uri.getScheme()) || !"catfk.com".equalsIgnoreCase(uri.getHost()) || uri.getUserInfo() != null) {
                return false;
            }
            if (uri.getPort() != -1 && uri.getPort() != 443) {
                return false;
            }
            if (path != null && path.startsWith("/shop/") && !path.equals("/shop/LGKJUTVC")) {
                if (!path.startsWith("/shop/LGKJUTVC/")) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /* renamed from: com.t4game.CardRechargeUi$3 */
    class C05423 extends WebViewClient {
        final /* synthetic */ Activity val$a;

        C05423(Activity activity) {
            this.val$a = activity;
        }

        @Override // android.webkit.WebViewClient
        public void onPageStarted(WebView webView, String str, Bitmap bitmap) {
            if (CardRechargeUi.allowed(str)) {
                return;
            }
            webView.stopLoading();
        }

        @Override // android.webkit.WebViewClient
        public boolean shouldOverrideUrlLoading(WebView webView, String str) {
            if (CardRechargeUi.allowed(str)) {
                return false;
            }
            Toast.makeText(this.val$a, "仅允许客户端内的云猫购卡页面，已阻止外部跳转", 1).show();
            return true;
        }
    }

    /* renamed from: com.t4game.CardRechargeUi$4 */
    class C05434 implements DownloadListener {
        final /* synthetic */ Activity val$a;

        C05434(Activity activity) {
            this.val$a = activity;
        }

        @Override // android.webkit.DownloadListener
        public void onDownloadStart(String str, String str2, String str3, String str4, long j) {
            Toast.makeText(this.val$a, "购卡页面不允许下载或打开外部应用", 1).show();
        }
    }

    /* renamed from: com.t4game.CardRechargeUi$5 */
    class ViewOnClickListenerC05445 implements View.OnClickListener {
        final /* synthetic */ Activity val$a;

        ViewOnClickListenerC05445(Activity activity) {
            this.val$a = activity;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            this.val$a.finish();
        }
    }

    public static void release(WebView webView, String str) {
        if (webView == null || !SHOP.equals(str)) {
            return;
        }
        webView.stopLoading();
        webView.setWebViewClient(null);
        webView.destroy();
    }
}
