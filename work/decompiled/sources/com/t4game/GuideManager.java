package com.t4game;

import com.t4game.mmorpg.dreamgame.Constants;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.lcdui.Alert;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/* loaded from: classes.dex */
public class GuideManager {
    private static final byte ACTION_ANSWER_DN = 14;
    private static final byte ACTION_ANSWER_OK = 36;
    private static final byte ACTION_ANSWER_SELECT = 35;
    private static final byte ACTION_AUTO_JUMP = 21;
    private static final byte ACTION_AUTO_OK = 25;
    private static final byte ACTION_AUTO_SELECT = 24;
    private static final byte ACTION_AUTO_SUBMIT = 59;
    private static final byte ACTION_AUTO_SWITCH = 23;
    private static final byte ACTION_COLLECITON_OK = 6;
    private static final byte ACTION_COLLECITON_SELECT = 5;
    private static final byte ACTION_DELIVERY_2_NPC = 42;
    private static final byte ACTION_EMAIL_BACK = 38;
    private static final byte ACTION_EMAIL_SELECT = 26;
    private static final byte ACTION_EMAIL_TAKE = 27;
    private static final byte ACTION_FIGHT_OK = 34;
    private static final byte ACTION_FIGHT_SELECT = 11;
    private static final byte ACTION_FIRST_LEAD = 1;
    private static final byte ACTION_FIRST_NPC = 2;
    private static final byte ACTION_FIRST_OK = 0;
    private static final byte ACTION_HUNTING_LIFE_BACK_JINGGU = 69;
    private static final byte ACTION_HUNTING_LIFE_INFO_JINGGU = 68;
    private static final byte ACTION_HUNTING_LIFE_JUQI = 71;
    private static final byte ACTION_INFO_AUTO_ATTACK = 55;
    private static final byte ACTION_INFO_MERATIAN = 57;
    private static final byte ACTION_INFO_MISC_PET = 56;
    private static final byte ACTION_INFO_MISSION = 60;
    private static final byte ACTION_INFO_OUTFIT = 53;
    private static final byte ACTION_INFO_SETTING = 54;
    private static final byte ACTION_KEY_JUMP = 37;
    private static final byte ACTION_KEY_OK = 19;
    private static final byte ACTION_KEY_SELECT = 18;
    private static final byte ACTION_KEY_SUBMIT = 58;
    private static final byte ACTION_KEY_SWITCH = 17;
    private static final byte ACTION_MAKE_BACK = 80;
    private static final byte ACTION_MAKE_TIP1 = 78;
    private static final byte ACTION_MAKE_TIP2 = 79;
    private static final byte ACTION_MAKE_TIP_START = 76;
    private static final byte ACTION_MERIDIAN_BACK = 41;
    private static final byte ACTION_MERIDIAN_OK = 40;
    private static final byte ACTION_MERIDIAN_OPEN = 39;
    private static final byte ACTION_MISC_PET_BACK = 29;
    private static final byte ACTION_MISC_PET_MENU = 8;
    private static final byte ACTION_MISC_PET_OK = 28;
    private static final byte ACTION_MISC_PET_USE = 90;
    private static final byte ACTION_MISSION_DN = 63;
    private static final byte ACTION_MISSION_GUIDE = 65;
    private static final byte ACTION_MISSION_OK = 64;
    private static final byte ACTION_MISSION_SWITCH = 62;
    private static final byte ACTION_NEW_GIFT = 72;
    private static final byte ACTION_NEW_GIFT_BACK = 75;
    private static final byte ACTION_NEW_GIFT_MENU = 73;
    private static final byte ACTION_NEW_GIFT_USE = 74;
    private static final byte ACTION_NPC_FUNTION_LIST = 20;
    private static final byte ACTION_NPC_TALK = 33;
    private static final byte ACTION_OPEN_LEFT_MENU_1 = 88;
    private static final byte ACTION_OPEN_LEFT_MENU_2 = 81;
    private static final byte ACTION_OPEN_LEFT_MENU_2_1_3 = 83;
    private static final byte ACTION_OPEN_LEFT_MENU_2_1_3_1 = 84;
    private static final byte ACTION_OPEN_LEFT_MENU_2_1_3_4 = 85;
    private static final byte ACTION_OPEN_LEFT_MENU_2_1_3_4_3 = 86;
    private static final byte ACTION_OPEN_LEFT_MENU_3 = 49;
    private static final byte ACTION_OPEN_LEFT_MENU_4 = 50;
    private static final byte ACTION_OPEN_LEFT_MENU_5 = 61;
    private static final byte ACTION_OPEN_LEFT_MENU_8 = 43;
    private static final byte ACTION_OPEN_LEFT_MENU_9 = 45;
    private static final byte ACTION_OPEN_LEFT_MENU_LF = 89;
    private static final byte ACTION_OPEN_LEFT_MENU_SUB_1_4 = 51;
    private static final byte ACTION_OPEN_LEFT_MENU_SUB_1_8 = 48;
    private static final byte ACTION_OPEN_LEFT_MENU_SUB_2_1 = 82;
    private static final byte ACTION_OPEN_LEFT_MENU_SUB_2_8 = 44;
    private static final byte ACTION_OPEN_LEFT_MENU_SUB_2_9 = 46;
    private static final byte ACTION_OPEN_LEFT_MENU_SUB_3_9 = 47;
    private static final byte ACTION_OPEN_LEFT_MENU_SUB_4_6 = 77;
    private static final byte ACTION_OPEN_LEFT_MENU_SUB_4_6_1 = 67;
    private static final byte ACTION_OPEN_LEFT_MENU_SUB_4_6_2 = 70;
    private static final byte ACTION_OPEN_LEFT_MENU_SUB_4_7 = 66;
    private static final byte ACTION_OPEN_LEFT_MENU_SUB_4_8_1 = 91;
    private static final byte ACTION_OPEN_LEFT_MENU_SUB_4_ZHENQI = 90;
    private static final byte ACTION_OPEN_LEFT_MENU_ZEON = 87;
    private static final byte ACTION_OPEN_ZHENQI_XIULIAN = 92;
    private static final byte ACTION_OUTFIT_BACK = 13;
    private static final byte ACTION_OUTFIT_MENU = 22;
    private static final byte ACTION_OUTFIT_ON = 12;
    private static final byte ACTION_PET_BACK = 32;
    private static final byte ACTION_PET_MENU = 30;
    private static final byte ACTION_PET_OK = 31;
    private static final byte ACTION_QUEST_ACCEPT = 4;
    private static final byte ACTION_QUEST_CHECK = 3;
    private static final byte ACTION_QUEST_DELIVER = 10;
    private static final byte ACTION_QUEST_LIST = 7;
    private static final byte ACTION_QUEST_LIST_TRANSFER = 9;
    private static final byte ACTION_SKILL_BACK = 16;
    private static final byte ACTION_SKILL_LEARN = 15;
    private static final byte ACTION_STAR = 52;
    private static final int NEXTTAG = 3;
    private static final byte STAR_LIMIT_USER_LEVEL = 5;
    private static final byte STATE_OFF = 0;
    private static final byte STATE_ON = 1;
    private static final byte STATE_WAIT = 2;
    private static final String TAGENDSTINGS = "</#>";
    private static final int TAG_CONTENT = 2;
    private static final int TAG_END = 1;
    private static final int TAG_START = 0;
    public static final byte UNIT_ACHIEVEMENT = 20;
    public static final byte UNIT_ANSWER = 7;
    public static final byte UNIT_AUTO_ATTACK = 10;
    public static final byte UNIT_EMAIL = 11;
    public static final byte UNIT_FIGHT = 3;
    public static final byte UNIT_FIRST_LEAD = 0;
    public static final byte UNIT_HUNTING_LIFE = 18;
    public static final byte UNIT_KEY_SETTING = 9;
    public static final byte UNIT_MERIDIAN = 14;
    public static final byte UNIT_MISC_PET = 12;
    public static final byte UNIT_MISSION = 17;
    public static final byte UNIT_NEW_GIFT = 19;
    public static final byte UNIT_NULL = -1;
    public static final byte UNIT_OUTFIT = 6;
    public static final byte UNIT_PET_ATTACK = 13;
    public static final byte UNIT_QUEST_ACCEPT = 1;
    public static final byte UNIT_QUEST_ACCEPT_2 = 16;
    public static final byte UNIT_QUEST_DELIVER = 2;
    public static final byte UNIT_QUEST_DELIVER_2_NPC = 4;
    public static final byte UNIT_QUEST_LIST = 5;
    public static final byte UNIT_REPUTATION = 21;
    public static final byte UNIT_SKILL = 8;
    public static final byte UNIT_STAR = 15;
    public static final byte UNIT_ZHENQI = 22;
    private String[] ALERT_TXTS_TAGS;
    private final byte TIME_GUILD_BY_FORCE;
    private boolean actionStaticDone;
    private int deferredFlags;
    private byte display_char_pos;
    private boolean display_type_writer;
    private int firtNPCId;
    private int flag;
    private GameWorld gameWorld;
    private byte idOfAction;
    private byte idOfUnit;
    private byte idxOfUnit;
    private Image imgGirl;
    private boolean isTicker;
    private int monsterId;
    private long nextGuideSync;
    private int pendingGuideFlags;
    private int pendingQuestNavigation;
    private String questName;
    private String[] questNames;
    private GameScreen screen;
    private int secondNPCId;
    private byte state;
    private String strAlert;
    private TagString tagString;
    private short tag_w;
    private String[] tags;
    private boolean taskNoticeActive;
    private boolean taskNoticeDelivered;
    private int taskNoticeId;
    private RoleQuest taskNoticeQuest;
    private Hashtable taskNoticeSeen;
    private Vector taskNotices;
    private int tickOfKey;
    private long timeTickerStart;
    private byte[][] UNIT_ACTION = {new byte[]{0, 1, 2}, new byte[]{4}, new byte[]{10}, new byte[]{34}, new byte[]{42}, new byte[]{7, 9}, new byte[]{53, 43, 44, 22, 12, 13}, new byte[]{14, 35, 36}, new byte[]{15, 16}, new byte[]{54, 45, 46, 17, 37, 17, 17, 18, 19, 58}, new byte[]{55, 45, 47, 21, 23, 24, 25, 59}, new byte[]{26, 27, 38}, new byte[]{8, 28, 90, 29}, new byte[]{30, 31, 32}, new byte[]{39, 40}, new byte[]{52}, new byte[]{4}, new byte[]{60, 61, 62, 63, 64, 65}, new byte[]{50, 66, 67, 68, 69, 70, 71}, new byte[]{72, 43, 48, 73, 74, 75}, new byte[]{76, 43, 77, 78, 79, 80}, new byte[]{81, 82, 83, 84, 85, 86, 87, 88, 89}, new byte[]{50, 90, 91, 92}};
    private String[] ALERT_TXTS = {"江湖路远，小柔陪主人同行。任务、行囊与修行，遇到新事物时，小柔会在旁提醒。", "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。", "导航中", "点击确定进入查看任务详情", "点击确定接受任务", "中键选择冰瑶花", "按中键采集", "打开功能键，调出任务操作菜单", "打开功能键，调出宝物操作菜单", "主人，选中确定即可自动导航到目标", "当主人点击确定，即可完成任务", "点击怪物进行攻击", "一切准备就绪，按确定即可装备", "一切都已完成啦，请主人返回吧", "点击选择正确答案", "一切准备就绪，点击确定即可学习", "招式是否学成，请看学习结果。学会后，主人可以自行安排快捷栏。", "请主人注意，此处需要手动切换到指定目标", "已锁定目标，请主人按确定将该技能设置到快捷栏", "请主人记得提交设置喔", "点击功能键，可以查看任务详情", "请主人，选中确定来跳转", "主人，选中确定可以打开操作菜单", "请主人注意，选中的目标可以切换喔", "选中技能并确定，就可以把新技能设置到自定义栏", "主人，技能已经设置成功，记得确定提交设置喔", "主人，读完邮件后，记得要锁定附件哦", "点击附件确定收取", "主人啊，点击确定，可以使用宝物喔", "主人真是百年难得一遇的奇才啊", "主人，按功能键，可以调出灵兽珍宠操作菜单喔", "主人，按确定键，就能召唤宠物出战", "主人真是天才啊，可以返回啦", "继续按确定键跟小柔对话", "选中即可攻击喔", "选择正确答案", "点击提交答案", "请主人，选中点击进行跳转", "主人真是聪明绝顶啊，可以返回啦", "这就是主人体内的经脉系统，小柔已经清晰地感到主人真气的流动", "点击穴道", "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。", "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。", "选择背包物品，打开随身的行囊。", "选择装备，看看适合自己的那一件。", "请主人啊看清楚，这只是第一步喔", "选择设置按键，把常用招式安排在顺手的位置。", "选择自定义战斗，按自己的习惯安排招式。", "选择宝物栏，先查看物品说明，再决定是否使用。", "当主人选择3.灵兽珍宠，就可以看见它们的样子啦", "进入武功招式，看看修行的各条道路。", "选择1.经脉", "主人，每当你使用召唤键，我都会感受到你的召唤。", "恭喜主人获得了更强装备，让小柔为主人更衣吧，可以由功能键进入装备界面", "主人，技能或宝物可以配置在快捷栏喔，点击功能键进入主菜单", "让小柔教主人自定义战斗吧，主人说话算话，以后要好好保护小柔啊", "恭喜主人，获得了传说中的灵宠", "主人想打通经脉，小柔来为主人护法", "技能已经配置到快捷栏中，请主人提交", "自定义战斗已经设置完毕，请主人保存", "主人，当前的任务都记在这里。先看清目标与进度，再踏上下一段旅程。", "选择任务明细，看看尚未完成的嘱托。", "请主人记住，点击切换到活动列表", "选中当前想要完成的任务。", "当主人点击任务，可以打开导航界面喔", "确定寻找任务目标", "请主人看清楚，选中五气朝元，是第二要务", "选择炼气。先看清所需与结果，再决定是否投入。", "炼气有不同阶段，所需各不相同。主人先看看当前说明，再作选择。", "请点击右键返回菜单到聚气界面，把炼化的气凝聚到身上会发幅度增加主人的实力哦", "请主人看清楚，选中2.聚气，可以把炼化的气聚集到身上", "元气各有长处，最高十二级。主人可按自己的修行方向装备与培养。", "行囊里的宝物各有用途。让小柔陪主人看看，使用之前先读清说明。", "选中想用的宝物，先读详情。用途和开启条件确认无误后，再由主人亲手使用。", "点击确定打开礼包。", "小柔已经说完啦。物品使用后，请留意结果提示与行囊变化。", "主人，记住那位老人家告诉你的打造方法了吗？小柔陪您回忆一下吧，先按左键。", "请点击6.技艺打开打造界面。", "在这个界面就能进行打造操作了，不过需要主人提前准备好足够的材料哦。", "材料可以通过采集与材料合成来制作，也可以从商城或玩家手中购买。", "好了，打造的方法已经说完了，请主人点右键返回。", "打开人物属性，看看一路积累的本领与声望。", "选择基础属性，查看人物状态。", "选择声望，进入声望属性列表", "这里是主人当前的声望。各方往来，各有际遇；具体用途以现有说明为准。", "选择江湖名门，进入慕家声望", "0键操作", "欢迎进入慕家", "使用左键", "选择慕阳天进入商店界面，选取您所需要声望商品", "请主人看清楚，选中真气修炼，是第二要务", "选择1.真气修炼", "真气循经而行。先查看所需精气与修炼效果，再决定是否投入。", "请看清所选宠物物品，确认后再使用。"};

