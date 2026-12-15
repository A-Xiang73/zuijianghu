package com.t4game;

import android.os.SystemClock;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/* loaded from: classes.dex */
public final class TaskNavigationUi {
    private static TcpNetwork connection;
    private static long deadline;
    private static byte[] detail;
    private static int npc;
    private static GameWorld owner;
    private static final LinkedHashMap<Integer, Integer> pending = new LinkedHashMap<>();
    private static GUser player;
    private static int requested;
    private static int scene;
    private static int showing;
    private static int travelGeneration;
    private static int travelNpc;
    private static int travelScene;
    private static int travelling;

    static void decode(GameWorld gameWorld, byte[] bArr) {
        gameWorld.openTaskCompletion(bArr);
    }

    private static void bind(GameWorld gameWorld) {
        if (owner != gameWorld || player != gameWorld.user || connection != gameWorld.network) {
            owner = gameWorld;
            player = gameWorld.user;
            connection = gameWorld.network;
            pending.clear();
            travelGeneration = 0;
            travelling = 0;
            scene = 0;
            npc = 0;
            showing = 0;
            requested = 0;
            detail = null;
        }
    }

    public static boolean walking(GameWorld gameWorld) {
        AutoCombatController autoCombatController = gameWorld.autoCombatController;
        return autoCombatController != null && gameWorld.user != null && autoCombatController.v54NavNetwork == gameWorld.network && autoCombatController.v54NavUser == gameWorld.user && autoCombatController.v54NavActive != 0 && autoCombatController.v54NavPath == autoCombatController.v54NavActive && gameWorld.user.controlType == 1;
    }

    public static boolean keepMenu(GameWorld gameWorld) {
        AutoCombatController autoCombatController = gameWorld.autoCombatController;
        return (autoCombatController == null || autoCombatController.v54NavActive == 0 || autoCombatController.v54NavAck != autoCombatController.v54NavActive || gameWorld.screen == null || (gameWorld.screen.State != 11 && gameWorld.screen.State != 21 && (gameWorld.screen.State != 30 || gameWorld.screen.dialogId == 0 || gameWorld.screen.dialogId == 40))) ? false : true;
    }

    public static boolean ready(GameWorld gameWorld, RoleQuest roleQuest, int i) {
        if (roleQuest == null) {
            return false;
        }
        if ((roleQuest.type != 0 && roleQuest.type != 1) || roleQuest.state != 1 || i <= 0) {
            return false;
        }
        bind(gameWorld);
        if (roleQuest.f1616id != requested && roleQuest.f1616id != showing && pending.size() < 127) {
            pending.put(Integer.valueOf(roleQuest.f1616id), Integer.valueOf(i));
        }
        return true;
    }

    private static boolean active(GameWorld gameWorld, int i) {
        RoleQuest roleQuest;
        if (gameWorld.roleQuestList == null || (roleQuest = (RoleQuest) gameWorld.roleQuestList.questList.get(String.valueOf(i))) == null || roleQuest.state != 1) {
            return false;
        }
        return roleQuest.type == 0 || roleQuest.type == 1;
    }

    private static boolean available(GameWorld gameWorld) {
        return (gameWorld.user == null || gameWorld.user.attr_baseHP <= 0 || gameWorld.user.spriteState == 1 || gameWorld.user.actionType == 2 || gameWorld.RoleDeathCommTitleMenuOn || gameWorld.screen == null || !gameWorld.screen.isInDefaultStateAndNotHaveDailog() || gameWorld.loading != GameWorld.NOLOADING || Defaults.lockKeyPress || gameWorld.isLockDeliverQuest || (gameWorld.guideManager != null && gameWorld.guideManager.isOn())) ? false : true;
    }

    private static boolean atNpc(GameWorld gameWorld, int i, int i2) {
        GNPC gnpc;
        if (gameWorld.sceneId != i2 || gameWorld.scene == null || gameWorld.scene.npcs == null || (gnpc = (GNPC) gameWorld.scene.npcs.get(String.valueOf(i))) == null || !gnpc.visibleReady) {
            return false;
        }
        int i3 = gameWorld.user.mapX - gnpc.mapX;
        int i4 = gameWorld.user.mapY - gnpc.mapY;
        return (i3 * i3) + (i4 * i4) <= 6400;
    }

