package com.t4game;

import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.UUID;
import javax.microedition.rms.RecordStore;

/* loaded from: classes.dex */
public final class BlacksmithClient {
    private static final int MAGIC = 1112757809;
    private static int end;
    private static int owner = -1;
    private static Pending repair;
    private static Pending sale;
    private static SaleWait saleWait;

    static final class Pending {
        boolean attempted;

        /* renamed from: id */
        String f1490id;
        byte[] nativeBody;
        int npc;
        int opcode;
        String proof = "";
        int scene;

        Pending() {
        }
    }

    private BlacksmithClient() {
    }

    static final class SaleWait {
        final TcpNetwork network;
        final int role;
        final long started = FrameClock.elapsed();
        final String token;
        final GameWorld world;

        SaleWait(GameWorld gameWorld, Pending pending, int i) {
            this.world = gameWorld;
            this.network = gameWorld.network;
            this.role = i;
            this.token = pending.f1490id;
        }
    }

    private static void bind() {
        int i = GameWorld.userIntId;
        if (owner != i) {
            Pending load = load(i, 76);
            Pending load2 = load(i, MessageCommands.OUTFIT_REPAIR_MESSAGE);
            sale = load;
            repair = load2;
            owner = i;
        }
    }

    private static Pending get(int i) {
        return i == 76 ? sale : repair;
    }

    private static void put(int i, Pending pending) {
        if (i == 76) {
            sale = pending;
        } else {
            repair = pending;
        }
    }

    public static synchronized void loadingStarted(GameWorld gameWorld, byte b) {
        synchronized (BlacksmithClient.class) {
            if (b == GameWorld.ONLOADING) {
                saleWait = null;
            }
        }
    }

    private static void stopped(GameWorld gameWorld) {
        gameWorld.loadBackState = (byte) 1;
        gameWorld.setLoadingState(GameWorld.LOADINGBACK);
    }

    private static void action(GameWorld gameWorld, int i, byte b) {
        if (i == 76) {
            gameWorld.choiceState = b;
        } else {
            gameWorld.choiceRepair = b;
        }
    }

    private static String store(int i) {
        return "zjh-bs1-" + owner + "-" + i;
    }

    public static synchronized boolean ownsSaleLoading(GameWorld gameWorld) {
        boolean z;
        synchronized (BlacksmithClient.class) {
            SaleWait saleWait2 = saleWait;
            if (saleWait2 != null && saleWait2.world == gameWorld && saleWait2.network == gameWorld.network && saleWait2.role == GameWorld.userIntId) {
                z = gameWorld.loading == GameWorld.ONLOADING;
            }
        }
        return z;
    }

    private static Pending load(int i, int i2) {
        RecordStore openRecordStore;
        RecordStore recordStore = null;
        if (i <= 0) {
            return null;
        }
        try {
            try {
                openRecordStore = RecordStore.openRecordStore("zjh-bs1-" + i + "-" + i2, true);
            } catch (Exception e) {
                e = e;
            }
        } catch (Throwable th) {
            th = th;
        }
        try {
            if (openRecordStore.getNumRecords() == 0) {
                if (openRecordStore != null) {
                    try {
                        openRecordStore.closeRecordStore();
                    } catch (Exception e2) {
                    }
                }
                return null;
            }
            byte[] record = openRecordStore.getRecord(1);
            if (record.length == 0) {
                if (openRecordStore != null) {
                    try {
                        openRecordStore.closeRecordStore();
                    } catch (Exception e3) {
                    }
                }
                return null;
            }
            if (record.length > 512) {
                throw new IOException("pending size");
            }
            DataInputStream dataInputStream = new DataInputStream(new ByteArrayInputStream(record));
            if (dataInputStream.readInt() != MAGIC || dataInputStream.readInt() != i || dataInputStream.readInt() != i2) {
                throw new IOException("pending owner");
            }
            Pending pending = new Pending();
            pending.opcode = i2;
            pending.npc = dataInputStream.readInt();
            pending.f1490id = dataInputStream.readUTF();
            pending.proof = dataInputStream.readUTF();
            int readUnsignedShort = dataInputStream.readUnsignedShort();
            if (readUnsignedShort < 2 || readUnsignedShort > 131) {
                throw new IOException("pending payload");
            }
            pending.nativeBody = new byte[readUnsignedShort];
            dataInputStream.readFully(pending.nativeBody);
            if (dataInputStream.available() != 0) {
                throw new IOException("pending trailing");
            }
            UUID.fromString(pending.f1490id);
            pending.attempted = true;
            if (openRecordStore != null) {
                try {
                    openRecordStore.closeRecordStore();
                } catch (Exception e4) {
                }
            }
            return pending;
        } catch (Exception e5) {
            e = e5;
            recordStore = openRecordStore;
            throw new IllegalStateException("铁匠待确认记录无法读取，请勿重复操作", e);
        } catch (Throwable th2) {
            th = th2;
            recordStore = openRecordStore;
            if (recordStore != null) {
                try {
                    recordStore.closeRecordStore();
                } catch (Exception e6) {
                }
            }
            throw th;
        }
    }

