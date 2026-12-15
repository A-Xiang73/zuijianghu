package com.t4game;

import com.t4game.mmorpg.dreamgame.ClientConstants;
import java.util.Hashtable;

/* loaded from: classes.dex */
public class Pack {
    private static final byte MAX_PACK_TYPE_PET_OUTFITS = 20;
    public static short NOMALATTACKID = 0;
    public static final short NULLSKILL = -100;
    public static final byte PACK_TYPE_PET_OUTFITS = 0;
    public byte[] acttion;
    private Package packOfPetOutfits;
    byte maxOutfitNum = 60;
    byte currrentOutfitNum = 0;
    byte maxDrugNum = 12;
    byte currrentDrugNum = 0;
    byte maxMaterialNum = 20;
    byte currrentMaterialNum = 0;
    byte maxQuestNum = 20;
    byte currrentQuestNum = 0;
    byte maxMiscNum = 20;
    byte currrentMiscNum = 0;
    byte maxFateNum = 60;
    byte currentFateNum = 0;
    public RoleOutfit[] outFitBagBlock = new RoleOutfit[this.maxOutfitNum];
    public RoleDrug[] drugBagBlock = new RoleDrug[this.maxDrugNum];
    public Hashtable totalNumForDrug = new Hashtable();
    public RoleFate[] fateBagBlock = new RoleFate[this.maxFateNum];
    public RoleMaterial[] materialBagBlock = new RoleMaterial[this.maxMaterialNum];
    public RoleQuestGood[] questBagBlock = new RoleQuestGood[this.maxQuestNum];
    public RoleMisc[] miscBagBlock = new RoleMisc[this.maxMiscNum];
    public byte maxSkillNum = 25;
    public byte oneLineNum = 6;
    public short[] skill = new short[this.maxSkillNum];

    class Package {
        private byte crnt;
        private RoleGoods[] goods;
        private byte max;
        private byte type;

        public Package(byte b, byte b2) {
            this.type = b;
            this.max = b2;
            this.goods = newGoods(b2);
        }

        private RoleGoods[] newGoods(byte b) {
            switch (this.type) {
                case 0:
                    return new PetOutfit[b];
                default:
                    return null;
            }
        }

        public void addMaxBy(int i) {
            this.max = (byte) (this.max + i);
            RoleGoods[] newGoods = newGoods(this.max);
            System.arraycopy(this.goods, 0, newGoods, 0, this.goods.length);
            this.goods = newGoods;
        }

        public void delGoodsByPos(byte b) {
            if (this.goods == null || this.goods[b] == null) {
                return;
            }
            this.goods[b] = null;
            this.crnt = (byte) (this.crnt - 1);
        }

        public byte getCrnt() {
            return this.crnt;
        }

        public RoleGoods[] getGoods() {
            return this.goods;
        }

        public RoleGoods getGoodsById(int i) {
            for (byte b = 0; b < this.max; b = (byte) (b + 1)) {
                if (this.goods[b] != null && this.goods[b].getId() == i) {
                    return this.goods[b];
                }
            }
            return null;
        }

        public short[] getGoodsIconId() {
            if (this.crnt <= 0) {
                return null;
            }
            short[] sArr = new short[this.crnt];
            byte b = 0;
            for (int i = 0; i < this.max; i++) {
                if (this.goods[i] != null) {
                    sArr[b] = this.goods[i].getIconId();
                    b = (byte) (b + 1);
                }
            }
            return null;
        }

        public byte getMax() {
            return this.max;
        }

        public byte getType() {
            return this.type;
        }

        public void release() {
            if (this.goods != null) {
                for (int i = 0; i < this.goods.length; i++) {
                    this.goods[i] = null;
                }
                this.goods = null;
            }
        }

        public void setCrnt(byte b) {
            this.crnt = b;
        }

        public void setGoods(RoleGoods[] roleGoodsArr) {
            this.goods = roleGoodsArr;
        }

