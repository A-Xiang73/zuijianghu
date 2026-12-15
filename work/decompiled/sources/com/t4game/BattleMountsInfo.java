package com.t4game;

import com.t4game.mmorpg.dreamgame.MessageCommands;
import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public class BattleMountsInfo {
    public static final int GET_USER_BATTLE_MOUNT = 0;
    private static BattleMountsInfo instance;
    private AbstractFunctionSet abstractFunctionSet = RoleInfoView.getInstance();
    private byte infoGiftedSkillSize;
    private Icon[] infoGiftedSkills;
    private String[] infoString;
    private byte infoStringSize;
    private boolean isUsedByRoleInfoView;

    private BattleMountsInfo() {
    }

    public static BattleMountsInfo getInstance() {
        BattleMountsInfo battleMountsInfo = instance;
        if (battleMountsInfo != null && RoleInfoView.getInstance() == battleMountsInfo.abstractFunctionSet) {
            return battleMountsInfo;
        }
        BattleMountsInfo battleMountsInfo2 = new BattleMountsInfo();
        instance = battleMountsInfo2;
        return battleMountsInfo2;
    }

    public void drawInfo(Graphics graphics) {
        if (this.abstractFunctionSet.screen.paintIntroOfSkill(graphics)) {
            return;
        }
        UtilGraphics.paintFloatingDailog("查看战骑", graphics);
        int i = 5 + Defaults.DIALOG_LEFTX;
        for (int i2 = 0; this.infoString != null && i2 < this.infoString.length; i2++) {
            UtilGraphics.drawStringPage(graphics, this.infoString, i, 28);
        }
        if (this.infoGiftedSkillSize > 0) {
            this.abstractFunctionSet.f1469ui.draw(graphics);
            UtilGraphics.paintAlertAtCommand(Defaults.view0String, graphics);
        }
    }

    public void initInfo() {
        if (this.infoGiftedSkillSize < 1) {
            return;
        }
        this.abstractFunctionSet.initUI("/data/ui/SinglePack.bin");
        GameUI gameUI = this.abstractFunctionSet.f1469ui;
        gameUI.deleteItem(0);
        gameUI.f1686y = (short) ((this.infoString.length * Defaults.sfh) + 28);
        gameUI.f1679h = (short) Defaults.SceneHight;
        UI_SpriteBox uI_SpriteBox = new UI_SpriteBox(gameUI);
        uI_SpriteBox.f1680id = (byte) 0;
        uI_SpriteBox.f1685x = (byte) (gameUI.f1685x + Defaults.DIALOG_LEFTX);
        uI_SpriteBox.f1686y = gameUI.f1686y;
        byte length = (byte) this.infoGiftedSkills.length;
        uI_SpriteBox.f1684w = (short) ((length + 1) * 44);
        uI_SpriteBox.f1679h = (short) (((byte) Util.getLineNumInt(length, length)) * 28);
        uI_SpriteBox.init(length, length, (short) 44, (short) 28, this.infoGiftedSkills);
        uI_SpriteBox.rtFocusIndex = (byte) -1;
        uI_SpriteBox.lfFocusIndex = (byte) -1;
        gameUI.addItem(uI_SpriteBox);
        gameUI.setFocus(uI_SpriteBox.f1680id);
    }

    public void keyInfo(int i) {
        if (this.abstractFunctionSet.screen.pressedIntroOfEquipOrSkill()) {
        }
        switch (i) {
            case -7:
                if (this.isUsedByRoleInfoView) {
                    this.abstractFunctionSet.back();
                } else {
                    this.abstractFunctionSet.screen.State = (short) 30;
                    this.abstractFunctionSet.screen.setDialogState(this.abstractFunctionSet.screen.dialogId);
                }
                release();
                break;
            case -6:
            case -5:
            case 48:
                if (this.infoGiftedSkillSize > 0) {
                    UI_SpriteBox.getSkillDetail((UI_SpriteBox) this.abstractFunctionSet.f1469ui.getUI((byte) 0), this.abstractFunctionSet.gameWorld);
                    break;
                }
                break;
            default:
                if (this.infoGiftedSkillSize > 0) {
                    this.abstractFunctionSet.f1469ui.keyEvent(i);
                    break;
                }
                break;
        }
    }

    public void process_ROLE_HORSE_INFO() {
        IoBuffer ioBuffer = this.abstractFunctionSet.readBuffer;
        if (!ioBuffer.getBoolean()) {
            this.abstractFunctionSet.addMsg(ioBuffer.getString());
            this.abstractFunctionSet.setLoadingState(GameWorld.NOLOADING);
            return;
        }
        this.abstractFunctionSet.setLoadingState(GameWorld.LOADINGBACK);
        this.infoGiftedSkillSize = ioBuffer.getByte();
        if (this.infoGiftedSkillSize > 0) {
            this.infoGiftedSkills = new Icon[this.infoGiftedSkillSize];
            for (int i = 0; i < this.infoGiftedSkills.length; i++) {
                this.infoGiftedSkills[i] = new Icon();
                this.infoGiftedSkills[i].read(ioBuffer);
            }
        }
        this.infoStringSize = ioBuffer.getByte();
        if (this.infoStringSize > 0) {
            this.infoString = new String[this.infoStringSize];
            for (int i2 = 0; i2 < this.infoString.length; i2++) {
                this.infoString[i2] = ioBuffer.getString();
            }
        }
    }

    public void release() {
        this.abstractFunctionSet = null;
        Icon.releaseArray(this.infoGiftedSkills);
        this.infoString = null;
        this.infoGiftedSkillSize = (byte) 0;
        this.infoStringSize = (byte) 0;
        instance = null;
    }

    public boolean send_ROLE_HORSE_INFO(int i, int i2) {
        this.isUsedByRoleInfoView = i2 == 0 || i == 0;
        this.abstractFunctionSet.setLoadingState(GameWorld.ONLOADING);
        this.abstractFunctionSet.sendBuffer.clearSend();
        this.abstractFunctionSet.sendBuffer.putInt(i);
        this.abstractFunctionSet.sendBuffer.putInt(i2);
        return this.abstractFunctionSet.network.SendData(MessageCommands.ROLE_HORSE_INFO, this.abstractFunctionSet.sendBuffer.toBuffer());
    }
}