    public GuideManager(GameWorld gameWorld) {
        String[] strArr = new String[94];
        strArr[0] = "10,14,<#|c=1|a=|$>,22,26,<#|c=1|a=|$>";
        strArr[1] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[2] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[3] = "2,4,<#|c=1|a=|$>,8,12,<#|c=1|a=|$>";
        strArr[4] = "2,4,<#|c=1|a=|$>";
        strArr[5] = "1,3,<#|c=1|a=|$>";
        strArr[6] = "1,3,<#|c=1|a=|$>";
        strArr[7] = "2,5,<#|c=1|a=|$>,8,14,<#|c=1|a=|$>";
        strArr[8] = "2,5,<#|c=1|a=|$>,8,14,<#|c=1|a=|$>";
        strArr[9] = "5,7,<#|c=1|a=|$>,9,13,<#|c=1|a=|$>";
        strArr[10] = "5,7,<#|c=1|a=|$>,10,14,<#|c=1|a=|$>";
        strArr[11] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[12] = "8,10,<#|c=1|a=|$>,12,14,<#|c=1|a=|$>";
        strArr[13] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[14] = "1,3,<#|c=1|a=|$>";
        strArr[15] = "9,11,<#|c=1|a=|$>";
        strArr[16] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[17] = "10,14,<#|c=1|a=|$>";
        strArr[18] = "1,5,<#|c=1|a=|$>,10,12,<#|c=1|a=|$>,16,22,<#|c=1|a=|$>";
        strArr[19] = "5,9,<#|c=1|a=|$>";
        strArr[20] = "2,5,<#|c=1|a=|$>,8,14,<#|c=1|a=|$>";
        strArr[21] = "6,8,<#|c=1|a=|$>";
        strArr[22] = "5,7,<#|c=1|a=|$>,11,15,<#|c=1|a=|$>";
        strArr[23] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[24] = "0,7,<#|c=1|a=|$>";
        strArr[25] = "14,20,<#|c=1|a=|$>";
        strArr[26] = "12,16,<#|c=1|a=|$>";
        strArr[27] = "0,4,<#|c=1|a=|$>";
        strArr[28] = "6,8,<#|c=1|a=|$>,11,15,<#|c=1|a=|$>";
        strArr[29] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[30] = "4,7,<#|c=1|a=|$>,12,20,<#|c=1|a=|$>";
        strArr[31] = "4,7,<#|c=1|a=|$>,10,16,<#|c=1|a=|$>";
        strArr[32] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[33] = "3,6,<#|c=1|a=|$>";
        strArr[34] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[35] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[36] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[37] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[38] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[39] = "8,12,<#|c=1|a=|$>";
        strArr[40] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[41] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[42] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[43] = "5,11,<#|c=1|a=|$>,15,19,<#|c=1|a=|$>";
        strArr[44] = "5,9,<#|c=1|a=|$>,15,18,<#|c=1|a=|$>";
        strArr[45] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[46] = "9,15,<#|c=1|a=|$>";
        strArr[47] = "6,13,<#|c=1|a=|$>,21,27,<#|c=1|a=|$>";
        strArr[48] = "5,9,<#|c=1|a=|$>";
        strArr[49] = "5,11,<#|c=1|a=|$>";
        strArr[50] = "12,18,<#|c=1|a=|$>";
        strArr[51] = "2,6,<#|c=1|a=|$>";
        strArr[52] = "8,10,<#|c=1|a=|$>";
        strArr[53] = "24,34,<#|c=1|a=|$>";
        strArr[54] = "18,29,<#|c=1|a=|$>";
        strArr[55] = "6,11,<#|c=1|a=|$>";
        strArr[56] = "12,14,<#|c=1|a=|$>";
        strArr[57] = "5,6,<#|c=1|a=|$>";
        strArr[58] = "7,10,<#|c=1|a=|$>";
        strArr[59] = "0,5,<#|c=1|a=|$>";
        strArr[60] = "9,13,<#|c=1|a=|$>,18,21,<#|c=1|a=|$>,23,26,<#|c=1|a=|$>";
        strArr[61] = "8,14,<#|c=1|a=|$>,19,23,<#|c=1|a=|$>";
        strArr[62] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[63] = "5,10,<#|c=1|a=|$>";
        strArr[64] = "3,7,<#|c=1|a=|$>,12,16,<#|c=1|a=|$>";
        strArr[65] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[66] = "9,13,<#|c=1|a=|$>";
        strArr[67] = "9,13,<#|c=1|a=|$>";
        strArr[68] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[69] = "3,5,<#|c=1|a=|$>";
        strArr[70] = "9,13,<#|c=1|a=|$>";
        strArr[71] = "3,12,<#|c=1|a=|$>,36,53,<#|c=1|a=|$>";
        strArr[72] = "7,13,<#|c=1|a=|$>,26,29,<#|c=1|a=|$>";
        strArr[73] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[74] = "2,4,<#|c=1|a=|$>";
        strArr[75] = "17,22,<#|c=1|a=|$>,34,37,<#|c=1|a=|$>";
        strArr[76] = "33,35,<#|c=1|a=|$>";
        strArr[77] = "3,7,<#|c=1|a=|$>";
        strArr[78] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[79] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[80] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[81] = "4,6,<#|c=1|a=|$>,7,9,<#|c=1|a=|$>,12,18,<#|c=1|a=|$>";
        strArr[82] = "2,8,<#|c=1|a=|$>";
        strArr[83] = "2,4,<#|c=1|a=|$>";
        strArr[84] = "4,6,<#|c=1|a=|$>";
        strArr[85] = "2,6,<#|c=1|a=|$>,9,11,<#|c=1|a=|$>";
        strArr[86] = "0,2,<#|c=1|a=|$>";
        strArr[87] = "4,6,<#|c=1|a=|$>";
        strArr[88] = "2,4,<#|c=1|a=|$>";
        strArr[89] = "2,5,<#|c=1|a=|$>,18,22,<#|c=1|a=|$>";
        strArr[90] = "9,13,<#|c=1|a=|$>";
        strArr[91] = "2,8,<#|c=1|a=|$>";
        strArr[92] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[0] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[16] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[42] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[43] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[44] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[46] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[47] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[48] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[50] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[60] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[61] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[63] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[67] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[68] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[71] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[72] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[73] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[75] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[81] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[82] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[84] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[92] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        strArr[93] = "主人，眼前正是这份嘱托的交付详情。先看清目标与奖励，再决定是否提交。";
        this.ALERT_TXTS_TAGS = strArr;
        this.display_type_writer = false;
        this.display_char_pos = (byte) 0;
        this.TIME_GUILD_BY_FORCE = (byte) 10;
        this.isTicker = false;
        this.timeTickerStart = 0L;
        this.tickOfKey = 0;
        this.gameWorld = gameWorld;
        this.screen = gameWorld.screen;
        byte[][] bArr = this.UNIT_ACTION;
        bArr[0] = new byte[]{0};
        bArr[4] = new byte[]{42, 10};
        bArr[6] = new byte[]{22, 12, 13};
        bArr[9] = new byte[]{17, 37, 17, 17, 18, 19, 58};
        bArr[10] = new byte[]{21, 23, 24, 25, 59};
        bArr[12] = new byte[]{8, 28, Constants.FUNCTION_FATE, 29};
        bArr[17] = new byte[]{60, 7, 9};
        bArr[19] = new byte[]{72, 73, 75};
        bArr[20] = new byte[]{78, 79, 80};
        bArr[21] = new byte[]{81, 82, 83, 84};
        this.state = (byte) 0;
    }

