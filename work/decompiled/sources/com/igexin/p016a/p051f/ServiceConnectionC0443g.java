package com.igexin.p016a.p051f;

import android.content.ServiceConnection;

/* renamed from: com.igexin.a.f.g */
/* loaded from: classes.dex */
class ServiceConnectionC0443g implements ServiceConnection {

    /* renamed from: a */
    final /* synthetic */ C0439c f1137a;

    ServiceConnectionC0443g(C0439c c0439c) {
        this.f1137a = c0439c;
    }

    /* JADX WARN: Code restructure failed: missing block: B:3:0x000a, code lost:
    
        r1 = r8.f1137a.m1283a(r8);
     */
    @Override // android.content.ServiceConnection
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void onServiceConnected(android.content.ComponentName r9, android.os.IBinder r10) {
        /*
            r8 = this;
            com.igexin.a.f.c r1 = r8.f1137a
            com.igexin.a.b.d r1 = com.igexin.p016a.p051f.C0439c.m1287b(r1)
            com.igexin.a.b.d r2 = com.igexin.p016a.p018b.EnumC0315d.active
            if (r1 != r2) goto L5a
            com.igexin.a.f.c r1 = r8.f1137a
            java.lang.String r1 = com.igexin.p016a.p051f.C0439c.m1284a(r1, r8)
            if (r1 == 0) goto L5a
            com.igexin.a.f.c r2 = r8.f1137a
            java.util.Map r2 = com.igexin.p016a.p051f.C0439c.m1295e(r2)
            java.lang.Object r1 = r2.get(r1)
            r0 = r1
            com.igexin.a.f.b r0 = (com.igexin.p016a.p051f.C0438b) r0
            r7 = r0
            com.igexin.sdk.aidl.IGexinMsgService r1 = com.igexin.sdk.aidl.AbstractBinderC0537c.m1658a(r10)     // Catch: java.lang.Exception -> L67
            r7.m1274a(r1)     // Catch: java.lang.Exception -> L67
            com.igexin.a.f.c r1 = r8.f1137a     // Catch: java.lang.Exception -> L67
            java.util.Map r1 = com.igexin.p016a.p051f.C0439c.m1295e(r1)     // Catch: java.lang.Exception -> L67
            java.lang.String r2 = r7.m1281e()     // Catch: java.lang.Exception -> L67
            r1.put(r2, r7)     // Catch: java.lang.Exception -> L67
            com.igexin.sdk.aidl.IGexinMsgService r1 = r7.m1278c()     // Catch: java.lang.Exception -> L67
            java.lang.String r2 = r7.m1272a()     // Catch: java.lang.Exception -> L67
            java.lang.String r3 = r7.m1276b()     // Catch: java.lang.Exception -> L67
            java.lang.String r4 = r7.m1281e()     // Catch: java.lang.Exception -> L67
            r5 = 0
            int r1 = r1.onASNLConnected(r2, r3, r4, r5)     // Catch: java.lang.Exception -> L67
            r2 = -1
            if (r1 != r2) goto L5b
            com.igexin.a.f.c r1 = r8.f1137a     // Catch: java.lang.Exception -> L67
            java.util.Map r1 = com.igexin.p016a.p051f.C0439c.m1295e(r1)     // Catch: java.lang.Exception -> L67
            java.lang.String r2 = r7.m1281e()     // Catch: java.lang.Exception -> L67
            r1.remove(r2)     // Catch: java.lang.Exception -> L67
        L5a:
            return
        L5b:
            boolean r1 = com.igexin.p016a.p018b.C0343g.f854n     // Catch: java.lang.Exception -> L67
            if (r1 == 0) goto L5a
            com.igexin.sdk.aidl.IGexinMsgService r1 = r7.m1278c()     // Catch: java.lang.Exception -> L67
            r1.onASNLNetworkConnected()     // Catch: java.lang.Exception -> L67
            goto L5a
        L67:
            r1 = move-exception
            com.igexin.a.f.c r1 = r8.f1137a
            java.util.Map r1 = com.igexin.p016a.p051f.C0439c.m1295e(r1)
            java.lang.String r2 = r7.m1281e()
            r1.remove(r2)
            goto L5a
        */
        throw new UnsupportedOperationException("Method not decompiled: com.igexin.p016a.p051f.ServiceConnectionC0443g.onServiceConnected(android.content.ComponentName, android.os.IBinder):void");
    }

