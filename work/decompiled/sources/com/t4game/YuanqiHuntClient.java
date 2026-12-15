package com.t4game;

import com.t4game.mmorpg.dreamgame.Constants;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.util.UUID;

/* loaded from: classes.dex */
public final class YuanqiHuntClient {
    private static boolean bootstrapRequested;
    private static TcpNetwork connection;
    private static long expected;
    private static int extensionBytes;
    private static GUser owner;
    private static UUID pending;
    private static int pendingAction;
    private static long revision = -1;

    private YuanqiHuntClient() {
    }

    private static void bind(GameWorld gameWorld, TcpNetwork tcpNetwork) {
        if (owner != gameWorld.user || connection != tcpNetwork) {
            owner = gameWorld.user;
            connection = tcpNetwork;
            revision = -1L;
            pending = null;
            bootstrapRequested = false;
        }
    }

    public static synchronized byte[] request(GameWorld gameWorld, TcpNetwork tcpNetwork, byte b) {
        synchronized (YuanqiHuntClient.class) {
            bind(gameWorld, tcpNetwork);
            if (b == -1) {
                IoBuffer ioBuffer = new IoBuffer();
                ioBuffer.clearSend();
                ioBuffer.putByte((byte) -1);
                ioBuffer.putByte(Constants.FUNCTION_NINEONE_LUNTAN);
                ioBuffer.putByte((byte) 1);
                ioBuffer.putLong(Math.max(0L, revision));
                ioBuffer.putLong(0L);
                ioBuffer.putLong(0L);
                return ioBuffer.toBuffer();
            }
            if (b < -2 || b > 4) {
                return null;
            }
            if (revision < 0) {
                gameWorld.alertManager.addTagMsg("请先重新打开炼气，确认当前境界后再操作。");
                return null;
            }
            if (pending != null && pendingAction != b) {
                gameWorld.alertManager.addTagMsg("上次炼气尚未确认，请先重试原操作。");
                return null;
            }
            if (pending == null) {
                pending = UUID.randomUUID();
                expected = revision;
                pendingAction = b;
            }
            IoBuffer ioBuffer2 = new IoBuffer();
            ioBuffer2.clearSend();
            ioBuffer2.putByte(b);
            ioBuffer2.putByte(Constants.FUNCTION_NINEONE_LUNTAN);
            ioBuffer2.putByte((byte) 1);
            ioBuffer2.putLong(expected);
            ioBuffer2.putLong(pending.getMostSignificantBits());
            ioBuffer2.putLong(pending.getLeastSignificantBits());
            return ioBuffer2.toBuffer();
        }
    }

    private static void require(IoBuffer ioBuffer, int i) {
        int index = ioBuffer.getIndex();
        if (index < 0 || index > ioBuffer.length || i < 0 || i > ioBuffer.length - index) {
            throw new IllegalArgumentException("incomplete yuanqi message");
        }
    }

    private static void skipString(IoBuffer ioBuffer) {
        require(ioBuffer, 2);
        short s = ioBuffer.getShort();
        require(ioBuffer, s);
        ioBuffer.skipByte(s);
    }

    public static synchronized boolean accept(GameWorld gameWorld, TcpNetwork tcpNetwork, IoBuffer ioBuffer) {
        long j;
        synchronized (YuanqiHuntClient.class) {
            bind(gameWorld, tcpNetwork);
            int index = ioBuffer.getIndex();
            int i = ioBuffer.length;
            extensionBytes = 0;
            try {
                try {
                    require(ioBuffer, 1);
                    ioBuffer.getByte();
                    skipString(ioBuffer);
                    require(ioBuffer, 1);
                    int i2 = ioBuffer.getByte() & 255;
                    if (i2 > 1) {
                        throw new IllegalArgumentException("intro flag");
                    }
                    for (int i3 = 0; i3 < 5; i3++) {
                        if (i2 == 1) {
                            skipString(ioBuffer);
                        }
                        skipString(ioBuffer);
                        require(ioBuffer, 1);
                        if ((ioBuffer.getByte() & 255) > 1) {
                            throw new IllegalArgumentException("button flag");
                        }
                    }
                    require(ioBuffer, 1);
                    byte b = ioBuffer.getByte();
                    if (b < 0 || b > 4) {
                        throw new IllegalArgumentException("focus");
                    }
                    int index2 = ioBuffer.getIndex();
                    if (index2 == ioBuffer.length) {
                        j = 0;
                    } else {
                        if ((ioBuffer.getByte() & 255) == 113) {
                            require(ioBuffer, 26);
                            if (ioBuffer.getByte() != 1) {
                                throw new IllegalArgumentException("extension version");
                            }
                            int i4 = index2 + 27;
                            long j2 = ioBuffer.getLong();
                            UUID uuid = new UUID(ioBuffer.getLong(), ioBuffer.getLong());
                            int i5 = ioBuffer.getByte() & 255;
                            if (j2 >= 0 && j2 >= revision && i5 <= 4) {
                                if (i5 != 1 && i5 != 2) {
                                    if (i5 == 0 && pending != null && pending.equals(uuid)) {
                                        pending = null;
                                    }
                                    revision = j2;
                                    extensionBytes = 27;
                                    ioBuffer.skipByte(index - ioBuffer.getIndex());
                                    return true;
                                }
                                if (pending != null && pending.equals(uuid)) {
                                    pending = null;
                                    revision = j2;
                                    extensionBytes = 27;
                                    ioBuffer.skipByte(index - ioBuffer.getIndex());
                                    return true;
                                }
                                ioBuffer.skipByte(i4 - ioBuffer.getIndex());
                                return false;
                            }
                            ioBuffer.skipByte(i4 - ioBuffer.getIndex());
                            return false;
                        }
                        j = 0;
                    }
                    try {
                        boolean z = revision < j;
                        if (!z) {
                            index = index2;
                        }
                        ioBuffer.skipByte(index - ioBuffer.getIndex());
                        return z;
                    } catch (RuntimeException e) {
                        i = index2;
                        gameWorld.alertManager.addTagMsg("炼气回包不完整，请重新打开确认；不会自动重复扣费。");
                        ioBuffer.skipByte(i - ioBuffer.getIndex());
                        return false;
                    } catch (Throwable th) {
                        th = th;
                        i = index2;
                        ioBuffer.skipByte(i - ioBuffer.getIndex());
                        throw th;
                    }
                } catch (RuntimeException e2) {
                }
            } catch (Throwable th2) {
                th = th2;
            }
        }
    }

    public static synchronized void finish(GameWorld gameWorld, TcpNetwork tcpNetwork, IoBuffer ioBuffer) {
        synchronized (YuanqiHuntClient.class) {
            if (extensionBytes > 0) {
                ioBuffer.skipByte(extensionBytes);
                extensionBytes = 0;
            } else if (!bootstrapRequested) {
                bootstrapRequested = true;
                tcpNetwork.SendData(MessageCommands.FATE_HUNT_MESSAGE, request(gameWorld, tcpNetwork, (byte) -1));
            }
        }
    }
}
