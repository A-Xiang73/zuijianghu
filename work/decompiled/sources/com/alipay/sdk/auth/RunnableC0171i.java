package com.alipay.sdk.auth;

import android.app.Activity;
import android.content.Intent;
import android.text.TextUtils;
import com.alipay.sdk.cons.C0180c;
import com.alipay.sdk.packet.C0192b;
import com.alipay.sdk.packet.impl.C0196a;
import com.alipay.sdk.protocol.C0202b;
import com.alipay.sdk.protocol.EnumC0201a;
import com.alipay.sdk.widget.C0216a;
import java.util.List;

/* renamed from: com.alipay.sdk.auth.i */
/* loaded from: classes.dex */
final class RunnableC0171i implements Runnable {

    /* renamed from: a */
    final /* synthetic */ Activity f290a;

    /* renamed from: b */
    final /* synthetic */ StringBuilder f291b;

    /* renamed from: c */
    final /* synthetic */ APAuthInfo f292c;

    RunnableC0171i(Activity activity, StringBuilder sb, APAuthInfo aPAuthInfo) {
        this.f290a = activity;
        this.f291b = sb;
        this.f292c = aPAuthInfo;
    }

    @Override // java.lang.Runnable
    public final void run() {
        C0216a c0216a;
        C0216a c0216a2;
        C0216a c0216a3;
        C0216a c0216a4;
        C0192b c0192b;
        C0216a c0216a5;
        String str;
        String str2;
        C0216a c0216a6;
        C0216a c0216a7;
        String str3;
        C0216a c0216a8;
        C0216a c0216a9;
        String str4;
        C0216a c0216a10;
        C0216a c0216a11;
        C0216a c0216a12;
        try {
            try {
                c0192b = new C0196a().mo395a(this.f290a, this.f291b.toString());
            } catch (Throwable th) {
                c0192b = null;
            }
            c0216a5 = C0170h.f288c;
            if (c0216a5 != null) {
                c0216a12 = C0170h.f288c;
                c0216a12.m518b();
                C0170h.m281b();
            }
            if (c0192b == null) {
                String unused = C0170h.f289d = this.f292c.getRedirectUri() + "?resultCode=202";
                Activity activity = this.f290a;
                str4 = C0170h.f289d;
                C0170h.m279a(activity, str4);
                c0216a10 = C0170h.f288c;
                if (c0216a10 != null) {
                    c0216a11 = C0170h.f288c;
                    c0216a11.m518b();
                    return;
                }
                return;
            }
            List<C0202b> m412a = C0202b.m412a(c0192b.m381a().optJSONObject(C0180c.f347c).optJSONObject(C0180c.f348d));
            int i = 0;
            while (true) {
                if (i >= m412a.size()) {
                    break;
                }
                if (m412a.get(i).f429a == EnumC0201a.WapPay) {
                    String unused2 = C0170h.f289d = m412a.get(i).f430b[0];
                    break;
                }
                i++;
            }
            str = C0170h.f289d;
            if (TextUtils.isEmpty(str)) {
                String unused3 = C0170h.f289d = this.f292c.getRedirectUri() + "?resultCode=202";
                Activity activity2 = this.f290a;
                str3 = C0170h.f289d;
                C0170h.m279a(activity2, str3);
                c0216a8 = C0170h.f288c;
                if (c0216a8 != null) {
                    c0216a9 = C0170h.f288c;
                    c0216a9.m518b();
                    return;
                }
                return;
            }
            Intent intent = new Intent(this.f290a, (Class<?>) AuthActivity.class);
            str2 = C0170h.f289d;
            intent.putExtra("params", str2);
            intent.putExtra("redirectUri", this.f292c.getRedirectUri());
            this.f290a.startActivity(intent);
            c0216a6 = C0170h.f288c;
            if (c0216a6 != null) {
                c0216a7 = C0170h.f288c;
                c0216a7.m518b();
            }
        } catch (Exception e) {
            c0216a3 = C0170h.f288c;
            if (c0216a3 != null) {
                c0216a4 = C0170h.f288c;
                c0216a4.m518b();
            }
        } catch (Throwable th2) {
            c0216a = C0170h.f288c;
            if (c0216a != null) {
                c0216a2 = C0170h.f288c;
                c0216a2.m518b();
            }
            throw th2;
        }
    }
}
