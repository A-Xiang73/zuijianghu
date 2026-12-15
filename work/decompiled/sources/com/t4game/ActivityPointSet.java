package com.t4game;

import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.util.Enumeration;
import java.util.Vector;
import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public class ActivityPointSet extends AbstractFunctionSet {
    private static final byte ACTION_CIENT_FUNCTION = 3;
    private static final byte ACTION_INFO = 1;
    private static final byte ACTION_NAVIGATION = 2;
    private static final byte ACTION_SERVER_FUNCTION = 4;
    private static final byte STATE_DEFAULT = 0;
    private static final byte STATE_INFO = 1;
    private static ActivityPointSet instance;
    private ActivityPage actionPage;
    private String info;
    private ActivityPage page;
    private Vector pageVector = new Vector();
    private byte state;

    private ActivityPointSet() {
    }

    private void action() {
        ActivityGrid actionGrid = getActionGrid();
        if (actionGrid == null) {
        }
        System.out.println("getActionGrid: " + actionGrid.getDisc() + ", type = " + ((int) actionGrid.getActType()));
        switch (actionGrid.getActType()) {
            case 1:
            case 3:
            case 4:
                send_TODAY_GUIDE_DEAL_ACTION(actionGrid, false);
                break;
            case 2:
                if (this.menu == null) {
                    initMenu(new String[]{"导航", "传送"});
                    break;
                } else {
                    byte command = this.menu.getCommand();
                    switch (command) {
                        case -3:
                        case -1:
                            break;
                        case -2:
                            this.menu = null;
                            break;
                        default:
                            back((short) 10);
                            send_TODAY_GUIDE_DEAL_ACTION(actionGrid, command == 1);
                            break;
                    }
                }
                break;
        }
    }

    private void addPage2UI(ActivityPage activityPage, UI_PageLable uI_PageLable, byte b) {
        UI_PageLable uI_PageLable2 = (UI_PageLable) uI_PageLable.mo1677clone();
        uI_PageLable2.setLabel(activityPage.getDisc());
        uI_PageLable2.f1680id = b;
        uI_PageLable2.f1685x = (short) (uI_PageLable.f1685x + (uI_PageLable2.f1684w * b));
        uI_PageLable2.lfFocusIndex = (byte) (uI_PageLable2.f1680id - 1);
        uI_PageLable2.rtFocusIndex = (byte) (uI_PageLable2.f1680id + 1);
        UI_Tree uI_Tree = uI_PageLable2.getUI_Tree(0);
        uI_Tree.f1685x = uI_PageLable.f1685x;
        uI_Tree.f1686y = (short) (uI_PageLable2.f1686y + uI_PageLable2.f1679h);
        uI_Tree.f1684w = (short) 240;
        uI_Tree.init(activityPage.getItemDiscs(), activityPage.getItemGridDisc(), activityPage.getItemColors(), activityPage.getItemGridColors());
        this.f1469ui.addItem(uI_PageLable2);
    }

    private void delete(ActivityPage activityPage) {
        this.pageVector.removeElement(activityPage);
    }

    private void drawInfo(Graphics graphics) {
        UtilGraphics.paintFloatingDailog(getActionGrid().getDisc(), graphics);
        UtilGraphics.drawStringCutLine(this.info, Defaults.DIALOG_LEFTX + 12, 32, (Defaults.FLOATING_DIALOG_WIDTH - 12) - 12, ClientPalette.FBBodyFontColor, graphics);
    }

    private void drawTODAY_GUIDE(Graphics graphics) {
        UtilGraphics.paintFloatingDailog("今日指引", graphics);
        if (this.f1469ui != null) {
            this.f1469ui.draw(graphics);
        }
        if (this.menu != null) {
            this.menu.draw(graphics);
        }
    }

    private ActivityGrid getActionGrid() {
        ActivityItem actionItem;
        if (this.page == null || (actionItem = this.page.getActionItem()) == null) {
            return null;
        }
        return actionItem.getActionGrid();
    }

    private ActivityGrid getGrid(int i) {
        Enumeration elements = this.pageVector.elements();
        while (elements.hasMoreElements()) {
            ActivityGrid grid = ((ActivityPage) elements.nextElement()).getGrid(i);
            if (grid != null) {
                return grid;
            }
        }
        return null;
    }

    public static ActivityPointSet getInstance() {
        if (instance == null) {
            instance = new ActivityPointSet();
        }
        return instance;
    }

    private void initTodayGuide() {
        initUI("/data/ui/RoleAttribute.bin");
        UI_PageLable uI_PageLable = (UI_PageLable) ((UI_PageLable) this.f1469ui.getUI((byte) 2)).mo1677clone();
        int size = this.f1469ui.size();
        for (int i = 0; i < size; i++) {
            this.f1469ui.deleteItem(i);
        }
        this.f1469ui.autoLayout();
        uI_PageLable.f1684w = (short) (this.f1469ui.f1684w / this.pageVector.size());
        uI_PageLable.f1685x = this.f1469ui.f1685x;
        uI_PageLable.f1686y = (short) (this.f1469ui.f1686y + 4 + 32);
        uI_PageLable.f1674gu.f1679h = this.f1469ui.f1679h;
        Enumeration elements = this.pageVector.elements();
        byte b = 0;
        while (elements.hasMoreElements()) {
            addPage2UI((ActivityPage) elements.nextElement(), uI_PageLable, b);
            b = (byte) (b + 1);
        }
        UI_PageLable uI_PageLable2 = (UI_PageLable) this.f1469ui.getTailUI();
        UI_PageLable uI_PageLable3 = (UI_PageLable) this.f1469ui.getHeadUI();
        uI_PageLable2.rtFocusIndex = uI_PageLable3.f1680id;
        uI_PageLable3.lfFocusIndex = uI_PageLable2.f1680id;
        this.f1469ui.setFocus((byte) 0);
        this.f1469ui.commandType = GameUI.CMD_TYPE_BOTH;
        this.state = (byte) 0;
    }

    private void keyDefault(int i) {
        if (this.menu != null) {
            this.menu.keyEvent(i);
        } else {
            this.f1469ui.keyEvent(i);
            update();
        }
        switch (i) {
            case -7:
                if (this.menu != null) {
                    this.menu = null;
                    break;
                } else {
                    back2Pre();
                    break;
                }
            case -6:
            case -5:
                action();
                break;
        }
    }

    private void keyInfo(int i) {
        if (i == -6 || i == -7 || i == -5) {
            this.state = (byte) 0;
        }
    }

    private void process_TODAY_GUIDE_DEAL_ACTION() {
        setLoadingState(GameWorld.NOLOADING);
        if (!this.readBuffer.getBoolean()) {
            addMsg(this.readBuffer.getString());
            return;
        }
        byte b = this.readBuffer.getByte();
        switch (b) {
            case 1:
                this.info = this.readBuffer.getString();
                this.state = (byte) 1;
                break;
            case 3:
                Controller controller = new Controller(this.gameWorld);
                controller.setCmdType(b);
                controller.readAndProcess(this.gameWorld.readBuffer);
                break;
        }
    }

    private void process_TODAY_GUIDE_INFO() {
        if (this.readBuffer.getBoolean()) {
            setLoadingState(GameWorld.LOADINGBACK);
            read(this.readBuffer);
        } else {
            setLoadingState(GameWorld.NOLOADING);
            addMsg(this.readBuffer.getString());
        }
    }

    private void process_TODAY_GUIDE_ITEM_UPDATE() {
        switch (this.readBuffer.getByte()) {
            case 0:
                ActivityGrid activityGrid = ActivityGrid.getInstance(this.readBuffer);
                ActivityGrid grid = getGrid(activityGrid.getId());
                if (grid != null) {
                    System.out.println("update....." + grid.getDisc());
                    grid.getCopy(activityGrid);
                    break;
                }
                break;
        }
    }

    private void read(IoBuffer ioBuffer) {
        byte b = ioBuffer.getByte();
        if (b > 0) {
            clear();
            for (int i = 0; i < b; i++) {
                add(ActivityPage.getInstance(ioBuffer));
            }
        }
    }

    private void refresh() {
    }

    private boolean send_TODAY_GUIDE_DEAL_ACTION(ActivityGrid activityGrid, boolean z) {
        setLoadingState(GameWorld.ONLOADING);
        this.sendBuffer.clearSend();
        this.sendBuffer.putInt(activityGrid.getId());
        this.sendBuffer.putByte(activityGrid.getActType());
        this.sendBuffer.putBoolean(z);
        return this.network.SendData(MessageCommands.TODAY_GUIDE_DEAL_ACTION, this.sendBuffer.toBuffer());
    }

    private void update() {
        UI_PageLable uI_PageLable = (UI_PageLable) this.f1469ui.getAction();
        this.page = (ActivityPage) this.pageVector.elementAt(uI_PageLable.f1680id);
        UI_Tree uI_Tree = uI_PageLable.getUI_Tree(0);
        this.page.setActionItem(uI_Tree.getCurrentTitle(), uI_Tree.getCurrentListItem());
    }

    public void add(ActivityPage activityPage) {
        this.pageVector.addElement(activityPage);
    }

    @Override // com.t4game.AbstractFunctionSet
    protected void clear() {
        super.clear();
        this.pageVector.removeAllElements();
    }

    @Override // com.t4game.IFuntionSet
    public void draw(Graphics graphics, short s) {
        switch (this.state) {
            case 0:
                drawTODAY_GUIDE(graphics);
                break;
            case 1:
                drawInfo(graphics);
                break;
        }
    }

    @Override // com.t4game.IFuntionSet
    public boolean function(short s) {
        return false;
    }

    public ActivityPage getActionPage() {
        return this.actionPage;
    }

    @Override // com.t4game.IFuntionSet
    public void init(short s) {
        initTodayGuide();
    }

    @Override // com.t4game.IFuntionSet
    public void keyProcess(int i, short s) {
        switch (this.state) {
            case 0:
                keyDefault(i);
                break;
            case 1:
                keyInfo(i);
                break;
        }
    }

    @Override // com.t4game.IFuntionSet
    public void processAlert(int i, boolean z) {
    }

    @Override // com.t4game.IFuntionSet
    public void processLodingBack(int i) {
        switch (i) {
            case MessageCommands.TODAY_GUIDE_INFO /* 694 */:
                this.screen.setDialog(GameScreen.DIALOG_ACTIVIEY_POINT);
                break;
        }
    }

    @Override // com.t4game.IFuntionSet
    public void processMessage(int i) {
        switch (i) {
            case MessageCommands.TODAY_GUIDE_INFO /* 694 */:
                process_TODAY_GUIDE_INFO();
                break;
            case MessageCommands.TODAY_GUIDE_DEAL_ACTION /* 695 */:
                process_TODAY_GUIDE_DEAL_ACTION();
                break;
            case MessageCommands.TODAY_GUIDE_ITEM_UPDATE /* 696 */:
                process_TODAY_GUIDE_ITEM_UPDATE();
                break;
        }
    }

    @Override // com.t4game.AbstractFunctionSet
    public void release() {
        super.release();
        instance = null;
    }

    public boolean send_TODAY_GUIDE_INFO() {
        setLoadingState(GameWorld.ONLOADING);
        this.sendBuffer.clearSend();
        return this.network.SendData(MessageCommands.TODAY_GUIDE_INFO, this.sendBuffer.toBuffer());
    }

    public void setActionPage(ActivityPage activityPage) {
        this.actionPage = activityPage;
    }
}
