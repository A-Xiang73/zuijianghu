package com.t4game;

import com.alipay.sdk.sys.C0203a;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.util.Arrays;
import java.util.UUID;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import javax.microedition.rms.RecordStore;

/* loaded from: classes.dex */
public final class BoundYuanbaoClient {
    static final int BYTES = 46;
    static final int CURRENCY = 29;
    static final int MAGIC = 1113145905;
    static final int MENU = 50;
    private static int account;
    private static TcpNetwork connection;
    private static byte[] pending;
    private static int pendingAccount;
    private static int role;
    private static boolean storageError;
    private static long priceVersion = -1;
    private static long revision = -1;
    private static long balance = -1;

    private BoundYuanbaoClient() {
    }

    static boolean valid(byte[] bArr) {
        if (bArr == null || bArr.length != 46) {
            return false;
        }
        ByteBuffer wrap = ByteBuffer.wrap(bArr);
        if (wrap.getInt() != MAGIC || wrap.get() != 1 || wrap.get() != 0 || wrap.getInt() != 50) {
            return false;
        }
        int i = wrap.getInt();
        int i2 = wrap.getInt();
        int i3 = wrap.getInt();
        long j = wrap.getLong();
        long j2 = wrap.getLong();
        long j3 = wrap.getLong();
        if (i <= 0 || i2 <= 0 || i2 > 200 || i3 < 0 || j < 0) {
            return false;
        }
        return (j2 == 0 && j3 == 0) ? false : true;
    }