    private static boolean automaticTask(RoleQuest roleQuest) {
        if (roleQuest == null) {
            return false;
        }
        if (roleQuest.type == 0) {
            return true;
        }
        int i = roleQuest.f1616id;
        return i >= 110001 && i <= 110007;
    }

    private void closeActionDynaminc() {
        this.state = (byte) 2;
        switch (this.idOfAction) {
            case 1:
                this.gameWorld.user.resetWalk();
                this.gameWorld.sendSpriteMoveMessage(this.gameWorld.user);
                break;
        }
    }

    private void closeActionStatic() {
        this.strAlert = null;
        this.imgGirl = null;
        switch (this.idOfAction) {
            case 5:
            case 6:
            case MessageCommands.ROLE_KEYMAP_MESSAGE /* 33 */:
            case 34:
                this.gameWorld.user.bubble.close();
                break;
            case 52:
                this.gameWorld.starManager.setVisible(true);
                break;
        }
    }

    private void closeDisplay() {
        this.display_type_writer = false;
        this.display_char_pos = (byte) 0;
    }

    private void dismissLegacy() {
        this.taskNoticeActive = false;
        this.taskNoticeQuest = null;
        if (this.state == 1) {
            this.deferredFlags = Util.setBitOn(this.deferredFlags, (int) this.idOfUnit);
            closeActionStatic();
            this.state = (byte) 2;
            this.actionStaticDone = false;
            this.screen.clearGuideKey();
        }
    }

