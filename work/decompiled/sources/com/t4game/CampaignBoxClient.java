package com.t4game;

import android.content.SharedPreferences;
import android.util.Log;
import java.security.SecureRandom;
import java.util.HashMap;
import javax.microedition.midlet.MIDlet;

/* loaded from: classes.dex */
public final class CampaignBoxClient {
    private static final int BIG = 993802;
    private static final int MAGIC = 1128608049;
    private static final int SMALL = 993801;
    private static int account;
    private static boolean automatic;
    private static boolean exchangeRefresh;
    private static boolean looked;
    private static boolean nativeBootstrap;
    private static Object pack;
    private static int role;
    private static GameWorld world;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final HashMap<Integer, Entry> slots = new HashMap<>();

    private static class Entry {
        final int goods;
        final int qty;
        final int rev;
        final RoleMisc shown;
        final int slot;
        final long uid;

        Entry(int i, int i2, long j, int i3, int i4, RoleMisc roleMisc) {
            this.slot = i;
            this.goods = i2;
            this.uid = j;
            this.rev = i3;
            this.qty = i4;
            this.shown = roleMisc;
        }

        String text(long j) {
            return j + "," + this.slot + "," + this.goods + "," + this.uid + "," + this.rev + "," + this.qty;
        }
    }

    private static void alert(GameWorld gameWorld, String str) {
        if (gameWorld.alertManager != null) {
            gameWorld.alertManager.addMsg(str);
        }
    }

    private static SharedPreferences prefs() {
        if (MIDlet.DEFAULT_ACTIVITY == null) {
            return null;
        }
        return MIDlet.DEFAULT_ACTIVITY.getSharedPreferences("zjh-event-box-1109", 0);
    }

    private static String key() {
        return "i/" + account + "/" + role;
    }

    private static boolean box(int i) {
        return i == 1964018 || i == 1964058 || i == 1964138 || i == 1964288 || i == 1964588 || i == 1964601 || i == 1964602 || i == 1964605 || i == 1964608 || i == 1964611 || i == SMALL || i == BIG;
    }

    private static boolean wire(GameWorld gameWorld, int i, long j, Entry entry) {
        if (gameWorld.network == null || gameWorld.sendBuffer == null) {
            return false;
        }
        IoBuffer ioBuffer = gameWorld.sendBuffer;
        ioBuffer.clearSend();
        ioBuffer.putByte((byte) 0);
        ioBuffer.putInt(0);
        ioBuffer.putByte((byte) entry.slot);
        ioBuffer.putInt(entry.goods);
        ioBuffer.putByte((byte) 65);
        ioBuffer.putLong(j);
        ioBuffer.putInt(MAGIC);
        ioBuffer.putByte((byte) i);
        ioBuffer.putInt(account);
        ioBuffer.putInt(role);
        ioBuffer.putLong(entry.uid);
        ioBuffer.putInt(entry.rev);
        ioBuffer.putInt(entry.qty);
        return gameWorld.network.SendData(207, ioBuffer.toBuffer());
    }

    private static boolean lookup(GameWorld gameWorld, int i, int i2) {
        return wire(gameWorld, 0, 18262L, new Entry(i, i2, 0L, 0, 0, null));
    }

    private static void reset(GameWorld gameWorld) {
        if (world != gameWorld || pack != gameWorld.pack || (role > 0 && role != gameWorld.v6GetRoleId())) {
            world = gameWorld;
            pack = gameWorld.pack;
            account = 0;
            role = 0;
            slots.clear();
            looked = false;
            automatic = false;
            exchangeRefresh = false;
            nativeBootstrap = false;
        }
    }

    private static int available(IoBuffer ioBuffer) {
        return ioBuffer.messageEnd() - ioBuffer.getIndex();
    }

    public static synchronized void purchaseMessage(GameWorld gameWorld, String str) {
        synchronized (CampaignBoxClient.class) {
            reset(gameWorld);
            exchangeRefresh = str != null && str.startsWith("本单已兑炽焰麒麟1只，物品号");
        }
    }