    private static void notify(GameWorld gameWorld, String str) {
        gameWorld.setLoadingState(GameWorld.NOLOADING);
        if (gameWorld.alertManager != null) {
            gameWorld.alertManager.addMsg(str);
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:67:0x00cd, code lost:
    
        if (0 == 0) goto L55;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static boolean bind(com.t4game.GameWorld r6, com.t4game.TcpNetwork r7) {
        /*
            Method dump skipped, instructions count: 229
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.t4game.BoundYuanbaoClient.bind(com.t4game.GameWorld, com.t4game.TcpNetwork):boolean");
    }

    private static boolean persist(GameWorld gameWorld, byte[] bArr, int i) {
        RecordStore recordStore = null;
        try {
            try {
                try {
                    byte[] array = bArr == null ? new byte[0] : ByteBuffer.allocate(54).putInt(i).putInt(role).put(bArr).array();
                    RecordStore openRecordStore = RecordStore.openRecordStore("byb1." + role, true);
                    if (openRecordStore.getNumRecords() != 0) {
                        if (openRecordStore.getNumRecords() == 1) {
                            openRecordStore.setRecord(1, array, 0, array.length);
                        } else {
                            throw new IllegalStateException("ambiguous purchase storage");
                        }
                    } else if (openRecordStore.getRecord(1) == null) {
                        if (openRecordStore.addRecord(array, 0, array.length) != 1) {
                            throw new IllegalStateException("purchase record id");
                        }
                    } else {
                        throw new IllegalStateException("purchase storage metadata incomplete");
                    }
                    if (openRecordStore.getNumRecords() != 1 || !Arrays.equals(array, openRecordStore.getRecord(1))) {
                        throw new IllegalStateException("purchase storage readback mismatch");
                    }
                    if (openRecordStore != null) {
                        openRecordStore.closeRecordStore();
                        return true;
                    }
                    return true;
                } catch (Exception e) {
                    storageError = true;
                    return false;
                }
            } catch (Throwable th) {
                if (0 != 0) {
                    try {
                        recordStore.closeRecordStore();
                    } catch (Exception e2) {
                        storageError = true;
                    }
                }
                throw th;
            }
        } catch (Exception e3) {
            storageError = true;
            notify(gameWorld, "购买记录保存失败，请重新打开游戏后核实，未发起新购买。");
            if (0 != 0) {
                recordStore.closeRecordStore();
            }
            return false;
        }
    }

    private static void wallet(GameWorld gameWorld, long j, long j2) {
        if (j >= 0 && j2 >= 0 && j >= revision) {
            revision = j;
            balance = j2;
        }
        if (balance >= 0 && gameWorld.goodsPay != null) {
            for (GoodsPay goodsPay : gameWorld.goodsPay) {
                if (goodsPay != null) {
                    byte[] discMoneyType = goodsPay.getDiscMoneyType();
                    long[] discMyMoney = goodsPay.getDiscMyMoney();
                    if (discMoneyType != null && discMyMoney != null) {
                        for (int i = 0; i < discMoneyType.length && i < discMyMoney.length; i++) {
                            if (discMoneyType[i] == 29) {
                                discMyMoney[i] = balance;
                            }
                        }
                    }
                }
            }
        }
    }

    private static String listString(ByteBuffer byteBuffer) throws Exception {
        int i = byteBuffer.getShort();
        if (i < 0 || i > 270 || i > byteBuffer.remaining()) {
            throw new IllegalArgumentException("bound list string length");
        }
        byte[] bArr = new byte[i];
        byteBuffer.get(bArr);
        return Charset.forName(C0203a.f443l).newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bArr)).toString();
    }

    public static synchronized boolean rejectList(GameWorld gameWorld, IoBuffer ioBuffer) {
        long j;
        synchronized (BoundYuanbaoClient.class) {
            int index = ioBuffer.getIndex();
            int messageEnd = ioBuffer.messageEnd();
            int i = messageEnd - index;
            boolean z = gameWorld.PayGoodsMenuId == 50;
            try {
                if (i < 5) {
                    if (z) {
                        throw new IllegalArgumentException("bound list header");
                    }
                    return false;
                }
                int i2 = ioBuffer.getUnsignedByte() == 1 ? 5 : 1;
                if (i < i2 + 4) {
                    if (z) {
                        throw new IllegalArgumentException("bound list header");
                    }
                    ioBuffer.skipByte(index - ioBuffer.getIndex());
                    return false;
                }
                if (i2 == 5) {
                    ioBuffer.skipByte(4);
                }
                int i3 = ioBuffer.getInt();
                ioBuffer.skipByte(index - ioBuffer.getIndex());
                if (i3 != 50) {
                    return false;
                }
                try {
                    if (i > 32767) {
                        throw new IllegalArgumentException("bound list length");
                    }
                    try {
                        ByteBuffer wrap = ByteBuffer.wrap(ioBuffer.getByteBuffer((short) i));
                        if (wrap.get() != 0 || wrap.getInt() != 50 || wrap.get() != -1) {
                            throw new IllegalArgumentException("bound list header");
                        }
                        byte b = wrap.get();
                        byte b2 = wrap.get();
                        if (b < 1 || b2 < 0) {
                            throw new IllegalArgumentException("bound list count");
                        }
                        int i4 = 0;
                        long j2 = -1;
                        while (i4 < b2) {
                            if (wrap.getInt() <= 0) {
                                throw new IllegalArgumentException("bound goods");
                            }
                            wrap.getShort();
                            byte b3 = wrap.get();
                            if (b3 < 0 || b3 > 4) {
                                throw new IllegalArgumentException("bound goods type");
                            }
                            if (listString(wrap).isEmpty()) {
                                throw new IllegalArgumentException("bound goods name");
                            }
                            wrap.get();
                            if (wrap.get() != 1 || wrap.get() != 29 || wrap.getInt() < 0 || !listString(wrap).equals("绑定元宝") || wrap.getShort() != 0) {
                                throw new IllegalArgumentException("bound quote");
                            }
                            long j3 = wrap.getLong();
                            if (j3 < 0 || (j2 >= 0 && j2 != j3)) {
                                throw new IllegalArgumentException("bound wallet rows");
                            }
                            if (wrap.get() == 1 && wrap.getShort() == 1) {
                                i4++;
                                j2 = j3;
                            } else {
                                throw new IllegalArgumentException("bound item flags");
                            }
                        }
                        if (wrap.remaining() != 37 || wrap.getInt() != MAGIC || wrap.get() != 1 || wrap.getInt() <= 0 || gameWorld.user == null || wrap.getInt() != gameWorld.user.intId || wrap.getLong() < 0 || wrap.getLong() < 0) {
                            throw new IllegalArgumentException("bound list trailer");
                        }
                        long j4 = wrap.getLong();
                        if (j4 < 0 || (j2 >= 0 && j2 != j4)) {
                            throw new IllegalArgumentException("bound list wallet");
                        }
                        GameScreen.shopPage = Math.max(0, Math.min(GameScreen.shopPage, b - 1));
                        ioBuffer.skipByte(index - ioBuffer.getIndex());
                        return false;
                    } catch (Exception e) {
                        j = -1;
                        z = true;
                        if (!z) {
                            ioBuffer.skipByte(index - ioBuffer.getIndex());
                            return false;
                        }
                        priceVersion = j;
                        gameWorld.PayGoodsMenuId = 50;
                        gameWorld.goodsPay = new GoodsPay[0];
                        ioBuffer.skipByte(messageEnd - ioBuffer.getIndex());
                        notify(gameWorld, "绑定元宝商店信息不完整，请重新打开商店；本次未扣款。");
                        return true;
                    }
                } catch (Exception e2) {
                }
            } catch (Exception e3) {
                j = -1;
            }
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:41:0x008a, code lost:
    
        if (r15.getIndex() < r1) goto L51;
     */
    /* JADX WARN: Code restructure failed: missing block: B:43:0x00ba, code lost:
    
        return;
     */
    /* JADX WARN: Code restructure failed: missing block: B:44:0x00b1, code lost:
    
        r15.skipByte(r1 - r15.getIndex());
     */
    /* JADX WARN: Code restructure failed: missing block: B:59:0x00af, code lost:
    
        if (r15.getIndex() >= r1) goto L52;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static synchronized void onList(com.t4game.GameWorld r13, com.t4game.TcpNetwork r14, com.t4game.IoBuffer r15) {
        /*
            java.lang.Class<com.t4game.BoundYuanbaoClient> r0 = com.t4game.BoundYuanbaoClient.class
            monitor-enter(r0)
            int r1 = r13.PayGoodsMenuId     // Catch: java.lang.Throwable -> Lcd
            r2 = 50
            if (r1 == r2) goto Lb
            monitor-exit(r0)
            return
        Lb:
            r1 = -1
            com.t4game.BoundYuanbaoClient.priceVersion = r1     // Catch: java.lang.Throwable -> Lcd
            int r1 = r15.messageEnd()     // Catch: java.lang.Throwable -> Lcd
            boolean r2 = bind(r13, r14)     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            if (r2 == 0) goto L9d
            int r2 = r15.getIndex()     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            int r2 = r1 - r2
            r3 = 37
            if (r2 != r3) goto L95
            int r2 = r15.getInt()     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            r3 = 1113145905(0x42594231, float:54.31464)
            if (r2 != r3) goto L95
            byte r2 = r15.getByte()     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            r3 = 1
            if (r2 != r3) goto L95
            int r2 = r15.getInt()     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            int r4 = r15.getInt()     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            long r5 = r15.getLong()     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            long r7 = r15.getLong()     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            long r9 = r15.getLong()     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            if (r2 <= 0) goto L8d
            int r11 = com.t4game.BoundYuanbaoClient.role     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            if (r4 != r11) goto L8d
            r11 = 0
            int r4 = (r5 > r11 ? 1 : (r5 == r11 ? 0 : -1))
            if (r4 < 0) goto L8d
            int r4 = (r7 > r11 ? 1 : (r7 == r11 ? 0 : -1))
            if (r4 < 0) goto L8d
            int r4 = (r9 > r11 ? 1 : (r9 == r11 ? 0 : -1))
            if (r4 < 0) goto L8d
            byte[] r4 = com.t4game.BoundYuanbaoClient.pending     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            if (r4 == 0) goto L63
            int r4 = com.t4game.BoundYuanbaoClient.pendingAccount     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            if (r4 != r2) goto L8d
        L63:
            com.t4game.BoundYuanbaoClient.account = r2     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            com.t4game.BoundYuanbaoClient.priceVersion = r5     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            wallet(r13, r7, r9)     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            byte[] r2 = com.t4game.BoundYuanbaoClient.pending     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            if (r2 == 0) goto L86
            byte[] r2 = com.t4game.BoundYuanbaoClient.pending     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            java.lang.Object r2 = r2.clone()     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            byte[] r2 = (byte[]) r2     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            r4 = 5
            r2[r4] = r3     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            r3 = 175(0xaf, float:2.45E-43)
            boolean r14 = r14.SendData(r3, r2)     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            if (r14 != 0) goto L86
            java.lang.String r14 = "原购买单尚未核实，连接恢复后重试原单。"
            notify(r13, r14)     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
        L86:
            int r13 = r15.getIndex()     // Catch: java.lang.Throwable -> Lcd
            if (r13 >= r1) goto Lb9
            goto Lb1
        L8d:
            java.lang.IllegalArgumentException r14 = new java.lang.IllegalArgumentException     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            java.lang.String r2 = "bound shop owner"
            r14.<init>(r2)     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            throw r14     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
        L95:
            java.lang.IllegalArgumentException r14 = new java.lang.IllegalArgumentException     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            java.lang.String r2 = "bound shop trailer"
            r14.<init>(r2)     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            throw r14     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
        L9d:
            java.lang.IllegalStateException r14 = new java.lang.IllegalStateException     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            java.lang.String r2 = "bound local purchase storage"
            r14.<init>(r2)     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
            throw r14     // Catch: java.lang.Exception -> La5 java.lang.Throwable -> Lbb
        La5:
            r14 = move-exception
            java.lang.String r14 = "绑定元宝商店信息不完整，请重新打开商店；本次未扣款。"
            notify(r13, r14)     // Catch: java.lang.Throwable -> Lbb
            int r13 = r15.getIndex()     // Catch: java.lang.Throwable -> Lcd
            if (r13 >= r1) goto Lb9
        Lb1:
            int r13 = r15.getIndex()     // Catch: java.lang.Throwable -> Lcd
            int r1 = r1 - r13
            r15.skipByte(r1)     // Catch: java.lang.Throwable -> Lcd
        Lb9:
            monitor-exit(r0)
            return
        Lbb:
            r13 = move-exception
            int r14 = r15.getIndex()     // Catch: java.lang.Throwable -> Lcd
            if (r14 >= r1) goto Lca
            int r14 = r15.getIndex()     // Catch: java.lang.Throwable -> Lcd
            int r1 = r1 - r14
            r15.skipByte(r1)     // Catch: java.lang.Throwable -> Lcd
        Lca:
            throw r13     // Catch: java.lang.Throwable -> Lcd
        Lcb:
            monitor-exit(r0)     // Catch: java.lang.Throwable -> Lcd
            throw r13
        Lcd:
            r13 = move-exception
            goto Lcb
        */
        throw new UnsupportedOperationException("Method not decompiled: com.t4game.BoundYuanbaoClient.onList(com.t4game.GameWorld, com.t4game.TcpNetwork, com.t4game.IoBuffer):void");
    }

    public static synchronized byte[] buyRequest(GameWorld gameWorld, TcpNetwork tcpNetwork, byte[] bArr) {
        GoodsPay goodsPay;
        synchronized (BoundYuanbaoClient.class) {
            if (gameWorld.PayGoodsMenuId != 50) {
                return DropSupplyClient.buyRequest(gameWorld, tcpNetwork, bArr);
            }
            if (!bind(gameWorld, tcpNetwork)) {
                return null;
            }
            if (pending != null) {
                if (account != pendingAccount) {
                    notify(gameWorld, "请先重新打开绑定元宝商店，核实原购买单。");
                    return null;
                }
                notify(gameWorld, "正在核实原购买单，未另建订单。");
                return (byte[]) pending.clone();
            }
            if (bArr == null || bArr.length != 12 || account <= 0 || priceVersion < 0) {
                notify(gameWorld, "请刷新绑定元宝商店后购买。");
                return null;
            }
            ByteBuffer wrap = ByteBuffer.wrap(bArr);
            int i = wrap.getInt();
            int i2 = wrap.getInt();
            if (wrap.getInt() != 50 || i < 1 || i > 200) {
                notify(gameWorld, "购买数量无效。");
                return null;
            }
            if (gameWorld.goodsPay != null) {
                GoodsPay[] goodsPayArr = gameWorld.goodsPay;
                int length = goodsPayArr.length;
                for (int i3 = 0; i3 < length; i3++) {
                    goodsPay = goodsPayArr[i3];
                    if (goodsPay != null && goodsPay.getGoods().getId() == i2) {
                        break;
                    }
                }
            }
            goodsPay = null;
            if (goodsPay == null || goodsPay.getNumDisc() != 1 || goodsPay.getDiscMoneyType()[0] != 29 || goodsPay.getDiscSellMoney()[0] < 0) {
                notify(gameWorld, "商品报价已失效，请刷新商店。");
                return null;
            }
            UUID randomUUID = UUID.randomUUID();
            byte[] array = ByteBuffer.allocate(46).putInt(MAGIC).put((byte) 1).put((byte) 0).putInt(50).putInt(i2).putInt(i).putInt(goodsPay.getDiscSellMoney()[0]).putLong(priceVersion).putLong(randomUUID.getMostSignificantBits()).putLong(randomUUID.getLeastSignificantBits()).array();
            if (!persist(gameWorld, array, account)) {
                return null;
            }
            pending = array;
            pendingAccount = account;
            return (byte[]) array.clone();
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:107:0x0197, code lost:
    
        if (r24.getIndex() >= r4) goto L103;
     */
    /* JADX WARN: Finally extract failed */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static synchronized boolean result(com.t4game.GameWorld r22, com.t4game.TcpNetwork r23, com.t4game.IoBuffer r24) {
        /*
            Method dump skipped, instructions count: 439
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.t4game.BoundYuanbaoClient.result(com.t4game.GameWorld, com.t4game.TcpNetwork, com.t4game.IoBuffer):boolean");
    }

    public static String amount(long j) {
        StringBuilder append = new StringBuilder().append(j / 100).append(".");
        long j2 = j % 100;
        return append.append(j2 < 10 ? "0" : "").append(j2).toString();
    }

    public static boolean paint(Image image, long j, int i, int i2, byte b, int i3, Graphics graphics, String str) {
        if (b != 29) {
            return false;
        }
        String str2 = amount(j) + " 绑定元宝";
        int i4 = Defaults.TOP_LEFT;
        if (i3 == -1) {
            i3 = 16777215;
        }
        UtilGraphics.drawString(str2, i, i2, i4, -1, i3, graphics);
        return true;
    }
}