        public void setMax(byte b) {
            this.max = b;
        }

        public void setType(byte b) {
            this.type = b;
        }

        public void updateGoodsByPos(byte b, RoleGoods roleGoods) {
            if (this.goods != null) {
                if (this.goods[b] == null) {
                    this.crnt = (byte) (this.crnt + 1);
                }
                this.goods[b] = roleGoods;
            }
        }
    }

    public Pack() {
        initBagDrug();
        initBagMaterial();
        initBagQuest();
        initSkill();
        initBagMisc();
        initBagFate();
        this.acttion = new byte[21];
        this.packOfPetOutfits = new Package((byte) 0, (byte) 20);
    }

    private void delRoleMaterialNum(byte b, byte b2) {
        this.materialBagBlock[b].setNum(this.materialBagBlock[b].getNum() - b2);
        if (this.materialBagBlock[b].getNum() == 0) {
            this.materialBagBlock[b] = null;
            this.currrentMaterialNum = (byte) (this.currrentMaterialNum - 1);
        }
    }

    public void addBagBlockNum(byte b, int i) {
        if (i < 0) {
            return;
        }
        if (b == 0) {
            this.maxOutfitNum = (byte) (this.maxOutfitNum + i);
            RoleOutfit[] roleOutfitArr = new RoleOutfit[this.maxOutfitNum];
            for (int i2 = 0; i2 < this.maxOutfitNum; i2++) {
                roleOutfitArr[i2] = null;
            }
            System.arraycopy(this.outFitBagBlock, 0, roleOutfitArr, 0, this.outFitBagBlock.length);
            this.outFitBagBlock = roleOutfitArr;
            return;
        }
        if (b == 1) {
            this.maxDrugNum = (byte) (this.maxDrugNum + i);
            RoleDrug[] roleDrugArr = new RoleDrug[this.maxDrugNum];
            for (int i3 = 0; i3 < this.maxDrugNum; i3++) {
                roleDrugArr[i3] = null;
            }
            System.arraycopy(this.drugBagBlock, 0, roleDrugArr, 0, this.drugBagBlock.length);
            this.drugBagBlock = roleDrugArr;
            return;
        }
        if (b == 2) {
            this.maxMaterialNum = (byte) (this.maxMaterialNum + i);
            RoleMaterial[] roleMaterialArr = new RoleMaterial[this.maxMaterialNum];
            for (int i4 = 0; i4 < this.maxMaterialNum; i4++) {
                roleMaterialArr[i4] = null;
            }
            System.arraycopy(this.materialBagBlock, 0, roleMaterialArr, 0, this.materialBagBlock.length);
            this.materialBagBlock = roleMaterialArr;
            return;
        }
        if (b == 4) {
            this.maxMiscNum = (byte) (this.maxMiscNum + i);
            RoleMisc[] roleMiscArr = new RoleMisc[this.maxMiscNum];
            for (int i5 = 0; i5 < this.maxMiscNum; i5++) {
                roleMiscArr[i5] = null;
            }
            System.arraycopy(this.miscBagBlock, 0, roleMiscArr, 0, this.miscBagBlock.length);
            this.miscBagBlock = roleMiscArr;
            return;
        }
        if (b == 3) {
            this.maxQuestNum = (byte) (this.maxQuestNum + i);
            RoleQuestGood[] roleQuestGoodArr = new RoleQuestGood[this.maxQuestNum];
            for (int i6 = 0; i6 < this.maxQuestNum; i6++) {
                roleQuestGoodArr[i6] = null;
            }
            System.arraycopy(this.questBagBlock, 0, roleQuestGoodArr, 0, this.questBagBlock.length);
            this.questBagBlock = roleQuestGoodArr;
            return;
        }
        if (b != 5) {
            if (b == 6) {
                this.packOfPetOutfits.addMaxBy(i);
                return;
            }
            return;
        }
        this.maxFateNum = (byte) (this.maxFateNum + i);
        RoleFate[] roleFateArr = new RoleFate[this.maxFateNum];
        for (int i7 = 0; i7 < this.maxFateNum; i7++) {
            roleFateArr[i7] = null;
        }
        System.arraycopy(this.fateBagBlock, 0, roleFateArr, 0, this.fateBagBlock.length);
        this.fateBagBlock = roleFateArr;
    }