    private void focusMenu(int i, boolean z) {
        FunctionMenuManager functionMenuManager = this.gameWorld.funcMenuManager;
        if (z) {
            functionMenuManager.setMenuTree((byte) 0, true);
            GameScreen gameScreen = this.screen;
            gameScreen.leftMenuActive = true;
            gameScreen.setState((short) 11, true);
        }
        FunctionMenu[] menuFunction = functionMenuManager.getMenuFunction();
        if (menuFunction != null) {
            int i2 = 0;
            while (true) {
                if (i2 >= menuFunction.length) {
                    break;
                }
                FunctionMenu functionMenu = menuFunction[i2];
                if (functionMenu.getId() != i) {
                    i2++;
                } else if (functionMenu.isOn()) {
                    functionMenuManager.setMenuIndex(i2 + 49);
                    return;
                }
            }
        }
        this.deferredFlags = Util.setBitOn(this.deferredFlags, (int) this.idOfUnit);
        this.state = (byte) 2;
    }

    private boolean focusPetEgg(byte b) {
        GameUI gameUI = this.screen.f1563ui;
        if (gameUI == null) {
            return false;
        }
        UI_Super ui = gameUI.getUI((byte) 5);
        if (!(ui instanceof UI_PageLable)) {
            return false;
        }
        UI_PageLable uI_PageLable = (UI_PageLable) ui;
        UI_Super ui2 = uI_PageLable.f1674gu.getUI((byte) 0);
        if (!(ui2 instanceof UI_GoodsBox)) {
            return false;
        }
        UI_GoodsBox uI_GoodsBox = (UI_GoodsBox) ui2;
        uI_PageLable.selfFocus = false;
        uI_PageLable.showInside = true;
        uI_GoodsBox.setFocus(true);
        uI_GoodsBox.setIndex(b);
        return true;
    }

    private boolean getDisplayType() {
        return this.display_type_writer;
    }

    private TagString getTagString(String[] strArr, String str, short s) {
        if (strArr != null && strArr.length < 3) {
            strArr = null;
        }
        StringBuffer stringBuffer = new StringBuffer();
        if (strArr == null || str == "") {
            return new TagString(str, ClientPalette.FBBodyFontSelectColor, s);
        }
        int i = 0;
        while (true) {
            if (i >= strArr.length / 3) {
                break;
            }
            if (str.length() > Integer.valueOf(strArr[(i * 3) + 0]).intValue()) {
                int intValue = Integer.valueOf(strArr[(i * 3) + 0]).intValue();
                int intValue2 = Integer.valueOf(strArr[(i * 3) + 1]).intValue();
                stringBuffer.append(str.substring(i == 0 ? 0 : Integer.valueOf(strArr[((i - 1) * 3) + 1]).intValue(), intValue));
                stringBuffer.append(strArr[(i * 3) + 2]);
                stringBuffer.append(str.substring(intValue, str.length() > intValue2 ? intValue2 : str.length()));
                stringBuffer.append(TAGENDSTINGS);
                if (i + 1 >= strArr.length / 3) {
                    if (intValue2 < str.length()) {
                        stringBuffer.append(str.substring(intValue2, str.length()));
                    }
                } else if (intValue2 >= str.length()) {
                    break;
                }
                i++;
            } else if (i == 0) {
                stringBuffer.append(str.substring(0, str.length()));
            } else {
                stringBuffer.append(str.substring(Integer.valueOf(strArr[((i - 1) * 3) + 1]).intValue(), str.length()));
            }
        }
        return new TagString(stringBuffer.toString(), ClientPalette.FBBodyFontSelectColor, s);
    }

    private byte getUnitDynamic() {
        return (this.screen.State == 10 && this.firtNPCId > 0 && ((this.flag | this.deferredFlags) & 1) == 0) ? (byte) 0 : (byte) -1;
    }

    private boolean isActionDynamicDone() {
        switch (this.idOfAction) {
            case 1:
                if (this.gameWorld.user.actionType != 0) {
                    break;
                }
                break;
        }
        return false;
    }

    private boolean isOnLegacy() {
        if (this.taskNoticeActive && this.screen.State != 10) {
            dismiss();
        }
        byte b = this.idOfUnit;
        if ((b == 1 || b == 2) && this.state == 1 && (this.screen.State != 30 || this.screen.dialogId != 40 || (this.idOfUnit != 1 ? this.gameWorld.getOrGiveMission != 0 : this.gameWorld.getOrGiveMission != 2))) {
            dismiss();
        }
        return !deathBlocksGuide() && this.state == 1;
    }

    private boolean isOverTicker() {
        if (this.isTicker && 10 - (((int) (Util.getTime() - this.timeTickerStart)) / 1000) <= 0) {
            this.isTicker = false;
            return true;
        }
        return false;
    }

