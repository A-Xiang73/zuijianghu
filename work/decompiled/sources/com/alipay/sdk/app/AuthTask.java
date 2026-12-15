package com.alipay.sdk.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.TextUtils;
import com.alipay.sdk.app.statistic.C0158a;
import com.alipay.sdk.app.statistic.C0160c;
import com.alipay.sdk.cons.C0180c;
import com.alipay.sdk.data.C0181a;
import com.alipay.sdk.data.C0183c;
import com.alipay.sdk.packet.impl.C0196a;
import com.alipay.sdk.protocol.C0202b;
import com.alipay.sdk.protocol.EnumC0201a;
import com.alipay.sdk.sys.C0203a;
import com.alipay.sdk.sys.C0204b;
import com.alipay.sdk.util.C0211e;
import com.alipay.sdk.util.C0215i;
import com.alipay.sdk.widget.C0216a;
import java.io.IOException;
import java.util.List;

/* loaded from: classes.dex */
public class AuthTask {

    /* renamed from: a */
    static final Object f176a = C0211e.class;

    /* renamed from: b */
    private static final int f177b = 73;

    /* renamed from: c */
    private Activity f178c;

    /* renamed from: d */
    private C0216a f179d;

    public AuthTask(Activity activity) {
        this.f178c = activity;
        C0204b m426a = C0204b.m426a();
        Activity activity2 = this.f178c;
        C0183c.m317a();
        m426a.m431a(activity2);
        C0158a.m240a(activity);
        this.f179d = new C0216a(activity, C0216a.f496c);
    }

    /* renamed from: a */
    private C0211e.a m187a() {
        return new C0143a(this);
    }

    /* renamed from: b */
    private void m193b() {
        if (this.f179d != null) {
            this.f179d.m517a();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: c */
    public void m194c() {
        if (this.f179d != null) {
            this.f179d.m518b();
        }
    }

    public synchronized String auth(String str, boolean z) {
        String m229a;
        Activity activity;
        String m424a;
        if (z) {
            m193b();
        }
        C0204b m426a = C0204b.m426a();
        Activity activity2 = this.f178c;
        C0183c.m317a();
        m426a.m431a(activity2);
        m229a = C0156n.m229a();
        try {
            try {
                activity = this.f178c;
                m424a = new C0203a(this.f178c).m424a(str);
            } finally {
                C0181a.m310b().m315a(this.f178c);
                m194c();
                C0158a.m241a(this.f178c, str);
            }
        } catch (Exception e) {
            C0181a.m310b().m315a(this.f178c);
            m194c();
            C0158a.m241a(this.f178c, str);
        }
        if (m191a(activity)) {
            String m482a = new C0211e(activity, new C0143a(this)).m482a(m424a);
            if (!TextUtils.equals(m482a, C0211e.f479a)) {
                m229a = TextUtils.isEmpty(m482a) ? C0156n.m229a() : m482a;
            }
        }
        m229a = m192b(activity, m424a);
        return m229a;
    }

    /* renamed from: a */
    private String m188a(Activity activity, String str) {
        String m424a = new C0203a(this.f178c).m424a(str);
        if (m191a(activity)) {
            String m482a = new C0211e(activity, new C0143a(this)).m482a(m424a);
            if (TextUtils.equals(m482a, C0211e.f479a)) {
                return m192b(activity, m424a);
            }
            return TextUtils.isEmpty(m482a) ? C0156n.m229a() : m482a;
        }
        return m192b(activity, m424a);
    }

    /* renamed from: b */
    private String m192b(Activity activity, String str) {
        EnumC0157o enumC0157o;
        m193b();
        try {
            try {
                List<C0202b> m412a = C0202b.m412a(new C0196a().mo395a(activity, str).m381a().optJSONObject(C0180c.f347c).optJSONObject(C0180c.f348d));
                m194c();
                int i = 0;
                while (true) {
                    int i2 = i;
                    if (i2 >= m412a.size()) {
                        m194c();
                        enumC0157o = null;
                        break;
                    }
                    if (m412a.get(i2).f429a == EnumC0201a.WapPay) {
                        return m189a(m412a.get(i2));
                    }
                    i = i2 + 1;
                }
            } catch (IOException e) {
                EnumC0157o m235a = EnumC0157o.m235a(EnumC0157o.NETWORK_ERROR.m238a());
                C0158a.m244a(C0160c.f235a, e);
                m194c();
                enumC0157o = m235a;
            } catch (Throwable th) {
                C0158a.m243a(C0160c.f236b, C0160c.f243i, th);
                m194c();
                enumC0157o = null;
            }
            if (enumC0157o == null) {
                enumC0157o = EnumC0157o.m235a(EnumC0157o.FAILED.m238a());
            }
            return C0156n.m230a(enumC0157o.m238a(), enumC0157o.m239b(), "");
        } finally {
            m194c();
        }
    }

    /* renamed from: a */
    private String m189a(C0202b c0202b) {
        String[] strArr = c0202b.f430b;
        Bundle bundle = new Bundle();
        bundle.putString("url", strArr[0]);
        Intent intent = new Intent(this.f178c, (Class<?>) H5AuthActivity.class);
        intent.putExtras(bundle);
        this.f178c.startActivity(intent);
        synchronized (f176a) {
            try {
                f176a.wait();
            } catch (InterruptedException e) {
                return C0156n.m229a();
            }
        }
        String str = C0156n.f220a;
        if (TextUtils.isEmpty(str)) {
            return C0156n.m229a();
        }
        return str;
    }

    /* renamed from: a */
    private static boolean m191a(Context context) {
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(C0215i.f490b, 128);
            if (packageInfo == null) {
                return false;
            }
            return packageInfo.versionCode >= 73;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }
}
