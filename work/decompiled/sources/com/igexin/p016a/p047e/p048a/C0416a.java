package com.igexin.p016a.p047e.p048a;

import com.igexin.p016a.p047e.p050c.AbstractC0426e;
import com.igexin.p016a.p047e.p050c.C0422a;
import com.igexin.p016a.p047e.p050c.C0423b;
import com.igexin.p016a.p047e.p050c.C0429h;
import com.igexin.p016a.p047e.p050c.C0432k;
import com.igexin.p016a.p047e.p050c.C0434m;
import com.igexin.p016a.p047e.p050c.C0435n;
import com.igexin.p016a.p047e.p050c.C0436o;
import com.igexin.p056b.p057a.p059b.AbstractC0471c;
import com.igexin.p056b.p057a.p059b.AbstractC0474f;
import com.igexin.p056b.p057a.p059b.C0473e;
import com.igexin.p056b.p057a.p063d.p064a.InterfaceC0483f;
import com.t4game.mmorpg.dreamgame.MessageCommands;

/* renamed from: com.igexin.a.e.a.a */
/* loaded from: classes.dex */
public class C0416a extends AbstractC0471c {
    C0416a(String str, AbstractC0471c abstractC0471c) {
        super(str, true);
        m1368a(abstractC0471c);
    }

    @Override // com.igexin.p056b.p057a.p059b.AbstractC0471c
    /* renamed from: a */
    public Object mo1238a(AbstractC0474f abstractC0474f, C0473e c0473e, Object obj) {
        if (obj instanceof AbstractC0426e) {
            AbstractC0426e abstractC0426e = (AbstractC0426e) obj;
            C0423b c0423b = new C0423b();
            c0423b.f1059b = (byte) abstractC0426e.f1077i;
            c0423b.m1255a(abstractC0426e.mo1254d());
            c0423b.f1060c = abstractC0426e.f1078j;
            return c0423b;
        }
        if (!(obj instanceof AbstractC0426e[])) {
            return null;
        }
        AbstractC0426e[] abstractC0426eArr = (AbstractC0426e[]) obj;
        C0423b[] c0423bArr = new C0423b[abstractC0426eArr.length];
        for (int i = 0; i < abstractC0426eArr.length; i++) {
            c0423bArr[i] = new C0423b();
            c0423bArr[i].f1059b = (byte) abstractC0426eArr[i].f1077i;
            c0423bArr[i].m1255a(abstractC0426eArr[i].mo1254d());
        }
        return c0423bArr;
    }

    @Override // com.igexin.p056b.p057a.p059b.AbstractC0471c
    /* renamed from: b, reason: merged with bridge method [inline-methods] */
    public InterfaceC0483f mo1240c(AbstractC0474f abstractC0474f, C0473e c0473e, Object obj) {
        AbstractC0426e c0422a;
        if (obj == null) {
            return null;
        }
        if (obj instanceof C0429h) {
            return (InterfaceC0483f) obj;
        }
        C0423b c0423b = (C0423b) obj;
        switch (c0423b.f1059b) {
            case 5:
                c0422a = new C0432k();
                break;
            case 9:
                c0422a = new C0436o();
                break;
            case MessageCommands.UPGRADE_RSP_MESSAGE /* 26 */:
                c0422a = new C0435n();
                break;
            case 28:
                c0422a = new C0422a();
                break;
            case 37:
                c0422a = new C0434m();
                break;
            default:
                c0422a = null;
                break;
        }
        if (c0422a == null) {
            return c0422a;
        }
        c0422a.mo1250a(c0423b.f1061d);
        return c0422a;
    }
}
