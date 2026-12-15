package com.t4game;

import android.app.Activity;
import android.content.Context;
import android.os.SystemClock;
import android.util.Log;
import com.igexin.getuiext.data.Consts;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
public final class BackgroundSession {
    private static boolean absent;
    private static Method bridge;
    private static boolean closed;
    private static Context context;
    private static long next;
    private static Object token;
    private static WeakReference<TcpNetwork> network = new WeakReference<>(null);
    private static WeakReference<GameScreen> screen = new WeakReference<>(null);

    public static synchronized void tick(GameScreen gameScreen) {
        synchronized (BackgroundSession.class) {
            long elapsedRealtime = SystemClock.elapsedRealtime();
            if (elapsedRealtime >= next && !absent) {
                next = elapsedRealtime + 1000;
                try {
                    try {
                    } catch (Exception e) {
                        absent = true;
                        Log.w("ZjhSession", "background service requires the updated APK; original connection retained", e);
                    }
                } catch (LinkageError e2) {
                    absent = true;
                    Log.w("ZjhSession", "background service unsupported; original connection retained", e2);
                }
                if (GameCanvasController.getInstance().gameScreen != gameScreen) {
                    return;
                }
                GameWorld gameWorld = gameScreen.gameWorld;
                TcpNetwork tcpNetwork = gameWorld == null ? null : gameWorld.network;
                boolean z = (GameCanvasController.isAuthenticate || tcpNetwork == null || tcpNetwork != GameCanvasController.network || gameWorld.user == null || (tcpNetwork.tcpState != TcpNetwork.TCP_OPEN && tcpNetwork.tcpState != TcpNetwork.TCP_NORMAL_STATE)) ? false : true;
                if (tcpNetwork != network.get() && z) {
                    network = new WeakReference<>(tcpNetwork);
                    token = new Object();
                    closed = false;
                }
                screen = new WeakReference<>(gameScreen);
                if (token == null) {
                    return;
                }
                if (bridge == null) {
                    Activity activity = GameMIDlet.getInstance().getActivity();
                    if (activity == null) {
                        return;
                    }
                    context = activity.getApplicationContext();
                    bridge = Class.forName("com.zjh.background.SessionService", true, activity.getClass().getClassLoader()).getMethod(Consts.INCREMENT_ACTION_UPDATE, Context.class, Object.class, Boolean.TYPE, Boolean.TYPE);
                }
                bridge.invoke(null, context, token, Boolean.valueOf(z && !closed), Boolean.valueOf(FrameClock.isForeground()));
            }
        }
    }

    public static synchronized void closed(TcpNetwork tcpNetwork) {
        synchronized (BackgroundSession.class) {
            if (tcpNetwork != network.get()) {
                return;
            }
            closed = true;
            publishClosed();
        }
    }

    public static synchronized void stopped(GameScreen gameScreen) {
        synchronized (BackgroundSession.class) {
            if (gameScreen != screen.get()) {
                return;
            }
            closed = true;
            publishClosed();
        }
    }

    private static void publishClosed() {
        if (bridge == null || token == null) {
            return;
        }
        try {
            bridge.invoke(null, context, token, false, false);
        } catch (Exception e) {
        }
    }
}
