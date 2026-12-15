package com.t4game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import javax.microedition.p070io.SocketConnection;

/* loaded from: classes.dex */
public final class PageIo {
    static final int MAX_BYTES = 262144;
    static final int MAX_FRAMES = 256;
    private static volatile PageIo active;
    private int bytes;
    private volatile boolean closed;
    private final GameCanvasController controller;
    private int count;
    private int[] drainedEnds;
    private int head;
    public final DataInputStream input;
    public long lastProcessedAt;
    public long lastReceivedAt;
    public long maxQueuedBytes;
    public long normalFrames;
    public final DataOutputStream output;
    public final TcpNetwork owner;
    private volatile boolean partial;
    private Pending pending;
    public long processedPages;
    public long queueWaits;
    private volatile boolean quitReplyReceived;
    public long receivedFrames;
    private volatile boolean receiverAlive;
    private final SocketConnection socket;
    private volatile long wake;
    private final Object generation = new Object();
    private final Frame[] frames = new Frame[256];

    public synchronized void drainTo(IoBuffer ioBuffer) {
        byte[] drain = drain();
        if (drain != null) {
            ioBuffer.setBuffer(drain, drain.length);
            ioBuffer.setFrameEnds(this.drainedEnds);
        }
    }

    static final class Frame {
        int cursor;
        final byte[] data;
        final Object generation;
        boolean normalOnly;
        final int opcode;

        Frame(byte[] bArr, Object obj) {
            this.data = bArr;
            this.generation = obj;
            this.opcode = PageIo.opcode(bArr);
        }
    }

    public void readFrame() throws IOException, InterruptedException {
        this.partial = false;
        markReceiveTime();
        do {
            int read = this.input.read();
            if (read < 0) {
                throw new EOFException("frame prefix");
            }
            this.partial = true;
            markReceiveTime();
            int read2 = this.input.read();
            if (read2 < 0) {
                throw new EOFException("frame prefix tail");
            }
            if (((read << 8) | read2) == 9253) {
                break;
            }
        } while (!this.closed);
        if (this.closed) {
            return;
        }
        int readShort = this.input.readShort() - 2;
        if (readShort < 0) {
            throw new IOException("negative native frame length");
        }
        byte[] bArr = new byte[readShort];
        this.input.readFully(bArr);
        this.partial = false;
        markReceiveTime();
        synchronized (this) {
            while (!this.closed && (this.count == 256 || this.bytes + readShort > 262144)) {
                this.queueWaits++;
                wait();
            }
            if (this.closed) {
                return;
            }
            this.frames[(this.head + this.count) % 256] = new Frame(bArr, this.generation);
            this.count++;
            this.bytes += readShort;
            this.receivedFrames++;
            if (this.bytes > this.maxQueuedBytes) {
                this.maxQueuedBytes = this.bytes;
            }
            this.lastReceivedAt = FrameClock.elapsed();
            if (readShort == 6 && (bArr[0] & 255) == 253 && bArr[1] == 1 && opcode(bArr) == 217 && bArr[4] == 0 && bArr[5] == 0) {
                this.quitReplyReceived = true;
            }
            if (current()) {
                Defaults.tcpBytesPack++;
                TcpNetwork.sendBlock = true;
            }
            signal();
        }
    }

    static final class Pending {
        final int dialog;
        final int opcode;
        final GameScreen screen;
        final int state;
        final GameWorld world;

        Pending(GameWorld gameWorld, GameScreen gameScreen, int i) {
            this.world = gameWorld;
            this.screen = gameScreen;
            this.opcode = i;
            this.state = gameScreen.State;
            this.dialog = gameScreen.dialogId;
        }
    }

    public PageIo(TcpNetwork tcpNetwork, GameCanvasController gameCanvasController, SocketConnection socketConnection, DataInputStream dataInputStream, DataOutputStream dataOutputStream) {
        this.owner = tcpNetwork;
        this.controller = gameCanvasController;
        this.socket = socketConnection;
        this.input = dataInputStream;
        this.output = dataOutputStream;
        active = this;
    }

    static int opcode(byte[] bArr) {
        int i = 0;
        if (bArr.length >= 4 && (bArr[0] & 255) == 253) {
            i = 2;
        }
        if (bArr.length < i + 2) {
            return -1;
        }
        return (bArr[i + 1] & 255) | ((bArr[i] & 255) << 8);
    }

    static boolean isPage(int i) {
        return i == 173 || i == 174 || i == 175 || i == 223 || i == 43;
    }

    private boolean current() {
        return !this.closed && active == this && this.owner.pageIo == this && TcpNetwork.f1647is == this.input;
    }

    private void markReceiveTime() {
        if (current()) {
            Defaults.lastRecvedTime = System.currentTimeMillis();
        }
    }