    public static void tick(GameWorld gameWorld) {
        bind(gameWorld);
        if (showing != 0 && (gameWorld.screen == null || gameWorld.screen.State != 30 || gameWorld.screen.dialogId != 40)) {
            showing = 0;
        }
        if (travelling != 0) {
            AutoCombatController autoCombatController = gameWorld.autoCombatController;
            if (!active(gameWorld, travelling) || autoCombatController == null || autoCombatController.v54NavActive != travelGeneration) {
                travelling = 0;
            } else if (atNpc(gameWorld, travelNpc, travelScene) && !walking(gameWorld) && available(gameWorld)) {
                pending.put(Integer.valueOf(travelling), Integer.valueOf(travelNpc));
                travelling = 0;
            }
        }
        if (requested != 0 && (!active(gameWorld, requested) || (detail == null && SystemClock.uptimeMillis() >= deadline))) {
            requested = 0;
            detail = null;
        }
        if (!(requested == 0 && pending.isEmpty()) && available(gameWorld)) {
            if (detail != null) {
                byte[] bArr = detail;
                detail = null;
                int i = requested;
                requested = 0;
                GameScreen gameScreen = gameWorld.screen;
                gameWorld.choicedFunctionNPCId = npc;
                gameWorld.NpcMissionComeInFromList = false;
                gameWorld.npcFunctionList.removeAllElements();
                gameWorld.selectMissionPosInList = (byte) 0;
                GameScreen.focusOfDialog = (byte) 0;
                gameWorld.typeQusetDetailTrigger = (byte) -2;
                gameWorld.loadTypeMessageCommand = MessageCommands.QUEST_DETAILS_MESSAGE;
                decode(gameWorld, bArr);
                showing = i;
                return;
            }
            if (requested != 0) {
                return;
            }
            Iterator<Map.Entry<Integer, Integer>> it = pending.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<Integer, Integer> next = it.next();
                int intValue = next.getKey().intValue();
                int intValue2 = next.getValue().intValue();
                it.remove();
                if (active(gameWorld, intValue)) {
                    gameWorld.sendBuffer.clearSend();
                    gameWorld.sendBuffer.putInt(intValue);
                    gameWorld.sendBuffer.putByte((byte) 78);
                    if (gameWorld.network.SendData(MessageCommands.QUEST_DETAILS_MESSAGE, gameWorld.sendBuffer.toBuffer())) {
                        requested = intValue;
                        npc = intValue2;
                        deadline = SystemClock.uptimeMillis() + 15000;
                        return;
                    }
                    gameWorld.alertManager.addMsg("任务详情请求失败，可从任务列表重新打开");
                    return;
                }
            }
        }
    }

    public static boolean receive(GameWorld gameWorld) {
        boolean receive = MainlineTaskList.receive(gameWorld);
        if (receive) {
            return receive;
        }
        IoBuffer ioBuffer = gameWorld.readBuffer;
        int messageEnd = ioBuffer.messageEnd();
        if (messageEnd == ioBuffer.getIndex()) {
            return false;
        }
        if (ioBuffer.getByte() != -127) {
            ioBuffer.skipByte(-1);
            return false;
        }
        bind(gameWorld);
        int index = messageEnd - ioBuffer.getIndex();
        if (index < 12) {
            ioBuffer.skipByte(index);
            return true;
        }
        int i = ioBuffer.getInt();
        int i2 = ioBuffer.getInt();
        int i3 = ioBuffer.getInt();
        int index2 = messageEnd - ioBuffer.getIndex();
        if (i == requested && requested != 0 && i2 == npc && i3 > 0 && index2 >= 5 && index2 <= 32767 && active(gameWorld, i)) {
            byte b = ioBuffer.getByte();
            int i4 = ioBuffer.getInt();
            ioBuffer.skipByte(-5);
            if (b == 0 && i4 == i) {
                detail = new byte[index2];
                ioBuffer.getByteBuffer(detail, 0, (short) index2);
                scene = i3;
                return true;
            }
        }
        if (i == requested) {
            requested = 0;
            detail = null;
        }
        ioBuffer.skipByte(index2);
        return true;
    }

    public static String button(GameWorld gameWorld) {
        return (showing == 0 || showing != gameWorld.selectMissionId || atNpc(gameWorld, npc, scene)) ? "完成任务" : "前往交付";
    }

    public static boolean navigateInstead(GameWorld gameWorld, int i) {
        if (gameWorld != owner || gameWorld.user != player || gameWorld.network != connection || showing != i || !active(gameWorld, i) || atNpc(gameWorld, npc, scene)) {
            return false;
        }
        if (gameWorld.sendNpcLeadMessage((byte) 9, i, npc, (short) -1, (byte) -1)) {
            travelling = i;
            travelNpc = npc;
            travelScene = scene;
            travelGeneration = gameWorld.autoCombatController.v54NavActive;
            gameWorld.screen.setState((short) 10, false);
            return true;
        }
        return true;
    }

    private TaskNavigationUi() {
    }
}
