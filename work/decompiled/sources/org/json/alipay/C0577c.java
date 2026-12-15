package org.json.alipay;

import com.t4game.UtilString;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/* renamed from: org.json.alipay.c */
/* loaded from: classes.dex */
public class C0577c {

    /* renamed from: a */
    public static final Object f1719a = new a(0);

    /* renamed from: b */
    private Map f1720b;

    /* renamed from: org.json.alipay.c$a */
    private static final class a {
        private a() {
        }

        /* synthetic */ a(byte b) {
            this();
        }

        protected final Object clone() {
            return this;
        }

        public final boolean equals(Object obj) {
            return obj == null || obj == this;
        }

        public final String toString() {
            return "null";
        }
    }

    public C0577c() {
        this.f1720b = new HashMap();
    }

    public C0577c(String str) {
        this(new C0578d(str));
    }

    public C0577c(Map map) {
        this.f1720b = map == null ? new HashMap() : map;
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
    public C0577c(org.json.alipay.C0578d r4) {
        /*
            r3 = this;
            r3.<init>()
            char r0 = r4.m1673c()
            r1 = 123(0x7b, float:1.72E-43)
            if (r0 == r1) goto L15
            java.lang.String r0 = "A JSONObject text must begin with '{'"
            org.json.alipay.a r0 = r4.m1670a(r0)
            throw r0
        L12:
            r4.m1671a()
        L15:
            char r0 = r4.m1673c()
            switch(r0) {
                case 0: goto L48;
                case 125: goto L80;
                default: goto L1c;
            }
        L1c:
            r4.m1671a()
            java.lang.Object r0 = r4.m1674d()
            java.lang.String r0 = r0.toString()
            char r1 = r4.m1673c()
            r2 = 61
            if (r1 != r2) goto L4f
            char r1 = r4.m1672b()
            r2 = 62
            if (r1 == r2) goto L3a
            r4.m1671a()
        L3a:
            java.lang.Object r1 = r4.m1674d()
            if (r0 != 0) goto L5a
            org.json.alipay.a r0 = new org.json.alipay.a
            java.lang.String r1 = "Null key."
            r0.<init>(r1)
            throw r0
        L48:
            java.lang.String r0 = "A JSONObject text must end with '}'"
            org.json.alipay.a r0 = r4.m1670a(r0)
            throw r0
        L4f:
            r2 = 58
            if (r1 == r2) goto L3a
            java.lang.String r0 = "Expected a ':' after a key"
            org.json.alipay.a r0 = r4.m1670a(r0)
            throw r0
        L5a:
            if (r1 == 0) goto L72
            m1664b(r1)
            java.util.Map r2 = r3.f1720b
            r2.put(r0, r1)
        L64:
            char r0 = r4.m1673c()
            switch(r0) {
                case 44: goto L78;
                case 59: goto L78;
                case 125: goto L80;
                default: goto L6b;
            }
        L6b:
            java.lang.String r0 = "Expected a ',' or '}'"
            org.json.alipay.a r0 = r4.m1670a(r0)
            throw r0
        L72:
            java.util.Map r1 = r3.f1720b
            r1.remove(r0)
            goto L64
        L78:
            char r0 = r4.m1673c()
            r1 = 125(0x7d, float:1.75E-43)
            if (r0 != r1) goto L12
        L80:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: org.json.alipay.C0577c.<init>(org.json.alipay.d):void");
    }

    /* renamed from: a */
    static String m1663a(Object obj) {
        if (obj == null || obj.equals(null)) {
            return "null";
        }
        if (!(obj instanceof Number)) {
            return ((obj instanceof Boolean) || (obj instanceof C0577c) || (obj instanceof C0576b)) ? obj.toString() : obj instanceof Map ? new C0577c((Map) obj).toString() : obj instanceof Collection ? new C0576b((Collection) obj).toString() : obj.getClass().isArray() ? new C0576b(obj).toString() : m1665c(obj.toString());
        }
        Number number = (Number) obj;
        if (number == null) {
            throw new C0575a("Null pointer");
        }
        m1664b(number);
        String obj2 = number.toString();
        if (obj2.indexOf(46) <= 0 || obj2.indexOf(MessageCommands.NPC_FUNCTION_GANG_DEMOTION_MESSAGE) >= 0 || obj2.indexOf(69) >= 0) {
            return obj2;
        }
        while (obj2.endsWith("0")) {
            obj2 = obj2.substring(0, obj2.length() - 1);
        }
        return obj2.endsWith(".") ? obj2.substring(0, obj2.length() - 1) : obj2;
    }

    /* renamed from: b */
    private static void m1664b(Object obj) {
        if (obj != null) {
            if (obj instanceof Double) {
                if (((Double) obj).isInfinite() || ((Double) obj).isNaN()) {
                    throw new C0575a("JSON does not allow non-finite numbers.");
                }
            } else if (obj instanceof Float) {
                if (((Float) obj).isInfinite() || ((Float) obj).isNaN()) {
                    throw new C0575a("JSON does not allow non-finite numbers.");
                }
            }
        }
    }

    /* renamed from: c */
    public static String m1665c(String str) {
        char c = 0;
        if (str == null || str.length() == 0) {
            return "\"\"";
        }
        int length = str.length();
        StringBuffer stringBuffer = new StringBuffer(length + 4);
        stringBuffer.append('\"');
        int i = 0;
        while (i < length) {
            char charAt = str.charAt(i);
            switch (charAt) {
                case '\b':
                    stringBuffer.append("\\b");
                    break;
                case '\t':
                    stringBuffer.append("\\t");
                    break;
                case '\n':
                    stringBuffer.append("\\n");
                    break;
                case '\f':
                    stringBuffer.append("\\f");
                    break;
                case '\r':
                    stringBuffer.append("\\r");
                    break;
                case '\"':
                case MessageCommands.NPC_FUNCTION_GET_BONUS_MESSAGE /* 92 */:
                    stringBuffer.append('\\');
                    stringBuffer.append(charAt);
                    break;
                case MessageCommands.FRIENDS_ONLINE_INFORM_MESSAGE /* 47 */:
                    if (c == '<') {
                        stringBuffer.append('\\');
                    }
                    stringBuffer.append(charAt);
                    break;
                default:
                    if (charAt >= ' ' && ((charAt < 128 || charAt >= 160) && (charAt < 8192 || charAt >= 8448))) {
                        stringBuffer.append(charAt);
                        break;
                    } else {
                        String str2 = "000" + Integer.toHexString(charAt);
                        stringBuffer.append("\\u" + str2.substring(str2.length() - 4));
                        break;
                    }
                    break;
            }
            i++;
            c = charAt;
        }
        stringBuffer.append('\"');
        return stringBuffer.toString();
    }

    /* renamed from: a */
    public final Object m1666a(String str) {
        Object obj = str == null ? null : this.f1720b.get(str);
        if (obj == null) {
            throw new C0575a("JSONObject[" + m1665c(str) + "] not found.");
        }
        return obj;
    }

    /* renamed from: a */
    public final Iterator m1667a() {
        return this.f1720b.keySet().iterator();
    }

    /* renamed from: b */
    public final boolean m1668b(String str) {
        return this.f1720b.containsKey(str);
    }

    public String toString() {
        try {
            Iterator m1667a = m1667a();
            StringBuffer stringBuffer = new StringBuffer("{");
            while (m1667a.hasNext()) {
                if (stringBuffer.length() > 1) {
                    stringBuffer.append(UtilString.f1692CL);
                }
                Object next = m1667a.next();
                stringBuffer.append(m1665c(next.toString()));
                stringBuffer.append(':');
                stringBuffer.append(m1663a(this.f1720b.get(next)));
            }
            stringBuffer.append('}');
            return stringBuffer.toString();
        } catch (Exception e) {
            return null;
        }
    }
}
