package com.t4game;

/* loaded from: classes.dex */
public final class PetGrowthPanel {
    private PetGrowthPanel() {
    }

    public static void addRows(GameWorld gameWorld, String str, int i) {
        int i2 = 0;
        while (true) {
            int indexOf = str.indexOf(65372, i2);
            if (indexOf >= 0) {
                gameWorld.addSkillDetial(str.substring(i2, indexOf), i);
                i2 = indexOf + 1;
            } else {
                gameWorld.addSkillDetial(str.substring(i2), i);
                return;
            }
        }
    }
}