    public void addGoods(RoleGoods roleGoods, byte b) {
        byte type = roleGoods.getType();
        if (type == 0) {
            this.outFitBagBlock[b] = (RoleOutfit) roleGoods;
            this.currrentOutfitNum = (byte) (this.currrentOutfitNum + 1);
            return;
        }
        if (type == 1) {
            this.drugBagBlock[b] = (RoleDrug) roleGoods;
            this.currrentDrugNum = (byte) (this.currrentDrugNum + 1);
            return;
        }
        if (type == 2) {
            this.materialBagBlock[b] = (RoleMaterial) roleGoods;
            this.currrentMaterialNum = (byte) (this.currrentMaterialNum + 1);
            return;
        }
        if (type == 4) {
            this.miscBagBlock[b] = (RoleMisc) roleGoods;
            this.currrentMiscNum = (byte) (this.currrentMiscNum + 1);
        } else if (type == 3) {
            this.questBagBlock[b] = (RoleQuestGood) roleGoods;
            this.currrentQuestNum = (byte) (this.currrentQuestNum + 1);
        } else if (type == 5) {
            this.fateBagBlock[b] = (RoleFate) roleGoods;
            this.currentFateNum = (byte) (this.currentFateNum + 1);
        } else if (type == 6) {
            this.packOfPetOutfits.updateGoodsByPos(b, roleGoods);
        }
    }

    public void addSkill(short s) {
        for (byte b = 1; b < this.maxSkillNum && s != this.skill[b]; b = (byte) (b + 1)) {
            if (this.skill[b] == -100) {
                this.skill[b] = s;
                return;
            }
        }
    }

    public void delGoodsFromPack(byte b, byte b2) {
        if (b == 1) {
            if (this.drugBagBlock[b2] != null) {
                this.drugBagBlock[b2] = null;
                this.currrentDrugNum = (byte) (this.currrentDrugNum - 1);
                return;
            }
            return;
        }
        if (b == 2) {
            if (this.materialBagBlock[b2] != null) {
                this.materialBagBlock[b2] = null;
                this.currrentMaterialNum = (byte) (this.currrentMaterialNum - 1);
                return;
            }
            return;
        }
        if (b == 4) {
            if (this.miscBagBlock[b2] != null) {
                this.miscBagBlock[b2] = null;
                this.currrentMiscNum = (byte) (this.currrentMiscNum - 1);
                return;
            }
            return;
        }
        if (b == 0) {
            if (this.outFitBagBlock[b2] != null) {
                this.outFitBagBlock[b2] = null;
                this.currrentOutfitNum = (byte) (this.currrentOutfitNum - 1);
                return;
            }
            return;
        }
        if (b == 3) {
            if (this.questBagBlock[b2] != null) {
                this.questBagBlock[b2] = null;
                this.currrentQuestNum = (byte) (this.currrentQuestNum - 1);
                return;
            }
            return;
        }
        if (b != 5) {
            if (b == 6) {
                this.packOfPetOutfits.delGoodsByPos(b2);
            }
        } else if (this.fateBagBlock[b2] != null) {
            this.fateBagBlock[b2] = null;
            this.currentFateNum = (byte) (this.currentFateNum - 1);
        }
    }

    public void delGoodsFromPack(byte b, byte[] bArr) {
        byte length = (byte) bArr.length;
        for (byte b2 = 0; b2 < length; b2 = (byte) (b2 + 1)) {
            delGoodsFromPack(b, bArr[b2]);
        }
    }