    public static synchronized void snapshot(GameWorld gameWorld) {
        IoBuffer ioBuffer;
        int messageEnd;
        int i;
        int i2;
        int unsignedByte;
        int unsignedByte2;
        int i3;
        int i4;
        int i5;
        int i6;
        RoleMisc roleMisc;
        synchronized (CampaignBoxClient.class) {
            try {
                reset(gameWorld);
                slots.clear();
                ioBuffer = gameWorld.readBuffer;
                messageEnd = ioBuffer.messageEnd();
            } catch (Throwable th) {
                th = th;
            }
            try {
                unsignedByte = ioBuffer.getUnsignedByte();
                unsignedByte2 = ioBuffer.getUnsignedByte();
            } catch (IndexOutOfBoundsException e) {
                e = e;
                i = messageEnd;
                Log.w("ZJH", "Invalid treasure snapshot", e);
                i2 = ioBuffer.getIndex();
                ioBuffer.skipByte(i - i2);
                return;
            } catch (NegativeArraySizeException e2) {
                e = e2;
                i = messageEnd;
                Log.w("ZJH", "Invalid treasure snapshot", e);
                i2 = ioBuffer.getIndex();
                ioBuffer.skipByte(i - i2);
                return;
            } catch (Throwable th2) {
                th = th2;
                ioBuffer.skipByte(messageEnd - ioBuffer.getIndex());
                throw th;
            }
            if (unsignedByte > 127) {
                i3 = messageEnd;
            } else {
                if (gameWorld.pack != null) {
                    RoleMisc[] roleMiscArr = new RoleMisc[unsignedByte];
                    RoleMisc[] roleMiscArr2 = new RoleMisc[unsignedByte2];
                    int[] iArr = new int[unsignedByte2];
                    boolean z = true;
                    for (int i7 = 0; i7 < unsignedByte2; i7++) {
                        int unsignedByte3 = ioBuffer.getUnsignedByte();
                        RoleGoods functionReadRoleGoods = gameWorld.functionReadRoleGoods(false);
                        if ((functionReadRoleGoods instanceof RoleMisc) && unsignedByte3 < unsignedByte && ioBuffer.getIndex() <= messageEnd) {
                            roleMiscArr2[i7] = (RoleMisc) functionReadRoleGoods;
                            iArr[i7] = unsignedByte3;
                            if (roleMiscArr[unsignedByte3] != null) {
                                z = false;
                            }
                            roleMiscArr[unsignedByte3] = roleMiscArr2[i7];
                        }
                        ioBuffer.skipByte(messageEnd - ioBuffer.getIndex());
                        return;
                    }
                    if (ioBuffer.getIndex() == messageEnd) {
                        if (exchangeRefresh) {
                            exchangeRefresh = false;
                            ioBuffer.skipByte(messageEnd - ioBuffer.getIndex());
                            return;
                        }
                        if (!z) {
                            ioBuffer.skipByte(messageEnd - ioBuffer.getIndex());
                            return;
                        }
                        gameWorld.pack.maxMiscNum = (byte) unsignedByte;
                        gameWorld.pack.miscBagBlock = roleMiscArr;
                        gameWorld.pack.currrentMiscNum = (byte) unsignedByte2;
                        if (!looked) {
                            nativeBootstrap = true;
                            looked = lookup(gameWorld, 255, SMALL);
                        }
                        ioBuffer.skipByte(messageEnd - ioBuffer.getIndex());
                        return;
                    }
                    if (messageEnd - ioBuffer.getIndex() < 13) {
                        i4 = messageEnd;
                    } else {
                        if (ioBuffer.getInt() == MAGIC) {
                            int i8 = ioBuffer.getInt();
                            int i9 = ioBuffer.getInt();
                            int unsignedByte4 = ioBuffer.getUnsignedByte();
                            if (i8 <= 0 || i9 <= 0 || gameWorld.v6GetRoleId() != i9) {
                                i5 = messageEnd;
                            } else if (messageEnd - ioBuffer.getIndex() != unsignedByte4 * 21) {
                                i5 = messageEnd;
                            } else {
                                if (unsignedByte4 <= unsignedByte) {
                                    RoleMisc[] roleMiscArr3 = gameWorld.pack.miscBagBlock;
                                    RoleMisc[] roleMiscArr4 = new RoleMisc[unsignedByte];
                                    if (!nativeBootstrap && z) {
                                        System.arraycopy(roleMiscArr, 0, roleMiscArr4, 0, unsignedByte);
                                    } else if (roleMiscArr3 != null) {
                                        System.arraycopy(roleMiscArr3, 0, roleMiscArr4, 0, Math.min(unsignedByte, roleMiscArr3.length));
                                    }
                                    for (int i10 = 0; i10 < unsignedByte; i10++) {
                                        if (roleMiscArr4[i10] != null && ExchangeGiftIdentity.accepts(roleMiscArr4[i10]) && box(roleMiscArr4[i10].getId())) {
                                            roleMiscArr4[i10] = null;
                                        }
                                    }
                                    HashMap hashMap = new HashMap();
                                    int i11 = 0;
                                    while (i11 < unsignedByte4) {
                                        int unsignedByte5 = ioBuffer.getUnsignedByte();
                                        int i12 = ioBuffer.getInt();
                                        long j = ioBuffer.getLong();
                                        int i13 = ioBuffer.getInt();
                                        i = messageEnd;
                                        try {
                                            int i14 = ioBuffer.getInt();
                                            if (unsignedByte5 < unsignedByte && box(i12) && j > 0 && i13 >= 0) {
                                                RoleMisc[] roleMiscArr5 = roleMiscArr2;
                                                if (i14 >= 1 && i14 <= 20 && !hashMap.containsKey(Integer.valueOf(unsignedByte5))) {
                                                    int i15 = 0;
                                                    while (true) {
                                                        if (i15 >= unsignedByte2) {
                                                            i6 = unsignedByte2;
                                                            roleMisc = null;
                                                            break;
                                                        }
                                                        i6 = unsignedByte2;
                                                        if (iArr[i15] == unsignedByte5 && roleMiscArr5[i15].getId() == i12 && ExchangeGiftIdentity.accepts(roleMiscArr5[i15]) && roleMiscArr5[i15].getNum() == i14) {
                                                            roleMisc = roleMiscArr5[i15];
                                                            break;
                                                        } else {
                                                            i15++;
                                                            unsignedByte2 = i6;
                                                        }
                                                    }
                                                    if (roleMisc == null) {
                                                        ioBuffer.skipByte(i - ioBuffer.getIndex());
                                                        return;
                                                    }
                                                    roleMiscArr4[unsignedByte5] = roleMisc;
                                                    hashMap.put(Integer.valueOf(unsignedByte5), new Entry(unsignedByte5, i12, j, i13, i14, roleMisc));
                                                    i11++;
                                                    messageEnd = i;
                                                    roleMiscArr2 = roleMiscArr5;
                                                    unsignedByte2 = i6;
                                                }
                                            }
                                            ioBuffer.skipByte(i - ioBuffer.getIndex());
                                            return;
                                        } catch (IndexOutOfBoundsException e3) {
                                            e = e3;
                                            Log.w("ZJH", "Invalid treasure snapshot", e);
                                            i2 = ioBuffer.getIndex();
                                            ioBuffer.skipByte(i - i2);
                                            return;
                                        } catch (NegativeArraySizeException e4) {
                                            e = e4;
                                            Log.w("ZJH", "Invalid treasure snapshot", e);
                                            i2 = ioBuffer.getIndex();
                                            ioBuffer.skipByte(i - i2);
                                            return;
                                        }
                                    }
                                    i = messageEnd;
                                    int i16 = 0;
                                    for (int i17 = 0; i17 < unsignedByte; i17++) {
                                        if (roleMiscArr4[i17] != null) {
                                            i16++;
                                        }
                                    }
                                    gameWorld.pack.miscBagBlock = roleMiscArr4;
                                    gameWorld.pack.maxMiscNum = (byte) unsignedByte;
                                    gameWorld.pack.currrentMiscNum = (byte) i16;
                                    if (account != i8 || role != i9) {
                                        automatic = false;
                                    }
                                    account = i8;
                                    role = i9;
                                    looked = true;
                                    slots.putAll(hashMap);
                                    if (!automatic) {
                                        automatic = true;
                                        sendSaved(gameWorld);
                                    }
                                    i2 = ioBuffer.getIndex();
                                    ioBuffer.skipByte(i - i2);
                                    return;
                                }
                                i5 = messageEnd;
                            }
                            ioBuffer.skipByte(i5 - ioBuffer.getIndex());
                            return;
                        }
                        i4 = messageEnd;
                    }
                    ioBuffer.skipByte(i4 - ioBuffer.getIndex());
                    return;
                }
                i3 = messageEnd;
            }
            ioBuffer.skipByte(i3 - ioBuffer.getIndex());
        }
    }

