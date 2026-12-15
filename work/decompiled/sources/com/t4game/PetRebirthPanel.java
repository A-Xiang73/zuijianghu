package com.t4game;

import com.t4game.mmorpg.dreamgame.MessageCommands;

/* loaded from: classes.dex */
public final class PetRebirthPanel {
    private static final String CURRENT = "｜当前成长率：";

    /* renamed from: MP */
    private static final String f1610MP = "｜内力值：";

    private PetRebirthPanel() {
    }

    private static String value(String str, String str2) {
        int indexOf;
        if (str == null || (indexOf = str.indexOf(str2)) < 0) {
            return null;
        }
        int length = indexOf + str2.length();
        int indexOf2 = str.indexOf(65372, length);
        if (indexOf2 < 0) {
            indexOf2 = str.length();
        }
        return str.substring(length, indexOf2);
    }

    private static String heading(String str) {
        if (str == null) {
            return "";
        }
        int indexOf = str.indexOf(65372);
        if (indexOf >= 0) {
            str = str.substring(0, indexOf);
        }
        return str.trim();
    }

    public static String grade(String str) {
        String heading = heading(str);
        int indexOf = heading.indexOf(MessageCommands.SWORN_COMMIT_BROTHER_MESSAGE);
        if (indexOf >= 0) {
            heading = heading.substring(0, indexOf);
        }
        return heading.trim();
    }

    private static String category(String str) {
        int indexOf = str.indexOf(MessageCommands.SWORN_COMMIT_BROTHER_MESSAGE);
        if (indexOf < 0) {
            return null;
        }
        int i = indexOf + 1;
        int indexOf2 = str.indexOf(MessageCommands.SWORN_COMMIT_BROTHER_MESSAGE, i);
        if (indexOf2 < 0) {
            indexOf2 = str.length();
        }
        String trim = str.substring(i, indexOf2).trim();
        if (!"普通".equals(trim) && !"精英".equals(trim) && !"首领".equals(trim) && !"神宠".equals(trim) && !"积分宠".equals(trim) && !"专属".equals(trim)) {
            return null;
        }
        return trim;
    }

    private static String turns(String str) {
        int lastIndexOf = str.lastIndexOf(MessageCommands.SWORN_COMMIT_BROTHER_MESSAGE);
        if (lastIndexOf < 0) {
            return null;
        }
        String trim = str.substring(lastIndexOf + 1).trim();
        if (trim.endsWith("转")) {
            trim = trim.substring(0, trim.length() - 1);
        }
        if (trim.length() != 3 || trim.charAt(1) != '/' || trim.charAt(0) < '0' || trim.charAt(0) > '8' || trim.charAt(2) < '1' || trim.charAt(2) > '8') {
            return null;
        }
        return trim;
    }

    public static String[] listRows(PetManager petManager, String[] strArr) {
        byte b = petManager.petIndex;
        if (strArr == null || strArr.length != 5 || b < 0 || petManager.petId == null || b >= petManager.petId.length || petManager.petId[b] <= 0) {
            return strArr;
        }
        String heading = heading(petManager.qianzhi[b]);
        String category = category(heading);
        strArr[1] = "品质：" + grade(heading);
        String rate = rate(petManager.growRatio[b]);
        String value = value(petManager.qianzhi[b], "｜上限：");
        if (value == null) {
            String value2 = value(petManager.qianzhi[b], CURRENT);
            int indexOf = value2 == null ? -1 : value2.indexOf(65288);
            if (indexOf >= 0 && value2.endsWith("）")) {
                value = value2.substring(indexOf + 1, value2.length() - 1);
            }
        }
        if (category != null && value != null) {
            rate = rate + "（" + value + "）";
        }
        strArr[2] = "成长率：" + rate;
        return strArr;
    }

    private static String rate(int i) {
        int i2 = i % 100;
        return (i / 100) + "." + (i2 < 10 ? "0" : "") + i2;
    }

    public static String current(int i, int i2, PetManager petManager) {
        return rate(i);
    }

    public static boolean details(GameWorld gameWorld, String str, int i) {
        boolean z = false;
        if (str == null) {
            return false;
        }
        if (str.startsWith("潜质：")) {
            str = str.substring(3);
        }
        String heading = heading(str);
        String category = category(heading);
        gameWorld.addSkillDetial("品质：" + grade(heading), i);
        String value = value(str, CURRENT);
        if (category != null && value != null && value.indexOf(65288) > 0 && value.endsWith("）")) {
            z = true;
        }
        if (z) {
            gameWorld.addSkillDetial("成长率：" + value, i);
        }
        return z;
    }

    public static void legacyRate(GameWorld gameWorld, String str, int i, boolean z) {
        if (!z) {
            gameWorld.addSkillDetial(str, i);
        }
    }

    public static String confirmation(PetManager petManager) {
        return "转生后回到1级，确认转生？";
    }

    public static void afterAck(PetManager petManager) {
        String str = petManager.qianzhi[petManager.petIndex];
        if (category(heading(str)) != null || value(str, CURRENT) != null) {
            return;
        }
        petManager.preparePetInfo();
    }

    public static byte menu(PetManager petManager, GameWorld gameWorld) {
        byte b = petManager.petIndex;
        String str = petManager.qianzhi[b];
        if (category(heading(str)) == null && value(str, CURRENT) == null) {
            return (byte) 9;
        }
        byte b2 = petManager.zhuanShengLevel[b];
        if (b2 == 0) {
            gameWorld.alertManager.addMsg("这只宠物无法继续转生。");
        } else {
            String str2 = petManager.lvl[b];
            if (Integer.parseInt(str2.substring(0, str2.endsWith("级") ? str2.length() - 1 : str2.length())) >= b2) {
                return (byte) 9;
            }
            gameWorld.alertManager.addMsg("宠物达到" + ((int) b2) + "级才能转生。");
        }
        return petManager.state;
    }
}