    public void delGoodsNum(byte b, byte b2, byte b3) {
        if (b == 2) {
            delRoleMaterialNum(b2, b3);
        } else if (b == 4) {
            delRoleMiscNum(b2, b3);
        } else {
            delGoodsFromPack(b, b2);
        }
    }

    public void delRoleMiscNum(byte b, byte b2) {
        this.miscBagBlock[b].setNum(this.miscBagBlock[b].getNum() - b2);
        if (this.miscBagBlock[b].getNum() == 0) {
            this.miscBagBlock[b] = null;
            this.currrentMiscNum = (byte) (this.currrentMiscNum - 1);
        }
    }

    public void delSkill(short s) {
        for (byte b = 1; b < this.maxSkillNum; b = (byte) (b + 1)) {
            if (this.skill[b] == s) {
                this.skill[b] = -100;
                return;
            }
        }
    }

    public int getDrugColor2ByDrugId(int i) {
        for (byte b = 0; b < this.maxDrugNum; b = (byte) (b + 1)) {
            if (this.drugBagBlock[b] != null && this.drugBagBlock[b].getId() == i) {
                return ClientConstants.QUALITYCOLOR2[this.drugBagBlock[b].getColor()];
            }
        }
        return -1;
    }

    public int getDrugColorByDrugId(int i) {
        for (byte b = 0; b < this.maxDrugNum; b = (byte) (b + 1)) {
            if (this.drugBagBlock[b] != null && this.drugBagBlock[b].getId() == i) {
                return ClientConstants.QUALITYCOLOR[this.drugBagBlock[b].getColor()];
            }
        }
        return -1;
    }

    public int getDrugFillColorByDrugId(int i) {
        for (byte b = 0; b < this.maxDrugNum; b = (byte) (b + 1)) {
            if (this.drugBagBlock[b] != null && this.drugBagBlock[b].getId() == i) {
                return this.drugBagBlock[b].getLimitUseLevel() / 20;
            }
        }
        return -1;
    }

    public short getDrugIconIdByDrugId(int i) {
        for (byte b = 0; b < this.maxDrugNum; b = (byte) (b + 1)) {
            if (this.drugBagBlock[b] != null && this.drugBagBlock[b].getId() == i) {
                return this.drugBagBlock[b].getIconId();
            }
        }
        return (short) -1;
    }

    public int getDrugLimitUseLevelByDrugId(int i) {
        for (byte b = 0; b < this.maxDrugNum; b = (byte) (b + 1)) {
            if (this.drugBagBlock[b] != null && this.drugBagBlock[b].getId() == i) {
                return this.drugBagBlock[b].getLimitUseLevel();
            }
        }
        return -1;
    }

    public int getDrugOneBlockNum(int i) {
        return this.drugBagBlock[i].getNum();
    }

    public int getDrugTotalNum(int i) {
        int i2 = 0;
        for (byte b = 0; b < this.maxDrugNum; b = (byte) (b + 1)) {
            if (this.drugBagBlock[b] != null && this.drugBagBlock[b].getId() == i) {
                i2 += this.drugBagBlock[b].getNum();
            }
        }
        return i2;
    }

    public RoleGoods[] getGoods(byte b) {
        switch (b) {
            case 0:
                return this.packOfPetOutfits.getGoods();
            default:
                return null;
        }
    }

