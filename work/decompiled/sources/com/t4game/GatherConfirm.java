package com.t4game;

import java.lang.ref.WeakReference;
import java.util.Enumeration;

/* loaded from: classes.dex */
public final class GatherConfirm {
    private static WeakReference<GBaseSprite> explicit = new WeakReference<>(null);

    public static void remember(GBaseSprite gBaseSprite) {
        explicit = new WeakReference<>(gBaseSprite);
    }

    public static void rememberCycle(GScene gScene) {
        remember(gScene.getSpriteFromHash(gScene.choicedSpriteId, gScene.choicedSpriteType));
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static void beforeAction(GScene gScene) {
        int distance2;
        GUser gUser = gScene.user;
        if (gUser.spriteState != 0 || gUser.isAutoHangUp() || gScene.collection.isEmpty()) {
            return;
        }
        GBaseSprite spriteFromHash = gScene.getSpriteFromHash(gScene.choicedSpriteId, gScene.choicedSpriteType);
        if (spriteFromHash == null || explicit.get() != spriteFromHash) {
            if (spriteFromHash == gUser || spriteFromHash == null || (spriteFromHash instanceof GCollection) || ((spriteFromHash instanceof GNPC) && spriteFromHash.canHit == 1)) {
                if (spriteFromHash == gUser && gScene.users.size() > 1) {
                    Enumeration elements = gScene.users.elements();
                    while (elements.hasMoreElements()) {
                        GUser gUser2 = (GUser) elements.nextElement();
                        if (gUser2 != gUser && gUser2.canHit == 1 && gUser2.canSelect == 1 && gUser2.visibleReady && !gUser2.isXianZhi(6) && Util.testInterRound(gUser2.mapX, gUser2.mapY, gUser.mapX, gUser.mapY, gUser.viewRadius)) {
                            return;
                        }
                    }
                }
                int min = Math.min(200, (int) gUser.viewRadius);
                Enumeration elements2 = gScene.collection.elements();
                int i = MathFP.MAX_VALUE;
                GNPC gnpc = null;
                while (elements2.hasMoreElements()) {
                    GCollection gCollection = (GCollection) elements2.nextElement();
                    if (gCollection.canCaiJi == 1 && gCollection.canSelect == 1 && gCollection.visibleReady && (distance2 = Util.getDistance2(gCollection.mapX, gCollection.mapY, gUser.mapX, gUser.mapY)) <= min * min && (distance2 < i || (distance2 == i && gCollection.intId < gnpc.intId))) {
                        gnpc = gCollection;
                        i = distance2;
                    }
                }
                if (gnpc == null) {
                    return;
                }
                Enumeration elements3 = gScene.npcs.elements();
                while (elements3.hasMoreElements()) {
                    GNPC gnpc2 = (GNPC) elements3.nextElement();
                    if (gnpc2.canHit == 1 && gnpc2.canSelect == 1 && gnpc2.visibleReady && gnpc2.actionType != 2 && !gnpc2.isXianZhi(6)) {
                        int distance22 = Util.getDistance2(gnpc2.mapX, gnpc2.mapY, gUser.mapX, gUser.mapY);
                        if (gnpc2.Flag == null || distance22 <= 6400) {
                            if (distance22 < i || (distance22 == i && (gnpc instanceof GNPC) && gnpc2.intId < gnpc.intId)) {
                                gnpc = gnpc2;
                                i = distance22;
                            }
                        }
                    }
                }
                if ((gnpc instanceof GNPC) && spriteFromHash == gUser) {
                    return;
                }
                gScene.choicedSpriteType = gnpc.type;
                gScene.choicedSpriteId = gnpc.intId;
                gnpc.distancepre = null;
            }
        }
    }
}
