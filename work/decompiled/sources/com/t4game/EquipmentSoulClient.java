package com.t4game;

import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.util.UUID;

/* loaded from: classes.dex */
public final class EquipmentSoulClient {
    private static int action;
    private static TcpNetwork connection;
    private static int expectedBag;
    private static long expectedCurrency;
    private static long expectedRevision;
    private static long expectedUid;
    private static int hole;
    private static int lastAck;
    private static int material;
    private static GUser owner;
    private static UUID pending;
    private static int phase;
    private static int tailBytes;
    private static long uid;
    private static UUID viewId;
    private static long revision = -1;
    private static long currency = -1;
    private static int bag = -1;

    public static synchronized void answer(GameWorld gameWorld, UUID uuid, byte b) {
        synchronized (EquipmentSoulClient.class) {
            if (b == 0 || b == 1) {
                UUID uuid2 = pending;
                if (uuid2 != null && uuid2.equals(uuid)) {
                    gameWorld.sendROLE_OUTFIT_INLAY(b);
                }
            }
        }
    }

    public static synchronized UUID confirmationId() {
        UUID uuid;
        synchronized (EquipmentSoulClient.class) {
            uuid = pending;
        }
        return uuid;
    }

    private EquipmentSoulClient() {
    }

    private static void bind(GameWorld gameWorld, TcpNetwork tcpNetwork) {
        if (owner != gameWorld.user || connection != tcpNetwork) {
            if (owner == null || gameWorld.user == null || owner.intId != gameWorld.user.intId) {
                pending = null;
                phase = 0;
            }
            owner = gameWorld.user;
            connection = tcpNetwork;
            revision = -1L;
            currency = -1L;
            uid = 0L;
            viewId = null;
        }
    }

    public static synchronized byte[] view(GameWorld gameWorld, TcpNetwork tcpNetwork, byte b) {
        byte[] buffer;
        synchronized (EquipmentSoulClient.class) {
            bind(gameWorld, tcpNetwork);
            bag = b & 255;
            viewId = UUID.randomUUID();
            IoBuffer ioBuffer = new IoBuffer();
            ioBuffer.clearSend();
            ioBuffer.putByte((byte) 0);
            ioBuffer.putByte(b);
            ioBuffer.putByte((byte) 83);
            ioBuffer.putByte((byte) 1);
            uuid(ioBuffer, viewId);
            buffer = ioBuffer.toBuffer();
        }
        return buffer;
    }

    public static synchronized byte[] mutation(GameWorld gameWorld, TcpNetwork tcpNetwork, byte b, byte b2, byte b3, byte b4, byte b5) {
        synchronized (EquipmentSoulClient.class) {
            bind(gameWorld, tcpNetwork);
            int i = 255;
            int i2 = b5 & 255;
            if (revision >= 0 && uid > 0) {
                if (i2 == 255) {
                    if (pending != null) {
                        if (expectedBag != (b & 255) || hole != (b2 & 255) || action != (b3 & 255) || material != (b4 & 255)) {
                            gameWorld.alertManager.addTagMsg("正在核实上次铸魂，请稍后重试本次操作。");
                            i2 = 0;
                        }
                    } else {
                        int i3 = b & 255;
                        if (bag != i3) {
                            return null;
                        }
                        pending = EquipmentSoulUpgradeIdentity.newOperation(b3);
                        expectedBag = i3;
                        hole = b2 & 255;
                        action = b3 & 255;
                        material = b4 & 255;
                        expectedUid = uid;
                        expectedRevision = revision;
                        expectedCurrency = currency;
                    }
                } else {
                    if (pending != null) {
                        if (i2 != 0 && i2 != 1) {
                        }
                    }
                    return null;
                }
                if (i2 != 1 || phase == 1 || phase == 2) {
                    i = i2;
                }
                if (i == 1) {
                    phase = 2;
                }
                IoBuffer ioBuffer = new IoBuffer();
                ioBuffer.clearSend();
                ioBuffer.putByte((byte) expectedBag);
                ioBuffer.putByte((byte) hole);
                ioBuffer.putByte((byte) action);
                ioBuffer.putByte((byte) material);
                ioBuffer.putByte((byte) i);
                ioBuffer.putByte((byte) 83);
                ioBuffer.putByte(EquipmentSoulUpgradeIdentity.wireVersion(pending));
                ioBuffer.putLong(expectedUid);
                ioBuffer.putLong(expectedRevision);
                ioBuffer.putLong(expectedCurrency);
                uuid(ioBuffer, pending);
                return ioBuffer.toBuffer();
            }
            gameWorld.alertManager.addTagMsg("请先重新查看腰饰或背饰，确认当前铸魂进境。");
            return null;
        }
    }

