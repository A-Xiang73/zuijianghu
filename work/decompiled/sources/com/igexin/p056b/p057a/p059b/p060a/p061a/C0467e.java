package com.igexin.p056b.p057a.p059b.p060a.p061a;

import android.os.PowerManager;
import com.igexin.p056b.p057a.p059b.AbstractC0471c;
import com.igexin.p056b.p057a.p059b.AbstractC0474f;
import com.igexin.p056b.p057a.p059b.C0472d;
import com.igexin.p056b.p057a.p059b.C0473e;
import com.igexin.p056b.p057a.p059b.InterfaceC0470b;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import com.igexin.p056b.p057a.p063d.C0488e;
import java.io.EOFException;
import java.io.IOException;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/* renamed from: com.igexin.b.a.b.a.a.e */
/* loaded from: classes.dex */
public final class C0467e extends AbstractC0474f {

    /* renamed from: l */
    static volatile C0467e f1192l;

    /* renamed from: e */
    Selector f1193e;

    /* renamed from: f */
    Selector f1194f;

    /* renamed from: g */
    AtomicBoolean f1195g;

    /* renamed from: h */
    AtomicBoolean f1196h;

    /* renamed from: i */
    volatile boolean f1197i;

    /* renamed from: j */
    final long f1198j;

    /* renamed from: k */
    int f1199k;

    /* renamed from: m */
    volatile long f1200m;

    /* renamed from: n */
    volatile long f1201n;

    /* renamed from: o */
    volatile long f1202o;

    /* renamed from: p */
    ConcurrentLinkedQueue f1203p;

    /* renamed from: q */
    List f1204q;

    /* renamed from: r */
    C0466d f1205r;

    /* renamed from: s */
    ByteBuffer f1206s;

    /* renamed from: t */
    boolean f1207t;

    /* renamed from: u */
    int f1208u;

    /* renamed from: v */
    final Comparator f1209v;

    public C0467e(int i, String str, AbstractC0471c abstractC0471c) {
        super(i, str, abstractC0471c);
        this.f1198j = 15000L;
        this.f1209v = new C0468f(this);
        this.f1195g = new AtomicBoolean(false);
        this.f1196h = new AtomicBoolean(true);
        this.f1203p = new ConcurrentLinkedQueue();
        this.f1204q = new ArrayList(16);
        this.f1206s = ByteBuffer.allocate(61440);
    }

    /* renamed from: a */
    public static C0467e m1361a(String str, AbstractC0471c abstractC0471c) {
        if (f1192l == null || f1192l.f1258F || f1192l.f1277x) {
            C0467e c0467e = new C0467e(-2047, str, abstractC0471c);
            f1192l = c0467e;
            return c0467e;
        }
        if (f1192l.f1228a.equals(str)) {
            return f1192l;
        }
        throw new IllegalArgumentException();
    }

    /* renamed from: h */
    public static C0467e m1362h() {
        return f1192l;
    }

    /* renamed from: a */
    final void m1363a(SocketChannel socketChannel) {
        int read;
        do {
            try {
                read = socketChannel.read(this.f1206s);
                if (read < 0) {
                    ActivityC0476a.m1405a("socketread|-1|");
                    this.f1208u++;
                    if (this.f1208u > 20) {
                        this.f1208u = 0;
                        throw new EOFException("NioConnection Read EOF!");
                    }
                    return;
                }
                if (read == 0) {
                    ActivityC0476a.m1405a("socketread|0|");
                    return;
                }
                this.f1207t = true;
                this.f1206s.flip();
                int remaining = this.f1206s.remaining();
                if (C0472d.f1218f) {
                    C0472d.m1371c().f1223d += remaining;
                } else {
                    C0472d.m1371c().f1221b += remaining;
                }
                if (this.f1229b != null) {
                    this.f1229b.mo1240c(this, this.f1231d, this.f1206s);
                }
                this.f1206s.clear();
            } catch (EOFException e) {
                ActivityC0476a.m1405a("exceptionsocketread|" + e.getMessage());
                throw e;
            } catch (Exception e2) {
                ActivityC0476a.m1405a("exceptionsocketread|" + e2.getMessage());
                throw new ClosedChannelException();
            }
        } while (read > 0);
    }

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public final int mo968a_() {
        return -2047;
    }

