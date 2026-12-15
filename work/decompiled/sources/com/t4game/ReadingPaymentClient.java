package com.t4game;

import java.nio.ByteBuffer;
import java.util.UUID;

/* loaded from: classes.dex */
public final class ReadingPaymentClient {
    private static int action;
    private static boolean activeLiuren;
    private static boolean awaitingConfirm;
    private static boolean confirmed;
    private static TcpNetwork connection;
    private static long expected;
    private static GUser owner;
    private static int page;
    private static UUID pending;
    private static long stamp = -1;
    private static int volume;

    private static void bind(GameWorld gameWorld, TcpNetwork tcpNetwork) {
        if (owner == gameWorld.user && connection == tcpNetwork) {
            return;
        }
        owner = gameWorld.user;
        connection = tcpNetwork;
        stamp = -1L;
        pending = null;
        awaitingConfirm = false;
    }

    public static synchronized void cancel() {
        synchronized (ReadingPaymentClient.class) {
            if (awaitingConfirm) {
                pending = null;
                awaitingConfirm = false;
            }
        }
    }

    public static synchronized byte[] request(GameWorld gameWorld, TcpNetwork tcpNetwork, byte[] bArr) {
        synchronized (ReadingPaymentClient.class) {
            bind(gameWorld, tcpNetwork);
            ByteBuffer wrap = ByteBuffer.wrap(bArr);
            int i = wrap.get() & 255;
            int i2 = wrap.getInt();
            int i3 = wrap.getInt();
            int i4 = wrap.get() & 255;
            activeLiuren = i2 >= 3001 && i2 <= 3003;
            if (!activeLiuren) {
                return bArr;
            }
            if (pending != null && (volume != i2 || page != i3 || action != i)) {
                if (!awaitingConfirm) {
                    gameWorld.alertManager.addTagMsg("请先等待本次阅读结果，或重登核实。");
                    return null;
                }
                pending = null;
                awaitingConfirm = false;
            }
            if (i == 1 && stamp < 0) {
                gameWorld.alertManager.addTagMsg("请重新打开书页详情，确认当前阅读费用。");
                return null;
            }
            if (pending == null) {
                if (i4 == 1) {
                    return null;
                }
                pending = UUID.randomUUID();
                expected = stamp;
                volume = i2;
                page = i3;
                action = i;
                confirmed = false;
            }
            if (i4 == 1) {
                if (!awaitingConfirm && !confirmed) {
                    return null;
                }
                confirmed = true;
                awaitingConfirm = false;
            }
            byte[] bArr2 = (byte[]) bArr.clone();
            bArr2[9] = (byte) (confirmed ? 1 : 0);
            return ByteBuffer.allocate(36).put(bArr2).put((byte) -45).put((byte) 1).putLong(expected).putLong(pending.getMostSignificantBits()).putLong(pending.getLeastSignificantBits()).array();
        }
    }