    private static void uuid(IoBuffer ioBuffer, UUID uuid) {
        ioBuffer.putLong(uuid.getMostSignificantBits());
        ioBuffer.putLong(uuid.getLeastSignificantBits());
    }

    private static void need(IoBuffer ioBuffer, int i) {
        int messageEnd;
        int index = ioBuffer.getIndex();
        if (i < 0 || index < 0 || index > (messageEnd = ioBuffer.messageEnd()) || i > messageEnd - index) {
            throw new IllegalArgumentException("incomplete soul packet");
        }
    }

    private static int byteValue(IoBuffer ioBuffer) {
        need(ioBuffer, 1);
        return ioBuffer.getByte() & 255;
    }

    private static void text(IoBuffer ioBuffer) {
        need(ioBuffer, 2);
        short s = ioBuffer.getShort();
        need(ioBuffer, s);
        ioBuffer.skipByte(s);
    }

    private static void effects(IoBuffer ioBuffer) {
        int byteValue = byteValue(ioBuffer);
        if (byteValue > 6) {
            throw new IllegalArgumentException("effects");
        }
        for (int i = 0; i < byteValue; i++) {
            text(ioBuffer);
        }
    }

    private static void detail(IoBuffer ioBuffer) {
        need(ioBuffer, 2);
        ioBuffer.skipByte(2);
        text(ioBuffer);
        need(ioBuffer, 4);
        ioBuffer.skipByte(4);
        effects(ioBuffer);
    }

    private static void hole(IoBuffer ioBuffer) {
        detail(ioBuffer);
        detail(ioBuffer);
        need(ioBuffer, 4);
        ioBuffer.skipByte(4);
        if (byteValue(ioBuffer) > 100) {
            throw new IllegalArgumentException("percent");
        }
        int byteValue = byteValue(ioBuffer);
        if (byteValue > 8) {
            throw new IllegalArgumentException("materials");
        }
        for (int i = 0; i < byteValue; i++) {
            text(ioBuffer);
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:118:0x0115, code lost:
    
        if (r4 == com.t4game.EquipmentSoulClient.uid) goto L78;
     */
    /* JADX WARN: Removed duplicated region for block: B:113:0x01d2 A[Catch: all -> 0x0217, TRY_LEAVE, TryCatch #3 {, blocks: (B:4:0x0005, B:107:0x01b6, B:109:0x01ba, B:111:0x01c0, B:113:0x01d2, B:48:0x0191, B:67:0x0146, B:80:0x0166, B:93:0x019f, B:60:0x0204, B:54:0x020e, B:55:0x0216, B:120:0x01e0), top: B:3:0x0005 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static synchronized boolean accept(com.t4game.GameWorld r21, com.t4game.TcpNetwork r22, com.t4game.IoBuffer r23, boolean r24) {
        /*
            Method dump skipped, instructions count: 538
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.t4game.EquipmentSoulClient.accept(com.t4game.GameWorld, com.t4game.TcpNetwork, com.t4game.IoBuffer, boolean):boolean");
    }

    public static synchronized void finish(GameWorld gameWorld, TcpNetwork tcpNetwork, IoBuffer ioBuffer, boolean z) {
        synchronized (EquipmentSoulClient.class) {
            int i = lastAck;
            if (tailBytes > 0) {
                ioBuffer.skipByte(tailBytes);
                tailBytes = 0;
            }
            if (!z && ((i == 2 || i == 0) && bag >= 0)) {
                tcpNetwork.SendData(MessageCommands.ROLE_OUTFIT_INLAY_VIEW, view(gameWorld, tcpNetwork, (byte) bag));
            }
        }
    }
}
