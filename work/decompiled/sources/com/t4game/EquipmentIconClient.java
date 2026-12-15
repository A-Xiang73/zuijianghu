package com.t4game;

import com.t4game.mmorpg.dreamgame.ClientConstants;
import java.util.Arrays;

/* loaded from: classes.dex */
public final class EquipmentIconClient {
    private static final int[] IDS = {731003, 741000, 741001, 741002, 741003, 741004, 741005, 741006, 741007, 741008, 741010, 741012, 741100, 741101, 741102, 741103, 741104, 741105, 741106, 741107, 741108, 741110, 741112, 741200, 741201, 741202, 741203, 741204, 741205, 741206, 741207, 741208, 741210, 741212, 741300, 741301, 741302, 741303, 741304, 741305, 741306, 741307, 741308, 741310, 741312, 741400, 741401, 741402, 741403, 741404, 741405, 741406, 741407, 741408, 741410, 741412, 741500, 741501, 741502, 741503, 741504, 741505, 741506, 741507, 741508, 741510, 741512, 742000, 742001, 742002, 742003, 742004, 742005, 742006, 742007, 742008, 742010, 742012, 742100, 742101, 742102, 742103, 742104, 742105, 742106, 742107, 742108, 742110, 742112, 742200, 742201, 742202, 742203, 742204, 742205, 742206, 742207, 742208, 742210, 742212, 742300, 742301, 742302, 742303, 742304, 742305, 742306, 742307, 742308, 742310, 742312, 742400, 742401, 742402, 742403, 742404, 742405, 742406, 742407, 742408, 742410, 742412, 742500, 742501, 742502, 742503, 742504, 742505, 742506, 742507, 742508, 742510, 742512, 743000, 743001, 743002, 743003, 743004, 743005, 743006, 743007, 743008, 743010, 743012, 743100, 743101, 743102, 743103, 743104, 743105, 743106, 743107, 743108, 743110, 743112, 743200, 743201, 743202, 743203, 743204, 743205, 743206, 743207, 743208, 743210, 743212, 743300, 743301, 743302, 743303, 743304, 743305, 743306, 743307, 743308, 743310, 743312, 743400, 743401, 743402, 743403, 743404, 743405, 743406, 743407, 743408, 743410, 743412, 743500, 743501, 743502, 743503, 743504, 743505, 743506, 743507, 743508, 743510, 743512, 744000, 744001, 744002, 744003, 744004, 744005, 744006, 744007, 744008, 744010, 744012, 744100, 744101, 744102, 744103, 744104, 744105, 744106, 744107, 744108, 744110, 744112, 744200, 744201, 744202, 744203, 744204, 744205, 744206, 744207, 744208, 744210, 744212, 744300, 744301, 744302, 744303, 744304, 744305, 744306, 744307, 744308, 744310, 744312, 744400, 744401, 744402, 744403, 744404, 744405, 744406, 744407, 744408, 744410, 744412, 744500, 744501, 744502, 744503, 744504, 744505, 744506, 744507, 744508, 744510, 744512};
    private static final byte[] QUALITY = {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2};

    private EquipmentIconClient() {
    }

    private static int baseQuality(int i) {
        int binarySearch = Arrays.binarySearch(IDS, i);
        if (binarySearch < 0) {
            return -1;
        }
        return QUALITY[binarySearch];
    }

    public static int templateColor(int i, int i2) {
        if (baseQuality(i) >= 0) {
            return 3;
        }
        return i2;
    }

    public static byte nameColor(AbstractRoleGoods abstractRoleGoods, byte b) {
        if (abstractRoleGoods.getType() != 0) {
            return b;
        }
        if (b < 0 || b > 8) {
            return (byte) 0;
        }
        return b;
    }

