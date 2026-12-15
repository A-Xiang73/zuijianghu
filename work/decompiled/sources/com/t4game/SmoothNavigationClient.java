package com.t4game;

import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.io.DataOutputStream;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;

/* loaded from: classes.dex */
final class SmoothNavigationClient {
    private static int taskGeneration;
    private static WeakReference<Object> announced = new WeakReference<>(null);
    private static WeakReference<Object> taskOutput = new WeakReference<>(null);

    SmoothNavigationClient() {
    }

    static boolean sendTracked(TcpNetwork tcpNetwork, int i, byte[] bArr) {
        DataOutputStream dataOutputStream = tcpNetwork.ownedOutput;
        boolean SendData = tcpNetwork.SendData(i, bArr);
        if (SendData && i == 8 && bArr.length == 17 && bArr[0] == 9) {
            ByteBuffer wrap = ByteBuffer.wrap(bArr);
            int i2 = wrap.getInt(13);
            if (wrap.getInt(9) == 1312904753 && i2 > 0) {
                synchronized (SmoothNavigationClient.class) {
                    if (dataOutputStream != null) {
                        if (dataOutputStream == tcpNetwork.ownedOutput) {
                            taskOutput = new WeakReference<>(dataOutputStream);
                            taskGeneration = i2;
                            if (announced.get() != dataOutputStream && tcpNetwork.SendData(MessageCommands.ROLE_MOVE_LIST, ByteBuffer.allocate(8).putInt(1398229809).putInt(i2).array())) {
                                announced = new WeakReference<>(dataOutputStream);
                            }
                        }
                    }
                    return SendData;
                }
            }
        }
        return SendData;
    }

    private static synchronized boolean ownsOutput(TcpNetwork tcpNetwork, int i) {
        boolean z;
        synchronized (SmoothNavigationClient.class) {
            if (i == taskGeneration && tcpNetwork.ownedOutput != null) {
                z = taskOutput.get() == tcpNetwork.ownedOutput;
            }
        }
        return z;
    }

    static void applyNavigationPath(GameWorld gameWorld) {
        IoBuffer ioBuffer = gameWorld.readBuffer;
        int index = ioBuffer.getIndex();
        int i = ioBuffer.getInt();
        short s = ioBuffer.getShort();
        ioBuffer.skipByte(index - ioBuffer.getIndex());
        HangupAnchor.applyNavigationPath(gameWorld);
        AutoPathWalk autoPathWalk = gameWorld.autoPathWalk;
        AutoCombatController autoCombatController = gameWorld.autoCombatController;
        if (s > 0 && i == gameWorld.sceneId && autoPathWalk != null && autoCombatController != null && autoPathWalk.packet.length == 9 && autoPathWalk.packet[0] == 9 && autoPathWalk.user == gameWorld.user && autoPathWalk.network == gameWorld.network) {
            if ((autoPathWalk.sceneId != i || autoPathWalk.scene != gameWorld.scene) && gameWorld.user.scene == gameWorld.scene && gameWorld.user.attr_baseHP > 0 && gameWorld.user.controlType == 1 && !gameWorld.user.DestPos.isEmpty() && autoPathWalk.generation > 0 && autoCombatController.v54NavActive == autoPathWalk.generation && autoCombatController.v54NavPath == autoPathWalk.generation && ownsOutput(gameWorld.network, autoPathWalk.generation)) {
                gameWorld.autoPathWalk = new AutoPathWalk(gameWorld, autoPathWalk.generation, autoPathWalk.packet, autoPathWalk.retried);
            }
        }
    }
}