    public RoleGoods getGoodsById(byte b, int i) {
        if (b == 0) {
            for (byte b2 = 0; b2 < this.maxOutfitNum; b2 = (byte) (b2 + 1)) {
                if (this.outFitBagBlock[b2] != null && this.outFitBagBlock[b2].getId() == i) {
                    return this.outFitBagBlock[b2];
                }
            }
            return null;
        }
        if (b == 1) {
            for (byte b3 = 0; b3 < this.maxDrugNum; b3 = (byte) (b3 + 1)) {
                if (this.drugBagBlock[b3] != null && this.drugBagBlock[b3].getId() == i) {
                    return this.drugBagBlock[b3];
                }
            }
            return null;
        }
        if (b == 2) {
            RoleMisc roleMisc = null;
            for (byte b4 = 0; b4 < this.maxMiscNum; b4 = (byte) (b4 + 1)) {
                if (this.miscBagBlock[b4] != null && this.miscBagBlock[b4].getId() == i) {
                    roleMisc = this.miscBagBlock[b4];
                }
            }
            return roleMisc;
        }
        if (b == 4) {
            RoleMisc roleMisc2 = null;
            for (byte b5 = 0; b5 < this.maxMiscNum; b5 = (byte) (b5 + 1)) {
                if (this.miscBagBlock[b5] != null && this.miscBagBlock[b5].getId() == i) {
                    roleMisc2 = this.miscBagBlock[b5];
                }
            }
            return roleMisc2;
        }
        if (b != 3) {
            if (b == 6) {
                return this.packOfPetOutfits.getGoodsById(i);
            }
            return null;
        }
        for (byte b6 = 0; b6 < this.maxQuestNum; b6 = (byte) (b6 + 1)) {
            if (this.questBagBlock[b6] != null && this.questBagBlock[b6].getId() == i) {
                return this.questBagBlock[b6];
            }
        }
        return null;
    }

    public RoleGoods getGoodsFromPack(byte b, byte b2) {
        if (b == 1) {
            return this.drugBagBlock[b2];
        }
        if (b == 2) {
            return this.materialBagBlock[b2];
        }
        if (b == 4) {
            return this.miscBagBlock[b2];
        }
        if (b == 0) {
            return this.outFitBagBlock[b2];
        }
        if (b == 3) {
            return this.questBagBlock[b2];
        }
        if (b == 5) {
            return this.fateBagBlock[b2];
        }
        if (b == 6) {
            return this.packOfPetOutfits.getGoods()[b2];
        }
        return null;
    }

    public RoleGoods[] getGoodsFromPackBy(byte b) {
        if (b == 0) {
            return this.outFitBagBlock;
        }
        if (b == 1) {
            return this.drugBagBlock;
        }
        if (b == 2) {
            return this.materialBagBlock;
        }
        if (b == 4) {
            return this.miscBagBlock;
        }
        if (b == 3) {
            return this.questBagBlock;
        }
        if (b == 5) {
            return this.fateBagBlock;
        }
        if (b == 6) {
            return this.packOfPetOutfits.getGoods();
        }
        return null;
    }

    public short[] getGoodsIcon(byte b) {
        byte b2 = 0;
        if (b == 0) {
            if (this.currrentOutfitNum <= 0) {
                return null;
            }
            short[] sArr = new short[this.currrentOutfitNum];
            for (int i = 0; i < this.maxOutfitNum; i++) {
                if (this.outFitBagBlock[i] != null) {
                    sArr[b2] = this.outFitBagBlock[i].getIconId();
                    b2 = (byte) (b2 + 1);
                }
            }
            return sArr;
        }
        if (b == 1) {
            if (this.currrentDrugNum <= 0) {
                return null;
            }
            short[] sArr2 = new short[this.currrentDrugNum];
            for (int i2 = 0; i2 < this.maxDrugNum; i2++) {
                if (this.drugBagBlock[i2] != null) {
                    sArr2[b2] = this.drugBagBlock[i2].getIconId();
                    b2 = (byte) (b2 + 1);
                }
            }
            return sArr2;
        }
        if (b == 2) {
            if (this.currrentMaterialNum <= 0) {
                return null;
            }
            short[] sArr3 = new short[this.currrentMaterialNum];
            for (int i3 = 0; i3 < this.maxMaterialNum; i3++) {
                if (this.materialBagBlock[i3] != null) {
                    sArr3[b2] = this.materialBagBlock[i3].getIconId();
                    b2 = (byte) (b2 + 1);
                }
            }
            return sArr3;
        }
        if (b == 4) {
            if (this.currrentMiscNum <= 0) {
                return null;
            }
            short[] sArr4 = new short[this.currrentMiscNum];
            for (int i4 = 0; i4 < this.maxMiscNum; i4++) {
                if (this.miscBagBlock[i4] != null) {
                    sArr4[b2] = this.miscBagBlock[i4].getIconId();
                    b2 = (byte) (b2 + 1);
                }
            }
            return sArr4;
        }
        if (b == 3) {
            if (this.currrentQuestNum <= 0) {
                return null;
            }
            short[] sArr5 = new short[this.currrentQuestNum];
            for (int i5 = 0; i5 < this.maxQuestNum; i5++) {
                if (this.questBagBlock[i5] != null) {
                    sArr5[b2] = this.questBagBlock[i5].getIconId();
                    b2 = (byte) (b2 + 1);
                }
            }
            return sArr5;
        }
        if (b != 5) {
            if (b == 6) {
                return this.packOfPetOutfits.getGoodsIconId();
            }
            return null;
        }
        if (this.currentFateNum <= 0) {
            return null;
        }
        short[] sArr6 = new short[this.currentFateNum];
        for (int i6 = 0; i6 < this.maxFateNum; i6++) {
            if (this.fateBagBlock[i6] != null) {
                sArr6[b2] = this.fateBagBlock[i6].getIconId();
                b2 = (byte) (b2 + 1);
            }
        }
        return sArr6;
    }

