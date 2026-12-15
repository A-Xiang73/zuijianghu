package com.t4game;

import java.util.UUID;

/* loaded from: classes.dex */
public final class DragonChartClient {
    private static TcpNetwork connection;
    private static long expected;
    private static GUser owner;
    private static UUID pending;
    private static int pendingAction;
    private static long revision = -1;

    private DragonChartClient() {
    }

    private static void bind(GameWorld gameWorld, TcpNetwork tcpNetwork) {
        if (owner != gameWorld.user || connection != tcpNetwork) {
            owner = gameWorld.user;
            connection = tcpNetwork;
            revision = -1L;
            pending = null;
        }
    }

    public static synchronized byte[] request(GameWorld gameWorld, TcpNetwork tcpNetwork, byte b) {
        synchronized (DragonChartClient.class) {
            bind(gameWorld, tcpNetwork);
            if (b == 0) {
                return new byte[]{0};
            }
            if (revision < 0) {
                gameWorld.alertManager.addTagMsg("请先重新打开龙图，确认当前轮次后再操作。");
                return null;
            }
            if (pending != null && pendingAction != b) {
                gameWorld.alertManager.addTagMsg("上一操作尚未确认，请先重试原操作，避免重复消耗。");
                return null;
            }
            if (pending == null) {
                pending = DragonOperationIdentity.create();
                expected = revision;
                pendingAction = b;
            }
            IoBuffer ioBuffer = new IoBuffer();
            ioBuffer.clearSend();
            ioBuffer.putByte(b);
            ioBuffer.putByte((byte) -46);
            ioBuffer.putByte((byte) 2);
            ioBuffer.putLong(expected);
            ioBuffer.putLong(pending.getMostSignificantBits());
            ioBuffer.putLong(pending.getLeastSignificantBits());
            return ioBuffer.toBuffer();
        }
    }

    private static void require(IoBuffer ioBuffer, int i) {
        int index = ioBuffer.getIndex();
        if (index < 0 || index > ioBuffer.length || i < 0 || i > ioBuffer.length - index) {
            throw new IllegalArgumentException("Incomplete dragon message");
        }
    }

    private static void skipString(IoBuffer ioBuffer) {
        require(ioBuffer, 2);
        short s = ioBuffer.getShort();
        require(ioBuffer, s);
        ioBuffer.skipByte(s);
    }

    public static synchronized boolean accept(GameWorld gameWorld, TcpNetwork tcpNetwork, IoBuffer ioBuffer) {
        synchronized (DragonChartClient.class) {
            bind(gameWorld, tcpNetwork);
            int index = ioBuffer.getIndex();
            int i = ioBuffer.length;
            try {
                try {
                    skipString(ioBuffer);
                    require(ioBuffer, 5);
                    ioBuffer.skipByte(5);
                    skipString(ioBuffer);
                    require(ioBuffer, 1);
                    int i2 = ioBuffer.getByte() & 255;
                    if (i2 > 1) {
                        throw new IllegalArgumentException("Invalid dragon popup flag");
                    }
                    if (i2 == 1) {
                        skipString(ioBuffer);
                    }
                    int index2 = ioBuffer.getIndex();
                    if (index2 != ioBuffer.length && (ioBuffer.getByte() & 255) == 210) {
                        require(ioBuffer, 26);
                        if (ioBuffer.getByte() != 1) {
                            throw new IllegalArgumentException("Unknown dragon extension");
                        }
                        int i3 = index2 + 27;
                        long j = ioBuffer.getLong();
                        UUID uuid = new UUID(ioBuffer.getLong(), ioBuffer.getLong());
                        int i4 = ioBuffer.getByte() & 255;
                        if (j >= 0 && j >= revision && i4 <= 4) {
                            if (i4 != 1 && i4 != 2) {
                                if (i4 == 0 && pending != null && pending.equals(uuid)) {
                                    pending = null;
                                }
                                revision = j;
                                ioBuffer.skipByte(index - ioBuffer.getIndex());
                                return true;
                            }
                            if (pending != null && pending.equals(uuid)) {
                                pending = null;
                                revision = j;
                                ioBuffer.skipByte(index - ioBuffer.getIndex());
                                return true;
                            }
                            ioBuffer.skipByte(i3 - ioBuffer.getIndex());
                            return false;
                        }
                        ioBuffer.skipByte(i3 - ioBuffer.getIndex());
                        return false;
                    }
                    try {
                        revision = -1L;
                        gameWorld.alertManager.addTagMsg("当前服务版本不支持安全刷新，请稍后重新进入。");
                        ioBuffer.skipByte(index2 - ioBuffer.getIndex());
                        return false;
                    } catch (RuntimeException e) {
                        i = index2;
                        gameWorld.alertManager.addTagMsg("龙图回包不完整，请重新打开确认；当前操作不会自动重发。");
                        ioBuffer.skipByte(i - ioBuffer.getIndex());
                        return false;
                    } catch (Throwable th) {
                        th = th;
                        i = index2;
                        ioBuffer.skipByte(i - ioBuffer.getIndex());
                        throw th;
                    }
                } catch (Throwable th2) {
                    th = th2;
                }
            } catch (RuntimeException e2) {
            }
        }
    }
}
