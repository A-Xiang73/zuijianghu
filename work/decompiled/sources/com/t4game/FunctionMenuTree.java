package com.t4game;

import java.util.Enumeration;
import java.util.Vector;

/* loaded from: classes.dex */
public class FunctionMenuTree {

    /* renamed from: id */
    private byte f1542id;
    private Vector menuVector = new Vector();

    public byte getId() {
        return this.f1542id;
    }

    public FunctionMenu getMenu(short s) {
        Enumeration elements = this.menuVector.elements();
        while (elements.hasMoreElements()) {
            FunctionMenu functionMenu = (FunctionMenu) elements.nextElement();
            if (functionMenu.getId() == s) {
                return functionMenu;
            }
            FunctionMenu menu = functionMenu.getMenu(s);
            if (menu != null) {
                return menu;
            }
        }
        return null;
    }

    public FunctionMenu[] getMenu() {
        if (this.menuVector.size() < 1) {
            return null;
        }
        FunctionMenu[] functionMenuArr = new FunctionMenu[this.menuVector.size()];
        this.menuVector.copyInto(functionMenuArr);
        return functionMenuArr;
    }

    public void release() {
        Enumeration elements = this.menuVector.elements();
        while (elements.hasMoreElements()) {
            ((FunctionMenu) elements.nextElement()).release();
        }
        this.menuVector = null;
    }

    private static FunctionMenu rootAction(FunctionMenu functionMenu, FunctionMenu functionMenu2) {
        FunctionMenu functionMenu3 = new FunctionMenu(functionMenu.getTopMenuId());
        functionMenu3.initFunctionMenu(functionMenu.isOn() && functionMenu2.isOn(), functionMenu2.getFunctionId(), functionMenu2.getId(), functionMenu2.getName(), new Vector());
        return functionMenu3;
    }

    public void read(IoBuffer ioBuffer) {
        this.f1542id = ioBuffer.getByte();
        byte b = ioBuffer.getByte();
        for (int i = 0; i < b; i++) {
            FunctionMenu functionMenu = new FunctionMenu(this.f1542id);
            if (functionMenu.read(ioBuffer)) {
                addRoot(this.menuVector, functionMenu);
            }
        }
        if (this.menuVector.isEmpty()) {
            return;
        }
        if (this.f1542id == 0) {
            placeCrafting();
        }
        if (this.f1542id == 1) {
            orderInteractions();
        }
    }

    private static void addRoot(Vector vector, FunctionMenu functionMenu) {
        if (functionMenu.getTopMenuId() != 1 || functionMenu.getId() != 920 || functionMenu.isCommon()) {
            vector.addElement(functionMenu);
            return;
        }
        FunctionMenu[] subMenu = functionMenu.getSubMenu();
        if (subMenu == null) {
            vector.addElement(functionMenu);
            return;
        }
        Vector vector2 = new Vector();
        FunctionMenu functionMenu2 = null;
        for (FunctionMenu functionMenu3 : subMenu) {
            if (functionMenu3.getId() == 49 && !functionMenu3.isCommon() && functionMenu3.getSubMenu() == null) {
                functionMenu2 = functionMenu3;
            } else {
                vector2.addElement(functionMenu3);
            }
        }
        if (vector2.size() == 1) {
            FunctionMenu functionMenu4 = (FunctionMenu) vector2.firstElement();
            if (functionMenu4.getId() == 50 && !functionMenu4.isCommon() && functionMenu4.getSubMenu() == null) {
                vector.addElement(rootAction(functionMenu, functionMenu4));
                if (functionMenu2 != null) {
                    vector.addElement(rootAction(functionMenu, functionMenu2));
                    return;
                }
                return;
            }
        }
        if (!vector2.isEmpty()) {
            functionMenu.initFunctionMenu(functionMenu.isOn(), functionMenu.getFunctionId(), functionMenu.getId(), functionMenu.getName(), vector2);
            vector.addElement(functionMenu);
        }
        if (functionMenu2 != null) {
            vector.addElement(rootAction(functionMenu, functionMenu2));
        }
    }

    private void orderInteractions() {
        if (getMenu((short) 11) == null) {
            FunctionMenu functionMenu = new FunctionMenu(this.f1542id);
            functionMenu.initFunctionMenu(true, (short) -1, (short) 11, "队伍", new Vector());
            this.menuVector.addElement(functionMenu);
        }
        int[] iArr = {9, 19, 17, 50, 920, 49, 11, 10, 15, 82, 13, 86};
        int i = 0;
        for (int i2 = 0; i2 < 12; i2++) {
            int i3 = iArr[i2];
            int i4 = i;
            while (true) {
                if (i4 < this.menuVector.size()) {
                    FunctionMenu functionMenu2 = (FunctionMenu) this.menuVector.elementAt(i4);
                    if (functionMenu2.getId() != i3) {
                        i4++;
                    } else {
                        if (i4 != i) {
                            this.menuVector.removeElementAt(i4);
                            this.menuVector.insertElementAt(functionMenu2, i);
                        }
                        i++;
                    }
                }
            }
        }
    }

    private void placeCrafting() {
        FunctionMenu functionMenu;
        FunctionMenu menu = getMenu((short) 7);
        int i = 0;
        while (true) {
            if (i < this.menuVector.size()) {
                if (((FunctionMenu) this.menuVector.elementAt(i)).getId() != 67) {
                    i++;
                } else {
                    functionMenu = (FunctionMenu) this.menuVector.remove(i);
                    break;
                }
            } else {
                functionMenu = null;
                break;
            }
        }
        if (menu == null || menu.getParentId() != -1 || menu.isCommon()) {
            return;
        }
        FunctionMenu menu2 = getMenu((short) 67);
        if (menu2 != null) {
            functionMenu = menu2;
        }
        Vector vector = new Vector();
        FunctionMenu[] subMenu = menu.getSubMenu();
        if (subMenu != null) {
            for (FunctionMenu functionMenu2 : subMenu) {
                if (functionMenu2.getId() == 67) {
                    functionMenu = functionMenu2;
                } else {
                    vector.addElement(functionMenu2);
                }
            }
        }
        if (functionMenu == null || functionMenu.getParentId() == -1) {
            FunctionMenu functionMenu3 = new FunctionMenu(this.f1542id, menu.getId());
            Vector vector2 = new Vector();
            FunctionMenu[] subMenu2 = functionMenu != null ? functionMenu.getSubMenu() : null;
            if (subMenu2 != null) {
                for (FunctionMenu functionMenu4 : subMenu2) {
                    vector2.addElement(functionMenu4);
                }
            }
            functionMenu3.initFunctionMenu(functionMenu == null || functionMenu.isOn(), functionMenu == null ? (short) -1 : functionMenu.getFunctionId(), (short) 67, functionMenu == null ? "打造" : functionMenu.getName(), vector2);
            functionMenu = functionMenu3;
        }
        if (functionMenu.getParentId() == menu.getId()) {
            vector.addElement(functionMenu);
        }
        menu.initFunctionMenu(menu.isOn(), menu.getFunctionId(), menu.getId(), "背包物品", vector);
    }
}
