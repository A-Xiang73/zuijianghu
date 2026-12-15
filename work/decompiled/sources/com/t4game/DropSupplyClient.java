package com.t4game;

import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.nio.ByteBuffer;
import java.util.LinkedHashSet;
import java.util.UUID;
import javax.microedition.rms.RecordStore;

/* loaded from: classes.dex */
public final class DropSupplyClient {
    private static final int BUY_MAGIC = 1146310705;
    private static final int MAGIC = 1213157966;
    private static long bagSequence;
    private static UUID buyId;
    private static boolean buyStorageReady;
    private static IoBuffer chatBuffer;
    private static int chatEnd;
    private static TcpNetwork connection;
    private static long materialSequence;
    private static byte[] pendingBuy;
    private static byte[] pendingHorn;
    private static UUID pendingId;
    private static int role;
    private static final LinkedHashSet<UUID> shown = new LinkedHashSet<>();
    private static boolean storageReady;

    private DropSupplyClient() {
    }

    private static void bind(GameWorld gameWorld, TcpNetwork tcpNetwork) {
        RecordStore openRecordStore;
        byte[] record;
        byte[] record2;
        int i = gameWorld.user == null ? 0 : gameWorld.user.intId;
        if (role != i) {
            role = i;
            pendingHorn = null;
            pendingId = null;
            shown.clear();
            storageReady = false;
            if (role > 0) {
                try {
                    openRecordStore = RecordStore.openRecordStore("zjh-horn-" + role, true);
                    try {
                        if (openRecordStore.getNumRecords() > 0 && (record = openRecordStore.getRecord(1)) != null && record.length > 21) {
                            ByteBuffer wrap = ByteBuffer.wrap(record, record.length - 21, 21);
                            if (wrap.getInt() != MAGIC || wrap.get() != 1) {
                                throw new IllegalStateException("horn pending version");
                            }
                            pendingId = new UUID(wrap.getLong(), wrap.getLong());
                            pendingHorn = record;
                        }
                        storageReady = true;
                        openRecordStore.closeRecordStore();
                    } finally {
                    }
                } catch (Exception e) {
                    gameWorld.alertManager.addTagMsg("小喇叭发言记录无法读取，请稍后重试；本次不会消耗。");
                }
            }
            connection = null;
            pendingBuy = null;
            buyId = null;
            buyStorageReady = false;
            if (role > 0) {
                try {
                    openRecordStore = RecordStore.openRecordStore("zjh-dropbuy-" + role, true);
                    try {
                        if (openRecordStore.getNumRecords() > 0 && (record2 = openRecordStore.getRecord(1)) != null && record2.length != 0) {
                            if (record2.length != 33) {
                                throw new IllegalStateException("purchase pending length");
                            }
                            ByteBuffer wrap2 = ByteBuffer.wrap(record2, 12, 21);
                            if (wrap2.getInt() != BUY_MAGIC || wrap2.get() != 1) {
                                throw new IllegalStateException("purchase pending version");
                            }
                            buyId = new UUID(wrap2.getLong(), wrap2.getLong());
                            pendingBuy = record2;
                        }
                        buyStorageReady = true;
                        openRecordStore.closeRecordStore();
                    } finally {
                    }
                } catch (Exception e2) {
                    gameWorld.alertManager.addTagMsg("购买记录无法读取，请稍后重试；当前未扣款。");
                }
            }
        }
        if (connection != tcpNetwork) {
            connection = tcpNetwork;
            bagSequence = 0L;
            materialSequence = 0L;
        }
    }

    public static synchronized void bagView(GameWorld gameWorld, TcpNetwork tcpNetwork, IoBuffer ioBuffer) {
        synchronized (DropSupplyClient.class) {
            bind(gameWorld, tcpNetwork);
            bagSequence = 0L;
            int messageEnd = ioBuffer.messageEnd() - ioBuffer.getIndex();
            if (messageEnd == 0) {
                return;
            }
            if (messageEnd < 10) {
                throw new IllegalStateException("synthesis preview length");
            }
            long j = ioBuffer.getLong();
            short s = ioBuffer.getShort();
            if (s < 0 || s != messageEnd - 10) {
                throw new IllegalStateException("synthesis preview string length");
            }
            ioBuffer.skipByte(-2);
            String string = ioBuffer.getString();
            if (j > 0) {
                bagSequence = j;
                gameWorld.worldAlertMessage = string;
            }
        }
    }

