package com.t4game;

import java.io.InputStream;
import java.util.Vector;

/* loaded from: classes.dex */
public class GBaseSkillData {
    public short iconImageId;

    /* renamed from: id */
    public String f1544id;
    public byte[] isSatisfied;
    public String[] limitCondition;
    public GBaseSkillTree tree;
    public String name = "天赋";
    public short levelLimit = 1;
    public byte levelInterval = 1;
    public byte columnIndex = 0;
    public byte rowIndex = 0;
    public byte maxPoint = 1;
    public short[] nextGeniusIdList = null;
    public String[] childList = null;
    public Vector parentList = null;
    public byte limitedNum = 0;

    public GBaseSkillData(GBaseSkillTree gBaseSkillTree) {
        this.tree = gBaseSkillTree;
    }

    private final void addParent(GBaseSkillData gBaseSkillData) {
        if (this.parentList == null) {
            this.parentList = new Vector();
        }
        this.parentList.addElement(gBaseSkillData);
    }

    public String getParentSkillDataId(byte b) {
        return ((GBaseSkillData) this.parentList.elementAt(b)).f1544id;
    }

    public String getParetSkillDataName(byte b) {
        return ((GBaseSkillData) this.parentList.elementAt(b)).name;
    }

    public void init(InputStream inputStream) throws Exception {
        this.f1544id = String.valueOf((int) GUtil.readShort(inputStream));
        this.columnIndex = (byte) inputStream.read();
        this.rowIndex = (byte) inputStream.read();
        this.nextGeniusIdList = new short[4];
        for (int i = 0; i < 4; i++) {
            this.nextGeniusIdList[i] = GUtil.readShort(inputStream);
        }
        int read = inputStream.read();
        this.childList = new String[read];
        for (int i2 = 0; i2 < read; i2++) {
            this.childList[i2] = String.valueOf((int) GUtil.readShort(inputStream));
        }
    }

    public void release() {
        this.nextGeniusIdList = null;
        this.childList = null;
        this.f1544id = null;
        if (this.parentList != null) {
            this.parentList.removeAllElements();
        }
        this.parentList = null;
    }

    public void updateRelation() {
        if (this.childList == null) {
            return;
        }
        for (int i = 0; i < this.childList.length; i++) {
            GBaseSkillData skillData = this.tree.getSkillData(this.childList[i]);
            if (skillData != null) {
                skillData.addParent(this);
            }
        }
    }
}
