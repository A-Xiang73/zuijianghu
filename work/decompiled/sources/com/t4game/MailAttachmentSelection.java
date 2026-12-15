package com.t4game;

/* loaded from: classes.dex */
public final class MailAttachmentSelection {
    private MailAttachmentSelection() {
    }

    private static RoleGoods[] bag(Pack pack, int i) {
        switch (i) {
            case 0:
                return pack.outFitBagBlock;
            case 1:
                return pack.drugBagBlock;
            case 2:
                return pack.materialBagBlock;
            case 3:
                return pack.questBagBlock;
            case 4:
                return pack.miscBagBlock;
            default:
                return null;
        }
    }

    public static boolean valid(Pack pack, RoleGoods[] roleGoodsArr, byte[] bArr, int i) {
        RoleGoods roleGoods;
        if (i < 0 || i > 8) {
            return false;
        }
        if (roleGoodsArr == null) {
            return i == 0;
        }
        if (pack == null || bArr == null || bArr.length < roleGoodsArr.length) {
            return false;
        }
        int i2 = 0;
        for (int i3 = 0; i3 < roleGoodsArr.length; i3++) {
            RoleGoods roleGoods2 = roleGoodsArr[i3];
            if (roleGoods2 != null) {
                i2++;
                if (i2 > 8) {
                    return false;
                }
                RoleGoods[] bag = bag(pack, roleGoods2.getType());
                byte b = bArr[i3];
                short num = roleGoods2.getNum();
                if (bag == null || b < 0 || b >= bag.length || num <= 0 || (roleGoods = bag[b]) == null || roleGoods.isBinded() || roleGoods2.isBinded() || roleGoods.getId() != roleGoods2.getId() || roleGoods.getType() != roleGoods2.getType()) {
                    return false;
                }
                for (int i4 = 0; i4 < i3; i4++) {
                    if (roleGoodsArr[i4] != null && bArr[i4] == b && roleGoodsArr[i4].getType() == roleGoods2.getType()) {
                        return false;
                    }
                }
                if (num > (roleGoods.getType() == 0 ? (short) 1 : roleGoods.getNum())) {
                    return false;
                }
            }
        }
        return i2 == i;
    }

    public static void refresh(GameScreen gameScreen, byte[] bArr) {
        if (gameScreen.dialogId != 132 || gameScreen.f1563ui == null) {
            return;
        }
        UI_GoodsBox uI_GoodsBox = gameScreen.getUI_GoodsBox(0);
        RoleGoods[] boxs = uI_GoodsBox.getBoxs();
        int i = 0;
        for (RoleGoods roleGoods : boxs) {
            if (roleGoods != null) {
                i++;
            }
        }
        if (!valid(gameScreen.userpack, boxs, bArr, i)) {
            for (byte b = 0; b < boxs.length; b = (byte) (b + 1)) {
                uI_GoodsBox.deleteGood(b);
            }
            gameScreen.gameWorld.alertManager.addMsg("背包物品已变化，请重新选择附件");
        }
        byte b2 = 0;
        while (b2 < 5) {
            byte b3 = (byte) (b2 + 1);
            UI_GoodsBox uI_GoodsBoxInPageLabel = gameScreen.getUI_GoodsBoxInPageLabel(b3, 0);
            RoleGoods[] bag = bag(gameScreen.userpack, b2);
            if (uI_GoodsBoxInPageLabel.getBoxs() != bag) {
                uI_GoodsBoxInPageLabel.setBoxs(bag);
            }
            for (byte b4 = 0; b4 < bag.length; b4 = (byte) (b4 + 1)) {
                RoleGoods roleGoods2 = bag[b4];
                boolean z = true;
                int num = (roleGoods2 == null || roleGoods2.isBinded()) ? 0 : b2 == 0 ? 1 : roleGoods2.getNum();
                for (int i2 = 0; i2 < boxs.length; i2++) {
                    if (boxs[i2] != null && boxs[i2].getType() == b2 && bArr[i2] == b4) {
                        num -= boxs[i2].getNum();
                    }
                }
                if (num > 0) {
                    z = false;
                }
                uI_GoodsBoxInPageLabel.setDisable(b4, z);
                uI_GoodsBoxInPageLabel.num[b4] = (byte) Math.max(0, Math.min(127, num));
            }
            b2 = b3;
        }
    }

    public static void add(GameScreen gameScreen, UI_GoodsBox uI_GoodsBox, UI_GoodsBox uI_GoodsBox2, byte b, byte[] bArr) {
        refresh(gameScreen, bArr);
        RoleGoods indexGood = uI_GoodsBox2.getIndexGood();
        byte index = uI_GoodsBox2.getIndex();
        if (indexGood == null) {
            return;
        }
        if (indexGood.isBinded()) {
            gameScreen.gameWorld.alertManager.addMsg("绑定物品不能当作附件发送");
            return;
        }
        if (b <= 0 || b > uI_GoodsBox2.getNum() || uI_GoodsBox2.getDisable(index)) {
            gameScreen.gameWorld.alertManager.addMsg("可选数量不足，请重新选择");
            return;
        }
        RoleGoods[] boxs = uI_GoodsBox.getBoxs();
        for (byte b2 = 0; b2 < boxs.length; b2 = (byte) (b2 + 1)) {
            if (boxs[b2] != null && boxs[b2].getType() == indexGood.getType() && bArr[b2] == index) {
                int num = boxs[b2].getNum() + b;
                boxs[b2].setNum(num);
                uI_GoodsBox.num[b2] = (byte) Math.min(127, num);
                refresh(gameScreen, bArr);
                return;
            }
        }
        for (byte b3 = 0; b3 < boxs.length && b3 < 8; b3 = (byte) (b3 + 1)) {
            if (boxs[b3] == null) {
                RoleGoods m1683clone = indexGood.m1683clone();
                m1683clone.setNum(b);
                uI_GoodsBox.setGood(b3, m1683clone, b);
                bArr[b3] = index;
                refresh(gameScreen, bArr);
                RoleGoods[] boxs2 = uI_GoodsBox.getBoxs();
                for (int i = 0; i < 8; i++) {
                    if (i >= boxs2.length || boxs2[i] == null) {
                        return;
                    }
                }
                gameScreen.gameWorld.alertManager.addMsg("附件已选满8格");
                return;
            }
        }
        gameScreen.gameWorld.alertManager.addMsg("每封邮件最多添加8格附件");
    }

    public static boolean beforeSend(GameWorld gameWorld, RoleGoods[] roleGoodsArr, byte[] bArr, int i) {
        if (valid(gameWorld.screen.userpack, roleGoodsArr, bArr, i)) {
            return true;
        }
        gameWorld.alertManager.addMsg("附件数量或背包物品已变化，请重新选择附件");
        return false;
    }
}
