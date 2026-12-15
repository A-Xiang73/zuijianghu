package com.t4game;

/* loaded from: classes.dex */
final class ExchangeGiftIdentity {
    ExchangeGiftIdentity() {
    }

    static boolean accepts(RoleMisc roleMisc) {
        int id = roleMisc.getId();
        return roleMisc.isBinded() || id == 1964602 || id == 1964605 || id == 1964611;
    }
}
