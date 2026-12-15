package com.t4game;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import com.alipay.sdk.cons.C0179b;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import j2ab.android.app.J2ABMIDletActivity;
import java.lang.ref.WeakReference;
import java.net.URI;

/* loaded from: classes.dex */
public final class PaymentBrowser {
    private static Object output;
    private static volatile boolean refresh;
    private static volatile WeakReference<GameWorld> returning = new WeakReference<>(null);

    private PaymentBrowser() {
    }

    public static String uiType(String str) {
        return str.startsWith("WAP:") ? "WAP" : str;
    }

    public static boolean allowed(String str) {
        try {
            URI uri = new URI(str);
            if (!C0179b.f335a.equalsIgnoreCase(uri.getScheme()) || !"pay.xzncraft.cn".equalsIgnoreCase(uri.getHost()) || uri.getUserInfo() != null) {
                return false;
            }
            if (uri.getPort() != -1) {
                if (uri.getPort() != 443) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static void open(T4gameRecharge t4gameRecharge, String str) {
        J2ABMIDletActivity j2ABMIDletActivity = J2ABMIDletActivity.DEFAULT_ACTIVITY;
        if (j2ABMIDletActivity == null || j2ABMIDletActivity.isFinishing()) {
            t4gameRecharge.attct.addMsg("无法打开支付页面，请返回充值中心重试。");
            return;
        }
        if ("https://catfk.com/shop/LGKJUTVC".equals(str)) {
            CardRechargeUi.remember(t4gameRecharge);
            j2ABMIDletActivity.getWebView(str);
            return;
        }
        if (!allowed(str)) {
            t4gameRecharge.attct.addMsg("支付链接不受信任，已阻止打开。");
            return;
        }
        GameWorld gameWorld = t4gameRecharge.attct.f1612gs.gameWorld;
        returning = new WeakReference<>(gameWorld);
        output = gameWorld.network.ownedOutput;
        refresh = false;
        try {
            j2ABMIDletActivity.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(str)));
        } catch (ActivityNotFoundException e) {
            returning.clear();
            output = null;
            t4gameRecharge.attct.addMsg("未找到可用浏览器，请安装浏览器后重试。");
        } catch (SecurityException e2) {
            returning.clear();
            output = null;
            t4gameRecharge.attct.addMsg("系统未允许打开浏览器，请检查设置后重试。");
        }
    }

    public static void resume() {
        if (returning.get() != null) {
            refresh = true;
        }
    }

    public static void tick(GameWorld gameWorld) {
        if (refresh) {
            refresh = false;
            GameWorld gameWorld2 = returning.get();
            returning.clear();
            Object obj = output;
            output = null;
            if (gameWorld2 == gameWorld && gameWorld.network != null && obj != null && obj == gameWorld.network.ownedOutput && !gameWorld.network.SendData(MessageCommands.SERVICE_LIST_MESSAGE, new byte[0])) {
                gameWorld.alertManager.addMsg("充值状态刷新失败，请重新进入充值中心查看；余额以服务器到账为准。");
            }
        }
    }
}
