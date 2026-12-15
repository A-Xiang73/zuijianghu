package com.t4game;

import com.t4game.mmorpg.dreamgame.ClientConstants;
import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public final class PetEggDisplay {
    private static final String HATCH = "孵化等级：";

    private PetEggDisplay() {
    }

    static int nameColor(RoleGoods roleGoods, GameWorld gameWorld, int i) {
        if (roleGoods == null || !roleGoods.hatchLevelMarked) {
            return i;
        }
        if (gameWorld == null) {
            gameWorld = GameScreen.getInstance().gameWorld;
        }
        if (gameWorld == null || gameWorld.user == null || gameWorld.user.grade >= roleGoods.getLimitUseLevel()) {
            return i;
        }
        return Defaults.IntroColor[1];
    }

    public static int auctionColor(RoleGoods roleGoods, GameWorld gameWorld) {
        return nameColor(roleGoods, gameWorld, Defaults.color[roleGoods.getColor() + 21]);
    }

    public static int linkColor(RoleGoods roleGoods, GameWorld gameWorld) {
        return nameColor(roleGoods, gameWorld, ClientConstants.QUALITYCOLOR[roleGoods.getColor()]);
    }

    public static int segmentColor(ChatMessage chatMessage, int[] iArr) {
        int i = iArr[1];
        RoleGoods[] roleGoodsArr = chatMessage.goods;
        if (roleGoodsArr == null || i < 0 || i >= roleGoodsArr.length) {
            return iArr[0];
        }
        RoleGoods roleGoods = roleGoodsArr[i];
        return (roleGoods == null || !roleGoods.hatchLevelMarked) ? iArr[0] : linkColor(roleGoods, null);
    }

    public static ListItem auctionCell(UI_List uI_List, GameWorld gameWorld, int i, int i2) {
        if (i2 == 0) {
            RoleGoods roleGoods = gameWorld.auctionRoleGoods[i];
            if (roleGoods.hatchLevelMarked) {
                return new AuctionName(uI_List, gameWorld, roleGoods);
            }
        }
        return new ListItem(uI_List);
    }

    static final class AuctionName extends ListItem {
        private final RoleGoods item;
        private final GameWorld viewer;

        AuctionName(UI_List uI_List, GameWorld gameWorld, RoleGoods roleGoods) {
            super(uI_List);
            this.viewer = gameWorld;
            this.item = roleGoods;
        }

        @Override // com.t4game.ListItem
        public void draw(Graphics graphics, short s, short s2, short s3, short s4, int i, boolean z) {
            this.Color[0] = PetEggDisplay.auctionColor(this.item, this.viewer);
            int[] iArr = this.HighColor == this.Color ? null : this.HighColor;
            int i2 = iArr == null ? 0 : iArr[0];
            if (iArr != null) {
                iArr[0] = PetEggDisplay.nameColor(this.item, this.viewer, i2);
            }
            try {
                super.draw(graphics, s, s2, s3, s4, i, z);
            } finally {
                if (iArr != null) {
                    iArr[0] = i2;
                }
            }
        }
    }

    public static void finishDetail(GameWorld gameWorld) {
        int readLevel;
        if (gameWorld.questGoodsShowIntroType != 4) {
            return;
        }
        String[] strArr = gameWorld.goodsIntro[0];
        for (int i = 3; i < strArr.length; i++) {
            String str = strArr[i];
            if (str != null && str.startsWith(HATCH) && (readLevel = readLevel(str)) >= 0) {
                gameWorld.questGoodsShowlimitLevel = (short) readLevel;
                strArr[1] = str;
                int length = strArr.length - 1;
                String[] strArr2 = new String[length];
                byte[] bArr = new byte[length];
                System.arraycopy(strArr, 0, strArr2, 0, i);
                int i2 = i + 1;
                int i3 = length - i;
                System.arraycopy(strArr, i2, strArr2, i, i3);
                System.arraycopy(gameWorld.introStringColor[0], 0, bArr, 0, i);
                System.arraycopy(gameWorld.introStringColor[0], i2, bArr, i, i3);
                bArr[1] = (byte) (gameWorld.user.grade < readLevel ? 1 : 0);
                gameWorld.goodsIntro[0] = strArr2;
                gameWorld.introStringColor[0] = bArr;
                return;
            }
        }
    }

    private static int readLevel(String str) {
        int i = 0;
        if (str.equals("孵化等级：不限")) {
            return 0;
        }
        int length = str.length() - 1;
        if (!str.endsWith("级") || length <= HATCH.length() || length - HATCH.length() > 3) {
            return -1;
        }
        for (int length2 = HATCH.length(); length2 < length; length2++) {
            char charAt = str.charAt(length2);
            if (charAt < '0' || charAt > '9') {
                return -1;
            }
            i = ((i * 10) + charAt) - 48;
        }
        if (i <= 0 || i > 255) {
            return -1;
        }
        return i;
    }

    private static boolean isEggDetail(GameWorld gameWorld, String[] strArr) {
        return gameWorld != null && gameWorld.questGoodsShowIntroType == 4 && gameWorld.goodsIntro != null && gameWorld.goodsIntro.length > 0 && gameWorld.goodsIntro[0] == strArr && strArr != null && strArr.length > 1 && strArr[1] != null && strArr[1].startsWith(HATCH);
    }

    public static boolean detailIconUsable(GameScreen gameScreen, String[] strArr) {
        GameWorld gameWorld = gameScreen.gameWorld;
        return !isEggDetail(gameWorld, strArr) || gameWorld.user.grade >= gameWorld.questGoodsShowlimitLevel;
    }

    public static int detailTextColor(GameScreen gameScreen, String str, int[] iArr, int i) {
        GameWorld gameWorld = gameScreen.gameWorld;
        if (gameWorld != null && gameWorld.goodsIntro != null && gameWorld.goodsIntro.length > 0) {
            String[] strArr = gameWorld.goodsIntro[0];
            if (isEggDetail(gameWorld, strArr) && strArr[1] == str) {
                return gameWorld.user.grade < gameWorld.questGoodsShowlimitLevel ? Defaults.IntroColor[1] : iArr[0];
            }
        }
        return iArr[i];
    }
}