    public static void refreshIdleClock() {
        PageIo pageIo = active;
        if (pageIo == null || !pageIo.receiverAlive || pageIo.partial || !pageIo.current()) {
            return;
        }
        pageIo.markReceiveTime();
    }

    private void signal() {
        this.wake++;
        GameScreen gameScreen = this.controller == null ? null : this.controller.gameScreen;
        if (gameScreen != null) {
            gameScreen.pageIoSignal();
        }
    }

    public void noteRequest(int i) {
        if (!isPage(i) || !current() || GameCanvasController.isAuthenticate) {
            return;
        }
        GameScreen gameScreen = this.controller == null ? null : this.controller.gameScreen;
        GameWorld gameWorld = gameScreen != null ? gameScreen.gameWorld : null;
        if (gameWorld != null && gameWorld.network == this.owner && gameWorld.loading == GameWorld.ONLOADING) {
            this.pending = new Pending(gameWorld, gameScreen, i);
            signal();
        }
    }

    public void receiveLoop() {
        this.receiverAlive = true;
        while (true) {
            try {
                try {
                    if (this.closed || this.owner.pageIo != this || this.quitReplyReceived) {
                        break;
                    } else {
                        readFrame();
                    }
                } catch (Exception e) {
                    if (!this.closed && this.owner.pageIo == this) {
                        this.owner.tcpState = TcpNetwork.TCP_INPUT_ERR_STATE;
                        e.printStackTrace();
                        this.owner.stop();
                    }
                }
            } finally {
                this.receiverAlive = false;
                signal();
            }
        }
    }

    public synchronized byte[] drain() {
        if (!this.closed && this.count != 0) {
            int i = 0;
            int i2 = 0;
            for (int i3 = 0; i3 < this.count; i3++) {
                Frame frame = this.frames[(this.head + i3) % 256];
                i2 += frame.data.length - frame.cursor;
            }
            byte[] bArr = new byte[i2];
            this.drainedEnds = new int[this.count];
            int i4 = 0;
            while (this.count > 0) {
                Frame frame2 = this.frames[this.head];
                int length = frame2.data.length - frame2.cursor;
                System.arraycopy(frame2.data, frame2.cursor, bArr, i, length);
                i += length;
                this.drainedEnds[i4] = i;
                i4++;
                this.frames[this.head] = null;
                this.head = (this.head + 1) % 256;
                this.count--;
                this.bytes -= frame2.data.length;
                this.normalFrames++;
            }
            notifyAll();
            return bArr;
        }
        return null;
    }

    private synchronized Frame pageHead(GameWorld gameWorld, GameScreen gameScreen, int i) {
        if (current() && this.count != 0 && !GameCanvasController.isAuthenticate) {
            Frame frame = this.frames[this.head];
            Pending pending = this.pending;
            if (frame != null && frame.generation == this.generation && !frame.normalOnly && frame.cursor == 0 && frame.data.length <= i && pending != null) {
                if (pending.world == gameWorld && pending.screen == gameScreen && gameWorld.network == this.owner && gameWorld.loading == GameWorld.ONLOADING && gameScreen.State == pending.state && gameScreen.dialogId == pending.dialog && frame.opcode == pending.opcode && isPage(frame.opcode)) {
                    if (gameWorld.readBuffer != null) {
                        if (gameWorld.readBuffer.length == 0) {
                            return frame;
                        }
                    }
                    return null;
                }
                return null;
            }
            return null;
        }
        return null;
    }

    private synchronized void finishPage(Frame frame, int i) {
        if (!this.closed && this.count != 0 && this.frames[this.head] == frame) {
            frame.cursor = i < 0 ? frame.data.length : Math.min(i, frame.data.length);
            if (frame.cursor == frame.data.length) {
                this.frames[this.head] = null;
                this.head = (this.head + 1) % 256;
                this.count--;
                this.bytes -= frame.data.length;
                notifyAll();
            } else {
                frame.normalOnly = true;
            }
            if (this.pending != null && this.pending.opcode == frame.opcode) {
                this.pending = null;
            }
            this.processedPages++;
            this.lastProcessedAt = FrameClock.elapsed();
        }
    }

    public int pump(GameWorld gameWorld, GameScreen gameScreen) {
        Frame pageHead;
        int i = 0;
        if (!FrameClock.isForeground() || gameWorld == null || gameScreen == null) {
            return 0;
        }
        long nanoTime = System.nanoTime();
        int i2 = 0;
        while (i < 4 && i2 < 32768 && (pageHead = pageHead(gameWorld, gameScreen, 32768 - i2)) != null) {
            finishPage(pageHead, gameWorld.processEarlyPageFrame(pageHead.data, pageHead.opcode));
            i++;
            i2 += pageHead.data.length;
            if (System.nanoTime() - nanoTime >= 3000000) {
                break;
            }
        }
        return i;
    }

