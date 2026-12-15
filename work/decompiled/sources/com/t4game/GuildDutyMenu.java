package com.t4game;

import com.t4game.mmorpg.dreamgame.ClientConstants;
import com.t4game.mmorpg.dreamgame.MessageCommands;

/* loaded from: classes.dex */
public final class GuildDutyMenu extends UI_Menu {
    private static final String SET = "设置帮派职务";
    private final UI_Menu back;
    private final int chosen;
    private final int gang;
    private final int oldRank;
    private final int stage;
    private final int target;
    private final String targetName;

    private GuildDutyMenu(String[] strArr, int i, GroupGang groupGang, MemberGroup memberGroup, int i2, UI_Menu uI_Menu) {
        super(strArr);
        this.stage = i;
        this.gang = groupGang.f1470id;
        this.target = memberGroup.f1590id;
        this.targetName = memberGroup.name;
        this.oldRank = memberGroup.duty;
        this.chosen = i2;
        this.back = uI_Menu;
    }

    static void open(GroupGang groupGang) {
        if (groupGang.f1470id <= 0 || !groupGang.isMine() || groupGang.user.gangDuty != 0 || groupGang.selectedMember < 0 || groupGang.memberList == null || groupGang.selectedMember >= groupGang.memberList.size()) {
            return;
        }
        MemberGroup member = groupGang.getMember(groupGang.selectedMember);
        String[] strArr = groupGang.screen.menu.menuString;
        String[] strArr2 = new String[strArr.length];
        strArr2[0] = SET;
        System.arraycopy(strArr, 0, strArr2, 1, strArr.length - 1);
        groupGang.screen.menu = new GuildDutyMenu(strArr2, 0, groupGang, member, 0, groupGang.screen.menu);
    }

    static byte command(GroupGang groupGang, byte b) {
        if (!(groupGang.screen.menu instanceof GuildDutyMenu)) {
            return b;
        }
        GuildDutyMenu guildDutyMenu = (GuildDutyMenu) groupGang.screen.menu;
        if (guildDutyMenu.stage == 0 && b != 0) {
            return b > 0 ? (byte) (b - 1) : b;
        }
        if (b == -1) {
            return (byte) -1;
        }
        if (b == -2) {
            groupGang.screen.menu = guildDutyMenu.back;
            return (byte) -1;
        }
        if (b < 0) {
            return (byte) -1;
        }
        if (groupGang.memberList == null || groupGang.selectedMember < 0 || groupGang.selectedMember >= groupGang.memberList.size()) {
            groupGang.memberState = 0;
            return (byte) -1;
        }
        MemberGroup member = groupGang.getMember(groupGang.selectedMember);
        if (groupGang.f1470id != guildDutyMenu.gang || !groupGang.isMine() || groupGang.user.gangDuty != 0 || member.f1590id != guildDutyMenu.target || member.duty != guildDutyMenu.oldRank) {
            groupGang.memberState = 0;
            groupGang.addMsg("职位或成员已变更，请刷新名单。");
            return (byte) -1;
        }
        if (member.f1590id == groupGang.user.intId || member.f1590id <= 0 || member.duty < 1 || member.duty >= ClientConstants.GANG_DUTYS.length) {
            groupGang.memberState = 0;
            groupGang.addMsg("请选择本帮其他成员设置职务。");
            return (byte) -1;
        }
        if (guildDutyMenu.stage == 0) {
            int length = ClientConstants.GANG_DUTYS.length - 1;
            String[] strArr = new String[length];
            System.arraycopy(ClientConstants.GANG_DUTYS, 1, strArr, 0, length);
            groupGang.screen.menu = new GuildDutyMenu(strArr, 1, groupGang, member, 0, guildDutyMenu);
        } else if (guildDutyMenu.stage == 1) {
            int i = b + 1;
            if (i >= ClientConstants.GANG_DUTYS.length) {
                return (byte) -1;
            }
            groupGang.screen.menu = new GuildDutyMenu(new String[]{"确定将" + guildDutyMenu.targetName + "设为" + ClientConstants.GANG_DUTYS[i]}, 2, groupGang, member, i, guildDutyMenu);
        } else if (b == 0) {
            groupGang.memberState = 0;
            groupGang.isShow = true;
            groupGang.sendBuffer.clearSend();
            groupGang.sendBuffer.putByte((byte) -89);
            groupGang.sendBuffer.putInt(guildDutyMenu.gang);
            groupGang.sendBuffer.putInt(guildDutyMenu.target);
            groupGang.sendBuffer.putByte((byte) guildDutyMenu.oldRank);
            groupGang.sendBuffer.putByte((byte) guildDutyMenu.chosen);
            groupGang.sendBuffer.putByte((byte) groupGang.memberListNowPage);
            groupGang.setLoadingState(GameWorld.ONLOADING);
            if (!groupGang.gameWorld.network.SendData(MessageCommands.NPC_FUNCTION_GANG_CLAN_MEMBER_MESSAGE, groupGang.sendBuffer.toBuffer())) {
                groupGang.setLoadingState(GameWorld.NOLOADING);
                groupGang.addMsg("未能发送职务设置，请重试。");
            }
        }
        return (byte) -1;
    }
}
