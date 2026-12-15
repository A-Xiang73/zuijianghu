package com.t4game;

/* loaded from: classes.dex */
class Material {
    private String desc;

    /* renamed from: id */
    private byte f1583id;
    private String name;
    private int num;

    public Material(IoBuffer ioBuffer) {
        read(ioBuffer);
    }

    public String getDesc() {
        return this.desc;
    }

    public byte getId() {
        return this.f1583id;
    }

    public String getName() {
        return this.name;
    }

    public int getNum() {
        return this.num;
    }

    public void read(IoBuffer ioBuffer) {
        this.f1583id = ioBuffer.getByte();
        this.name = ioBuffer.getString();
        this.num = ioBuffer.getInt();
        this.desc = ioBuffer.getString();
    }
}
