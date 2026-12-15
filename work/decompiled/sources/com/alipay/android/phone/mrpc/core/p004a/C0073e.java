package com.alipay.android.phone.mrpc.core.p004a;

import com.alipay.android.phone.mrpc.core.C0083c;
import com.alipay.p001a.p002a.C0058f;
import java.util.ArrayList;
import org.apache.http.client.utils.URLEncodedUtils;
import org.apache.http.message.BasicNameValuePair;

/* renamed from: com.alipay.android.phone.mrpc.core.a.e */
/* loaded from: classes.dex */
public final class C0073e extends AbstractC0070b {

    /* renamed from: c */
    private int f22c;

    /* renamed from: d */
    private Object f23d;

    public C0073e(int i, String str, Object obj) {
        super(str, obj);
        this.f22c = i;
    }

    @Override // com.alipay.android.phone.mrpc.core.p004a.InterfaceC0074f
    /* renamed from: a */
    public final void mo18a(Object obj) {
        this.f23d = obj;
    }

    @Override // com.alipay.android.phone.mrpc.core.p004a.InterfaceC0074f
    /* renamed from: a */
    public final byte[] mo19a() {
        try {
            ArrayList arrayList = new ArrayList();
            if (this.f23d != null) {
                arrayList.add(new BasicNameValuePair("extParam", C0058f.m8a(this.f23d)));
            }
            arrayList.add(new BasicNameValuePair("operationType", this.f20a));
            arrayList.add(new BasicNameValuePair("id", new StringBuilder().append(this.f22c).toString()));
            new StringBuilder("mParams is:").append(this.f21b);
            arrayList.add(new BasicNameValuePair("requestData", this.f21b == null ? "[]" : C0058f.m8a(this.f21b)));
            return URLEncodedUtils.format(arrayList, "utf-8").getBytes();
        } catch (Exception e) {
            throw new C0083c(9, new StringBuilder("request  =").append(this.f21b).append(":").append(e).toString() == null ? "" : e.getMessage(), e);
        }
    }
}
