package com.t4game;

import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;

/* loaded from: classes.dex */
public final class MainlineTaskList {
    private static final String[][] EMPTY = new String[0][];
    private static TcpNetwork connection;
    private static String[][][] offers;
    private static GameUI page;
    private static int pending;
    private static GUser player;
    private static int roleId;
    private static int sequence;

    static {
        String[][] strArr = EMPTY;
        offers = new String[][][]{strArr, strArr};
    }

    private MainlineTaskList() {
    }

    public static void opened(GameScreen gameScreen) {
        GameWorld gameWorld = gameScreen.gameWorld;
        page = gameScreen.f1563ui;
        player = gameWorld.user;
        connection = gameWorld.network;
        roleId = player == null ? 0 : player.intId;
        offers[0] = EMPTY;
        offers[1] = EMPTY;
        pending = 0;
        request(gameScreen);
    }

    public static void cancelled(GameScreen gameScreen) {
        if (gameScreen.f1563ui != null) {
            if ((gameScreen.f1563ui.focus == 0 || gameScreen.f1563ui.focus == 1) && current(gameScreen.gameWorld)) {
                request(gameScreen);
            }
        }
    }

    private static boolean current(GameWorld gameWorld) {
        return gameWorld != null && gameWorld.user != null && gameWorld.user == player && player.intId == roleId && gameWorld.network != null && gameWorld.network == connection && gameWorld.screen != null && gameWorld.screen.State == 30 && gameWorld.screen.dialogId == 0 && gameWorld.screen.f1563ui == page && page != null;
    }

    public static void encodeCancel(IoBuffer ioBuffer, int i, GameWorld gameWorld) {
        ioBuffer.putInt(i);
        RoleQuest roleQuest = (RoleQuest) gameWorld.roleQuestList.questList.get(String.valueOf(i));
        if (roleQuest != null) {
            if (roleQuest.type == 0 || roleQuest.type == 1) {
                ioBuffer.putByte((byte) 79);
            }
        }
    }

    public static boolean consumeCancel(GameWorld gameWorld) {
        UI_List uI_List;
        String str;
        boolean z;
        RoleQuest roleQuest;
        IoBuffer ioBuffer = gameWorld.readBuffer;
        int messageEnd = ioBuffer.messageEnd();
        int index = messageEnd - ioBuffer.getIndex();
        if (index <= 0) {
            return true;
        }
        byte b = ioBuffer.getByte();
        if (index == 1 && (b == 0 || b == 1)) {
            ioBuffer.skipByte(-1);
            return false;
        }
        if (index != 10 || b != -124) {
            ioBuffer.skipByte(messageEnd - ioBuffer.getIndex());
            return true;
        }
        int i = ioBuffer.getInt();
        int i2 = ioBuffer.getInt();
        byte b2 = ioBuffer.getByte();
        if ((b2 != 0 && b2 != 1) || gameWorld.user == null || gameWorld.user.intId != i || i2 <= 0) {
            return true;
        }
        if (b2 == 0) {
            gameWorld.alertManager.addMsg("放弃任务失败");
            return true;
        }
        String valueOf = String.valueOf(i2);
        RoleQuest roleQuest2 = (RoleQuest) gameWorld.roleQuestList.questList.get(valueOf);
        boolean current = current(gameWorld);
        if (roleQuest2 == null || (roleQuest2.type != 0 && roleQuest2.type != 1)) {
            if (current) {
                request(gameWorld.screen);
            }
            return true;
        }
        byte b3 = roleQuest2.type;
        String str2 = roleQuest2.name;
        if (current) {
            uI_List = gameWorld.screen.getUI_ListInPageLabel(b3, 0);
        } else {
            uI_List = null;
        }
        if (uI_List == null) {
            str = null;
            z = false;
        } else {
            String[][] refreshMession = gameWorld.refreshMession(b3);
            short GetCommand = uI_List.GetCommand();
            if (refreshMession == null) {
                str = null;
            } else {
                if (GetCommand >= 0 && GetCommand < refreshMession.length) {
                    str = refreshMession[GetCommand][3];
                } else {
                    str = null;
                }
                int i3 = 0;
                while (true) {
                    if (i3 >= refreshMession.length || i3 >= uI_List.size()) {
                        break;
                    }
                    if (!valueOf.equals(refreshMession[i3][3])) {
                        i3++;
                    } else {
                        uI_List.DeletChoice((short) i3);
                        break;
                    }
                }
            }
            z = page.focus == b3 && valueOf.equals(str) && gameWorld.screen.viewStateOfDialog == 6;
        }
        gameWorld.roleQuestList.delRoleQuest(valueOf);
        if (gameWorld.roleQuestListBack != null && (roleQuest = (RoleQuest) gameWorld.roleQuestListBack.questList.get(valueOf)) != null) {
            roleQuest.state = (byte) 0;
        }
        if (gameWorld.npcFunctionList != null) {
            Iterator it = gameWorld.npcFunctionList.iterator();
            while (it.hasNext()) {
                Object next = it.next();
                if (next instanceof NpcQuest) {
                    NpcQuest npcQuest = (NpcQuest) next;
                    if (npcQuest.f1595id == i2) {
                        npcQuest.npcFunctionId = (short) -2;
                    }
                }
            }
        }
        gameWorld.rushMinLimitedTaskTime();
        if (uI_List != null) {
            if (str2 != null && str2.length() > 0) {
                String[][] strArr = offers[b3];
                boolean z2 = false;
                for (String[] strArr2 : strArr) {
                    if (valueOf.equals(strArr2[3])) {
                        z2 = true;
                    }
                }
                if (!z2) {
                    String[][] strArr3 = (String[][]) Arrays.copyOf(strArr, strArr.length + 1);
                    strArr3[strArr.length] = pendingRow(valueOf, str2, "");
                    showOffers(gameWorld, b3, strArr3);
                }
            }
            if (str != null) {
                String[][] refreshMession2 = gameWorld.refreshMession(b3);
                int i4 = 0;
                while (true) {
                    if (refreshMession2 == null || i4 >= refreshMession2.length) {
                        break;
                    }
                    if (!str.equals(refreshMession2[i4][3])) {
                        i4++;
                    } else {
                        uI_List.setSub_Id((byte) i4);
                        uI_List.scrollVertical();
                        break;
                    }
                }
            }
            if (z) {
                gameWorld.screen.isMissionDetail = false;
                gameWorld.screen.viewStateOfDialog = (byte) 0;
                gameWorld.screen.alert4Dialog = null;
                gameWorld.screen.menu = null;
            }
            request(gameWorld.screen);
        }
        return true;
    }