    public static synchronized void bagResult(GameWorld gameWorld, TcpNetwork tcpNetwork, IoBuffer ioBuffer) {
        synchronized (DropSupplyClient.class) {
            bind(gameWorld, tcpNetwork);
            bagSequence = readSequence(ioBuffer);
        }
    }

    public static synchronized void materialView(GameWorld gameWorld, TcpNetwork tcpNetwork, IoBuffer ioBuffer) {
        synchronized (DropSupplyClient.class) {
            bind(gameWorld, tcpNetwork);
            materialSequence = readSequence(ioBuffer);
        }
    }

    public static long readSequence(IoBuffer ioBuffer) {
        int messageEnd = ioBuffer.messageEnd() - ioBuffer.getIndex();
        if (messageEnd == 0) {
            return 0L;
        }
        if (messageEnd == 8) {
            return Math.max(0L, ioBuffer.getLong());
        }
        throw new IllegalStateException("synthesis sequence length");
    }

    public static synchronized byte[] bagRequest(GameWorld gameWorld, TcpNetwork tcpNetwork, byte[] bArr) {
        byte[] appendSequence;
        synchronized (DropSupplyClient.class) {
            bind(gameWorld, tcpNetwork);
            appendSequence = appendSequence(bArr, bagSequence);
        }
        return appendSequence;
    }

    public static synchronized byte[] materialRequest(GameWorld gameWorld, TcpNetwork tcpNetwork, byte[] bArr) {
        byte[] appendSequence;
        synchronized (DropSupplyClient.class) {
            bind(gameWorld, tcpNetwork);
            appendSequence = appendSequence(bArr, materialSequence);
        }
        return appendSequence;
    }

    private static byte[] appendSequence(byte[] bArr, long j) {
        return j > 0 ? ByteBuffer.allocate(bArr.length + 8).put(bArr).putLong(j).array() : bArr;
    }

    public static synchronized byte[] chatRequest(GameWorld gameWorld, TcpNetwork tcpNetwork, byte[] bArr) {
        synchronized (DropSupplyClient.class) {
            if (bArr != null) {
                if (bArr.length >= 8 && bArr[0] == 6 && bArr[bArr.length - 1] == 1) {
                    bind(gameWorld, tcpNetwork);
                    if (storageReady && role > 0) {
                        if (pendingHorn != null) {
                            tcpNetwork.SendData(160, pendingHorn);
                            gameWorld.alertManager.addTagMsg("正在核实上次小喇叭发言，请待回执后再发新消息。");
                            return null;
                        }
                        UUID randomUUID = UUID.randomUUID();
                        byte[] array = ByteBuffer.allocate(bArr.length + 21).put(bArr).putInt(MAGIC).put((byte) 1).putLong(randomUUID.getMostSignificantBits()).putLong(randomUUID.getLeastSignificantBits()).array();
                        if (!store(array)) {
                            gameWorld.alertManager.addTagMsg("发言记录保存失败，小喇叭未消耗。");
                            return null;
                        }
                        pendingHorn = array;
                        pendingId = randomUUID;
                        return array;
                    }
                    gameWorld.alertManager.addTagMsg("发言记录尚未就绪，小喇叭未消耗。");
                    return null;
                }
            }
            return bArr;
        }
    }

    public static synchronized boolean chatResult(GameWorld gameWorld, TcpNetwork tcpNetwork, IoBuffer ioBuffer) {
        synchronized (DropSupplyClient.class) {
            bind(gameWorld, tcpNetwork);
            int index = ioBuffer.getIndex();
            int messageEnd = ioBuffer.messageEnd();
            chatBuffer = null;
            boolean z = true;
            if (messageEnd - index < 22) {
                return true;
            }
            try {
                int i = ioBuffer.getByte() & 15;
                ioBuffer.skipByte((messageEnd - 22) - ioBuffer.getIndex());
                if (ioBuffer.getInt() == MAGIC && ioBuffer.getByte() == 1) {
                    UUID uuid = new UUID(ioBuffer.getLong(), ioBuffer.getLong());
                    int i2 = ioBuffer.getByte() & 255;
                    if (i2 > 3) {
                        ioBuffer.skipByte(index - ioBuffer.getIndex());
                        return true;
                    }
                    chatBuffer = ioBuffer;
                    chatEnd = messageEnd;
                    if (uuid.equals(pendingId) && i2 <= 2 && store(new byte[0])) {
                        pendingHorn = null;
                        pendingId = null;
                    }
                    if (i == 6 && (i2 == 1 || i2 == 2)) {
                        z = shown.add(uuid);
                        if (shown.size() > 2048) {
                            shown.remove(shown.iterator().next());
                        }
                    }
                    return z;
                }
                ioBuffer.skipByte(index - ioBuffer.getIndex());
                return true;
            } finally {
                if (!z) {
                    index = messageEnd;
                }
                ioBuffer.skipByte(index - ioBuffer.getIndex());
            }
        }
    }