    public byte getGoodsType(byte b) {
        switch (b) {
            case 0:
                return (byte) 6;
            default:
                return (byte) 0;
        }
    }

    public int getMaterialTotalNum(int i) {
        return this.materialBagBlock[i].getNum();
    }

    public byte getMaxBagBlockNumBy(byte b) {
        switch (b) {
            case 0:
                return this.maxOutfitNum;
            case 1:
                return this.maxDrugNum;
            case 2:
                return this.maxMaterialNum;
            case 3:
                return this.maxQuestNum;
            case 4:
                return this.maxMiscNum;
            case 5:
            default:
                return (byte) 0;
            case 6:
                return this.packOfPetOutfits.getMax();
        }
    }

    public short getMiscNumById(int i) {
        short s = 0;
        for (byte b = 0; b < this.maxMiscNum; b = (byte) (b + 1)) {
            if (this.miscBagBlock[b] != null && this.miscBagBlock[b].getId() == i) {
                s = (short) (s + this.miscBagBlock[b].getNum());
            }
        }
        return s;
    }

    public int getMiscTotalNum(int i) {
        int i2 = 0;
        for (byte b = 0; b < this.maxMiscNum; b = (byte) (b + 1)) {
            if (this.miscBagBlock[b] != null && this.miscBagBlock[b].getId() == i) {
                i2 += this.miscBagBlock[b].getNum();
            }
        }
        return i2;
    }

    public int getQuestGoodsTotalNum(int i) {
        int i2 = 0;
        for (byte b = 0; b < this.maxQuestNum; b = (byte) (b + 1)) {
            if (this.questBagBlock[b] != null && this.questBagBlock[b].getId() == i) {
                i2 += this.questBagBlock[b].getNum();
            }
        }
        return i2;
    }

    public byte getSkillNum() {
        byte b = 0;
        for (byte b2 = 1; b2 < this.maxSkillNum; b2 = (byte) (b2 + 1)) {
            if (this.skill[b2] != -100) {
                b = (byte) (b + 1);
            }
        }
        return b;
    }

    public short getTotalDrugNum(int i) {
        String str = (String) this.totalNumForDrug.get(String.valueOf(i));
        if (str != null) {
            return Short.parseShort(str);
        }
        return (short) 0;
    }

