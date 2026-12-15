package com.igexin.p016a.p027d.p028a.p029a.p030a;

import com.igexin.download.Downloads;
import com.igexin.p016a.p018b.EnumC0295b;
import com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p018b.p025f.C0342b;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0374b;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0377e;
import com.igexin.p016a.p027d.p028a.p029a.p032c.C0384c;
import com.igexin.p016a.p027d.p028a.p029a.p035f.C0395a;
import com.igexin.p016a.p027d.p028a.p029a.p035f.C0396b;
import com.igexin.p016a.p027d.p028a.p029a.p038i.C0401a;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;
import java.util.ArrayList;
import javax.microedition.midlet.MIDlet;
import javax.wireless.messaging.MessageConnection;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.d.a.a.a.h */
/* loaded from: classes.dex */
public class C0367h implements InterfaceC0272a {
    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public C0297b mo734a(JSONObject jSONObject) {
        if (C0384c.m1131a().m1141e() && jSONObject.has(Downloads.COLUMN_TITLE) && jSONObject.has(MessageConnection.TEXT_MESSAGE)) {
            try {
                C0377e c0377e = new C0377e();
                c0377e.m813b("popup");
                c0377e.mo811a(jSONObject.getString("actionid"));
                c0377e.m815c(jSONObject.getString("do"));
                c0377e.m1109d(jSONObject.getString(Downloads.COLUMN_TITLE));
                c0377e.m1111e(jSONObject.getString(MessageConnection.TEXT_MESSAGE));
                if (jSONObject.has("img")) {
                    c0377e.m1113f(jSONObject.getString("img"));
                }
                if (!jSONObject.has("buttons")) {
                    return c0377e;
                }
                ArrayList arrayList = new ArrayList();
                JSONArray jSONArray = jSONObject.getJSONArray("buttons");
                if (jSONArray.length() > 0) {
                    for (int i = 0; i < jSONArray.length(); i++) {
                        C0374b c0374b = new C0374b();
                        JSONObject jSONObject2 = jSONArray.getJSONObject(i);
                        c0374b.m1095a(jSONObject2.getString(MessageConnection.TEXT_MESSAGE));
                        c0374b.m1097b(jSONObject2.getString("do"));
                        arrayList.add(c0374b);
                    }
                }
                c0377e.m1107a(arrayList);
                return c0377e;
            } catch (JSONException e) {
            }
        }
        return null;
    }

    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public EnumC0295b mo735a(C0300e c0300e, C0297b c0297b) {
        C0377e c0377e = (C0377e) c0297b;
        String m1114g = c0377e.m1114g();
        if (m1114g != null && m1114g.startsWith(MIDlet.PROTOCOL_HTTP)) {
            String m1133a = C0384c.m1131a().m1133a(m1114g);
            if (m1133a.equals("")) {
                m1066a(m1114g, c0300e.m858d(), c0300e.m851b(), c0297b, 1);
                return EnumC0295b.wait;
            }
            c0377e.m1115g(m1133a);
        }
        return EnumC0295b.success;
    }

    /* renamed from: a */
    public void m1066a(String str, String str2, String str3, C0297b c0297b, int i) {
        C0395a c0395a = new C0395a(new C0396b(str, str2, c0297b, i, new C0368i(this, c0297b, str, str2, str3, i)));
        ((C0377e) c0297b).m1106a(((C0377e) c0297b).m1117i() + 1);
        C0472d.m1371c().m1445a((AbstractC0487d) c0395a, false, true);
    }

    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: b */
    public boolean mo736b(C0300e c0300e, C0297b c0297b) {
        C0342b.m1016a().m1019a(new C0401a(c0300e, (C0377e) c0297b));
        return true;
    }
}