    private boolean isReady(byte b) {
        PetManager petManager;
        int[] iArr;
        int length;
        byte b2;
        Pack pack;
        if (b == 17) {
            b = 5;
        }
        if (b == 6 && ((pack = this.gameWorld.pack) == null || pack.currrentOutfitNum <= 0)) {
            return false;
        }
        if (b == 13 && ((petManager = this.gameWorld.petManager) == null || (iArr = petManager.petId) == null || (length = iArr.length) <= 0 || (b2 = petManager.petIndex) < 0 || b2 >= length)) {
            return false;
        }
        switch (b) {
            case 5:
                return this.gameWorld.refreshMession(0) != null;
            case 6:
            case 7:
            case 9:
            case 10:
            default:
                return true;
            case 8:
                byte[] bArr = this.gameWorld.npcSkillFlag;
                return bArr != null && bArr.length > 0 && bArr[0] == 0;
            case 11:
                return this.screen.recieveGoods != null && this.screen.recieveGoods.length > 0;
            case 12:
                RoleMisc[] roleMiscArr = this.gameWorld.pack.miscBagBlock;
                if (roleMiscArr != null) {
                    for (int i = 0; i < roleMiscArr.length; i++) {
                        if (roleMiscArr[i] != null && roleMiscArr[i].getSubType0() == 29) {
                            return true;
                        }
                    }
                }
                return false;
        }
    }

    private boolean isSeclected(int i) {
        return this.gameWorld.scene.choicedSpriteId == i && this.gameWorld.scene.choicedSpriteType == 2;
    }

    private boolean isTriggered(byte b) {
        return true;
    }

    private int keyFilterLegacy(int i) {
        byte b = this.idOfUnit;
        if ((b == 1 || b == 2) && isOn() && !Defaults.lockKeyPress && this.gameWorld.loading == GameWorld.NOLOADING && i != -7 && i != -5 && i != -6) {
            dismiss();
            return i;
        }
        if (this.state == 1 && i == -7) {
            dismiss();
            return Device.KEY_NULL;
        }
        if (Defaults.lockKeyPress || this.gameWorld.loading != GameWorld.NOLOADING) {
            return Device.KEY_NULL;
        }
        if (this.state != 1) {
            return i;
        }
        if (getDisplayType()) {
            closeDisplay();
            return Device.KEY_NULL;
        }
        this.actionStaticDone = true;
        switch (this.idOfAction) {
            case 0:
            case 42:
            case 52:
            case 53:
            case 54:
            case 55:
            case 60:
            case MessageCommands.ROLE_UPDATE_GOODSITEM_MESSAGE /* 68 */:
            case 72:
            case MessageCommands.NPC_FUNCTION_TALK_MESSAGE /* 73 */:
            case MessageCommands.NPC_FUNCTION_SALE_MESSAGE /* 76 */:
            case MessageCommands.NPC_FUNCTION_DEPOT_LIST_MESSAGE /* 78 */:
            case MessageCommands.NPC_FUNCTION_DEPOT_PUTIN_MESSAGE /* 79 */:
            case MessageCommands.NPC_FUNCTION_GET_BONUS_MESSAGE /* 92 */:
                break;
            case 1:
                this.actionStaticDone = false;
                break;
            case 13:
            case 16:
            case MessageCommands.ROLE_DRUGBAG_MESSAGE /* 29 */:
            case 32:
            case 38:
            case MessageCommands.ROLE_LEVELUP_MESSAGE /* 41 */:
            case 69:
            case MessageCommands.ROLE_BUFFLIST_MESSAGE /* 71 */:
            case MessageCommands.NPC_FUNCTION_TRADE_LIST_MESSAGE /* 75 */:
            case MessageCommands.NPC_FUNCTION_DEPOT_GETOUT_MESSAGE /* 80 */:
                break;
            case 14:
            case MessageCommands.UPGRADE_RSP_MESSAGE /* 26 */:
            case 63:
                break;
            case 17:
            case 23:
                break;
            case 19:
            case 25:
            case 43:
            case MessageCommands.ROLE_ENTERSCENE_REQUEST_MESSAGE /* 45 */:
            case 49:
            case 50:
            case MessageCommands.TEAM_INVITE_MESSAGE /* 58 */:
            case MessageCommands.TEAM_REMOVE_MEMBER_MESSAGE /* 59 */:
            case 61:
                break;
            case MessageCommands.TEAM_MEMBER_HAT_MESSAGE /* 62 */:
                break;
        }
        return Device.KEY_NULL;
    }

    private void nextActionLegacy() {
        if (this.taskNoticeActive) {
            dismiss();
            return;
        }
        this.state = (byte) 2;
        byte b = (byte) (this.idxOfUnit + 1);
        this.idxOfUnit = b;
        if (b < this.UNIT_ACTION[this.idOfUnit].length) {
            this.idOfAction = this.UNIT_ACTION[this.idOfUnit][this.idxOfUnit];
            startAction();
            return;
        }
        this.flag = Util.setBitOn(this.flag, (int) this.idOfUnit);
        send_ROLE_GUIDE_FLAG_MESSAGE(this.idOfUnit);
        this.gameWorld.funcMenuManager.setCrntMenuTreeId((byte) -1);
        if (this.screen.State == 10 || this.screen.State == 12) {
            return;
        }
        if (this.screen.State == 30 && this.screen.dialogId == 133) {
            return;
        }
        this.screen.setState((short) 10, false);
        this.screen.PreState = (short) 10;
    }

    private void openLeftMenuAt(int i) {
        this.screen.leftMenuActive = true;
        this.screen.setState((short) 11, true);
        this.gameWorld.funcMenuManager.setMenuIndex(i);
    }

    private boolean send_ROLE_GUIDE_FLAG_MESSAGE(byte b) {
        this.pendingGuideFlags = Util.setBitOn(this.pendingGuideFlags, (int) b);
        IoBuffer ioBuffer = this.gameWorld.sendBuffer;
        ioBuffer.clearSend();
        ioBuffer.putByte(b);
        return this.gameWorld.network.SendData(512, ioBuffer.toBuffer());
    }