    public static synchronized boolean accept(GameWorld gameWorld, TcpNetwork tcpNetwork, IoBuffer ioBuffer) {
        boolean z;
        boolean z2;
        boolean z3;
        boolean z4;
        boolean z5;
        synchronized (ReadingPaymentClient.class) {
            bind(gameWorld, tcpNetwork);
            int index = ioBuffer.getIndex();
            int messageEnd = ioBuffer.messageEnd();
            try {
                try {
                    requireReadingBytes(ioBuffer, messageEnd, 2);
                    int i = ioBuffer.getByte() & 255;
                    int i2 = ioBuffer.getByte() & 255;
                    if (i > 1) {
                        z2 = false;
                    } else {
                        if (i2 <= 3) {
                            skipReadingText(ioBuffer, messageEnd);
                            if (i2 == 1 || i2 == 2) {
                                skipReadingEntries(ioBuffer, messageEnd);
                                requireReadingBytes(ioBuffer, messageEnd, 8);
                                int i3 = ioBuffer.getInt();
                                int i4 = ioBuffer.getInt();
                                if (i3 < 0 || i4 <= 0) {
                                    z3 = false;
                                } else if (i3 > i4) {
                                    z3 = false;
                                } else {
                                    skipReadingEntries(ioBuffer, messageEnd);
                                    requireReadingBytes(ioBuffer, messageEnd, 1);
                                    int i5 = ioBuffer.getByte() & 255;
                                    if (i5 > 2) {
                                        return false;
                                    }
                                    if (i5 == 2 && i == 1) {
                                        skipReadingText(ioBuffer, messageEnd);
                                    }
                                    if (i2 == 2) {
                                        skipReadingText(ioBuffer, messageEnd);
                                    }
                                }
                                return z3;
                            }
                            if (ioBuffer.getIndex() == messageEnd) {
                                if (!activeLiuren || pending == null) {
                                    ioBuffer.skipByte(index - ioBuffer.getIndex());
                                    return true;
                                }
                                gameWorld.alertManager.addTagMsg("服务端未返回阅读凭据，请重登核实后再操作。");
                                return false;
                            }
                            if (!activeLiuren) {
                                z4 = false;
                            } else {
                                if (messageEnd - ioBuffer.getIndex() == 27) {
                                    if ((ioBuffer.getByte() & 255) != 211) {
                                        z5 = false;
                                    } else {
                                        if (ioBuffer.getByte() == 1) {
                                            long j = ioBuffer.getLong();
                                            z = false;
                                            try {
                                                UUID uuid = new UUID(ioBuffer.getLong(), ioBuffer.getLong());
                                                int i6 = ioBuffer.getByte() & 255;
                                                if (pending == null || !pending.equals(uuid) || i6 > 4 || j < 0 || i != action) {
                                                    return false;
                                                }
                                                if ((i2 == 0 && i6 != 0 && i6 != 4) || ((i2 == 1 && (i != 0 || i6 != 3)) || ((i2 == 2 && (i != 1 || (i6 != 1 && i6 != 2))) || (i2 == 3 && (i != 1 || i6 != 3 || awaitingConfirm || confirmed))))) {
                                                    return false;
                                                }
                                                stamp = j;
                                                if (i2 == 3 && i6 == 3) {
                                                    awaitingConfirm = true;
                                                } else if (i6 != 4) {
                                                    pending = null;
                                                    awaitingConfirm = false;
                                                    if (i6 == 0) {
                                                        stamp = -1L;
                                                    }
                                                }
                                                ioBuffer.skipByte(index - ioBuffer.getIndex());
                                                return true;
                                            } catch (RuntimeException e) {
                                                gameWorld.alertManager.addTagMsg("阅读回包不完整，请重登核实。");
                                                return z;
                                            }
                                        }
                                        z5 = false;
                                    }
                                    return z5;
                                }
                                z4 = false;
                            }
                            return z4;
                        }
                        z2 = false;
                    }
                    return z2;
                } catch (RuntimeException e2) {
                    z = false;
                }
            } finally {
                ioBuffer.skipByte(messageEnd - ioBuffer.getIndex());
            }
        }
    }

    private static void requireReadingBytes(IoBuffer ioBuffer, int i, int i2) {
        if (i2 < 0 || i2 > i - ioBuffer.getIndex()) {
            throw new IllegalArgumentException("reading frame");
        }
    }

    private static void skipReadingText(IoBuffer ioBuffer, int i) {
        requireReadingBytes(ioBuffer, i, 2);
        short s = ioBuffer.getShort();
        requireReadingBytes(ioBuffer, i, s);
        ioBuffer.skipByte(s);
    }

    private static void skipReadingEntries(IoBuffer ioBuffer, int i) {
        requireReadingBytes(ioBuffer, i, 1);
        byte b = ioBuffer.getByte();
        if (b < 0) {
            throw new IllegalArgumentException("reading count");
        }
        for (int i2 = 0; i2 < b; i2++) {
            requireReadingBytes(ioBuffer, i, 1);
            ioBuffer.getByte();
            skipReadingText(ioBuffer, i);
        }
    }

    public static void finish(IoBuffer ioBuffer) {
        ioBuffer.skipByte(ioBuffer.messageEnd() - ioBuffer.getIndex());
    }
}
