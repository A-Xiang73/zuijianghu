package com.igexin.p016a.p047e.p050c;

import com.t4game.mmorpg.dreamgame.MessageCommands;

/* renamed from: com.igexin.a.e.c.g */
/* loaded from: classes.dex */
public class C0428g {

    /* renamed from: a */
    public static int f1083a = 5;

    /* renamed from: b */
    public int f1084b;

    /* renamed from: c */
    public int f1085c;

    /* renamed from: d */
    public int f1086d;

    /* renamed from: e */
    public int f1087e;

    /* renamed from: f */
    public int f1088f;

    /* renamed from: g */
    public byte f1089g;

    /* renamed from: h */
    public byte f1090h;

    /* renamed from: i */
    public byte f1091i;

    /* renamed from: a */
    public void m1266a() {
        this.f1089g = (byte) (this.f1087e & 128);
        this.f1090h = (byte) (this.f1087e & MessageCommands.FIGHT_FORCE_ATTACK_MESSAGE);
        this.f1091i = (byte) (this.f1087e & 15);
    }

    /* renamed from: a */
    public void m1267a(byte b) {
        this.f1087e = b & 255;
        m1266a();
    }

    /* renamed from: b */
    public void m1268b() {
        this.f1087e |= this.f1089g;
        this.f1087e |= this.f1090h;
        this.f1087e |= this.f1091i;
    }

    /* renamed from: c */
    public int m1269c() {
        m1268b();
        return this.f1087e;
    }
}
