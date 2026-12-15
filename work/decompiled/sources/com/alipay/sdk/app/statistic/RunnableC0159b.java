package com.alipay.sdk.app.statistic;

import android.content.Context;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import com.alipay.sdk.packet.impl.C0199d;
import com.alipay.sdk.util.C0214h;
import java.io.IOException;

/* renamed from: com.alipay.sdk.app.statistic.b */
/* loaded from: classes.dex */
final class RunnableC0159b implements Runnable {

    /* renamed from: a */
    final /* synthetic */ Context f233a;

    /* renamed from: b */
    final /* synthetic */ String f234b;

    RunnableC0159b(Context context, String str) {
        this.f233a = context;
        this.f234b = str;
    }

    @Override // java.lang.Runnable
    public final void run() {
        C0199d c0199d = new C0199d();
        try {
            String m485a = C0214h.m485a(this.f233a, C0158a.f231a);
            if (!TextUtils.isEmpty(m485a) && c0199d.mo395a(this.f233a, m485a) != null) {
                try {
                    PreferenceManager.getDefaultSharedPreferences(this.f233a).edit().remove(C0158a.f231a).commit();
                } catch (Throwable th) {
                }
            }
        } catch (Throwable th2) {
        }
        try {
            if (!TextUtils.isEmpty(this.f234b)) {
                c0199d.mo395a(this.f233a, this.f234b);
            }
        } catch (IOException e) {
            C0214h.m486a(this.f233a, C0158a.f231a, this.f234b);
        } catch (Throwable th3) {
        }
    }
}
