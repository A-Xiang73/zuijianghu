package com.t4game;

import java.util.UUID;

/* loaded from: classes.dex */
public final class EquipmentSoulUpgradeIdentity {
    private EquipmentSoulUpgradeIdentity() {
    }

    public static UUID newOperation(int i) {
        UUID randomUUID = UUID.randomUUID();
        return i == 1 ? new UUID((randomUUID.getMostSignificantBits() & (-61441)) | 32768, randomUUID.getLeastSignificantBits()) : randomUUID;
    }

    /* JADX WARN: Code restructure failed: missing block: B:5:0x000f, code lost:
    
        if (r2.variant() == 2) goto L9;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static byte wireVersion(java.util.UUID r2) {
        /*
            if (r2 == 0) goto L12
            int r0 = r2.version()
            r1 = 8
            if (r0 != r1) goto L12
            int r2 = r2.variant()
            r0 = 2
            if (r2 != r0) goto L12
            goto L13
        L12:
            r0 = 1
        L13:
            byte r2 = (byte) r0
            return r2
        */
        throw new UnsupportedOperationException("Method not decompiled: com.t4game.EquipmentSoulUpgradeIdentity.wireVersion(java.util.UUID):byte");
    }

    public static boolean acceptVersion(boolean z, int i, UUID uuid) {
        return i == (z ? (byte) 1 : wireVersion(uuid));
    }
}
