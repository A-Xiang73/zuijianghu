package com.t4game;

import com.t4game.mmorpg.dreamgame.Constants;
import java.util.UUID;

/* loaded from: classes.dex */
public final class ZhenqiTrainingClient {
    private static int action;
    private static int confirmation;
    private static TcpNetwork connection;
    private static int element;
    private static int extensionBytes;
    private static boolean invalidResponse;
    private static UUID operation;
    private static GUser owner;
    private static int phase;
    private static long sequence;

    private ZhenqiTrainingClient() {
    }

    private static void bind(GameWorld gameWorld, TcpNetwork tcpNetwork) {
        if (owner != gameWorld.user || connection != tcpNetwork) {
            owner = gameWorld.user;
            connection = tcpNetwork;
            sequence = 0L;
            operation = null;
            phase = 0;
            extensionBytes = 0;
        }
    }

    public static synchronized byte[] request(GameWorld gameWorld, TcpNetwork tcpNetwork, byte b, byte b2, byte b3) {
        synchronized (ZhenqiTrainingClient.class) {
            bind(gameWorld, tcpNetwork);
            if (b >= 0 && b <= 2 && b2 >= 0 && b2 < 5 && b3 >= 0 && b3 <= 1) {
                if (b == 1 && (phase == 1 || phase == 3)) {
                    if (action == b && element == b2) {
                        return payload();
                    }
                    gameWorld.alertManager.addTagMsg("上次修炼尚未确认，请先重试原操作。");
                    return null;
                }
                if (b3 == 1) {
                    if (operation != null && phase == 2 && action == b && element == b2) {
                        confirmation = 1;
                        phase = 3;
                        return payload();
                    }
                    gameWorld.alertManager.addTagMsg("请先重新预览本次修炼。");
                    return null;
                }
                if (sequence == Long.MAX_VALUE) {
                    gameWorld.alertManager.addTagMsg("请重新登录后修炼。");
                    return null;
                }
                sequence++;
                operation = UUID.randomUUID();
                action = b;
                element = b2;
                confirmation = 0;
                phase = 1;
                return payload();
            }
            return null;
        }
    }

    private static byte[] payload() {
        IoBuffer ioBuffer = new IoBuffer();
        ioBuffer.clearSend();
        ioBuffer.putByte((byte) action);
        ioBuffer.putByte((byte) element);
        ioBuffer.putByte((byte) confirmation);
        ioBuffer.putByte(Constants.FUNCTION_NINEONE_USER);
        ioBuffer.putByte((byte) 1);
        ioBuffer.putLong(sequence);
        ioBuffer.putLong(operation.getMostSignificantBits());
        ioBuffer.putLong(operation.getLeastSignificantBits());
        return ioBuffer.toBuffer();
    }

    private static void require(IoBuffer ioBuffer, int i, int i2) {
        int index = ioBuffer.getIndex();
        if (i < 0 || index < 0 || index > i2 || i > i2 - index) {
            throw new IllegalArgumentException("truncated zhenqi response");
        }
    }

    private static int readByte(IoBuffer ioBuffer, int i) {
        require(ioBuffer, 1, i);
        return ioBuffer.getByte() & 255;
    }

    private static boolean flag(IoBuffer ioBuffer, int i) {
        int readByte = readByte(ioBuffer, i);
        if (readByte <= 1) {
            return readByte == 1;
        }
        throw new IllegalArgumentException("invalid flag");
    }

    private static void string(IoBuffer ioBuffer, int i) {
        require(ioBuffer, 2, i);
        short s = ioBuffer.getShort();
        require(ioBuffer, s, i);
        ioBuffer.skipByte(s);
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:20:0x0170  */
    /* JADX WARN: Removed duplicated region for block: B:46:0x0160  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static synchronized boolean accept(com.t4game.GameWorld r18, com.t4game.TcpNetwork r19, com.t4game.IoBuffer r20) {
        /*
            Method dump skipped, instructions count: 381
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.t4game.ZhenqiTrainingClient.accept(com.t4game.GameWorld, com.t4game.TcpNetwork, com.t4game.IoBuffer):boolean");
    }

    public static synchronized boolean invalidResponse() {
        boolean z;
        synchronized (ZhenqiTrainingClient.class) {
            z = invalidResponse;
        }
        return z;
    }

    public static synchronized void finish(IoBuffer ioBuffer) {
        synchronized (ZhenqiTrainingClient.class) {
            if (extensionBytes > 0) {
                ioBuffer.skipByte(extensionBytes);
                extensionBytes = 0;
            }
        }
    }
}
