package com.igexin.p016a.p027d.p028a.p029a.p035f;

import android.os.Process;
import com.igexin.p016a.p052g.p053a.AbstractC0449b;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.entity.InputStreamEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.util.EntityUtils;

/* renamed from: com.igexin.a.d.a.a.f.a */
/* loaded from: classes.dex */
public class C0395a extends AbstractC0487d {

    /* renamed from: a */
    public AbstractC0449b f1000a;

    /* renamed from: b */
    public HttpRequestBase f1001b;

    /* renamed from: c */
    public HttpClient f1002c;

    public C0395a(AbstractC0449b abstractC0449b) {
        super(0);
        this.f1000a = abstractC0449b;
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
        String m1330c = this.f1000a.m1330c();
        byte[] m1331d = this.f1000a.m1331d();
        InputStream m1332e = this.f1000a.m1332e();
        if (this.f1000a == null || m1330c == null) {
            return;
        }
        this.f1002c = new DefaultHttpClient();
        try {
            if (this.f1000a.m1331d() == null && this.f1000a.m1332e() == null) {
                HttpGet httpGet = new HttpGet(URI.create(m1330c));
                this.f1001b = httpGet;
                execute = this.f1002c.execute(httpGet);
            } else {
                HttpPost httpPost = new HttpPost(URI.create(m1330c));
                this.f1001b = httpPost;
                if (m1332e != null) {
                    httpPost.setEntity(new InputStreamEntity(m1332e, this.f1000a.m1333f()));
                } else {
                    httpPost.setEntity(new InputStreamEntity(new ByteArrayInputStream(m1331d), m1331d.length));
                }
                execute = this.f1002c.execute(httpPost);
            }
            if (execute.getStatusLine().getStatusCode() != 200) {
                Exception exc = new Exception("Http response code is : " + execute.getStatusLine().getStatusCode());
                this.f1000a.mo973a(exc);
                throw exc;
            }
            this.f1000a.mo974a(EntityUtils.toByteArray(execute.getEntity()));
            C0472d.m1371c().m1446a(this.f1000a);
            C0472d.m1371c().m1383d();
        } catch (Exception e) {
            this.f1000a.mo973a(e);
            throw e;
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
        if (this.f1001b != null) {
            this.f1001b.abort();
        }
        this.f1002c = null;
    }
}