    private void startAction() {
        this.screen.beginGuideInput();
        this.state = (byte) 1;
        this.actionStaticDone = false;
        if (this.idOfAction < this.ALERT_TXTS.length) {
            this.strAlert = this.ALERT_TXTS[this.idOfAction];
        }
        this.tags = UtilString.split(this.ALERT_TXTS_TAGS[this.idOfAction], ",");
        startDisplay();
        startTicker();
        byte b = this.idOfAction;
        switch (b) {
            case 43:
                focusMenu(7, true);
                break;
            case 44:
                focusMenu(26, false);
                break;
            case MessageCommands.ROLE_ENTERSCENE_REQUEST_MESSAGE /* 45 */:
                focusMenu(8, true);
                break;
            case 46:
                focusMenu(36, false);
                break;
            case MessageCommands.FRIENDS_ONLINE_INFORM_MESSAGE /* 47 */:
                focusMenu(37, false);
                break;
            case 48:
                focusMenu(25, false);
                break;
            case 49:
                focusMenu(99, true);
                break;
            case 50:
                focusMenu(3, true);
                break;
            case 51:
                focusMenu(30, false);
                break;
            case 61:
                focusMenu(4, true);
                break;
            case 66:
                focusMenu(93, false);
                break;
            case MessageCommands.ROLE_SOUNDRIES_DETAIL_MESSAGE /* 67 */:
                focusMenu(94, false);
                break;
            case 70:
                focusMenu(95, false);
                break;
            case 81:
                focusMenu(1, true);
                break;
            case MessageCommands.NPC_FUNCTION_INSURANCE_LIST_MESSAGE /* 82 */:
                focusMenu(21, false);
                break;
            case 90:
                focusMenu(116, false);
                break;
            case 91:
                focusMenu(MessageCommands.DUEL_RESULT_MESSAGE, false);
                break;
            default:
                switch (b) {
                    case 1:
                        GBaseSprite spriteFromHash = this.gameWorld.scene.getSpriteFromHash(this.firtNPCId, (byte) 2);
                        if (spriteFromHash != null) {
                            this.gameWorld.user.setMoveDestPos(spriteFromHash.mapX, spriteFromHash.mapY, (byte) 3);
                            this.gameWorld.user.controlType = (byte) 5;
                            this.gameWorld.user.setBubble(this.ALERT_TXTS[this.idOfAction]);
                            break;
                        }
                        break;
                    case 8:
                        RoleMisc[] roleMiscArr = this.gameWorld.pack.miscBagBlock;
                        for (int i = 0; i < roleMiscArr.length; i++) {
                            if (roleMiscArr[i] != null && roleMiscArr[i].getSubType0() == 29) {
                                GameScreen gameScreen = this.screen;
                                if (!focusPetEgg((byte) i)) {
                                    this.state = (byte) 2;
                                    break;
                                }
                            }
                        }
                        break;
                    case 34:
                        this.gameWorld.user.setBubble(this.ALERT_TXTS[this.idOfAction]);
                        break;
                    case 43:
                        openLeftMenuAt(56);
                        break;
                    case 44:
                    case 46:
                        this.gameWorld.funcMenuManager.setMenuIndex(50);
                        break;
                    case MessageCommands.ROLE_ENTERSCENE_REQUEST_MESSAGE /* 45 */:
                        openLeftMenuAt(57);
                        break;
                    case MessageCommands.FRIENDS_ONLINE_INFORM_MESSAGE /* 47 */:
                        this.gameWorld.funcMenuManager.setMenuIndex(51);
                        break;
                    case 48:
                    case 51:
                    case MessageCommands.ROLE_SOUNDRIES_DETAIL_MESSAGE /* 67 */:
                    case MessageCommands.NPC_FUNCTION_INSURANCE_LIST_MESSAGE /* 82 */:
                    case 91:
                        this.gameWorld.funcMenuManager.setMenuIndex(49);
                        break;
                    case 49:
                        openLeftMenuAt(51);
                        break;
                    case 50:
                        openLeftMenuAt(52);
                        break;
                    case 61:
                        openLeftMenuAt(53);
                        break;
                    case 66:
                        this.gameWorld.funcMenuManager.setMenuIndex(55);
                        break;
                    case 70:
                        this.gameWorld.funcMenuManager.setMenuIndex(50);
                        break;
                    case MessageCommands.NPC_FUNCTION_POSTHOUSE_MESSAGE /* 77 */:
                        this.gameWorld.funcMenuManager.setMenuIndex(54);
                        break;
                    case 81:
                        openLeftMenuAt(50);
                        break;
                    case MessageCommands.NPC_FUNCTION_INSURANCE_INFO_MESSAGE /* 84 */:
                        this.screen.f1563ui.setFocus((byte) 2);
                        this.screen.pageOfDialog = (byte) 2;
                        break;
                    case MessageCommands.NPC_FUNCTION_LABORAGE_COMMIT_MESSAGE /* 87 */:
                        this.gameWorld.sendWorldAtrrbuiteDesc((short) 21);
                        break;
                    case 90:
                        FunctionMenu[] menuFunction = this.gameWorld.funcMenuManager.getMenuFunction();
                        for (int i2 = 0; i2 < menuFunction.length; i2++) {
                            if (menuFunction[i2].getName().endsWith("真气修炼")) {
                                this.gameWorld.funcMenuManager.setMenuIndex(i2 + 1 + 48);
                            }
                        }
                        break;
                }
        }
    }

    private void startDisplay() {
        this.display_type_writer = true;
        this.display_char_pos = (byte) 0;
    }

    private void startTicker() {
        this.isTicker = false;
    }

    private void syncPending() {
        int i = this.pendingGuideFlags;
        if (i != 0) {
            long currentTimeMillis = System.currentTimeMillis();
            if (currentTimeMillis >= this.nextGuideSync) {
                this.nextGuideSync = currentTimeMillis + Alert.DEFAULT_TIMEOUT;
                for (byte b = 0; b < 23; b = (byte) (b + 1)) {
                    if (Util.isTrueOnBit(i, b)) {
                        send_ROLE_GUIDE_FLAG_MESSAGE(b);
                    }
                }
                GameWorld gameWorld = this.gameWorld;
                IoBuffer ioBuffer = gameWorld.sendBuffer;
                ioBuffer.clearSend();
                gameWorld.network.SendData(MessageCommands.GUIDE_INFO_MESSAGE, ioBuffer.toBuffer());
            }
        }
    }

    public void keyProcess(int i) {
        if (this.state == 1 && this.actionStaticDone) {
            closeActionStatic();
            nextAction();
        }
    }

    public void paint(Graphics graphics) {
        int i;
        if ((!this.taskNoticeActive || isOn()) && !deathBlocksGuide() && this.state == 1 && !UtilString.empty(this.strAlert)) {
            if (this.imgGirl == null) {
                this.imgGirl = Util.createImage("/ui/starBeauty.png");
            }
            int i2 = Defaults.sfh;
            int width = this.imgGirl.getWidth();
            int i3 = Defaults.CANVAS_W - width;
            this.tag_w = (short) (i3 - 5);
            this.tagString = new TagString(this.strAlert, ClientPalette.FBBodyFontSelectColor, this.tag_w);
            int totalLine = (this.tagString.getTotalLine() * i2) + (i2 >> 1);
            int i4 = Defaults.SceneHight - totalLine;
            int i5 = this.tagString.getTotalLine() == 1 ? i4 - i2 : i4;
            if (this.idOfUnit == 11) {
                UtilGraphics.drawImage(graphics, this.imgGirl, Defaults.CANVAS_W - width, Defaults.SceneHight - this.imgGirl.getHeight(), true, false);
                i = 0;
            } else {
                if (this.idOfUnit != 15 || this.taskNoticeActive) {
                    graphics.drawImage(this.imgGirl, 0, Defaults.SceneHight, 36);
                }
                i = width;
            }
            UIPainter.getInstance().drawPanel((byte) 46, i + 1, i5 + 1, i3 - 1, totalLine - 1);
            if (!getDisplayType()) {
                this.tagString = getTagString(this.tags, this.strAlert, this.tag_w);
                this.tagString.paint(i + 5, (i2 >> 2) + i5, 0, this.tagString.getTotalLine(), graphics, -1, false);
            } else if (this.display_char_pos < this.strAlert.length()) {
                this.display_char_pos = (byte) (this.display_char_pos + 1);
                this.tagString = getTagString(this.tags, this.strAlert.substring(0, this.display_char_pos), this.tag_w);
                this.tagString.paint(i + 5, (i2 >> 2) + i5, 0, this.tagString.getTotalLine(), graphics, -1, false);
            } else {
                this.tagString = getTagString(this.tags, this.strAlert, this.tag_w);
                this.tagString.paint(i + 5, (i2 >> 2) + i5, 0, this.tagString.getTotalLine(), graphics, -1, false);
                closeDisplay();
            }
        }
    }

