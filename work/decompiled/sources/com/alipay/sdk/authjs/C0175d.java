package com.alipay.sdk.authjs;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.widget.Toast;
import com.alipay.sdk.authjs.C0172a;
import java.util.Timer;
import javax.microedition.media.PlayerListener;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.alipay.sdk.authjs.d */
/* loaded from: classes.dex */
public final class C0175d {

    /* renamed from: a */
    InterfaceC0174c f314a;

    /* renamed from: b */
    Context f315b;

    /* renamed from: a */
    private static /* synthetic */ C0172a.a m299a(C0175d c0175d, C0172a c0172a) {
        if (c0172a != null && "toast".equals(c0172a.f303k)) {
            JSONObject jSONObject = c0172a.f305m;
            String optString = jSONObject.optString("content");
            int i = jSONObject.optInt("duration") < 2500 ? 0 : 1;
            Toast.makeText(c0175d.f315b, optString, i).show();
            new Timer().schedule(new C0177f(c0175d, c0172a), i);
        }
        return C0172a.a.NONE_ERROR;
    }

    public C0175d(Context context, InterfaceC0174c interfaceC0174c) {
        this.f315b = context;
        this.f314a = interfaceC0174c;
    }

    /* renamed from: a */
    private void m303a(String str) {
        String str2;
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
                    m306a(c0172a);
                }
            } catch (Exception e) {
                str2 = string;
                if (!TextUtils.isEmpty(str2)) {
                    try {
                        m307a(str2, C0172a.a.RUNTIME_ERROR);
                    } catch (JSONException e2) {
                    }
                }
            }
        } catch (Exception e3) {
            str2 = null;
        }
    }

    /* renamed from: a */
    public final void m306a(C0172a c0172a) throws JSONException {
        if (c0172a != null) {
            if (TextUtils.isEmpty(c0172a.f303k)) {
                m307a(c0172a.f301i, C0172a.a.INVALID_PARAMETER);
                return;
            }
            RunnableC0176e runnableC0176e = new RunnableC0176e(this, c0172a);
            if (Looper.getMainLooper() == Looper.myLooper()) {
                runnableC0176e.run();
            } else {
                new Handler(Looper.getMainLooper()).post(runnableC0176e);
            }
        }
    }

    /* renamed from: a */
    public final void m307a(String str, C0172a.a aVar) throws JSONException {
        if (!TextUtils.isEmpty(str)) {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put(PlayerListener.ERROR, aVar.ordinal());
            C0172a c0172a = new C0172a(C0172a.f295c);
            c0172a.f305m = jSONObject;
            c0172a.f301i = str;
            this.f314a.mo275a(c0172a);
        }
    }

    /* renamed from: a */
    private static void m302a(Runnable runnable) {
        if (runnable != null) {
            if (Looper.getMainLooper() == Looper.myLooper()) {
                runnable.run();
            } else {
                new Handler(Looper.getMainLooper()).post(runnable);
            }
        }
    }

    /* renamed from: b */
    private C0172a.a m304b(C0172a c0172a) {
        if (c0172a != null && "toast".equals(c0172a.f303k)) {
            JSONObject jSONObject = c0172a.f305m;
            String optString = jSONObject.optString("content");
            int i = jSONObject.optInt("duration") < 2500 ? 0 : 1;
            Toast.makeText(this.f315b, optString, i).show();
            new Timer().schedule(new C0177f(this, c0172a), i);
        }
        return C0172a.a.NONE_ERROR;
    }

    /* renamed from: c */
    private void m305c(C0172a c0172a) {
        int i;
        JSONObject jSONObject = c0172a.f305m;
        String optString = jSONObject.optString("content");
        if (jSONObject.optInt("duration") >= 2500) {
            i = 1;
        } else {
            i = 0;
        }
        Toast.makeText(this.f315b, optString, i).show();
        new Timer().schedule(new C0177f(this, c0172a), i);
    }
}