    private static void stopSaleWaiting(SaleWait saleWait2, String str, boolean z) {
        if (saleWait != saleWait2) {
            return;
        }
        boolean ownsSaleLoading = ownsSaleLoading(saleWait2.world);
        System.out.println("blacksmith-sale stage=wait-end role=" + saleWait2.role + " operation=" + saleWait2.token + " owned=" + ownsSaleLoading + " invalidateQuote=" + z);
        saleWait = null;
        if (z && sale != null && !sale.attempted && saleWait2.token.equals(sale.f1490id)) {
            sale = null;
        }
        if (ownsSaleLoading) {
            saleWait2.world.loadBackState = (byte) 1;
            saleWait2.world.setLoadingState(GameWorld.NOLOADING);
            saleWait2.world.alertManager.addTagMsg(str);
        }
    }

    private static void save(int i, Pending pending) throws Exception {
        if (owner <= 0) {
            throw new IOException("role unavailable");
        }
        RecordStore openRecordStore = RecordStore.openRecordStore(store(i), true);
        try {
            if (pending == null) {
                if (openRecordStore.getNumRecords() > 0) {
                    openRecordStore.setRecord(1, new byte[0], 0, 0);
                }
                return;
            }
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            DataOutputStream dataOutputStream = new DataOutputStream(byteArrayOutputStream);
            dataOutputStream.writeInt(MAGIC);
            dataOutputStream.writeInt(owner);
            dataOutputStream.writeInt(i);
            dataOutputStream.writeInt(pending.npc);
            dataOutputStream.writeUTF(pending.f1490id);
            dataOutputStream.writeUTF(pending.proof);
            dataOutputStream.writeShort(pending.nativeBody.length);
            dataOutputStream.write(pending.nativeBody);
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            if (openRecordStore.getNumRecords() == 0) {
                openRecordStore.addRecord(byteArray, 0, byteArray.length);
            } else {
                openRecordStore.setRecord(1, byteArray, 0, byteArray.length);
            }
        } finally {
            openRecordStore.closeRecordStore();
        }
    }

    private static byte[] encode(Pending pending) {
        IoBuffer ioBuffer = new IoBuffer();
        ioBuffer.clearSend();
        for (byte b : pending.nativeBody) {
            ioBuffer.putByte(b);
        }
        ioBuffer.putInt(MAGIC);
        ioBuffer.putInt(pending.npc);
        ioBuffer.putString(pending.f1490id);
        ioBuffer.putString(pending.proof);
        return ioBuffer.toBuffer();
    }

    public static boolean sendSale(GameWorld gameWorld, byte[] bArr) {
        SaleWait saleWait2;
        String str;
        byte[] request = request(gameWorld, bArr, 76);
        if (request == null) {
            gameWorld.loadBackState = (byte) 1;
            gameWorld.setLoadingState(GameWorld.NOLOADING);
            return false;
        }
        synchronized (BlacksmithClient.class) {
            saleWait2 = new SaleWait(gameWorld, sale, owner);
            saleWait = saleWait2;
        }
        boolean z = saleWait2.network != null && saleWait2.network.SendData(76, request);
        System.out.println("blacksmith-sale stage=send role=" + saleWait2.role + " operation=" + saleWait2.token + " action=" + ((int) request[0]) + " accepted=" + z);
        if (!z) {
            synchronized (BlacksmithClient.class) {
                if (sale != null && sale.attempted) {
                    str = "出售确认发送未完成，请重新打开出售核对原操作";
                } else {
                    str = "出售报价未发送，请检查连接后重新打开出售";
                }
                stopSaleWaiting(saleWait2, str, false);
            }
        }
        return z;
    }