    public RoleGoods[] getTradeGoods() {
        byte b;
        byte b2;
        RoleGoods[] roleGoodsArr = null;
        if (this.currrentOutfitNum > 0) {
            byte b3 = 0;
            for (byte b4 = 0; b4 < this.maxOutfitNum; b4 = (byte) (b4 + 1)) {
                if (this.outFitBagBlock[b4] != null) {
                    b3 = (byte) (b3 + 1);
                }
            }
            b = b3;
        } else {
            b = 0;
        }
        if (this.currrentDrugNum > 0) {
            byte b5 = 0;
            for (byte b6 = 0; b6 < this.maxDrugNum; b6 = (byte) (b6 + 1)) {
                if (this.drugBagBlock[b6] != null) {
                    b5 = (byte) (b5 + 1);
                }
            }
            b2 = b5;
        } else {
            b2 = 0;
        }
        int i = (byte) (b + b2);
        if (i > 0) {
            roleGoodsArr = new RoleGoods[i];
            byte b7 = 0;
            for (byte b8 = 0; b8 < this.maxOutfitNum; b8 = (byte) (b8 + 1)) {
                if (this.outFitBagBlock[b8] != null) {
                    roleGoodsArr[b7] = this.outFitBagBlock[b8];
                    b7 = (byte) (b7 + 1);
                }
            }
            for (byte b9 = 0; b9 < this.maxDrugNum; b9 = (byte) (b9 + 1)) {
                if (this.drugBagBlock[b9] != null) {
                    roleGoodsArr[b7] = this.drugBagBlock[b9];
                    b7 = (byte) (b7 + 1);
                }
            }
        }
        return roleGoodsArr;
    }

    public byte indexOf(byte b, int i) {
        if (b == 1) {
            for (byte b2 = 0; b2 < this.maxDrugNum; b2 = (byte) (b2 + 1)) {
                if (this.drugBagBlock[b2] != null && this.drugBagBlock[b2].getId() == i) {
                    return b2;
                }
            }
            return (byte) -1;
        }
        if (b != 4) {
            return (byte) -1;
        }
        for (byte b3 = 0; b3 < this.maxMiscNum; b3 = (byte) (b3 + 1)) {
            if (this.miscBagBlock[b3] != null && this.miscBagBlock[b3].getId() == i) {
                return b3;
            }
        }
        return (byte) -1;
    }

    public void initBagDrug() {
        this.currrentDrugNum = (byte) 0;
        for (int i = 0; i < this.maxDrugNum; i++) {
            this.drugBagBlock[i] = null;
        }
    }

    public void initBagFate() {
        this.currentFateNum = (byte) 0;
        for (int i = 0; i < this.maxFateNum; i++) {
            this.fateBagBlock[i] = null;
        }
    }

    public void initBagMaterial() {
        this.currrentMaterialNum = (byte) 0;
        for (int i = 0; i < this.maxMaterialNum; i++) {
            this.materialBagBlock[i] = null;
        }
    }

    public void initBagMisc() {
        this.currrentMiscNum = (byte) 0;
        for (int i = 0; i < this.maxMiscNum; i++) {
            this.miscBagBlock[i] = null;
        }
    }

    public void initBagOutFit(byte b) {
        this.maxOutfitNum = b;
        this.outFitBagBlock = new RoleOutfit[this.maxOutfitNum];
        this.currrentOutfitNum = (byte) 0;
        for (int i = 0; i < this.maxOutfitNum; i++) {
            this.outFitBagBlock[i] = null;
        }
    }

    public void initBagQuest() {
        this.currrentQuestNum = (byte) 0;
        for (int i = 0; i < this.maxQuestNum; i++) {
            this.questBagBlock[i] = null;
        }
    }

    public void initSkill() {
        for (byte b = 0; b < this.maxSkillNum; b = (byte) (b + 1)) {
            this.skill[b] = -100;
        }
    }

