package com.t4game;

/* loaded from: classes.dex */
final class AutoPathPortal {
    boolean accepted;
    final TcpNetwork connection;
    final int mode;
    final int[] request;
    final GScene scene;
    final int sceneId;
    final int type;
    final GUser user;

    private AutoPathPortal(GameWorld gameWorld, int[] iArr, int i, int i2) {
        this.user = gameWorld.user;
        this.connection = gameWorld.network;
        this.scene = gameWorld.scene;
        this.sceneId = gameWorld.sceneId;
        this.request = iArr;
        this.type = i;
        this.mode = i2;
    }

    static void sent(GameWorld gameWorld, int[] iArr, byte[] bArr) {
        gameWorld.autoPathPortal = null;
        if (bArr.length == 7) {
            if (bArr[0] != 1 && bArr[0] != 5) {
                return;
            }
            int i = ((bArr[1] & 255) << 8) | (bArr[2] & 255);
            int i2 = (bArr[3] << 24) | ((bArr[4] & 255) << 16) | ((bArr[5] & 255) << 8) | (bArr[6] & 255);
            boolean z = i2 >= -1255 && i2 <= -1000;
            if (i == gameWorld.sceneId) {
                if (z || (bArr[0] == 5 && i2 > 0)) {
                    gameWorld.autoPathPortal = new AutoPathPortal(gameWorld, iArr, z ? Device.KEY_NULL - i2 : -1, bArr[0]);
                }
            }
        }
    }

    static void arrived(GameWorld gameWorld, int i) {
        GTransferArea isInTransferAreaM;
        AutoPathPortal autoPathPortal = gameWorld.autoPathPortal;
        if (autoPathPortal != null && autoPathPortal.mode == i && autoPathPortal.accepted) {
            gameWorld.autoPathPortal = null;
            if (i == 1 && autoPathPortal.type >= 0 && gameWorld.user == autoPathPortal.user && gameWorld.network == autoPathPortal.connection && gameWorld.scene == autoPathPortal.scene && gameWorld.sceneId == autoPathPortal.sceneId && gameWorld.user.attr_baseHP > 0) {
                if ((i != 1 || gameWorld.autoCombatController.v54NavActive == autoPathPortal.request[0]) && (isInTransferAreaM = gameWorld.scene.isInTransferAreaM(gameWorld.user.mapX, gameWorld.user.mapY)) != null && (isInTransferAreaM.f1555id & 255) == autoPathPortal.type) {
                    gameWorld.enterAutoPathPortal(isInTransferAreaM.f1555id);
                }
            }
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:16:0x002c A[Catch: all -> 0x0039, TRY_LEAVE, TryCatch #0 {all -> 0x0039, blocks: (B:7:0x000f, B:9:0x0017, B:11:0x001d, B:14:0x0026, B:16:0x002c), top: B:6:0x000f }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    static void reply(com.t4game.GameWorld r4, int[] r5) {
        /*
            com.t4game.AutoPathPortal r0 = r4.autoPathPortal
            if (r0 == 0) goto L43
            int[] r1 = r0.request
            if (r1 == r5) goto L9
            goto L43
        L9:
            com.t4game.IoBuffer r5 = r4.readBuffer
            int r1 = r5.getIndex()
            int r2 = r5.messageEnd()     // Catch: java.lang.Throwable -> L39
            int r2 = r2 - r1
            r3 = 2
            if (r2 < r3) goto L25
            byte r2 = r5.getByte()     // Catch: java.lang.Throwable -> L39
            if (r2 != 0) goto L25
            byte r2 = r5.getByte()     // Catch: java.lang.Throwable -> L39
            r3 = 1
            if (r2 != r3) goto L25
            goto L26
        L25:
            r3 = 0
        L26:
            r0.accepted = r3     // Catch: java.lang.Throwable -> L39
            boolean r0 = r0.accepted     // Catch: java.lang.Throwable -> L39
            if (r0 != 0) goto L2f
            r0 = 0
            r4.autoPathPortal = r0     // Catch: java.lang.Throwable -> L39
        L2f:
            int r4 = r5.getIndex()
            int r1 = r1 - r4
            r5.skipByte(r1)
            return
        L39:
            r4 = move-exception
            int r0 = r5.getIndex()
            int r1 = r1 - r0
            r5.skipByte(r1)
            throw r4
        L43:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.t4game.AutoPathPortal.reply(com.t4game.GameWorld, int[]):void");
    }

    static boolean ownsCorrection(GameWorld gameWorld) {
        AutoPathPortal autoPathPortal = gameWorld.autoPathPortal;
        return autoPathPortal != null && autoPathPortal.mode == 5 && autoPathPortal.accepted && autoPathPortal.user == gameWorld.user && autoPathPortal.connection == gameWorld.network && autoPathPortal.scene == gameWorld.scene && autoPathPortal.sceneId == gameWorld.sceneId;
    }
}