    public static synchronized void chatFinish(IoBuffer ioBuffer) {
        synchronized (DropSupplyClient.class) {
            if (chatBuffer != ioBuffer) {
                return;
            }
            chatBuffer = null;
            if (ioBuffer.getIndex() != chatEnd - 22) {
                throw new IllegalStateException("horn response length");
            }
            ioBuffer.skipByte(22);
        }
    }

    public static synchronized byte[] buyRequest(GameWorld gameWorld, TcpNetwork tcpNetwork, byte[] bArr) {
        synchronized (DropSupplyClient.class) {
            if (bArr != null) {
                if (bArr.length == 12) {
                    int i = ByteBuffer.wrap(bArr, 4, 4).getInt();
                    if (i == 900444 || (i >= 900461 && i <= 900463)) {
                        bind(gameWorld, tcpNetwork);
                        if (buyStorageReady && role > 0) {
                            if (pendingBuy != null) {
                                tcpNetwork.SendData(MessageCommands.PAYFOR_GOODSPY_MESSAGE, pendingBuy);
                                gameWorld.alertManager.addTagMsg("正在核实上次购买，请待回执后再购买。");
                                return null;
                            }
                            UUID randomUUID = UUID.randomUUID();
                            byte[] array = ByteBuffer.allocate(33).put(bArr).putInt(BUY_MAGIC).put((byte) 1).putLong(randomUUID.getMostSignificantBits()).putLong(randomUUID.getLeastSignificantBits()).array();
                            if (!store("zjh-dropbuy-", array)) {
                                gameWorld.alertManager.addTagMsg("购买记录保存失败，当前未扣款。");
                                return null;
                            }
                            pendingBuy = array;
                            buyId = randomUUID;
                            return array;
                        }
                        gameWorld.alertManager.addTagMsg("购买记录尚未就绪，当前未扣款。");
                        return null;
                    }
                    return bArr;
                }
            }
            return bArr;
        }
    }

    public static synchronized void buyResult(GameWorld gameWorld, TcpNetwork tcpNetwork, IoBuffer ioBuffer) {
        synchronized (DropSupplyClient.class) {
            bind(gameWorld, tcpNetwork);
            int index = ioBuffer.getIndex();
            int messageEnd = ioBuffer.messageEnd() - index;
            if (messageEnd < 4) {
                return;
            }
            try {
                if (ioBuffer.getInt() != BUY_MAGIC) {
                    return;
                }
                if (messageEnd != 22 || ioBuffer.getByte() != 1) {
                    throw new IllegalStateException("purchase response length/version");
                }
                UUID uuid = new UUID(ioBuffer.getLong(), ioBuffer.getLong());
                int i = ioBuffer.getByte() & 255;
                if (i > 3) {
                    throw new IllegalStateException("purchase response status");
                }
                ioBuffer.skipByte(index - ioBuffer.getIndex());
                ioBuffer.skipByte(22);
                if (uuid.equals(buyId) && i <= 2 && store("zjh-dropbuy-", new byte[0])) {
                    pendingBuy = null;
                    buyId = null;
                }
            } finally {
                ioBuffer.skipByte(index - ioBuffer.getIndex());
            }
        }
    }

    private static boolean store(byte[] bArr) {
        return store("zjh-horn-", bArr);
    }

    private static boolean store(String str, byte[] bArr) {
        try {
            RecordStore openRecordStore = RecordStore.openRecordStore(str + role, true);
            try {
                if (openRecordStore.getNumRecords() == 0) {
                    if (openRecordStore.addRecord(bArr, 0, bArr.length) != 1) {
                        return false;
                    }
                } else {
                    openRecordStore.setRecord(1, bArr, 0, bArr.length);
                }
                return true;
            } finally {
                openRecordStore.closeRecordStore();
            }
        } catch (Exception e) {
            return false;
        }
    }
}
