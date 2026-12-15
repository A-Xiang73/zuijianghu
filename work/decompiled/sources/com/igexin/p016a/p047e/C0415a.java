package com.igexin.p016a.p047e;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import com.igexin.p056b.p057a.p059b.AbstractC0471c;
import com.igexin.p056b.p057a.p059b.AbstractC0474f;
import com.igexin.p056b.p057a.p059b.p060a.p061a.C0465c;
import com.igexin.p056b.p057a.p059b.p060a.p061a.C0469g;
import com.igexin.p056b.p057a.p063d.p064a.InterfaceC0479b;

/* renamed from: com.igexin.a.e.a */
/* loaded from: classes.dex */
public class C0415a implements InterfaceC0479b {

    /* renamed from: a */
    public ConnectivityManager f1040a;

    /* renamed from: b */
    public Context f1041b;

    public C0415a(Context context, ConnectivityManager connectivityManager) {
        this.f1040a = connectivityManager;
        this.f1041b = context;
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0479b
    /* renamed from: a, reason: merged with bridge method [inline-methods] */
    public AbstractC0474f mo1237a(String str, Integer num, AbstractC0471c abstractC0471c) {
        if (!str.startsWith("socket")) {
            if (str.startsWith("disConnect")) {
                return new C0465c(str);
            }
            return null;
        }
        if (this.f1040a == null) {
            return null;
        }
        NetworkInfo activeNetworkInfo = this.f1040a.getActiveNetworkInfo();
        if (activeNetworkInfo == null || !activeNetworkInfo.isAvailable()) {
            return null;
        }
        return new C0469g(str, abstractC0471c);
    }
}
