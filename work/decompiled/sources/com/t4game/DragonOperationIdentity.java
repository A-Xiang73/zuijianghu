package com.t4game;

import java.util.UUID;

/* loaded from: classes.dex */
public final class DragonOperationIdentity {
    private DragonOperationIdentity() {
    }

    public static UUID create() {
        UUID randomUUID = UUID.randomUUID();
        long currentTimeMillis = System.currentTimeMillis();
        if (currentTimeMillis < 0 || currentTimeMillis > 281474976710655L) {
            throw new IllegalStateException("Clock outside UUIDv7 timestamp range");
        }
        return new UUID((currentTimeMillis << 16) | 28672 | (randomUUID.getMostSignificantBits() & 4095), randomUUID.getLeastSignificantBits());
    }
}