    public void read(IoBuffer ioBuffer) {
        this.flag = ioBuffer.getInt();
        if (this.flag < 8388607) {
            this.firtNPCId = ioBuffer.getInt();
            this.monsterId = ioBuffer.getInt();
            this.secondNPCId = ioBuffer.getInt();
            int i = ioBuffer.getByte();
            this.questNames = new String[i];
            for (int i2 = 0; i2 < i; i2++) {
                this.questNames[i2] = ioBuffer.getString();
            }
        }
        int i3 = this.flag;
        int i4 = this.pendingGuideFlags & (~i3);
        this.pendingGuideFlags = i4;
        this.flag = i3 | i4;
        if (this.state != 1) {
            this.state = (byte) 2;
        }
    }

    public void release() {
        GameWorld gameWorld = this.gameWorld;
        if (gameWorld != null) {
            gameWorld.clearGuideRequests();
        }
        this.taskNoticeSeen = null;
        this.pendingQuestNavigation = 0;
        this.taskNoticeId = 0;
        this.taskNotices = null;
        this.taskNoticeActive = false;
        this.taskNoticeQuest = null;
        this.strAlert = null;
        this.questName = null;
        this.questName = null;
        this.UNIT_ACTION = (byte[][]) null;
        this.ALERT_TXTS = null;
        this.ALERT_TXTS_TAGS = null;
        this.gameWorld = null;
        this.screen = null;
        this.tags = null;
        this.tagString = null;
    }

    public void setQuestName(String str) {
        this.questName = str;
    }

    public void startUnit(byte b) {
        if (!deathBlocksGuide() && b >= 0 && b < 23 && this.state != 1) {
            if (b == 1 || b == 2 || b == 15 || !Util.isTrueOnBit(this.deferredFlags, b)) {
                this.state = (byte) 2;
                if (this.state == 0 || b == -1) {
                    return;
                }
                if ((b == 1 || b == 2 || b == 15 || !Util.isTrueOnBit(this.flag, b)) && isTriggered(b) && isReady(b)) {
                    this.idOfUnit = b;
                    this.idxOfUnit = (byte) 0;
                    this.idOfAction = this.UNIT_ACTION[this.idOfUnit][this.idxOfUnit];
                    startAction();
                }
            }
        }
    }

    public void startUnitBy(short s) {
        GameWorld gameWorld;
        int i;
        if (s == 40 && (i = (gameWorld = this.gameWorld).selectMissionId) > 0) {
            RoleQuest currentTask = currentTask(i);
            if (currentTask == null) {
                RoleQuestList roleQuestList = gameWorld.roleQuestListBack;
                if (roleQuestList == null) {
                    return;
                } else {
                    currentTask = (RoleQuest) roleQuestList.questList.get(String.valueOf(i));
                }
            }
            if (automaticTask(currentTask)) {
                isOn();
                if (this.state != 1) {
                    byte b = -1;
                    switch (s) {
                        case 0:
                            b = 5;
                            if (Util.isTrueOnBit(this.flag, (byte) 5)) {
                                b = 17;
                                break;
                            }
                            break;
                        case 3:
                            b = 6;
                            break;
                        case 7:
                            b = 12;
                            if (Util.isTrueOnBit(this.flag | this.deferredFlags, (byte) 12) || !isReady((byte) 12)) {
                                if (this.gameWorld.pack.currrentMiscNum > 0) {
                                    b = 19;
                                    break;
                                } else {
                                    return;
                                }
                            }
                            break;
                        case 15:
                            b = 10;
                            break;
                        case 36:
                            b = 9;
                            break;
                        case 40:
                            byte b2 = this.gameWorld.getOrGiveMission;
                            if (b2 == 2) {
                                b = 1;
                                break;
                            } else if (b2 == 0) {
                                b = 2;
                                break;
                            } else {
                                return;
                            }
                        case 56:
                            b = 20;
                            break;
                        case MessageCommands.DUEL_PREPARE_MESSAGE /* 115 */:
                            b = 21;
                            break;
                        case MessageCommands.DUEL_RESULT_MESSAGE /* 117 */:
                            b = 8;
                            break;
                        case MessageCommands.ACCEPT_QUEST_MESSAGE /* 122 */:
                            if (this.screen.EMAIL_RECEIVE_state == 1) {
                                b = 11;
                                break;
                            } else {
                                return;
                            }
                        case MessageCommands.ROLE_QUEST_DETAILS_MESSAGE /* 126 */:
                            b = 14;
                            break;
                        case 127:
                            b = 13;
                            break;
                        case MessageCommands.SPRITE_MOVE_MESSAGE /* 133 */:
                            b = 7;
                            break;
                        case MessageCommands.PAYFOR_GOODSPY_MESSAGE /* 175 */:
                            b = 18;
                            break;
                        case MessageCommands.MARRY_CHECK_MESSAGE /* 189 */:
                            b = 22;
                            break;
                    }
                    startUnit(b);
                }
            }
        }
    }

    public void update() {
        if (deathBlocksGuide()) {
            return;
        }
        syncPending();
        tryNavigatePending();
        showTaskNotice();
        if (this.state == 0) {
            return;
        }
        if (this.state != 1) {
            if (this.state == 2) {
                startUnit(getUnitDynamic());
            }
        } else if (isActionDynamicDone()) {
            closeActionDynaminc();
            nextAction();
        }
    }

    public boolean deathBlocksGuide() {
        if (this.gameWorld == null) {
            return true;
        }
        if (!this.gameWorld.RoleDeathCommTitleMenuOn) {
            return false;
        }
        if (!this.taskNoticeActive) {
            dismissLegacy();
        }
        return true;
    }

    private RoleQuest currentTask(int i) {
        if (this.gameWorld == null || this.gameWorld.roleQuestList == null) {
            return null;
        }
        return (RoleQuest) this.gameWorld.roleQuestList.questList.get(String.valueOf(i));
    }

    private String taskNoticeKey(int i, int i2) {
        return i + ":" + i2;
    }

    private boolean taskNoticeRemember(int i, int i2) {
        if (this.taskNoticeSeen == null) {
            this.taskNoticeSeen = new Hashtable();
        }
        return this.taskNoticeSeen.put(taskNoticeKey(i, i2), Boolean.TRUE) != null;
    }

    private boolean taskSceneReady() {
        return (this.gameWorld == null || this.screen == null || this.screen.State != 10 || !this.screen.isInDefaultStateAndNotHaveDailog() || this.gameWorld.loading != GameWorld.NOLOADING || Defaults.lockKeyPress || deathBlocksGuide()) ? false : true;
    }

    private void clearTaskNotice() {
        this.taskNoticeActive = false;
        this.taskNoticeId = 0;
        closeActionStatic();
        this.state = (byte) 2;
        this.screen.beginGuideInput();
    }

    public void dismiss() {
        if (!this.taskNoticeActive) {
            dismissLegacy();
        } else {
            clearTaskNotice();
        }
    }

    public boolean isOn() {
        RoleQuest currentTask;
        if (!this.taskNoticeActive) {
            return isOnLegacy();
        }
        if (this.taskNoticeDelivered || ((currentTask = currentTask(this.taskNoticeId)) != null && currentTask.state == 1)) {
            return this.state == 1 && taskSceneReady();
        }
        clearTaskNotice();
        return false;
    }