    public static synchronized byte[] request(GameWorld gameWorld, byte[] bArr, int i) {
        Pending pending;
        synchronized (BlacksmithClient.class) {
            try {
                bind();
                if (owner <= 0 || bArr == null || bArr.length < 2) {
                    throw new IOException("role or payload");
                }
                Pending pending2 = get(i);
                if (pending2 != null && pending2.attempted) {
                    gameWorld.alertManager.addTagMsg("正在核对上一笔铁匠操作");
                    action(gameWorld, i, (byte) 1);
                    return encode(pending2);
                }
                if (bArr[0] == -1) {
                    pending = new Pending();
                    pending.opcode = i;
                    pending.npc = gameWorld.choicedFunctionNPCId;
                    pending.scene = gameWorld.sceneId;
                    pending.f1490id = UUID.randomUUID().toString();
                    pending.nativeBody = (byte[]) bArr.clone();
                    put(i, pending);
                } else {
                    if (bArr[0] != 1) {
                        if (pending2 != null) {
                            put(i, null);
                            save(i, null);
                        }
                        return null;
                    }
                    if (pending2 == null || pending2.proof.length() == 0) {
                        throw new IOException("quote unavailable");
                    }
                    byte[] bArr2 = (byte[]) pending2.nativeBody.clone();
                    bArr2[0] = 1;
                    if (Arrays.equals(bArr, bArr2) && pending2.npc == gameWorld.choicedFunctionNPCId) {
                        Pending pending3 = new Pending();
                        pending3.opcode = pending2.opcode;
                        pending3.npc = pending2.npc;
                        pending3.f1490id = pending2.f1490id;
                        pending3.proof = pending2.proof;
                        pending3.nativeBody = bArr2;
                        pending3.attempted = true;
                        save(i, pending3);
                        put(i, pending3);
                        pending = pending3;
                    } else {
                        throw new IOException("selection changed");
                    }
                }
                action(gameWorld, i, pending.nativeBody[0]);
                return encode(pending);
            } catch (Exception e) {
                stopped(gameWorld);
                gameWorld.alertManager.addTagMsg("铁匠操作未发送，请重新打开；如有待核实操作请勿重复确认");
                return null;
            }
        }
    }

    private static void need(IoBuffer ioBuffer, int i) {
        if (i < 0 || ioBuffer.getIndex() < 0 || i > end - ioBuffer.getIndex()) {
            throw new IllegalArgumentException("blacksmith frame boundary");
        }
    }

    private static String text(IoBuffer ioBuffer) {
        need(ioBuffer, 2);
        need(ioBuffer, ioBuffer.getUnsignedShort());
        ioBuffer.skipByte(-2);
        return ioBuffer.getString();
    }

    public static synchronized void tickSale(GameWorld gameWorld) {
        String str;
        synchronized (BlacksmithClient.class) {
            SaleWait saleWait2 = saleWait;
            if (saleWait2 == null || gameWorld == null || saleWait2.world != gameWorld) {
                return;
            }
            if (!ownsSaleLoading(gameWorld)) {
                saleWait = null;
                return;
            }
            if (sale == null || !saleWait2.token.equals(sale.f1490id)) {
                saleWait = null;
                return;
            }
            if (!sale.attempted && (sale.npc != gameWorld.choicedFunctionNPCId || sale.scene != gameWorld.sceneId)) {
                stopSaleWaiting(saleWait2, "出售报价已失效，请重新打开出售", true);
            } else if (FrameClock.elapsed() - saleWait2.started >= 40000) {
                if (sale.attempted) {
                    str = "出售结果尚未确认，请重新打开出售核对原操作";
                } else {
                    str = "出售报价等待超时，请重新打开出售";
                }
                stopSaleWaiting(saleWait2, str, sale.attempted ? false : true);
            }
        }
    }

    public static synchronized void finish(GameWorld gameWorld) {
        synchronized (BlacksmithClient.class) {
            IoBuffer ioBuffer = gameWorld.readBuffer;
            if (end >= ioBuffer.getIndex() && end <= ioBuffer.length) {
                ioBuffer.skipByte(end - ioBuffer.getIndex());
            }
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:50:0x00fc, code lost:
    
        if (r10.equals(r15.f1490id) == false) goto L63;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static synchronized boolean accept(com.t4game.GameWorld r18, int r19) {
        /*
            Method dump skipped, instructions count: 533
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.t4game.BlacksmithClient.accept(com.t4game.GameWorld, int):boolean");
    }
}
