package com.igexin.p016a.p047e.p050c;

import com.alipay.sdk.sys.C0203a;
import com.igexin.p056b.p057a.p063d.AbstractC0477a;
import com.t4game.mmorpg.dreamgame.MessageCommands;

/* renamed from: com.igexin.a.e.c.e */
/* loaded from: classes.dex */
public abstract class AbstractC0426e extends AbstractC0477a {

    /* renamed from: i */
    public int f1077i;

    /* renamed from: j */
    public byte f1078j;

    /* renamed from: a */
    protected int m1263a(String str) {
        if (str.equals(C0203a.f443l)) {
            return 1;
        }
        if (str.equals("UTF-16")) {
            return 2;
        }
        if (str.equals("UTF-16BE")) {
            return 16;
        }
        if (str.equals("UTF-16LE")) {
            return 17;
        }
        if (str.equals("GBK")) {
            return 25;
        }
        if (str.equals("GB2312")) {
            return 26;
        }
        if (str.equals("GB18030")) {
            return 27;
        }
        return str.equals("ISO-8859-1") ? 33 : 1;
    }

    /* renamed from: a */
    protected String m1264a(byte b) {
        switch (b & 63) {
            case 1:
                break;
            case 2:
                break;
            case 16:
                break;
            case 17:
                break;
            case 25:
                break;
            case MessageCommands.UPGRADE_RSP_MESSAGE /* 26 */:
                break;
            case MessageCommands.ROLE_SKILL_MESSAGE /* 27 */:
                break;
            case MessageCommands.ROLE_KEYMAP_MESSAGE /* 33 */:
                break;
        }
        return C0203a.f443l;
    }

    /* renamed from: a */
    public abstract void mo1250a(byte[] bArr);

    @Override // com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f
    /* renamed from: a_ */
    public int mo968a_() {
        return this.f1077i;
    }

    /* renamed from: d */
    public abstract byte[] mo1254d();
}
