package com.t4game;

/* loaded from: classes.dex */
final class ExchangeDiskRider {
    ExchangeDiskRider() {
    }

    static byte nextFrame(GSprite gSprite) {
        byte b = gSprite.nowFrame;
        if (gSprite.horseObjectData != null && gSprite.horseObjectData.intId == 24993 && gSprite.actionType == 0 && ((gSprite.actionId == 0 || gSprite.actionId == 1) && !gSprite.drawOutFlag && b >= 0 && (GameWorld.tickCounter & 3) == 0)) {
            return b;
        }
        return (byte) (b + 1);
    }

    static int travelPose(GSprite gSprite) {
        if (gSprite.actionId != 3 || gSprite.actionType != 1 || gSprite.drawOutFlag || gSprite.horseObjectData.getIntId() != 24993) {
            return -1;
        }
        byte actionAnimDataIndex = gSprite.objectData.getActionAnimDataIndex(0, gSprite.dir);
        if (actionAnimDataIndex >= 0) {
            return actionAnimDataIndex;
        }
        byte actionAnimDataIndexLR = gSprite.objectData.getActionAnimDataIndexLR(0, gSprite.dir);
        if (actionAnimDataIndexLR < 0) {
            return -1;
        }
        return actionAnimDataIndexLR | 256;
    }
}