    public boolean isTaskNoticeOn() {
        return this.taskNoticeActive && isOn();
    }

    public boolean hasPendingTaskNotice() {
        return this.taskNoticeActive || !(this.taskNotices == null || this.taskNotices.isEmpty());
    }

    public int keyFilter(int i) {
        if (!this.taskNoticeActive) {
            return keyFilterLegacy(i);
        }
        if (!isOn()) {
            return i;
        }
        if (i != -7) {
            if (i == -5 || i == -6) {
                nextAction();
                return Device.KEY_NULL;
            }
            return Device.KEY_NULL;
        }
        dismiss();
        return Device.KEY_NULL;
    }

    private void nextAction() {
        RoleQuest currentTask;
        if (!this.taskNoticeActive) {
            nextActionLegacy();
            return;
        }
        int i = this.taskNoticeId;
        boolean z = this.taskNoticeDelivered;
        dismiss();
        if (z || (currentTask = currentTask(i)) == null || currentTask.state != 1) {
            return;
        }
        navigateTask(i);
    }

    public void queueTaskNotice(RoleQuest roleQuest, boolean z, String str) {
        if (roleQuest == null) {
            return;
        }
        if (str == null || str.length() == 0) {
            str = roleQuest.name;
        }
        queueTaskNoticeId(roleQuest.f1616id, z, str);
    }

    public void queueTaskNoticeId(int i, boolean z, String str) {
        Vector vector;
        if (i <= 0) {
            return;
        }
        RoleQuest currentTask = currentTask(i);
        if (automaticTask(currentTask)) {
            if ((!z && (currentTask == null || currentTask.state != 1)) || str == null || str.length() == 0 || taskNoticeRemember(i, z ? 1 : 0)) {
                return;
            }
            if (this.pendingQuestNavigation == i) {
                this.pendingQuestNavigation = 0;
            }
            if (z && this.taskNoticeActive && this.taskNoticeId == i) {
                clearTaskNotice();
            }
            if (this.taskNotices == null) {
                this.taskNotices = new Vector();
            }
            int size = this.taskNotices.size() - 1;
            while (true) {
                vector = this.taskNotices;
                if (size < 0) {
                    break;
                }
                if (((Integer) ((Object[]) vector.elementAt(size))[0]).intValue() == i) {
                    this.taskNotices.removeElementAt(size);
                }
                size--;
            }
            if (vector.size() >= 20) {
                this.taskNotices.removeElementAt(0);
            }
            this.taskNotices.addElement(new Object[]{Integer.valueOf(i), Boolean.valueOf(z), str});
            if (this.gameWorld.starManager != null) {
                this.gameWorld.starManager.deferGuideForTaskNotice();
            }
        }
    }

    private void showTaskNotice() {
        String str;
        if (this.state != 2 || (this.flag & 1) == 0 || !taskSceneReady() || this.taskNotices == null) {
            return;
        }
        if (this.gameWorld.starManager == null || !this.gameWorld.starManager.isHasQuickShowAlert()) {
            while (!this.taskNotices.isEmpty()) {
                Object[] objArr = (Object[]) this.taskNotices.elementAt(0);
                this.taskNotices.removeElementAt(0);
                int intValue = ((Integer) objArr[0]).intValue();
                boolean booleanValue = ((Boolean) objArr[1]).booleanValue();
                RoleQuest currentTask = currentTask(intValue);
                if (booleanValue || (currentTask != null && currentTask.state == 1)) {
                    this.idOfUnit = (byte) 15;
                    this.idxOfUnit = (byte) 0;
                    this.idOfAction = this.UNIT_ACTION[15][0];
                    startAction();
                    this.taskNoticeId = intValue;
                    this.taskNoticeDelivered = booleanValue;
                    this.taskNoticeActive = true;
                    StringBuilder append = new StringBuilder().append("主人，《").append((String) objArr[2]);
                    if (booleanValue) {
                        str = "》已提交成功。下一段任务请先查看详情，再决定是否接取。";
                    } else {
                        str = "》的目标已完成。点确定前往交付人物；返回只关闭提醒。";
                    }
                    this.strAlert = append.append(str).toString();
                    this.tags = new String[0];
                    this.display_type_writer = false;
                    this.screen.beginGuideInput();
                    return;
                }
            }
        }
    }

    public void restoreTaskNotices() {
        if (this.gameWorld == null || this.gameWorld.roleQuestList == null) {
            return;
        }
        Enumeration elements = this.gameWorld.roleQuestList.questList.elements();
        while (elements.hasMoreElements()) {
            RoleQuest roleQuest = (RoleQuest) elements.nextElement();
            if (roleQuest != null && roleQuest.state == 1) {
                queueTaskNotice(roleQuest, false, roleQuest.name);
            }
        }
    }

    public void acceptedQuest(RoleQuest roleQuest) {
        if (roleQuest == null || roleQuest.f1616id <= 0 || taskNoticeRemember(roleQuest.f1616id, 2)) {
            return;
        }
        this.taskNoticeSeen.remove(taskNoticeKey(roleQuest.f1616id, 0));
        this.taskNoticeSeen.remove(taskNoticeKey(roleQuest.f1616id, 1));
        if (roleQuest.state != 1) {
            if (roleQuest.state == 0) {
                this.pendingQuestNavigation = roleQuest.f1616id;
                return;
            }
            return;
        }
        queueTaskNotice(roleQuest, false, roleQuest.name);
    }

    public void taskRemoved(int i) {
        if (this.pendingQuestNavigation == i) {
            this.pendingQuestNavigation = 0;
        }
        if (this.taskNoticeActive && this.taskNoticeId == i && !this.taskNoticeDelivered) {
            clearTaskNotice();
        }
        if (this.taskNotices != null) {
            for (int size = this.taskNotices.size() - 1; size >= 0; size--) {
                Object[] objArr = (Object[]) this.taskNotices.elementAt(size);
                if (((Integer) objArr[0]).intValue() == i && !((Boolean) objArr[1]).booleanValue()) {
                    this.taskNotices.removeElementAt(size);
                }
            }
        }
        if (this.taskNoticeSeen != null) {
            this.taskNoticeSeen.remove(taskNoticeKey(i, 2));
        }
    }

    private void navigateTask(int i) {
        RoleQuest currentTask = currentTask(i);
        if (currentTask != null) {
            if ((currentTask.state != 0 && currentTask.state != 1) || this.gameWorld.starManager == null) {
                return;
            }
            Controller controller = this.gameWorld.starManager.controller;
            controller.setCmdType(3);
            controller.setFunctionType(3);
            controller.setQuestId(i);
            controller.processFunction();
        }
    }

    private void tryNavigatePending() {
        if (this.pendingQuestNavigation <= 0 || this.state == 1 || !taskSceneReady()) {
            return;
        }
        int i = this.pendingQuestNavigation;
        this.pendingQuestNavigation = 0;
        RoleQuest currentTask = currentTask(i);
        if (currentTask == null || currentTask.state != 0) {
            if (currentTask != null && currentTask.state == 1) {
                queueTaskNotice(currentTask, false, currentTask.name);
                return;
            }
            return;
        }
        navigateTask(i);
    }

    public void startUnitByQuest() {
        this.questName = null;
        tryNavigatePending();
    }
}