    private static int sendSaved(GameWorld gameWorld) {
        SharedPreferences prefs = prefs();
        if (prefs == null || account <= 0 || role <= 0) {
            return 0;
        }
        String string = prefs.getString(key(), "");
        if (string.isEmpty()) {
            return 0;
        }
        try {
            String[] split = string.split(",", -1);
            if (split.length != 6) {
                throw new IllegalArgumentException();
            }
            long parseLong = Long.parseLong(split[0]);
            Entry entry = new Entry(Integer.parseInt(split[1]), Integer.parseInt(split[2]), Long.parseLong(split[3]), Integer.parseInt(split[4]), Integer.parseInt(split[5]), null);
            if (parseLong <= 0 || !box(entry.goods) || entry.slot < 0 || entry.slot > 254 || entry.uid <= 0 || entry.rev < 0 || entry.qty < 1 || entry.qty > 20) {
                throw new IllegalArgumentException();
            }
            if (prefs.edit().putString(key(), string).commit()) {
                return wire(gameWorld, 2, parseLong, entry) ? 1 : -1;
            }
            alert(gameWorld, "未能保存开箱请求，请检查存储后重试");
            return -1;
        } catch (RuntimeException e) {
            alert(gameWorld, "开箱记录暂时无法读取，请保留应用数据并联系运营核对");
            return -1;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:125:0x0077 A[Catch: all -> 0x0190, TryCatch #0 {, blocks: (B:4:0x0003, B:6:0x000e, B:8:0x0014, B:10:0x001b, B:11:0x0023, B:13:0x0029, B:15:0x002f, B:17:0x0038, B:19:0x0044, B:22:0x0050, B:24:0x0054, B:26:0x005a, B:28:0x0061, B:29:0x0065, B:31:0x006a, B:36:0x0087, B:38:0x008d, B:40:0x0093, B:48:0x00a3, B:53:0x00af, B:55:0x00bf, B:58:0x00c9, B:60:0x00cd, B:62:0x00d1, B:65:0x00da, B:72:0x00e6, B:74:0x00ec, B:77:0x00f3, B:80:0x0105, B:82:0x011b, B:85:0x0122, B:89:0x0128, B:92:0x0132, B:94:0x0136, B:96:0x013c, B:97:0x0143, B:99:0x0156, B:101:0x015a, B:103:0x015e, B:105:0x0166, B:109:0x0170, B:112:0x017f, B:115:0x0178, B:118:0x0189, B:121:0x007f, B:125:0x0077, B:127:0x004c), top: B:3:0x0003 }] */
    /* JADX WARN: Removed duplicated region for block: B:126:0x0072  */
    /* JADX WARN: Removed duplicated region for block: B:31:0x006a A[Catch: all -> 0x0190, TryCatch #0 {, blocks: (B:4:0x0003, B:6:0x000e, B:8:0x0014, B:10:0x001b, B:11:0x0023, B:13:0x0029, B:15:0x002f, B:17:0x0038, B:19:0x0044, B:22:0x0050, B:24:0x0054, B:26:0x005a, B:28:0x0061, B:29:0x0065, B:31:0x006a, B:36:0x0087, B:38:0x008d, B:40:0x0093, B:48:0x00a3, B:53:0x00af, B:55:0x00bf, B:58:0x00c9, B:60:0x00cd, B:62:0x00d1, B:65:0x00da, B:72:0x00e6, B:74:0x00ec, B:77:0x00f3, B:80:0x0105, B:82:0x011b, B:85:0x0122, B:89:0x0128, B:92:0x0132, B:94:0x0136, B:96:0x013c, B:97:0x0143, B:99:0x0156, B:101:0x015a, B:103:0x015e, B:105:0x0166, B:109:0x0170, B:112:0x017f, B:115:0x0178, B:118:0x0189, B:121:0x007f, B:125:0x0077, B:127:0x004c), top: B:3:0x0003 }] */
    /* JADX WARN: Removed duplicated region for block: B:33:0x0075  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static synchronized int click(com.t4game.GameWorld r9, byte r10, int r11, byte r12, int r13) {
        /*
            Method dump skipped, instructions count: 403
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.t4game.CampaignBoxClient.click(com.t4game.GameWorld, byte, int, byte, int):int");
    }

    public static synchronized void ack(GameWorld gameWorld) {
        synchronized (CampaignBoxClient.class) {
            IoBuffer ioBuffer = gameWorld.readBuffer;
            try {
                int available = available(ioBuffer);
                if ((available != 13 && available != 42) || ioBuffer.getInt() != MAGIC) {
                    int available2 = available(ioBuffer);
                    if (available2 > 0) {
                        ioBuffer.skipByte(available2);
                    }
                    return;
                }
                long j = ioBuffer.getLong();
                int unsignedByte = ioBuffer.getUnsignedByte();
                if (unsignedByte != 3 || available != 42) {
                    if (available != 13 || (unsignedByte != 1 && unsignedByte != 2)) {
                        int available3 = available(ioBuffer);
                        if (available3 > 0) {
                            ioBuffer.skipByte(available3);
                        }
                        return;
                    }
                    SharedPreferences prefs = prefs();
                    if (prefs != null && account > 0 && role > 0 && gameWorld.v6GetRoleId() == role) {
                        if (prefs.getString(key(), "").startsWith(j + ",") && !prefs.edit().remove(key()).commit()) {
                            alert(gameWorld, "回执已到，重登时将再核一次");
                        }
                        int available4 = available(ioBuffer);
                        if (available4 > 0) {
                            ioBuffer.skipByte(available4);
                        }
                        return;
                    }
                    int available5 = available(ioBuffer);
                    if (available5 > 0) {
                        ioBuffer.skipByte(available5);
                    }
                    return;
                }
                int i = ioBuffer.getInt();
                int i2 = ioBuffer.getInt();
                int i3 = ioBuffer.getInt();
                int unsignedByte2 = ioBuffer.getUnsignedByte();
                long j2 = ioBuffer.getLong();
                int i4 = ioBuffer.getInt();
                int i5 = ioBuffer.getInt();
                if (i == account && i2 == role && gameWorld.v6GetRoleId() == i2 && box(i3) && unsignedByte2 != 255 && j > 0 && j2 > 0 && i4 >= 0 && i5 > 0 && i5 <= 20) {
                    SharedPreferences prefs2 = prefs();
                    if (prefs2 != null && prefs2.getString(key(), "").isEmpty() && !prefs2.edit().putString(key(), new Entry(unsignedByte2, i3, j2, i4, i5, null).text(j)).commit()) {
                        alert(gameWorld, "上次开箱记录尚未保存，请稍后重试");
                    }
                    int available6 = available(ioBuffer);
                    if (available6 > 0) {
                        ioBuffer.skipByte(available6);
                    }
                    return;
                }
                int available7 = available(ioBuffer);
                if (available7 > 0) {
                    ioBuffer.skipByte(available7);
                }
            } finally {
            }
        }
    }
}
