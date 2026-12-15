package com.igexin.p016a.p027d.p028a.p029a.p030a;

import android.content.Intent;
import android.net.Uri;
import com.alipay.sdk.packet.AbstractC0194d;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.EnumC0295b;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a;
import com.igexin.p016a.p018b.p021b.C0297b;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0376d;
import javax.microedition.midlet.MIDlet;
import org.json.JSONObject;

/* renamed from: com.igexin.a.d.a.a.a.e */
/* loaded from: classes.dex */
public class C0364e implements InterfaceC0272a {
    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public C0297b mo734a(JSONObject jSONObject) {
        try {
            if (jSONObject.has("do") && jSONObject.has("actionid") && jSONObject.has(AbstractC0194d.f416p) && jSONObject.has("address") && C0343g.f848h && !jSONObject.getString("address").equals("")) {
                C0376d c0376d = new C0376d();
                c0376d.m813b("dial");
                c0376d.mo811a(jSONObject.getString("actionid"));
                c0376d.m815c(jSONObject.getString("do"));
                c0376d.m1105d(jSONObject.getString("address"));
                return c0376d;
            }
        } catch (Exception e) {
        }
        return null;
    }

    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: a */
    public EnumC0295b mo735a(C0300e c0300e, C0297b c0297b) {
        return EnumC0295b.success;
    }

    @Override // com.igexin.p016a.p018b.p019a.p020a.InterfaceC0272a
    /* renamed from: b */
    public boolean mo736b(C0300e c0300e, C0297b c0297b) {
        try {
            Intent intent = new Intent("android.intent.action.CALL", Uri.parse(MIDlet.PROTOCOL_PHONE + ((C0376d) c0297b).m1104d()));
            intent.setFlags(268435456);
            C0343g.f849i.startActivity(intent);
            if (c0297b.m814c().equals("")) {
                return true;
            }
            C0282f.m743a().m769a(c0300e.m858d(), c0300e.m851b(), c0297b.m814c());
            return true;
        } catch (SecurityException e) {
            return true;
        }
    }
}
