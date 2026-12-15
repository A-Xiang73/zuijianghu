package com.t4game;

import java.util.Vector;

/* loaded from: classes.dex */
public final class ChatChannelFilter {
    private ChatChannelFilter() {
    }

    public static boolean visible(ChatMessage chatMessage) {
        byte chatSetIndex = Defaults.getChatSetIndex(chatMessage.type);
        return chatSetIndex < 0 || Defaults.testOpenSystemSet((byte) 1, chatSetIndex);
    }

    public static UI_List settingsList(GameScreen gameScreen, byte b, int i) {
        if (gameScreen.State == 30 && gameScreen.dialogId == 30) {
            return gameScreen.getUI_ListInPageLabel(b, i);
        }
        return null;
    }

    public static void settingsApplied(GameWorld gameWorld) {
        GameScreen gameScreen = gameWorld.screen;
        byte b = 0;
        while (true) {
            Object obj = null;
            if (b >= gameWorld.chatVector.length) {
                break;
            }
            Vector vector = gameWorld.chatVector[b];
            int chatViewFocus = gameWorld.getChatViewFocus(b);
            if (chatViewFocus >= 0 && chatViewFocus < vector.size()) {
                obj = vector.elementAt(chatViewFocus);
            }
            removeHidden(vector);
            if (chatViewFocus >= 0) {
                gameWorld.setChatState(b, (byte) Math.max(0, obj == null ? -1 : vector.indexOf(obj)));
            }
            if (gameScreen.State == 21 && gameScreen.pageOfDialog == b) {
                GameScreen.focusOfDialog = (byte) Math.max(0, gameWorld.getChatViewFocus(b));
            }
            b = (byte) (b + 1);
        }
        removeHidden(gameWorld.curruntChat);
        if (gameScreen.State == 21 && gameScreen.chat != null && !visible(gameScreen.chat)) {
            gameScreen.chat = null;
            gameScreen.showIntro = false;
            gameScreen.viewStateOfDialog = (byte) 0;
        }
    }

    private static void removeHidden(Vector vector) {
        for (int size = vector.size() - 1; size >= 0; size--) {
            if (!visible((ChatMessage) vector.elementAt(size))) {
                vector.removeElementAt(size);
            }
        }
    }
}
