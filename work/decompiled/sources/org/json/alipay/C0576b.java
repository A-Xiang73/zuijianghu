package org.json.alipay;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;

/* renamed from: org.json.alipay.b */
/* loaded from: classes.dex */
public class C0576b {

    /* renamed from: a */
    private ArrayList f1718a;

    public C0576b() {
        this.f1718a = new ArrayList();
    }

    public C0576b(Object obj) {
        this();
        if (!obj.getClass().isArray()) {
            throw new C0575a("JSONArray initial value should be a string or collection or array.");
        }
        int length = Array.getLength(obj);
        for (int i = 0; i < length; i++) {
            this.f1718a.add(Array.get(obj, i));
        }
    }

    public C0576b(String str) {
        this(new C0578d(str));
    }

    public C0576b(Collection collection) {
        this.f1718a = collection == null ? new ArrayList() : new ArrayList(collection);
    }

    /*  JADX ERROR: JadxRuntimeException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxRuntimeException: Failed to find switch 'out' block (already processed)
        	at jadx.core.dex.visitors.regions.maker.SwitchRegionMaker.calcSwitchOut(SwitchRegionMaker.java:202)
        	at jadx.core.dex.visitors.regions.maker.SwitchRegionMaker.process(SwitchRegionMaker.java:61)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:115)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:69)
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.makeEndlessLoop(LoopRegionMaker.java:281)
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.process(LoopRegionMaker.java:64)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:92)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:69)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:100)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:109)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:69)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeMthRegion(RegionMaker.java:49)
        	at jadx.core.dex.visitors.regions.RegionMakerVisitor.visit(RegionMakerVisitor.java:25)
        */
    public C0576b(org.json.alipay.C0578d r5) {
        /*
            r4 = this;
            r3 = 93
            r4.<init>()
            char r0 = r5.m1673c()
            r1 = 91
            if (r0 != r1) goto L15
            r0 = r3
        Le:
            char r1 = r5.m1673c()
            if (r1 != r3) goto L23
        L14:
            return
        L15:
            r1 = 40
            if (r0 != r1) goto L1c
            r0 = 41
            goto Le
        L1c:
            java.lang.String r0 = "A JSONArray text must start with '['"
            org.json.alipay.a r0 = r5.m1670a(r0)
            throw r0
        L23:
            r5.m1671a()
        L26:
            char r1 = r5.m1673c()
            r2 = 44
            if (r1 != r2) goto L45
            r5.m1671a()
            java.util.ArrayList r1 = r4.f1718a
            r2 = 0
            r1.add(r2)
        L37:
            char r1 = r5.m1673c()
            switch(r1) {
                case 41: goto L5c;
                case 44: goto L52;
                case 59: goto L52;
                case 93: goto L5c;
                default: goto L3e;
            }
        L3e:
            java.lang.String r0 = "Expected a ',' or ']'"
            org.json.alipay.a r0 = r5.m1670a(r0)
            throw r0
        L45:
            r5.m1671a()
            java.util.ArrayList r1 = r4.f1718a
            java.lang.Object r2 = r5.m1674d()
            r1.add(r2)
            goto L37
        L52:
            char r1 = r5.m1673c()
            if (r1 == r3) goto L14
            r5.m1671a()
            goto L26
        L5c:
            if (r0 == r1) goto L14
            java.lang.StringBuilder r1 = new java.lang.StringBuilder
            java.lang.String r2 = "Expected a '"
            r1.<init>(r2)
            java.lang.Character r2 = new java.lang.Character
            r2.<init>(r0)
            java.lang.StringBuilder r0 = r1.append(r2)
            java.lang.String r1 = "'"
            java.lang.StringBuilder r0 = r0.append(r1)
            java.lang.String r0 = r0.toString()
            org.json.alipay.a r0 = r5.m1670a(r0)
            throw r0
        */
        throw new UnsupportedOperationException("Method not decompiled: org.json.alipay.C0576b.<init>(org.json.alipay.d):void");
    }

    /* renamed from: a */
    private String m1660a(String str) {
        int size = this.f1718a.size();
        StringBuffer stringBuffer = new StringBuffer();
        for (int i = 0; i < size; i++) {
            if (i > 0) {
                stringBuffer.append(str);
            }
            stringBuffer.append(C0577c.m1663a(this.f1718a.get(i)));
        }
        return stringBuffer.toString();
    }

    /* renamed from: a */
    public final int m1661a() {
        return this.f1718a.size();
    }

    /* renamed from: a */
    public final Object m1662a(int i) {
        Object obj = (i < 0 || i >= this.f1718a.size()) ? null : this.f1718a.get(i);
        if (obj == null) {
            throw new C0575a("JSONArray[" + i + "] not found.");
        }
        return obj;
    }

    public String toString() {
        try {
            return "[" + m1660a(",") + ']';
        } catch (Exception e) {
            return null;
        }
    }
}