    /* JADX WARN: Code restructure failed: missing block: B:3:0x000c, code lost:
    
        r1 = r9.f1137a.m1283a(r9);
     */
    @Override // android.content.ServiceConnection
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void onServiceDisconnected(android.content.ComponentName r10) {
        /*
            r9 = this;
            java.lang.String r8 = "S-"
            com.igexin.a.f.c r0 = r9.f1137a
            com.igexin.a.b.d r0 = com.igexin.p016a.p051f.C0439c.m1287b(r0)
            com.igexin.a.b.d r1 = com.igexin.p016a.p018b.EnumC0315d.active
            if (r0 != r1) goto L94
            com.igexin.a.f.c r0 = r9.f1137a
            java.lang.String r1 = com.igexin.p016a.p051f.C0439c.m1284a(r0, r9)
            if (r1 == 0) goto L94
            com.igexin.a.f.c r0 = r9.f1137a
            java.util.Map r0 = com.igexin.p016a.p051f.C0439c.m1295e(r0)
            java.lang.Object r0 = r0.get(r1)
            com.igexin.a.f.b r0 = (com.igexin.p016a.p051f.C0438b) r0
            com.igexin.a.f.c r2 = r9.f1137a
            java.util.Map r2 = com.igexin.p016a.p051f.C0439c.m1295e(r2)
            r2.remove(r1)
            com.igexin.a.f.c r1 = r9.f1137a
            java.lang.String r0 = r0.m1281e()
            java.util.List r1 = com.igexin.p016a.p051f.C0439c.m1285a(r1, r0)
            int r0 = r1.size()
            if (r0 == 0) goto L94
            r0 = 0
            r2 = r0
        L3b:
            int r0 = r1.size()
            if (r2 >= r0) goto L94
            java.lang.Object r0 = r1.get(r2)
            java.lang.String r0 = (java.lang.String) r0
            java.lang.String r3 = "S-"
            boolean r3 = r0.startsWith(r8)
            if (r3 == 0) goto L87
            com.igexin.a.e.c.l r3 = new com.igexin.a.e.c.l
            r3.<init>()
            r4 = 2
            java.lang.String r4 = r0.substring(r4)
            java.lang.Long r4 = java.lang.Long.valueOf(r4)
            long r4 = r4.longValue()
            r3.f1103a = r4
            com.igexin.a.b.f r4 = com.igexin.p016a.p018b.C0340f.m977a()
            com.igexin.a.f.j r4 = r4.m992f()
            java.lang.StringBuilder r5 = new java.lang.StringBuilder
            r5.<init>()
            java.lang.String r6 = "S-"
            java.lang.StringBuilder r5 = r5.append(r8)
            long r6 = r3.f1103a
            java.lang.String r6 = java.lang.String.valueOf(r6)
            java.lang.StringBuilder r5 = r5.append(r6)
            java.lang.String r5 = r5.toString()
            r4.m1320a(r5, r3)
        L87:
            com.igexin.a.f.c r3 = r9.f1137a
            java.util.Map r3 = com.igexin.p016a.p051f.C0439c.m1296f(r3)
            r3.remove(r0)
            int r0 = r2 + 1
            r2 = r0
            goto L3b
        L94:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.igexin.p016a.p051f.ServiceConnectionC0443g.onServiceDisconnected(android.content.ComponentName):void");
    }
}
