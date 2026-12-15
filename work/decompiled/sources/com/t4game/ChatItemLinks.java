package com.t4game;

import java.util.Vector;

/* loaded from: classes.dex */
final class ChatItemLinks {
    ChatItemLinks() {
    }

    static boolean pointer(GameScreen gameScreen) {
        Vector vector = gameScreen.gameWorld.chatVector[gameScreen.pageOfDialog];
        for (int max = Math.max(0, gameScreen.vectorEndNum); max <= gameScreen.vectorStartNum && max < vector.size(); max++) {
            ChatMessage chatMessage = (ChatMessage) vector.elementAt(max);
            int pointedGoodsIndex = chatMessage.pointedGoodsIndex();
            if (pointedGoodsIndex >= 0) {
                GameScreen.focusOfDialog = (byte) max;
                gameScreen.chat = chatMessage;
                gameScreen.gameWorld.funcMenuManager.process((short) 66);
                gameScreen.gameWorld.funcMenuManager.showChatItem(pointedGoodsIndex);
                PointerUtil.clearReleasePointer();
                return true;
            }
        }
        return false;
    }

    static boolean ownMenu(GameScreen gameScreen, int i) {
        if (i != -5 && i != -6) {
            return false;
        }
        Vector vector = gameScreen.gameWorld.chatVector[gameScreen.pageOfDialog];
        byte b = GameScreen.focusOfDialog;
        if (b < 0 || b >= vector.size()) {
            return false;
        }
        ChatMessage chatMessage = (ChatMessage) vector.elementAt(b);
        if (chatMessage.spriteId != gameScreen.gameWorld.user.intId || chatMessage.goods == null || chatMessage.goods.length == 0) {
            return false;
        }
        gameScreen.chat = chatMessage;
        gameScreen.gameWorld.funcMenuManager.process((short) 66);
        return true;
    }
}