    public void close() {
        synchronized (this) {
            if (this.closed) {
                return;
            }
            this.closed = true;
            this.pending = null;
            for (int i = 0; i < this.frames.length; i++) {
                this.frames[i] = null;
            }
            this.bytes = 0;
            this.count = 0;
            this.head = 0;
            notifyAll();
            synchronized (PageIo.class) {
                if (active == this) {
                    active = null;
                }
                if (TcpNetwork.f1647is == this.input) {
                    TcpNetwork.f1647is = null;
                }
                if (TcpNetwork.f1648os == this.output) {
                    TcpNetwork.f1648os = null;
                }
            }
            signal();
            try {
                if (this.socket != null) {
                    this.socket.close();
                }
            } catch (IOException e) {
            }
            try {
                if (this.input != null) {
                    this.input.close();
                }
            } catch (IOException e2) {
            }
            try {
                if (this.output != null) {
                    this.output.close();
                }
            } catch (IOException e3) {
            }
        }
    }

    public static void closeNetwork(TcpNetwork tcpNetwork, SocketConnection socketConnection) {
        PageIo pageIo = tcpNetwork.pageIo;
        if (pageIo != null) {
            pageIo.close();
            return;
        }
        if (socketConnection != null) {
            try {
                socketConnection.close();
            } catch (IOException e) {
            }
        }
        DataInputStream dataInputStream = tcpNetwork.ownedInput;
        DataOutputStream dataOutputStream = tcpNetwork.ownedOutput;
        synchronized (PageIo.class) {
            if (TcpNetwork.f1647is == dataInputStream) {
                TcpNetwork.f1647is = null;
            }
            if (TcpNetwork.f1648os == dataOutputStream) {
                TcpNetwork.f1648os = null;
            }
        }
        if (dataInputStream != null) {
            try {
                dataInputStream.close();
            } catch (IOException e2) {
            }
        }
        if (dataOutputStream != null) {
            try {
                dataOutputStream.close();
            } catch (IOException e3) {
            }
        }
    }

    public static boolean safePage(GameScreen gameScreen) {
        if (gameScreen == null || gameScreen.gameWorld == null || gameScreen.gameWorld.loading != GameWorld.NOLOADING || gameScreen.pageIoHasOverlay()) {
            return false;
        }
        GameWorld gameWorld = gameScreen.gameWorld;
        if (gameWorld.commListOn || gameWorld.commGoodsDetail || gameWorld.commSkillDetail || gameWorld.commBulletinOn || gameWorld.RoleDeathCommTitleMenuOn) {
            return false;
        }
        return gameScreen.State == 3 || (gameScreen.State == 30 && gameScreen.dialogId == 31);
    }

    public static void recordDraw(GameScreen gameScreen) {
        gameScreen.pageIoLastDraw = FrameClock.elapsed();
        gameScreen.pageIoDirty = false;
    }

    public static void awaitFrames(GameScreen gameScreen, long j) throws InterruptedException {
        long j2 = 100 + j;
        while (gameScreen.pageIoRunning()) {
            long j3 = gameScreen.pageIoWakeSequence;
            GameWorld gameWorld = gameScreen.gameWorld;
            TcpNetwork tcpNetwork = gameWorld == null ? null : gameWorld.network;
            PageIo pageIo = tcpNetwork != null ? tcpNetwork.pageIo : null;
            if (pageIo != null && pageIo.pump(gameWorld, gameScreen) > 0) {
                gameScreen.pageIoDirty = true;
            }
            long elapsed = FrameClock.elapsed();
            if (elapsed >= j2) {
                return;
            }
            if (gameScreen.pageIoDirty && safePage(gameScreen) && FrameClock.isForeground() && elapsed + 34 <= j2 && elapsed - gameScreen.pageIoLastDraw >= 34) {
                gameScreen.pageIoRenderPage();
                recordDraw(gameScreen);
                elapsed = FrameClock.elapsed();
            }
            if (!gameScreen.pageIoCanRenderSmooth()) {
                FrameClock.leaveCadence();
            }
            long nextWakeAt = FrameClock.nextWakeAt(j);
            if (gameScreen.pageIoDirty && safePage(gameScreen) && FrameClock.isForeground()) {
                long max = Math.max(elapsed, gameScreen.pageIoLastDraw + 34);
                if (34 + max <= j2 && max < nextWakeAt) {
                    nextWakeAt = max;
                }
            }
            long j4 = nextWakeAt - elapsed;
            if (j4 > 0) {
                synchronized (gameScreen) {
                    if (j3 == gameScreen.pageIoWakeSequence && gameScreen.pageIoRunning()) {
                        gameScreen.wait(j4);
                    }
                }
            } else if (FrameClock.canRenderExtra(j, elapsed)) {
                gameScreen.pageIoRenderSmooth();
            } else if (elapsed >= j2) {
                return;
            }
        }
    }
}
