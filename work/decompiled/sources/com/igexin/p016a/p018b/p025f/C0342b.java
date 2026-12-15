package com.igexin.p016a.p018b.p025f;

import android.content.Intent;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.sdk.PushActivity;
import java.util.HashMap;
import java.util.Map;

/* renamed from: com.igexin.a.b.f.b */
/* loaded from: classes.dex */
public class C0342b {

    /* renamed from: b */
    private static C0342b f808b;

    /* renamed from: a */
    private Map f809a = new HashMap();

    /* renamed from: a */
    public static C0342b m1016a() {
        if (f808b == null) {
            f808b = new C0342b();
        }
        return f808b;
    }

    /* renamed from: d */
    private void m1017d(AbstractC0341a abstractC0341a) {
        if (abstractC0341a != null) {
            this.f809a.put(abstractC0341a.m1001a(), abstractC0341a);
        }
    }

    /* renamed from: a */
    public AbstractC0341a m1018a(Long l) {
        return (AbstractC0341a) this.f809a.get(l);
    }

    /* renamed from: a */
    public void m1019a(AbstractC0341a abstractC0341a) {
        if (abstractC0341a != null) {
            m1017d(abstractC0341a);
            Intent intent = new Intent(C0343g.f849i, (Class<?>) PushActivity.class);
            intent.putExtra("activityid", abstractC0341a.m1001a());
            intent.setFlags(268435456);
            C0343g.f849i.startActivity(intent);
        }
    }

    /* renamed from: b */
    public void m1020b(AbstractC0341a abstractC0341a) {
        if (abstractC0341a != null) {
            abstractC0341a.mo1015i();
            m1021c(abstractC0341a);
        }
    }

    /* renamed from: c */
    public void m1021c(AbstractC0341a abstractC0341a) {
        if (abstractC0341a != null) {
            this.f809a.remove(abstractC0341a.m1001a());
        }
    }
}