    /* renamed from: b */
    final long m1364b(SocketChannel socketChannel) {
        ByteBuffer byteBuffer;
        int i;
        int i2;
        if (this.f1203p.isEmpty()) {
            return -1L;
        }
        try {
            long currentTimeMillis = System.currentTimeMillis();
            int i3 = 0;
            loop0: while (true) {
                C0469g c0469g = (C0469g) this.f1203p.peek();
                c0469g.f1231d = this.f1231d;
                if (c0469g.f1212f != null) {
                    byteBuffer = c0469g.f1212f;
                    i = i3;
                    i2 = 0;
                } else {
                    ByteBuffer wrap = ByteBuffer.wrap((byte[]) this.f1229b.m1370d(c0469g, this.f1231d, c0469g.f1230c));
                    c0469g.f1212f = wrap;
                    byteBuffer = wrap;
                    i = i3;
                    i2 = 0;
                }
                while (byteBuffer.hasRemaining()) {
                    try {
                        i = socketChannel.write(byteBuffer);
                    } catch (IOException e) {
                        i = -1;
                    } catch (Exception e2) {
                    }
                    if (i <= 0) {
                        if (i >= 0) {
                            if (i != 0) {
                                break loop0;
                            }
                            int i4 = i2 + 1;
                            if (i2 >= 140) {
                                break loop0;
                            }
                            wait(200L);
                            i2 = i4;
                        } else {
                            throw new ClosedChannelException();
                        }
                    } else if (C0472d.f1218f) {
                        C0472d.m1371c().f1224e += i;
                    } else {
                        C0472d.m1371c().f1222c += i;
                    }
                }
                C0469g c0469g2 = (C0469g) this.f1203p.poll();
                if (c0469g2.f1263K <= 0 || c0469g2.f1268P == null) {
                    c0469g2.m1431p();
                    C0472d.m1371c().m1446a(c0469g2);
                } else {
                    c0469g2.m1425a(currentTimeMillis);
                    this.f1204q.add(c0469g2);
                    Collections.sort(this.f1204q, this.f1209v);
                }
                if (this.f1203p.isEmpty()) {
                    return this.f1204q.isEmpty() ? -1L : TimeUnit.SECONDS.toMillis(((C0469g) this.f1204q.get(0)).f1263K);
                }
                i3 = i;
            }
            throw new SocketTimeoutException("write data error!");
        } finally {
            this.f1205r.m1358b(!this.f1203p.isEmpty());
        }
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: b */
    public void mo1046b() {
        PowerManager.WakeLock m;
        int select;
        boolean z;
        super.mo1046b();
        if (this.f1231d == null) {
            try {
                if (m1428m() != null) {
                    m1428m().release();
                }
                m1365g();
                if (m != null) {
                    return;
                } else {
                    return;
                }
            } finally {
                if (m1428m() != null) {
                    m1428m().acquire();
                }
            }
        }
        if (this.f1195g.get() || this.f1205r.f1187b) {
            if (this.f1195g.get()) {
                C0464b c0464b = new C0464b();
                c0464b.f1184a = 1;
                C0472d.m1371c().m1446a(c0464b);
            }
            throw new ClosedChannelException();
        }
        if (!this.f1203p.isEmpty()) {
            this.f1205r.m1358b(true);
        }
        if (this.f1200m < 0) {
            this.f1200m = 0L;
        }
        this.f1201n = System.currentTimeMillis();
        this.f1196h.set(false);
        try {
            if (m1428m() != null) {
                ActivityC0476a.m1405a("wakelock|niosockettask|off");
                m1428m().release();
            }
            if (this.f1200m > 0) {
                f1252Q.m1447b(this.f1201n + this.f1200m + C0488e.f1281z);
                select = this.f1193e.select(this.f1200m);
                f1252Q.m1448f();
            } else {
                select = this.f1193e.select();
            }
            this.f1200m = -1L;
            this.f1202o = System.currentTimeMillis() - this.f1201n;
            if (this.f1202o >= 30 || select != 0) {
                this.f1199k = 0;
            } else {
                this.f1199k++;
                Thread.yield();
                if (this.f1199k > 59) {
                    ActivityC0476a.m1405a("exceptionrebuildselector");
                    this.f1194f = Selector.open();
                    for (SelectionKey selectionKey : this.f1193e.keys()) {
                        if (!selectionKey.isValid() || selectionKey.interestOps() == 0) {
                            selectionKey.cancel();
                        } else {
                            this.f1205r.f1190e = this.f1205r.f1186a.register(this.f1194f, selectionKey.interestOps(), selectionKey.attachment());
                        }
                    }
                    this.f1199k = 0;
                    this.f1193e.selectNow();
                    this.f1193e.close();
                    this.f1193e = this.f1194f;
                    return;
                }
            }
            if (select > 0) {
                this.f1207t = false;
                Set<SelectionKey> selectedKeys = this.f1193e.selectedKeys();
                for (SelectionKey selectionKey2 : selectedKeys) {
                    selectedKeys.remove(selectionKey2);
                    if (selectionKey2.isValid() && selectionKey2.isWritable()) {
                        this.f1200m = m1364b((SocketChannel) selectionKey2.channel());
                    }
                    if (selectionKey2.isValid() && selectionKey2.isReadable()) {
                        m1363a((SocketChannel) selectionKey2.channel());
                    }
                }
                return;
            }
            if (this.f1204q.isEmpty()) {
                return;
            }
            long currentTimeMillis = System.currentTimeMillis();
            Iterator it = this.f1204q.iterator();
            boolean z2 = false;
            while (it.hasNext()) {
                C0469g c0469g = (C0469g) it.next();
                if (c0469g.f1268P != null) {
                    if (!c0469g.f1268P.mo1413b()) {
                        c0469g.m1431p();
                        z = z2;
                    } else if (this.f1207t || z2) {
                        c0469g.m1431p();
                        c0469g.f1268P.mo1248b(c0469g);
                        z = z2;
                    } else if (c0469g.f1268P.mo1411a(currentTimeMillis, c0469g)) {
                        c0469g.m1431p();
                        c0469g.f1268P.mo1247a(c0469g);
                        z = true;
                    } else {
                        long mo1412b = c0469g.f1268P.mo1412b(currentTimeMillis, c0469g);
                        if (this.f1200m < 0 || this.f1200m < mo1412b) {
                            this.f1200m = mo1412b;
                        }
                    }
                    it.remove();
                    z2 = z;
                } else {
                    c0469g.m1431p();
                    it.remove();
                }
            }
            if (z2) {
                throw new SocketTimeoutException("SocketTask do timeOut!");
            }
        } finally {
            if (m1428m() != null) {
                m1428m().acquire();
                ActivityC0476a.m1405a("wakelock|niosockettask|on");
            }
        }
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: d */
    public final void mo1048d() {
        super.mo1048d();
        this.f1279z = true;
        this.f1253A = true;
        this.f1272U = true;
    }

    @Override // com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: e */
    protected void mo1049e() {
    }

    @Override // com.igexin.p056b.p057a.p059b.AbstractC0474f, com.igexin.p056b.p057a.p063d.AbstractC0487d
    /* renamed from: f */
    public void mo1187f() {
        try {
            this.f1205r.m1354a();
        } catch (Exception e) {
        }
        if (this.f1193e != null) {
            try {
                this.f1193e.selectNow();
                this.f1193e.close();
            } catch (Exception e2) {
            }
        }
        this.f1193e = null;
        this.f1195g = null;
        if (!this.f1203p.isEmpty()) {
            Iterator it = this.f1203p.iterator();
            while (it.hasNext()) {
                C0469g c0469g = (C0469g) it.next();
                c0469g.m1431p();
                C0472d.m1371c().m1446a(c0469g);
            }
            this.f1203p.clear();
        }
        this.f1203p = null;
        if (!this.f1204q.isEmpty()) {
            for (C0469g c0469g2 : this.f1204q) {
                c0469g2.m1431p();
                C0472d.m1371c().m1446a(c0469g2);
            }
            this.f1204q.clear();
        }
        this.f1206s.clear();
        this.f1206s = null;
        this.f1196h = null;
        this.f1195g = null;
        if (f1192l == this) {
            f1192l = null;
        }
        super.mo1187f();
    }

    /* renamed from: g */
    final void m1365g() {
        if (this.f1193e == null) {
            this.f1193e = Selector.open();
        }
        if (this.f1205r == null) {
            this.f1205r = new C0466d(this.f1193e);
        }
        if (!this.f1205r.m1359b()) {
            this.f1205r.m1357a(this.f1228a);
        }
        if (this.f1195g.get()) {
            C0464b c0464b = new C0464b();
            c0464b.f1184a = 2;
            C0472d.m1371c().m1446a(c0464b);
            throw new ClosedChannelException();
        }
        if (this.f1193e.select(15000L) <= 0) {
            throw new SocketTimeoutException();
        }
        Set<SelectionKey> selectedKeys = this.f1193e.selectedKeys();
        for (SelectionKey selectionKey : selectedKeys) {
            selectedKeys.remove(selectionKey);
            if (selectionKey.isValid() && selectionKey.isConnectable()) {
                SocketChannel socketChannel = (SocketChannel) selectionKey.channel();
                if (socketChannel.finishConnect()) {
                    this.f1197i = true;
                    this.f1231d = new C0473e();
                    this.f1231d.m1384a((InterfaceC0470b) this.f1205r);
                    Socket socket = socketChannel.socket();
                    ActivityC0476a.m1405a("connected|" + (socket.getInetAddress() != null ? socketChannel.socket().getInetAddress().getHostAddress() : "0.0.0.0") + ":" + socketChannel.socket().getPort() + "|" + (socket.getLocalAddress() != null ? socketChannel.socket().getLocalAddress().getHostAddress() : "0.0.0.0") + ":" + socketChannel.socket().getLocalPort());
                }
            }
        }
        if (this.f1231d == null) {
            return;
        }
        this.f1193e.selectNow();
        this.f1193e.close();
        this.f1193e = null;
        this.f1193e = Selector.open();
        this.f1205r.m1355a(this.f1193e);
        this.f1205r.f1190e = this.f1205r.m1360c().register(this.f1193e, 1);
    }

    /* renamed from: i */
    public void m1366i() {
        if (this.f1193e == null) {
            throw new NullPointerException();
        }
        if (!this.f1193e.isOpen()) {
            throw new IllegalStateException();
        }
        if (this.f1196h.compareAndSet(false, true)) {
            this.f1193e.wakeup();
        }
    }
}
