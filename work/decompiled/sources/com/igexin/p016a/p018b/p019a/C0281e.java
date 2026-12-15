package com.igexin.p016a.p018b.p019a;

import com.igexin.p016a.p017a.C0266h;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p047e.p050c.C0422a;
import com.igexin.p016a.p047e.p050c.C0424c;
import com.igexin.p016a.p052g.p054b.C0453c;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import com.igexin.p056b.p057a.p063d.AbstractC0487d;

/* renamed from: com.igexin.a.b.a.e */
/* loaded from: classes.dex */
public class C0281e extends AbstractC0271a {

    /* renamed from: a */
    private static final String f641a = C0266h.f589a;

    /* renamed from: a */
    private void m741a(String str, C0422a c0422a) {
        if (str != null) {
            String substring = str.substring("CDN".length(), str.length());
            if (!substring.contains("@")) {
                ActivityC0476a.m1406a(f641a, "------sdk analyzeCDNData stop, the cdnStr is wrong...");
                return;
            }
            String[] split = substring.split("\\@");
            String str2 = split[0];
            if (!split[1].contains("|")) {
                ActivityC0476a.m1406a(f641a, "------sdk analyzeCDNData stop, the cdnStr is wrong...");
                return;
            }
            String[] split2 = split[1].split("\\|");
            String str3 = split2[0];
            String str4 = split2[1];
            ActivityC0476a.m1406a(f641a, "------sdk analyzeCDNData msgId:" + str2 + " groupId:" + str3 + " cdnUrl:" + str4);
            if (str2 == null || str3 == null || str4 == null) {
                return;
            }
            C0300e c0300e = new C0300e();
            c0300e.m846a(C0343g.f843c);
            c0300e.m857c(str2);
            c0300e.m859d(str3);
            c0300e.m853b(str2);
            c0300e.m863f(C0343g.f844d);
            c0300e.m845a(1);
            C0282f.m743a().m757a(c0300e);
            C0282f.m743a().m761a(str4, c0422a, c0300e);
            ActivityC0476a.m1406a(f641a, "------sdk startCDNHttpTask start...");
        }
    }

    @Override // com.igexin.p016a.p018b.p019a.AbstractC0271a
    /* renamed from: a */
    public boolean mo732a(AbstractC0487d abstractC0487d) {
        return super.mo732a(abstractC0487d);
    }

    @Override // com.igexin.p016a.p018b.p019a.AbstractC0271a
    /* renamed from: a */
    public boolean mo733a(Object obj) {
        if (!(obj instanceof C0422a)) {
            return true;
        }
        C0422a c0422a = (C0422a) obj;
        if (c0422a.f1053c == null) {
            return true;
        }
        String str = (String) c0422a.f1053c;
        ActivityC0476a.m1406a(f641a, "------sdk CDNFormatedReceive cdnStr:" + str);
        if (!str.startsWith("RCV")) {
            if (!str.contains("CDN")) {
                return true;
            }
            m741a(str, c0422a);
            return true;
        }
        String substring = str.substring("RCV".length(), str.length());
        if (!C0343g.f837aa.containsKey(substring)) {
            return true;
        }
        C0424c c0424c = (C0424c) C0343g.f837aa.get(substring);
        C0343g.f837aa.remove(substring);
        if (c0424c == null) {
            return true;
        }
        C0453c m1261e = c0424c.m1261e();
        if (m1261e != null) {
            m1261e.m1436u();
        }
        ActivityC0476a.m1406a(f641a, "------sdk CDNFormatedReceive feedback sucessfully... RCV" + substring);
        ActivityC0476a.m1406a(f641a, "------sdk CDNFormatedReceive receiveMap removed " + substring);
        return true;
    }
}