    public void release() {
        this.packOfPetOutfits.release();
        initBagDrug();
        this.outFitBagBlock = null;
        if (this.materialBagBlock != null) {
            initBagMaterial();
        }
        this.materialBagBlock = null;
        if (this.questBagBlock != null) {
            initBagQuest();
        }
        this.questBagBlock = null;
        this.skill = null;
        if (this.miscBagBlock != null) {
            initBagMisc();
        }
        this.miscBagBlock = null;
        if (this.fateBagBlock != null) {
            initBagFate();
        }
        this.fateBagBlock = null;
    }

    public void resetGoods(RoleGoods roleGoods, byte b) {
        byte type = roleGoods.getType();
        if (type == 0) {
            this.outFitBagBlock[b] = (RoleOutfit) roleGoods;
            return;
        }
        if (type == 1) {
            this.drugBagBlock[b] = (RoleDrug) roleGoods;
            return;
        }
        if (type == 2) {
            this.materialBagBlock[b] = (RoleMaterial) roleGoods;
            return;
        }
        if (type == 4) {
            this.miscBagBlock[b] = (RoleMisc) roleGoods;
        } else if (type == 3) {
            this.questBagBlock[b] = (RoleQuestGood) roleGoods;
        } else if (type == 5) {
            this.fateBagBlock[b] = (RoleFate) roleGoods;
        }
    }

    public void restoreGoods(RoleGoods roleGoods, byte b) {
        if (roleGoods == null || b < 0) {
            return;
        }
        RoleGoods goodsFromPack = getGoodsFromPack(roleGoods.getType(), b);
        if (goodsFromPack != null) {
            goodsFromPack.setNum(goodsFromPack.getNum() + roleGoods.getNum());
        } else {
            addGoods(roleGoods, b);
        }
    }

    public void setRoleGoodsNum(byte b, byte b2, byte b3) {
        if (b == 1) {
            this.drugBagBlock[b2].setNum(b3);
            if (b3 == 0) {
                this.drugBagBlock[b2] = null;
                this.currrentDrugNum = (byte) (this.currrentDrugNum - 1);
                return;
            }
            return;
        }
        if (b == 2) {
            this.materialBagBlock[b2].setNum(b3);
            if (b3 == 0) {
                this.materialBagBlock[b2] = null;
                this.currrentMaterialNum = (byte) (this.currrentMaterialNum - 1);
                return;
            }
            return;
        }
        if (b == 4) {
            this.miscBagBlock[b2].setNum(b3);
            if (b3 == 0) {
                this.miscBagBlock[b2] = null;
                this.currrentMiscNum = (byte) (this.currrentMiscNum - 1);
                return;
            }
            return;
        }
        if (b == 3) {
            this.questBagBlock[b2].setNum(b3);
            if (b3 == 0) {
                this.questBagBlock[b2] = null;
                this.currrentQuestNum = (byte) (this.currrentQuestNum - 1);
                return;
            }
            return;
        }
        if (b == 5) {
            this.fateBagBlock[b2].setNum(b3);
            if (b3 == 0) {
                this.fateBagBlock[b2] = null;
                this.currentFateNum = (byte) (this.currentFateNum - 1);
            }
        }
    }

    public void setTotalDrugNum(int i, short s) {
        if (((String) this.totalNumForDrug.get(String.valueOf(i))) != null) {
            String.valueOf((int) s);
        } else {
            this.totalNumForDrug.put(String.valueOf(i), String.valueOf((int) s));
        }
    }

    public boolean testDrugCanUseByID(int i, short s) {
        for (byte b = 0; b < this.maxDrugNum; b = (byte) (b + 1)) {
            if (this.drugBagBlock[b] != null && this.drugBagBlock[b].getId() == i) {
                return this.drugBagBlock[b].testCanUse(s);
            }
        }
        return false;
    }

    public boolean testMiscCanUseById(int i, short s) {
        for (byte b = 0; b < this.maxMiscNum; b = (byte) (b + 1)) {
            if (this.miscBagBlock[b] != null && this.miscBagBlock[b].getId() == i) {
                return this.miscBagBlock[b].testCanUse(s);
            }
        }
        return false;
    }
}
