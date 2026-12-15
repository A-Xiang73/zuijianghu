package com.t4game;

/* loaded from: classes.dex */
final class PrivateChat {
    private PrivateChat() {
    }

    static byte[] request(GameWorld gameWorld, TcpNetwork tcpNetwork, byte[] bArr) {
        byte[] chatRequest = DropSupplyClient.chatRequest(gameWorld, tcpNetwork, bArr);
        if (chatRequest == null || chatRequest.length == 0 || chatRequest[0] != 1) {
            return chatRequest;
        }
        byte[] bArr2 = new byte[chatRequest.length + 4];
        System.arraycopy(chatRequest, 0, bArr2, 0, chatRequest.length);
        bArr2[chatRequest.length] = 80;
        bArr2[chatRequest.length + 1] = 77;
        bArr2[chatRequest.length + 2] = 48;
        bArr2[chatRequest.length + 3] = 49;
        return bArr2;
    }

    static ChatMessage create(GameWorld gameWorld, int i, int i2) {
        ChatMessage chatMessage = new ChatMessage();
        if (i == 1 && i2 == 1) {
            chatMessage.privateOutgoingAuthorId = gameWorld.user.intId;
        }
        return chatMessage;
    }

    static int author(ChatMessage chatMessage) {
        return chatMessage.privateOutgoingAuthorId != 0 ? chatMessage.privateOutgoingAuthorId : chatMessage.spriteId;
    }

    static void render(ChatMessage chatMessage, String str, GameWorld gameWorld) {
        if (chatMessage.type != 1 || chatMessage.name == null || chatMessage.name.length() == 0) {
            chatMessage.initMessage(str);
            return;
        }
        String str2 = chatMessage.name;
        if (chatMessage.privateOutgoingAuthorId != 0) {
            chatMessage.name = "发给" + str2;
        } else if (chatMessage.spriteId != gameWorld.user.intId) {
            chatMessage.name = "来自" + str2;
        }
        try {
            chatMessage.initMessage(str);
        } finally {
            chatMessage.name = str2;
        }
    }
}
