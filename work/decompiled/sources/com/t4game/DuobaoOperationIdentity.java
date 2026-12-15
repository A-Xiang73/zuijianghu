package com.t4game;

import java.nio.ByteBuffer;

/* loaded from: classes.dex */
public final class DuobaoOperationIdentity {
    private static final int MAGIC = 1146438194;
    private static final int TAIL = 44;
    private static long revision = -1;
    private static byte[] catalog = new byte[32];

    private DuobaoOperationIdentity() {
    }

    public static void reset() {
        revision = -1L;
        catalog = new byte[32];
    }

    public static byte[] append(byte[] bArr) {
        return ByteBuffer.allocate(bArr.length + 44).put(bArr).putInt(MAGIC).putLong(revision).put(catalog).array();
    }

    public static boolean begin(int i, IoBuffer ioBuffer) {
        if (i == 635) {
            reset();
            return true;
        }
        if (i != 633) {
            return true;
        }
        int index = ioBuffer.getIndex();
        int messageEnd = ioBuffer.messageEnd() - index;
        if (messageEnd < 44) {
            reset();
            ioBuffer.skipByte(messageEnd);
            return false;
        }
        ioBuffer.skipByte(messageEnd - 44);
        int i2 = ioBuffer.getInt();
        long j = ioBuffer.getLong();
        byte[] bArr = new byte[32];
        for (int i3 = 0; i3 < 32; i3++) {
            bArr[i3] = ioBuffer.getByte();
        }
        if (i2 != MAGIC || j < 0) {
            reset();
            return false;
        }
        if (j < revision) {
            return false;
        }
        revision = j;
        catalog = bArr;
        ioBuffer.skipByte(index - ioBuffer.getIndex());
        return true;
    }

    public static void finish(int i, IoBuffer ioBuffer) {
        if (i != 633) {
            return;
        }
        if (ioBuffer.messageEnd() - ioBuffer.getIndex() != 44) {
            reset();
            throw new IllegalStateException("Invalid Duobao response boundary");
        }
        ioBuffer.skipByte(44);
    }
}
