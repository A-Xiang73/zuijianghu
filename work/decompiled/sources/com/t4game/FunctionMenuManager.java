package com.t4game;

import com.t4game.mmorpg.dreamgame.ClientConstants;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.util.Objects;
import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public class FunctionMenuManager {
    public static final byte TREE_NULL = -1;
    private UI_Menu checkMenu;
    private byte checkMenuType;
    private GameWorld gameWorld;
    private FunctionMenu[] menuFunction;
    private FunctionMenuTree[] menuTree;
    private int roleId;
    private String roleName;
    private GameScreen screen;
    private UI_Menu treeMenu;
    private byte crntMenuTreeId = -1;
    private boolean isMenuFunctionUpdated = false;
    private final byte CHECKMENUTYPE_CHAT = 1;
    private final byte CHECKMENUTYPE_OTHERPLAYER = 2;

    public FunctionMenuManager(GameWorld gameWorld) {
        this.gameWorld = gameWorld;
        this.screen = gameWorld.screen;
    }

    private void createCheckMenu(byte b) {
        this.checkMenuType = b;
        switch (this.checkMenuType) {
            case 1:
                this.checkMenu = new UI_Menu(this.screen.chat.getGoodNames());
                this.checkMenu.setColor(this.screen.chat.getGoodColors());
                this.screen.viewStateOfDialog = (byte) 3;
                break;
        }
    }

    private void doCommonMenu(FunctionMenu functionMenu) {
        this.gameWorld.send_FUNCTION_COMMON_MEESAGE(functionMenu.getId(), functionMenu.getFunctionId());
    }

    private void doFunctionMenu(short s) {
        process(s);
        processSetDialog(s);
    }

    private void process(FunctionMenu functionMenu) {
        FunctionMenu[] subMenu = functionMenu.getSubMenu();
        if (subMenu != null) {
            this.menuFunction = subMenu;
            initTreeMenu();
        } else if (functionMenu.isCommon()) {
            doCommonMenu(functionMenu);
        } else {
            doFunctionMenu(functionMenu.getId());
        }
    }

    private void processSetDialog(short s) {
        switch (s) {
            case 4:
                setDialog((short) 0);
                break;
            case 5:
                setDialog((short) 17);
                break;
            case 6:
                setDialog((short) 16);
                break;
            case 10:
                setDialog((short) 42);
                break;
            case 11:
                if (this.gameWorld.teamList.size() <= 0) {
                    this.gameWorld.alertManager.addMsg("你还没有在队伍中");
                    break;
                } else {
                    setDialog((short) 21);
                    break;
                }
            case 15:
                this.screen.gotoEmailFromMenu = true;
                setState((byte) 99, true);
                this.gameWorld.starManager.removeForFunctionType(13);
                break;
            case 18:
                setState((byte) 21, true);
                this.gameWorld.starManager.removeForFunctionType(12);
                break;
            case 20:
                if (Defaults.isGuest) {
                    setState((byte) 23, true);
                    break;
                }
                break;
            case 25:
                setDialog((short) 7);
                this.gameWorld.starManager.removeForFunctionType(4);
                break;
            case MessageCommands.UPGRADE_RSP_MESSAGE /* 26 */:
                this.screen.gotoDialogFlag[2] = true;
                setDialog((short) 3);
                this.gameWorld.starManager.removeForFunctionType(4);
                break;
            case MessageCommands.ROLE_SKILL_MESSAGE /* 27 */:
                setDialog((short) 4);
                this.gameWorld.starManager.removeForFunctionType(4);
                break;
            case 28:
                setDialog((short) 5);
                this.gameWorld.starManager.removeForFunctionType(4);
                break;
            case MessageCommands.ROLE_DRUGBAG_MESSAGE /* 29 */:
                setDialog((short) 6);
                this.gameWorld.starManager.removeForFunctionType(4);
                break;
            case 30:
                setDialog((short) 126);
                this.gameWorld.starManager.removeForFunctionType(10);
                break;
            case 31:
                setDialog((short) 15);
                break;
            case 32:
                setDialog((short) 32);
                break;
            case 35:
                setDialog((short) 30);
                break;
            case 36:
                setDialog((short) 36);
                this.gameWorld.starManager.removeForFunctionType(8);
                break;
            case 37:
                setDialog((short) 15);
                this.gameWorld.starManager.removeForFunctionType(7);
                break;
            case MessageCommands.NPC_FUNCTION_GANG_KICKOUT_MESSAGE /* 102 */:
                BattleMounts.getInstance().setDialog((byte) 0);
                setDialog(GameScreen.DIALOG_BATTLE_MOUNTS);
                break;
            case MessageCommands.ATTACK_MESSAGE /* 108 */:
                this.screen.setDialog(GameScreen.DIALOG_BLOODSHED_LUNG);
                break;
            case MessageCommands.NPC_DROP_LIST_MESSAGE /* 110 */:
                this.screen.setDialog(GameScreen.DIALOG_SOULEATER_REFININGSOUL_LUNG);
                break;
            case MessageCommands.DUEL_RESULT_MESSAGE /* 117 */:
                this.screen.setDialog(GameScreen.DIALOG_ACTIVIEY_ZHENQI_XIULIAN);
                break;
            case MessageCommands.QUEST_DETAILS_MESSAGE /* 118 */:
                this.screen.setDialog(GameScreen.DIALOG_ACTIVIEY_ZHENQI_SKILL);
                break;
        }
    }

    private void setDialog(short s) {
        this.screen.setDialog(s);
    }

    private void setState(byte b, boolean z) {
        this.screen.setState(b, z);
    }

    public void draw(Graphics graphics) {
        try {
            if (this.checkMenu != null) {
                this.checkMenu.draw(graphics);
            } else if (this.treeMenu != null) {
                this.treeMenu.draw(graphics);
            }
        } catch (Exception e) {
        }
    }

    public byte getCrntMenuTreeId() {
        return this.crntMenuTreeId;
    }

    public FunctionMenu[] getMenuFunction() {
        return this.menuFunction;
    }

    public FunctionMenuTree[] getMenuTree() {
        return this.menuTree;
    }

    public void initTreeMenu() {
        short parentId = this.menuFunction[0].getParentId();
        if (this.isMenuFunctionUpdated) {
            int topMenuId = this.menuFunction[0].getTopMenuId();
            if (parentId != -1) {
                this.menuFunction = this.menuTree[topMenuId].getMenu(parentId).getSubMenu();
            } else {
                this.menuFunction = this.menuTree[topMenuId].getMenu();
            }
        }
        restoreChatItemAction();
        int length = this.menuFunction.length;
        String[] strArr = new String[length];
        byte[] bArr = new byte[length];
        int i = 0;
        for (byte b = 0; b < length; b = (byte) (b + 1)) {
            if (this.menuFunction[b].getId() == 132 && GameScreen.getInstance().gameworld_user.grade < 60) {
                i++;
                bArr[b] = this.menuFunction[b].isOn() ? (byte) -1 : b;
            } else if (this.menuFunction[b].getId() != 129 || GameScreen.getInstance().gameworld_user.grade >= 70) {
                strArr[b] = this.menuFunction[b].getName();
                bArr[b] = this.menuFunction[b].isOn() ? (byte) -1 : b;
            } else {
                i++;
                bArr[b] = this.menuFunction[b].isOn() ? (byte) -1 : b;
            }
        }
        String[] strArr2 = new String[length - i];
        byte b2 = 0;
        for (byte b3 = 0; b3 < length; b3 = (byte) (b3 + 1)) {
            if (strArr[b3] != null) {
                strArr2[b2] = strArr[b3];
                b2 = (byte) (b2 + 1);
            }
        }
        this.treeMenu = new UI_Menu(strArr2);
        this.treeMenu.setDisableItemIndex(bArr);
        this.treeMenu.index = (byte) 0;
    }

    public boolean isMenuFunctionUpdated() {
        return this.isMenuFunctionUpdated;
    }

    public void keyPressed(int i) {
        try {
            if (this.checkMenu != null) {
                this.checkMenu.keyEvent(i);
                processCheckMenu();
            }
            if (this.treeMenu == null) {
                setState((byte) 10, true);
                return;
            }
            this.treeMenu.keyEvent(i);
            byte command = this.treeMenu.getCommand();
            switch (command) {
                case -3:
                    this.gameWorld.alertManager.addMsg("你的级别不够，请继续练级！");
                    break;
                case -2:
                    int topMenuId = this.menuFunction[0].getTopMenuId();
                    short parentId = this.menuFunction[0].getParentId();
                    if (parentId == -1) {
                        releaseTreeMenu();
                        if (this.screen.State != 21) {
                            if (this.screen.State != 30) {
                                setState((byte) 10, true);
                                break;
                            }
                        } else {
                            this.screen.viewStateOfDialog = (byte) 0;
                            break;
                        }
                    } else {
                        short parentId2 = this.menuTree[topMenuId].getMenu(parentId).getParentId();
                        if (parentId2 != -1) {
                            this.menuFunction = this.menuTree[topMenuId].getMenu(parentId2).getSubMenu();
                        } else {
                            this.menuFunction = this.menuTree[topMenuId].getMenu();
                        }
                        initTreeMenu();
                        break;
                    }
                    break;
                case -1:
                    break;
                default:
                    process(this.menuFunction[command]);
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void lockRole(String str, int i) {
        this.roleName = str;
        this.roleId = i;
    }

    public int pointer() {
        if (this.checkMenu == null) {
            return this.treeMenu.pointer();
        }
        int pointer = this.checkMenu.pointer();
        processCheckMenu();
        return pointer;
    }

    public void process(short s) {
        int i;
        int i2;
        int i3;
        short s2;
        if (this.gameWorld.selectPlayer != null) {
            i = this.gameWorld.selectPlayer.intId;
            String str = this.gameWorld.selectPlayer.name;
        } else {
            i = -1;
        }
        if (this.screen.State == 21) {
            String str2 = this.screen.chatToName;
            i = this.screen.chat.spriteId;
        }
        switch (s) {
            case 0:
                this.gameWorld.sendGetGoodsPayMenuMessage();
                this.gameWorld.npcOrMenuPay = (byte) 2;
                break;
            case 2:
                this.gameWorld.sendROLE_PET_LIST();
                break;
            case 9:
                this.gameWorld.SendActivity_Type_Message();
                break;
            case 13:
                this.gameWorld.sendFriendsListMessage((byte) 0, Defaults.linesOfScreen);
                this.screen.FromeEmail = false;
                break;
            case 17:
                this.gameWorld.sendSeniorityMenuListMessage();
                break;
            case 21:
                this.gameWorld.sendGetRoleAttriTitleMessage();
                this.gameWorld.sendGetRolePropertyMessage();
                break;
            case 22:
                this.gameWorld.sendROLE_TILE_LIST_Message();
                break;
            case MessageCommands.ROLE_KEYMAP_MESSAGE /* 33 */:
                this.gameWorld.sendXINFA_LIST();
                break;
            case 34:
                GameScreen.teamLeadrFirstGroup = false;
                GameScreen.gangListToZhenFa = false;
                this.gameWorld.clan.sendZHENFA_LIST();
                break;
            case 38:
                this.gameWorld.sendGMMessage();
                break;
            case MessageCommands.ROLE_PROPERTY_MESSAGE /* 39 */:
                this.gameWorld.sendOutOfLimitMessage();
                break;
            case 40:
                if (!Defaults.isGuest) {
                    if (this.screen.gameworld_user.spriteState != 0) {
                        this.gameWorld.alertManager.addMsg("战斗中不能重选角色");
                        break;
                    } else {
                        this.screen.viewStateOfDialog = (byte) 1;
                        this.screen.startQuitTime = Util.getTime();
                        break;
                    }
                } else {
                    this.gameWorld.alertManager.addMsg("游客账户只能有一个角色，不能重选角色！");
                    break;
                }
            case MessageCommands.ROLE_LEVELUP_MESSAGE /* 41 */:
                if (this.screen.gameworld_user.spriteState != 0) {
                    this.gameWorld.alertManager.addMsg("战斗中不能退出游戏");
                    break;
                } else {
                    if (Defaults.isGuest) {
                        this.screen.viewStateOfDialog = (byte) 3;
                    } else {
                        this.screen.viewStateOfDialog = (byte) 2;
                    }
                    this.screen.startQuitTime = Util.getTime();
                    break;
                }
            case 42:
            case 43:
            case 44:
            case MessageCommands.ROLE_ENTERSCENE_REQUEST_MESSAGE /* 45 */:
            case 46:
            case MessageCommands.FRIENDS_ONLINE_INFORM_MESSAGE /* 47 */:
                this.gameWorld.sendBattleFieldInfoMessage((byte) (s - 42));
                break;
            case 48:
                this.gameWorld.sendTeacherGroupListMessage();
                break;
            case 49:
                this.gameWorld.clan.send_MEMBER_LIST_Message(this.gameWorld.user.clanID);
                break;
            case 50:
                this.gameWorld.gang.send_CLAN_MEMBER_LIST_Message();
                break;
            case 51:
                this.gameWorld.sendBlackListMessage();
                break;
            case 52:
                if (this.screen.State != 21) {
                    this.roleName = this.gameWorld.playerMenuTitle[0];
                }
                this.screen.setChatPrivate(this.roleName);
                break;
            case 53:
                this.gameWorld.sendQuestTradeMessage(this.roleName);
                break;
            case 55:
                this.gameWorld.sendAddFriendMessage(true, this.roleName);
                break;
            case 56:
                this.gameWorld.sendAddPlayerInTeamMessage(this.roleName);
                break;
            case 57:
                this.gameWorld.sendFightInterchangeMessage(true, this.gameWorld.selectPlayer.intId, false);
                break;
            case MessageCommands.TEAM_INVITE_MESSAGE /* 58 */:
                this.gameWorld.sendFightForceAttackMessage(this.gameWorld.selectPlayer.intId);
                setState((byte) 10, true);
                break;
            case MessageCommands.TEAM_REMOVE_MEMBER_MESSAGE /* 59 */:
                this.gameWorld.sendFollowPlayer(this.gameWorld.selectPlayer.type, this.gameWorld.selectPlayer.intId);
                setState((byte) 10, true);
                break;
            case 61:
                this.gameWorld.sendTeacherSelectCheckMessage(this.roleId, false);
                break;
            case MessageCommands.TEAM_MEMBER_HAT_MESSAGE /* 62 */:
                this.gameWorld.clan.send_INVITE_Message(this.roleName);
                break;
            case 63:
                this.gameWorld.gang.send_INVITE_Message(this.roleName);
                break;
            case 64:
                this.gameWorld.sendAddBlackListMessage(true, this.roleName);
                break;
            case MessageCommands.TEAM_MEMBER_INFO_MESSAGE /* 65 */:
                byte chatSetIndex = Defaults.getChatSetIndex(this.screen.chat.type);
                if (chatSetIndex == -1) {
                    this.gameWorld.alertManager.addMsg("此频道不能屏蔽");
                    break;
                } else if (!Defaults.testOpenSystemSet((byte) 1, chatSetIndex)) {
                    this.gameWorld.alertManager.addMsg("已经屏蔽过该频道");
                    break;
                } else {
                    this.gameWorld.sendSystemSetChangeMessage((byte) 1, chatSetIndex);
                    this.gameWorld.alertManager.addMsg("屏蔽" + Defaults.sysSetList[1][chatSetIndex][0] + "频道");
                    break;
                }
            case 66:
                createCheckMenu((byte) 1);
                break;
            case MessageCommands.ROLE_SOUNDRIES_DETAIL_MESSAGE /* 67 */:
                if (!Defaults.disableFunction[18]) {
                    LifeSkills.getInstance().send_ROLE_LIFE_SKILLS_TYPE_LIST_MESSAGE();
                    break;
                } else {
                    this.gameWorld.alertManager.addMsg("此功能被屏蔽！");
                    break;
                }
            case MessageCommands.ROLE_UPDATE_GOODSITEM_MESSAGE /* 68 */:
                this.gameWorld.send_MARRY_SHOW_MESSAGE();
                break;
            case 69:
                this.gameWorld.sendTeacherSelectCheckMessage(this.roleId, true);
                break;
            case 70:
                this.gameWorld.send_GANG_STATION_BATTLE_DECLARE_MESSAGE((byte) 0, (byte) 1, this.roleId);
                break;
            case MessageCommands.NPC_FUNCTION_TALK_MESSAGE /* 73 */:
                this.gameWorld.sendSetSecurityLockState((byte) 0);
                break;
            case MessageCommands.NPC_FUNCTION_BUY_MESSAGE /* 74 */:
                this.gameWorld.sendSetSecurityLockState((byte) 1);
                break;
            case MessageCommands.NPC_FUNCTION_TRADE_LIST_MESSAGE /* 75 */:
                this.gameWorld.sendSetSecurityLockState((byte) 2);
                break;
            case MessageCommands.NPC_FUNCTION_SALE_MESSAGE /* 76 */:
                if (this.screen.State == 21) {
                    this.roleId = PrivateChat.author(this.screen.chat);
                    short s3 = this.screen.chat.sceneId;
                    int i4 = this.screen.chat.f1504gx;
                    int i5 = this.screen.chat.f1505gy;
                    this.gameWorld.screen.closeChatDailog();
                    i2 = i5;
                    i3 = i4;
                    s2 = s3;
                } else {
                    i2 = 0;
                    i3 = 0;
                    s2 = 0;
                }
                this.gameWorld.sendCoordInateTransport((byte) 0, this.roleId, s2, i3, i2);
                break;
            case MessageCommands.NPC_FUNCTION_POSTHOUSE_MESSAGE /* 77 */:
                this.screen.setDialog((short) 53);
                break;
            case MessageCommands.NPC_FUNCTION_DEPOT_LIST_MESSAGE /* 78 */:
                this.screen.setDialog((short) 149);
                break;
            case MessageCommands.NPC_FUNCTION_DEPOT_PUTIN_MESSAGE /* 79 */:
                this.gameWorld.send_GANG_STATION_BATTLE_LIST_MESSAGE((byte) 0, (short) 1);
                this.screen.statePreGangBattleList = this.screen.State;
                break;
            case 81:
                this.gameWorld.sendProsperity();
                break;
            case MessageCommands.NPC_FUNCTION_INSURANCE_BUY_MESSAGE /* 83 */:
                this.screen.doAuctionBuy();
                break;
            case MessageCommands.NPC_FUNCTION_INSURANCE_INFO_MESSAGE /* 84 */:
                this.screen.setDialog((short) 46);
                break;
            case MessageCommands.NPC_FUNCTION_INSURANCE_COMMIT_MESSAGE /* 85 */:
                this.screen.setDialog((short) 45);
                break;
            case 86:
                this.gameWorld.sendEnemyListMessage((byte) 0, Defaults.linesOfScreen);
                break;
            case MessageCommands.NPC_FUNCTION_LABORAGE_COMMIT_MESSAGE /* 87 */:
                this.gameWorld.send_PET_SKILL();
                break;
            case 88:
            case MessageCommands.NPC_FUNCTION_LABORAGE_INFO_MESSAGE /* 89 */:
            case 90:
            case 98:
            case MessageCommands.NPC_FUNCTION_GANG_UNCHAIN_MESSAGE /* 105 */:
                RoleInfoView.getInstance().process(s, this.roleName, this.roleId);
                break;
            case 91:
                this.gameWorld.sendApplyRideMessage((byte) -1, (byte) 0, i);
                setState((byte) 10, true);
                break;
            case MessageCommands.NPC_FUNCTION_GET_BONUS_MESSAGE /* 92 */:
                this.gameWorld.sendApplyRideMessage((byte) -1, (byte) 1, i);
                setState((byte) 10, true);
                break;
            case 94:
                FateSystem.getInstance().sendBuildGasMessage((byte) -1);
                break;
            case 95:
                this.screen.setDialog(GameScreen.DIALOG_HUNTING_LIFE);
                FateSystem.getInstance().setState((byte) 1);
                break;
            case MessageCommands.NPC_FUNCTION_GANG_INVITE_MESSAGE /* 97 */:
                this.screen.setDialog(GameScreen.DIALOG_HUNTING_LIFE);
                FateSystem.getInstance().setState((byte) 3);
                break;
            case MessageCommands.NPC_FUNCTION_GANG_DEMOTION_MESSAGE /* 101 */:
                BattleMounts.getInstance().send_ROLE_HORSE_STABLE((byte) 0, this.roleId, 0, false);
                break;
            case MessageCommands.NPC_FUNCTION_GANG_DISMISS_MESSAGE /* 103 */:
                BattleMounts.getInstance().send_ROLE_HORSE_FIELD(this.roleId);
                break;
            case 104:
                RoleCheats.getInstance().send_CHEATS_VIEW();
                break;
            case MessageCommands.ATTACK_MESSAGE /* 108 */:
                DragonPictureSet.getInstance().send_BLOOD_DRAGON((byte) 0);
                break;
            case MessageCommands.NPC_DROP_LIST_MESSAGE /* 110 */:
                DragonPictureSet.getInstance().send_COLLECT_SOUL((byte) 0);
                break;
            case MessageCommands.GET_DROP_ITEM_MESSAGE /* 111 */:
                this.gameWorld.sendROLE_PET_LIST2equip();
                break;
            case MessageCommands.DUEL_RESULT_MESSAGE /* 117 */:
                ZhenQiFunctionSet.getInstance().setStateMessage((byte) 0);
                break;
            case MessageCommands.QUEST_DETAILS_MESSAGE /* 118 */:
                ZhenQiFunctionSet.getInstance().setStateMessage((byte) 1);
                break;
            case 120:
            case MessageCommands.NPC_QUEST_TALK_MESSAGE /* 121 */:
            case MessageCommands.ACCEPT_QUEST_MESSAGE /* 122 */:
            case MessageCommands.DELIVER_QUEST_MESSAGE /* 123 */:
            case MessageCommands.REMOVE_QUEST_MESSAGE /* 124 */:
                RoleAchievement.getInstance().setAchievementType((byte) (s - 120));
                RoleAchievement.getInstance().setAchieveName(this.menuFunction[(byte) (s - 120)].getName());
                RoleAchievement.getInstance().sendGetROLE_ACHIEVE_LIST_Message();
                break;
            case MessageCommands.ROLE_QUEST_LIST_MESSAGE /* 125 */:
                PetAttach.getInstance().sendPET_FIXED_SOUL_DETAIL_Message();
                break;
            case MessageCommands.ROLE_QUEST_DETAILS_MESSAGE /* 126 */:
                this.screen.setDialog(GameScreen.DIALOG_XINGHUNMINGPAN);
                MingGe.getInstance().sendMessage(MessageCommands.DESTINY_FETCH_VIEW_MSG);
                break;
            case 127:
                this.screen.setDialog(GameScreen.DIALOG_XINGHUNMINGPAN);
                MingGe.getInstance().changeState((byte) 1);
                MingGe.getInstance().sendMessage(MessageCommands.DESTINY_PLACE_VIEW_MSG);
                break;
            case 128:
                this.screen.setDialog(GameScreen.DIALOG_XINGHUNMINGPAN);
                MingGe.getInstance().changeState((byte) 2);
                break;
            case 130:
                SwordAndLute.getInstance().sendMsg_Sword_View();
                break;
            case MessageCommands.DRUG_USE_MESSAGE /* 131 */:
                SwordAndLute.getInstance().sendMsg_Lute_View();
                break;
        }
    }

    public void release() {
        releaseTreeMenu();
        for (int i = 0; this.menuFunction != null && i < this.menuFunction.length; i++) {
            if (this.menuFunction[i] != null) {
                this.menuFunction[i].release();
            }
            this.menuFunction[i] = null;
        }
        for (int i2 = 0; this.menuTree != null && i2 < this.menuTree.length; i2++) {
            if (this.menuTree[i2] != null) {
                this.menuTree[i2].release();
            }
            this.menuTree[i2] = null;
        }
        this.gameWorld = null;
        this.screen = null;
    }

    public void releaseTreeMenu() {
        if (this.treeMenu != null) {
            this.treeMenu.release();
            this.treeMenu = null;
        }
    }

    public void setCrntMenuTreeId(byte b) {
        this.crntMenuTreeId = b;
    }

    public void setMenuFunction(FunctionMenu[] functionMenuArr) {
        this.menuFunction = functionMenuArr;
    }

    public void setMenuFunctionUpdated(boolean z) {
        this.isMenuFunctionUpdated = z;
    }

    public void setMenuIndex(int i) {
        this.treeMenu.keyEvent(i);
    }

    public void setMenuTree(byte b, boolean z) {
        if (z || this.crntMenuTreeId != b) {
            this.crntMenuTreeId = b;
            this.menuFunction = this.menuTree[this.crntMenuTreeId].getMenu();
        }
    }

    public void setMenuTree(FunctionMenuTree[] functionMenuTreeArr) {
        this.menuTree = functionMenuTreeArr;
    }

    public byte size() {
        return (byte) (this.menuTree == null ? 0 : this.menuTree.length);
    }

    private void restoreChatItemAction() {
        ChatMessage chatMessage;
        if (this.crntMenuTreeId != 3 || this.screen.State != 21 || this.screen.viewStateOfDialog != 1 || this.menuFunction[0].getParentId() != -1 || (chatMessage = this.screen.chat) == null || chatMessage.goodsSize <= 0 || chatMessage.goods == null || chatMessage.goodsId == null) {
            return;
        }
        for (FunctionMenu functionMenu : this.menuFunction) {
            if (functionMenu.getId() == 66) {
                return;
            }
        }
        FunctionMenu[] functionMenuArr = new FunctionMenu[this.menuFunction.length + 1];
        System.arraycopy(this.menuFunction, 0, functionMenuArr, 0, this.menuFunction.length);
        FunctionMenu functionMenu2 = new FunctionMenu((short) 66, ClientConstants.STR_MENU[66]);
        functionMenu2.setOn(true);
        functionMenuArr[this.menuFunction.length] = functionMenu2;
        this.menuFunction = functionMenuArr;
    }

    public void setMenuTree(int i, FunctionMenuTree functionMenuTree) {
        this.menuTree[i] = functionMenuTree;
        if ((i != 0 && i != 1) || this.crntMenuTreeId != i || this.menuFunction == null || this.menuFunction.length == 0) {
            return;
        }
        FunctionMenu[] functionMenuArr = this.menuFunction;
        short parentId = functionMenuArr[0].getParentId();
        if (parentId != -1) {
            if (parentId != (i == 0 ? (short) 7 : (short) 920)) {
                return;
            }
        }
        FunctionMenu[] functionMenuArr2 = null;
        FunctionMenu menu = parentId == -1 ? null : functionMenuTree.getMenu(parentId);
        if (menu != null && menu.isOn()) {
            functionMenuArr2 = menu.getSubMenu();
        }
        if (functionMenuArr2 == null) {
            functionMenuArr2 = functionMenuTree.getMenu();
        }
        this.menuFunction = functionMenuArr2;
        if (functionMenuArr2 == null) {
            this.crntMenuTreeId = (byte) -1;
            if (this.treeMenu != null) {
                releaseTreeMenu();
                return;
            }
            return;
        }
        if (this.treeMenu == null) {
            return;
        }
        boolean z = (functionMenuArr.length == functionMenuArr2.length && parentId == functionMenuArr2[0].getParentId()) ? false : true;
        for (int i2 = 0; !z && i2 < functionMenuArr.length; i2++) {
            FunctionMenu functionMenu = functionMenuArr[i2];
            FunctionMenu functionMenu2 = functionMenuArr2[i2];
            z = (functionMenu.getId() == functionMenu2.getId() && functionMenu.isOn() == functionMenu2.isOn() && functionMenu.getFunctionId() == functionMenu2.getFunctionId() && Objects.equals(functionMenu.getName(), functionMenu2.getName())) ? false : true;
        }
        if (z) {
            initTreeMenu();
        }
    }

    private void processCheckMenu() {
        byte command = this.checkMenu.getCommand();
        if (command != -1 && this.checkMenuType == 1) {
            if (command == -2) {
                this.checkMenu.release();
                this.checkMenu = null;
                this.screen.viewStateOfDialog = (byte) 0;
                return;
            }
            showChatItem(command);
        }
    }

    public void showChatItem(int i) {
        ChatMessage chatMessage = this.screen.chat;
        if (chatMessage == null || chatMessage.goods == null || chatMessage.goodsId == null || i < 0 || i >= chatMessage.goods.length || i >= chatMessage.goodsId.length) {
            return;
        }
        RoleGoods roleGoods = chatMessage.goods[i];
        this.gameWorld.questGoodsShowIntroName = roleGoods.getWholeName();
        this.gameWorld.questGoodsShowIntroIconId = roleGoods.getIconId();
        this.gameWorld.questGoodsShowIntroColor = roleGoods.getColor();
        this.gameWorld.questGoodsShowlimitLevel = roleGoods.getLimitUseLevel();
        this.gameWorld.questGoodsShowBind = roleGoods.isBinded();
        this.gameWorld.sendGoodsDetialMessageType = (byte) 9;
        GameScreen.showEquipmentIntroIndex = (byte) 0;
        GameWorld.getOneGoodIcon(roleGoods.getType(), roleGoods.getIconId());
        this.gameWorld.sendGoodsDetailOhterOneMessage(roleGoods.getType(), PrivateChat.author(chatMessage), chatMessage.goodsId[i]);
    }
}
