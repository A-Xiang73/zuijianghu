package com.t4game;

/* loaded from: classes.dex */
public class RoleSoulGood extends RoleGoods {
    public RoleSoulGood() {
        setType((byte) 7);
    }

    @Override // com.t4game.AbstractRoleGoods
    public String getWholeName() {
        return getName();
    }
}
