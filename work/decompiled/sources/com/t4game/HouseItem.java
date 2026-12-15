package com.t4game;

/* loaded from: classes.dex */
class HouseItem {
    private String[] desc;

    /* renamed from: id */
    private byte f1571id;
    private byte level;
    private String name;

    HouseItem() {
    }

    public String[] getDesc() {
        return this.desc;
    }

    public byte getId() {
        return this.f1571id;
    }

    public byte getLevel() {
        return this.level;
    }

    public String getName() {
        return this.name;
    }

    public void read(IoBuffer ioBuffer) {
        this.f1571id = ioBuffer.getByte();
        this.name = ioBuffer.getString();
        this.level = ioBuffer.getByte();
        int i = ioBuffer.getByte();
        this.desc = new String[i];
        for (int i2 = 0; i2 < i; i2++) {
            this.desc[i2] = ioBuffer.getString();
        }
    }
}