    private static String[] pendingRow(String str, String str2, String str3) {
        return new String[]{str2 + "【待接取】", (str3.length() == 0 ? "前往任务发放人处接取。" : "前往" + str3 + "处接取。") + "选中此任务可导航。", "", str, "$#0"};
    }

    private static void request(GameScreen gameScreen) {
        if (current(gameScreen.gameWorld)) {
            sequence = sequence != Integer.MAX_VALUE ? 1 + sequence : 1;
            pending = sequence;
            IoBuffer ioBuffer = new IoBuffer();
            ioBuffer.putInt(pending);
            ioBuffer.putByte((byte) 79);
            if (!connection.SendData(MessageCommands.QUEST_DETAILS_MESSAGE, ioBuffer.toBuffer())) {
                pending = 0;
                gameScreen.gameWorld.alertManager.addMsg("未能读取可接任务，请重新打开任务列表。");
            }
        }
    }

    private static String string(IoBuffer ioBuffer, int i) {
        if (i - ioBuffer.getIndex() < 2) {
            throw new IllegalArgumentException();
        }
        if (ioBuffer.getUnsignedShort() > i - ioBuffer.getIndex()) {
            throw new IllegalArgumentException();
        }
        ioBuffer.skipByte(-2);
        return ioBuffer.getString();
    }

    public static String[][] rows(GameWorld gameWorld, int i, String[][] strArr) {
        if ((i != 0 && i != 1) || offers[i].length == 0 || !current(gameWorld)) {
            return strArr;
        }
        String[][] strArr2 = offers[i];
        int length = strArr == null ? 0 : strArr.length;
        int i2 = 0;
        for (String[] strArr3 : strArr2) {
            if (!gameWorld.roleQuestList.questList.containsKey(strArr3[3])) {
                i2++;
            }
        }
        if (i2 == 0) {
            return strArr;
        }
        String[][] strArr4 = new String[i2 + length][];
        if (length > 0) {
            System.arraycopy(strArr, 0, strArr4, 0, length);
        }
        for (String[] strArr5 : strArr2) {
            if (!gameWorld.roleQuestList.questList.containsKey(strArr5[3])) {
                strArr4[length] = strArr5;
                length++;
            }
        }
        return strArr4;
    }

    public static boolean selected(GameScreen gameScreen, RoleQuest roleQuest, int i) {
        if (roleQuest != null) {
            return false;
        }
        if (current(gameScreen.gameWorld) && (page.focus == 0 || page.focus == 1)) {
            for (String[] strArr : offers[page.focus]) {
                if (strArr[3].equals(String.valueOf(i))) {
                    gameScreen.isFormQuickStarManager = false;
                    gameScreen.setQuestId(i);
                    gameScreen.setActionId((byte) 9);
                    gameScreen.gameWorld.send_QUEST_QUICK_LEAD_MESSAGE(i);
                    return true;
                }
            }
        }
        return true;
    }

