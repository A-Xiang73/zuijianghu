package com.t4game;

/* loaded from: classes.dex */
final class SceneEntryReady {
    private static final byte[] EMPTY = new byte[0];
    private final TcpNetwork connection;
    private final PageIo page;
    private final GUser role;
    private final int roleId;
    private final short scene;

    SceneEntryReady(GameWorld gameWorld, TcpNetwork tcpNetwork, PageIo pageIo) {
        this.connection = tcpNetwork;
        this.page = pageIo;
        this.role = gameWorld.user;
        this.roleId = this.role == null ? 0 : this.role.intId;
        this.scene = gameWorld.sceneId;
    }

    static boolean live(TcpNetwork tcpNetwork) {
        return TcpNetwork.tcpOpen && (tcpNetwork.tcpState == TcpNetwork.TCP_OPEN || tcpNetwork.tcpState == TcpNetwork.TCP_NORMAL_STATE);
    }

    static boolean replacesRequest(int i, IoBuffer ioBuffer) {
        if (i == 10 || i == 32) {
            return true;
        }
        if (i != 45 || ioBuffer.getIndex() >= ioBuffer.messageEnd()) {
            return false;
        }
        byte b = ioBuffer.getByte();
        ioBuffer.skipByte(-1);
        return b == 1;
    }

    static boolean skipFailedFrame(IoBuffer ioBuffer, int i) {
        if (i < 0 || i >= ioBuffer.length) {
            return false;
        }
        ioBuffer.skipByte((i + 1) - ioBuffer.getIndex());
        int messageEnd = ioBuffer.messageEnd();
        if (messageEnd <= i || messageEnd >= ioBuffer.length) {
            return false;
        }
        ioBuffer.skipByte(messageEnd - ioBuffer.getIndex());
        return true;
    }

    void retry(GameWorld gameWorld) {
        if (gameWorld.network != this.connection || this.connection.pageIo != this.page || gameWorld.user != this.role || ((this.role != null && this.role.intId != this.roleId) || gameWorld.sceneId != this.scene || GameWorld.requestResFlag != 2 || !live(this.connection))) {
            gameWorld.pendingSceneReady = null;
            return;
        }
        if (!TcpNetwork.sendBlock || this.connection.ownedOutput == null) {
            return;
        }
        if (this.connection.SendData(10, EMPTY) || !live(this.connection)) {
            gameWorld.pendingSceneReady = null;
        }
    }
}
