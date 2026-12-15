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

/* renamed from: com.igexin.a.g.a.a */
/* loaded from: classes.dex */
public class C0448a extends AbstractC0487d {

    /* renamed from: a */
    public AbstractC0449b f1153a;

    /* renamed from: b */
    public HttpRequestBase f1154b;

    /* renamed from: c */
    public HttpClient f1155c;

    public C0448a(AbstractC0449b abstractC0449b) {
        super(0);
        this.f1153a = abstractC0449b;
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public final int mo968a_() {
        return -2147483639;
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: b */
    public final void mo1046b() {
        HttpResponse execute;
        super.mo1046b();
        Process.setThreadPriority(10);
        if (this.f1153a == null || this.f1153a.f1156b == null) {
            return;
        }
        this.f1155c = new DefaultHttpClient();
        try {
            if (this.f1153a.f1157c == null && this.f1153a.f1158d == null) {
                HttpGet httpGet = new HttpGet(URI.create(this.f1153a.f1156b));
                this.f1154b = httpGet;
                execute = this.f1155c.execute(httpGet);
            } else {
                HttpPost httpPost = new HttpPost(URI.create(this.f1153a.f1156b));
                this.f1154b = httpPost;
                if (this.f1153a.f1158d != null) {
                    httpPost.setEntity(new InputStreamEntity(this.f1153a.f1158d, this.f1153a.f1159e));
                } else {
                    httpPost.setEntity(new InputStreamEntity(new ByteArrayInputStream(this.f1153a.f1157c), this.f1153a.f1157c.length));
                }
                execute = this.f1155c.execute(httpPost);
            }
            if (execute.getStatusLine().getStatusCode() != 200) {
                Exception exc = new Exception("Http response code is : " + execute.getStatusLine().getStatusCode());
                this.f1153a.mo973a(exc);
                throw exc;
            }
            try {
                this.f1153a.mo974a(EntityUtils.toByteArray(execute.getEntity()));
                C0472d.m1371c().m1446a(this.f1153a);
                C0472d.m1371c().m1383d();
            } catch (Exception e) {
                this.f1153a.mo973a(e);
                throw e;
            }
        } catch (Exception e2) {
            this.f1153a.mo973a(e2);
            throw e2;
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
        if (this.f1154b != null) {
            this.f1154b.abort();
        }
        this.f1155c = null;
    }
}