    public static boolean receive(GameWorld gameWorld) {
        IoBuffer ioBuffer = gameWorld.readBuffer;
        int messageEnd = ioBuffer.messageEnd();
        if (ioBuffer.getIndex() >= messageEnd) {
            return false;
        }
        if (ioBuffer.getByte() != -125) {
            ioBuffer.skipByte(-1);
            return false;
        }
        if (messageEnd - ioBuffer.getIndex() < 10) {
            ioBuffer.skipByte(messageEnd - ioBuffer.getIndex());
            return true;
        }
        int i = ioBuffer.getInt();
        int i2 = ioBuffer.getInt();
        if (!current(gameWorld) || i != pending || pending == 0 || i2 != roleId) {
            ioBuffer.skipByte(messageEnd - ioBuffer.getIndex());
            return true;
        }
        pending = 0;
        int unsignedShort = ioBuffer.getUnsignedShort();
        if (unsignedShort == 65535) {
            ioBuffer.skipByte(messageEnd - ioBuffer.getIndex());
            gameWorld.alertManager.addMsg("暂时无法读取可接任务，请稍后重新打开任务列表。");
            return true;
        }
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (int i3 = 0; i3 < unsignedShort; i3++) {
            try {
                if (messageEnd - ioBuffer.getIndex() < 11) {
                    throw new IllegalArgumentException();
                }
                byte b = ioBuffer.getByte();
                int i4 = ioBuffer.getInt();
                ioBuffer.getUnsignedShort();
                String string = string(ioBuffer, messageEnd);
                String string2 = string(ioBuffer, messageEnd);
                if ((b != 0 && b != 1) || i4 <= 0 || string.length() == 0) {
                    throw new IllegalArgumentException();
                }
                String valueOf = String.valueOf(i4);
                if (!gameWorld.roleQuestList.questList.containsKey(valueOf)) {
                    (b == 0 ? arrayList : arrayList2).add(pendingRow(valueOf, string, string2));
                }
            } catch (IllegalArgumentException e) {
                ioBuffer.skipByte(messageEnd - ioBuffer.getIndex());
                gameWorld.alertManager.addMsg("未能读取可接任务，请重新打开任务列表。");
                return true;
            }
        }
        if (ioBuffer.getIndex() != messageEnd) {
            throw new IllegalArgumentException();
        }
        showOffers(gameWorld, 0, (String[][]) arrayList.toArray(new String[arrayList.size()][]));
        showOffers(gameWorld, 1, (String[][]) arrayList2.toArray(new String[arrayList2.size()][]));
        return true;
    }

    private static void showOffers(GameWorld gameWorld, int i, String[][] strArr) {
        String[][] strArr2 = offers[i];
        if (Arrays.deepEquals(strArr2, strArr)) {
            return;
        }
        char c = 0;
        UI_List uI_ListInPageLabel = gameWorld.screen.getUI_ListInPageLabel((byte) i, 0);
        int size = uI_ListInPageLabel.size() - strArr2.length;
        int GetCommand = uI_ListInPageLabel.GetCommand();
        String str = (GetCommand < size || GetCommand >= uI_ListInPageLabel.size()) ? null : strArr2[GetCommand - size][3];
        for (int i2 = 0; i2 < strArr2.length; i2++) {
            uI_ListInPageLabel.DeletChoice((short) (uI_ListInPageLabel.size() - 1));
        }
        offers[i] = strArr;
        int i3 = 0;
        while (i3 < strArr.length) {
            String[] strArr3 = strArr[i3];
            int column = uI_ListInPageLabel.getColumn();
            ListItem[] listItemArr = new ListItem[column];
            int i4 = 0;
            while (i4 < column) {
                listItemArr[i4] = new ListItem(uI_ListInPageLabel);
                listItemArr[i4].Init(null, new int[]{ClientPalette.FBBodyFontColor}, new String[]{strArr3[c]}, strArr3[1] + strArr3[4], ClientPalette.MISSION_DETAIL_UNDERLINE_CHAR, 9291327, null, false);
                i4++;
                c = 0;
            }
            uI_ListInPageLabel.addChoice(listItemArr);
            if (strArr3[3].equals(str)) {
                GetCommand = size + i3;
            }
            i3++;
            c = 0;
        }
        if (uI_ListInPageLabel.size() > 0) {
            if (gameWorld.screen.f1563ui.focus == i && !gameWorld.screen.getUI_PageLable(i).selfFocus) {
                uI_ListInPageLabel.setFocus(true);
            }
            uI_ListInPageLabel.setSub_Id((byte) Math.max(0, Math.min(GetCommand, uI_ListInPageLabel.size() - 1)));
            uI_ListInPageLabel.scrollVertical();
        }
    }
}
