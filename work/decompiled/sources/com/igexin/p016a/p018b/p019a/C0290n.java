package com.igexin.p016a.p018b.p019a;

import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.C0340f;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.p023d.C0329n;
import com.igexin.p016a.p018b.p023d.C0332q;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* renamed from: com.igexin.a.b.a.n */
/* loaded from: classes.dex */
public class C0290n extends AbstractC0278b {

    /* renamed from: a */
    private static final String f652a = C0266h.f589a;

    @Override // com.igexin.p016a.p018b.p019a.AbstractC0278b
    /* renamed from: a */
    public boolean mo740a(Object obj, JSONObject jSONObject) {
        long j;
        try {
            if (!jSONObject.has("action") || !jSONObject.getString("action").equals("redirect_server")) {
                return true;
            }
            String string = jSONObject.getString("delay");
            ArrayList arrayList = new ArrayList();
            JSONArray jSONArray = jSONObject.getJSONArray("address_list");
            for (int i = 0; i < jSONArray.length(); i++) {
                String string2 = jSONArray.getString(i);
                int indexOf = string2.indexOf(44);
                if (indexOf > 0) {
                    String substring = string2.substring(0, indexOf);
                    String substring2 = string2.substring(indexOf + 1);
                    long currentTimeMillis = System.currentTimeMillis();
                    if (substring2 != null) {
                        try {
                            long parseLong = Long.parseLong(substring2);
                            C0332q c0332q = new C0332q();
                            c0332q.f781a = "socket://" + substring;
                            c0332q.f782b = (parseLong * 1000) + currentTimeMillis;
                            arrayList.add(c0332q);
                        } catch (NumberFormatException e) {
                        }
                    }
                }
            }
            try {
                j = Long.parseLong(string) * 1000;
            } catch (NumberFormatException e2) {
                j = 0;
            }
            if (j >= 0) {
                C0343g.f814E = j;
            }
            C0329n.m961a(arrayList);
            C0340f.m977a().m994h().m785e();
            return true;
        } catch (JSONException e3) {
            return true;
        }
    }
}
