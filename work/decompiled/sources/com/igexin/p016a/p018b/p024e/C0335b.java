package com.igexin.p016a.p018b.p024e;

import com.igexin.p016a.p018b.C0340f;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p047e.p050c.C0422a;
import com.igexin.p016a.p047e.p050c.C0424c;
import com.igexin.p016a.p052g.p053a.AbstractC0449b;
import com.igexin.p056b.p057a.p058a.C0461a;
import com.igexin.p056b.p057a.p059b.C0475g;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import java.util.Timer;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.e.b */
/* loaded from: classes.dex */
public class C0335b extends AbstractC0449b {

    /* renamed from: a */
    private String f784a;

    /* renamed from: g */
    private String f785g;

    /* renamed from: h */
    private C0422a f786h;

    /* renamed from: i */
    private C0300e f787i;

    public C0335b(String str, C0422a c0422a, C0300e c0300e) {
        super(str);
        this.f785g = str;
        this.f784a = c0300e.m851b();
        this.f786h = c0422a;
        this.f787i = c0300e;
    }

    /* renamed from: a */
    protected void m972a(C0300e c0300e, C0422a c0422a) {
        C0424c c0424c = new C0424c();
        c0424c.m1259b();
        c0424c.f1064c = "RTV" + c0300e.m851b() + "@" + c0300e.m858d();
        c0424c.f1065d = C0343g.f860t;
        c0424c.f1062a = (int) System.currentTimeMillis();
        C0340f.m977a().m992f().m1320a("C-" + C0343g.f860t, c0424c);
        ActivityC0476a.m1405a("---------------RTV|" + c0300e.m851b() + "@" + c0300e.m858d());
        if (c0422a.m1253c() < 2) {
            long m792k = C0282f.m743a().m792k();
            ActivityC0476a.m1406a("HttpPlugin", "------sdk retry CMHttpTask once after: " + m792k);
            Timer timer = new Timer();
            timer.schedule(new C0337d(this, c0300e, c0422a), m792k);
            C0343g.f835Z.put(c0300e.m858d(), timer);
            ActivityC0476a.m1406a("HttpPlugin", "------sdk sendRetrieveCDNMessage add retrieveMap value: " + c0300e.m858d());
        }
    }

    @Override // com.igexin.p016a.p052g.p053a.AbstractC0449b
    /* renamed from: a */
    public void mo973a(Exception exc) {
        if (this.f786h.m1251b() >= 2) {
            m972a(this.f787i, this.f786h);
            ActivityC0476a.m1406a("HttpPlugin", "------sdk sendRetrieveCDNMessage to CM... messageID: " + this.f787i.m851b());
        } else {
            long m792k = C0282f.m743a().m792k();
            ActivityC0476a.m1406a("HttpPlugin", "------sdk retry CDNHttpTask once after: " + m792k);
            new Timer().schedule(new C0336c(this), m792k);
        }
    }

    @Override // com.igexin.p016a.p052g.p053a.AbstractC0449b
    /* renamed from: a */
    public void mo974a(byte[] bArr) {
        if (bArr != null) {
            byte[] m1400b = C0475g.m1400b(C0461a.m1350a(bArr, C0343g.f845e));
            if (m1400b == null) {
                throw new Exception("Get error CDNData, can not UnGzip it...");
            }
            JSONObject jSONObject = new JSONObject(new String(m1400b, "utf-8"));
            jSONObject.put("id", this.f784a);
            jSONObject.put("messageid", this.f784a);
            jSONObject.put("cdnType", true);
            try {
                String string = jSONObject.getString("action");
                ActivityC0476a.m1406a("HttpPlugin", "------sdk startCDNHttpTask callback jsonObject: " + jSONObject.toString());
                if ("pushmessage".equals(string)) {
                    C0282f.m743a().m771a(jSONObject, jSONObject.has("extraData") ? jSONObject.getString("extraData").getBytes() : null);
                    ActivityC0476a.m1406a("HttpPlugin", "------sdk startCDNHttpTask end...");
                }
            } catch (JSONException e) {
                e.printStackTrace();
                ActivityC0476a.m1406a("HttpPlugin", "------sdk startCDNHttpTask callBack Exception: " + e);
            }
        }
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public int mo968a_() {
        return 0;
    }
}