    public static int detailNameColor(GameWorld gameWorld, String[] strArr, int i) {
        if (!gameWorld.isOutFitDetail || gameWorld.goodsIntro == null || gameWorld.introColor == null) {
            return i;
        }
        for (int i2 = 0; i2 < gameWorld.goodsIntro.length && i2 < gameWorld.introColor.length; i2++) {
            int[] iArr = gameWorld.introColor[i2];
            if (gameWorld.goodsIntro[i2] == strArr && iArr != null && iArr.length >= 3 && iArr[2] >= 3 && iArr[2] <= 8) {
                return ClientConstants.QUALITYCOLOR[iArr[2]];
            }
        }
        return i;
    }

    private static boolean setName(String str) {
        return str != null && (str.startsWith("乾·") || str.startsWith("兑·") || str.startsWith("震·") || str.startsWith("巽·"));
    }

    private static RoleOutfit selected(GameWorld gameWorld, int i, int i2) {
        RoleOutfit[] roleOutfitArr;
        if (i == 1) {
            if (gameWorld.user == null) {
                roleOutfitArr = null;
            } else {
                roleOutfitArr = gameWorld.user.outFitOn;
            }
        } else if (i != 0 || gameWorld.pack == null) {
            roleOutfitArr = null;
        } else {
            roleOutfitArr = gameWorld.pack.outFitBagBlock;
        }
        if (roleOutfitArr == null || i2 < 0 || i2 >= roleOutfitArr.length) {
            return null;
        }
        return roleOutfitArr[i2];
    }

    private static void put(GameWorld gameWorld, int i, int i2, boolean z) {
        if (gameWorld.introColor != null && i >= 0 && i < gameWorld.introColor.length && gameWorld.introColor[i].length >= 3) {
            int[] iArr = gameWorld.introColor[i];
            if (!z || i2 < 3 || i2 > 8) {
                i2 = 0;
            }
            iArr[2] = i2;
        }
    }

    public static void captureNormal(GameWorld gameWorld, int i, int i2, int i3, int i4) {
        boolean z = true;
        RoleOutfit selected = (i <= 0 || i2 != 1) ? null : selected(gameWorld, i2, i3);
        if (selected == null) {
            z = setName(gameWorld.questGoodsShowIntroName);
        } else if (baseQuality(selected.getId()) < 0) {
            z = false;
        }
        put(gameWorld, i, i4, z);
    }

    public static void captureProgress(GameWorld gameWorld, int i, int i2, int i3, int i4) {
        RoleOutfit selected = selected(gameWorld, i2, i3);
        put(gameWorld, i, i4, selected != null && baseQuality(selected.getId()) >= 0);
    }

    public static void refreshRefinementStars(GameWorld gameWorld, int i, int i2, String str) {
        RoleOutfit selected = selected(gameWorld, i, i2);
        if (selected == null || baseQuality(selected.getId()) < 0 || str == null) {
            return;
        }
        int length = str.length();
        byte[] bArr = new byte[length];
        for (int i3 = 0; i3 < length; i3++) {
            char charAt = str.charAt(i3);
            if (charAt < '0' || charAt > '8') {
                return;
            }
            bArr[i3] = (byte) (charAt - '0');
        }
        selected.setStarType(bArr);
        gameWorld.questGoodsShowIntroColor = selected.getColor();
    }

    public static int detailColor(GameWorld gameWorld, String[] strArr, int i) {
        int[] iArr;
        if (!gameWorld.isOutFitDetail || gameWorld.goodsIntro == null || gameWorld.introColor == null) {
            return i;
        }
        for (int i2 = 0; i2 < gameWorld.goodsIntro.length && i2 < gameWorld.introColor.length; i2++) {
            if (gameWorld.goodsIntro[i2] == strArr && (iArr = gameWorld.introColor[i2]) != null && iArr.length >= 3 && iArr[2] >= 3 && iArr[2] <= 8) {
                return ClientConstants.QUALITYCOLOR2[iArr[2]];
            }
        }
        return i;
    }
}
