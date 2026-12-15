package com.t4game;

import java.util.Enumeration;
import java.util.Hashtable;

/* loaded from: classes.dex */
public class RoleQuestList {
    static final byte TYPE_MASTER = 0;
    static final byte TYPE_PARTY = 2;
    static final byte TYPE_SLAVE = 1;
    private static RoleQuest roleMainQuest = null;
    static final byte totalType = 3;
    public Hashtable questList = new Hashtable();
    public Hashtable questInMap = new Hashtable();

    public static RoleQuest getMainQuest() {
        return roleMainQuest;
    }

    public void addMapName(short s, String str) {
        this.questInMap.put(String.valueOf((int) s), str);
    }

    public void addRoleQuest(RoleQuest roleQuest) {
        if (roleQuest.type == 0) {
            roleMainQuest = roleQuest;
        }
        this.questList.put(String.valueOf(roleQuest.f1616id), roleQuest);
    }

    public void delRoleQuest(String str) {
        if (((RoleQuest) this.questList.get(str)) != null) {
            ((RoleQuest) this.questList.get(str)).release();
            this.questList.remove(str);
        }
    }

    public boolean isHaveRoleQuest(int i) {
        return this.questList.containsKey(String.valueOf(i));
    }

    public void release() {
        Enumeration elements = this.questList.elements();
        while (elements.hasMoreElements()) {
            ((RoleQuest) elements.nextElement()).release();
        }
        this.questList.clear();
        this.questInMap.clear();
    }
}
