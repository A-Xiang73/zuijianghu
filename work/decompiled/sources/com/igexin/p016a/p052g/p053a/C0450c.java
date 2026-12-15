package com.igexin.p016a.p052g.p053a;

import android.os.Process;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import java.io.ByteArrayInputStream;
import java.net.URI;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.entity.InputStreamEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.util.EntityUtils;

/* renamed from: com.igexin.a.g.a.c */
/* loaded from: classes.dex */
public class C0450c extends AbstractC0487d {

    /* renamed from: a */
    public AbstractC0449b f1161a;

    /* renamed from: b */
    public HttpRequestBase f1162b;

    /* renamed from: c */
    public HttpClient f1163c;

    public C0450c(AbstractC0449b abstractC0449b) {
        super(0);
        this.f1161a = abstractC0449b;
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public final int mo968a_() {
        return -2147483638;
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: b */
    public final void mo1046b() {
        HttpResponse execute;
        super.mo1046b();
        Process.setThreadPriority(10);
        if (this.f1161a == null || this.f1161a.f1156b == null) {
            return;
        }
        this.f1163c = new DefaultHttpClient();
        if (0 < 3) {
            if (this.f1161a.f1157c == null && this.f1161a.f1158d == null) {
                HttpGet httpGet = new HttpGet(URI.create(this.f1161a.f1156b));
                this.f1162b = httpGet;
                execute = this.f1163c.execute(httpGet);
            } else {
                HttpPost httpPost = new HttpPost(URI.create(this.f1161a.f1156b));
                this.f1162b = httpPost;
                if (this.f1161a.f1158d != null) {
                    httpPost.setEntity(new InputStreamEntity(this.f1161a.f1158d, this.f1161a.f1159e));
                } else {
                    httpPost.setEntity(new InputStreamEntity(new ByteArrayInputStream(this.f1161a.f1157c), this.f1161a.f1157c.length));
                }
                execute = this.f1163c.execute(httpPost);
            }
            if (execute.getStatusLine().getStatusCode() != 200) {
                throw new Exception("Http response code is : " + execute.getStatusLine().getStatusCode() + " try times = " + (0 + 1));
            }
            this.f1161a.mo974a(EntityUtils.toByteArray(execute.getEntity()));
            C0472d.m1371c().m1446a(this.f1161a);
            C0472d.m1371c().m1383d();
        }
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: d */
    public void mo1048d() {
        this.f1279z = true;
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: e */
    protected void mo1049e() {
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: f */
    public void mo1187f() {
        super.mo1187f();
        if (this.f1162b != null) {
            this.f1162b.abort();
        }
        this.f1163c = null;
    }
}
