package com.igexin.p056b.p057a.p059b.p060a.p061a;

import com.igexin.p056b.p057a.p059b.C0475g;
import com.igexin.p056b.p057a.p059b.InterfaceC0470b;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import com.igexin.p056b.p057a.p063d.p064a.InterfaceC0478a;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;

/* renamed from: com.igexin.b.a.b.a.a.d */
/* loaded from: classes.dex */
public final class C0466d implements InterfaceC0470b, InterfaceC0478a {

    /* renamed from: a */
    SocketChannel f1186a;

    /* renamed from: b */
    boolean f1187b;

    /* renamed from: c */
    long f1188c;

    /* renamed from: d */
    SelectionKey f1189d;

    /* renamed from: e */
    SelectionKey f1190e;

    /* renamed from: f */
    Selector f1191f;

    public C0466d(Selector selector) {
        this.f1191f = selector;
        System.setProperty("java.net.preferIPv6Addresses", "false");
    }

    /* renamed from: a */
    public void m1354a() {
        try {
            m1356a(false);
        } catch (Exception e) {
        }
        this.f1186a = null;
        this.f1191f = null;
    }

    /* renamed from: a */
    final void m1355a(Selector selector) {
        this.f1191f = selector;
    }

    /* JADX WARN: Finally extract failed */
    /* renamed from: a */
    public final void m1356a(boolean z) {
        if (z) {
            this.f1187b = true;
            return;
        }
        try {
            if (this.f1186a != null) {
                this.f1186a.close();
            }
            if (this.f1189d != null) {
                this.f1189d.cancel();
                this.f1189d.attach(null);
            }
            this.f1189d = null;
            if (this.f1190e != null) {
                this.f1190e.cancel();
                this.f1190e.attach(null);
            }
            this.f1190e = null;
        } catch (Throwable th) {
            if (this.f1189d != null) {
                this.f1189d.cancel();
                this.f1189d.attach(null);
            }
            this.f1189d = null;
            if (this.f1190e != null) {
                this.f1190e.cancel();
                this.f1190e.attach(null);
            }
            this.f1190e = null;
            throw th;
        }
    }

    /* renamed from: a */
    public final boolean m1357a(String str) {
        if (this.f1187b) {
            throw new IllegalStateException();
        }
        SocketChannel m1360c = m1360c();
        String[] m1397a = C0475g.m1397a(str);
        InetSocketAddress inetSocketAddress = new InetSocketAddress(m1397a[1], Integer.parseInt(m1397a[2]));
        this.f1189d = m1360c.register(this.f1191f, 8);
        this.f1188c = System.currentTimeMillis();
        m1360c.connect(inetSocketAddress);
        ActivityC0476a.m1405a("connected");
        Socket socket = m1360c.socket();
        InetAddress localAddress = socket.getLocalAddress();
        ActivityC0476a.m1405a("connecting|" + inetSocketAddress.getAddress().getHostAddress() + ":" + inetSocketAddress.getPort() + "|" + (localAddress != null ? localAddress.getHostAddress() : "0.0.0.0") + ":" + socket.getLocalPort());
        this.f1186a = m1360c;
        return true;
    }

    /* renamed from: b */
    final void m1358b(boolean z) {
        if (this.f1190e == null || !this.f1190e.isValid()) {
            return;
        }
        int interestOps = this.f1190e.interestOps();
        this.f1190e.interestOps(z ? interestOps | 4 : interestOps & (-5));
    }

    /* renamed from: b */
    public final boolean m1359b() {
        if (this.f1186a == null || this.f1187b) {
            return false;
        }
        return this.f1186a.isOpen() && (this.f1186a.isConnected() || this.f1186a.isConnectionPending());
    }

    /* renamed from: c */
    SocketChannel m1360c() {
        if (this.f1186a != null && this.f1186a.isOpen()) {
            return this.f1186a;
        }
        SocketChannel open = SocketChannel.open();
        open.configureBlocking(false);
        Socket socket = open.socket();
        socket.setTcpNoDelay(false);
        socket.setSoLinger(true, 0);
        socket.setSoTimeout(15000);
        return open;
    }
}
