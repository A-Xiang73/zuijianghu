package com.igexin.p016a.p051f;

import android.content.ServiceConnection;
import com.igexin.sdk.aidl.IGexinMsgService;

/* renamed from: com.igexin.a.f.b */
/* loaded from: classes.dex */
public class C0438b {

    /* renamed from: a */
    private String f1120a;

    /* renamed from: b */
    private String f1121b;

    /* renamed from: c */
    private IGexinMsgService f1122c;

    /* renamed from: d */
    private ServiceConnection f1123d;

    /* renamed from: e */
    private String f1124e;

    /* renamed from: a */
    public String m1272a() {
        return this.f1120a;
    }

    /* renamed from: a */
    public void m1273a(ServiceConnection serviceConnection) {
        this.f1123d = serviceConnection;
    }

    /* renamed from: a */
    public void m1274a(IGexinMsgService iGexinMsgService) {
        this.f1122c = iGexinMsgService;
    }

    /* renamed from: a */
    public void m1275a(String str) {
        this.f1120a = str;
    }

    /* renamed from: b */
    public String m1276b() {
        return this.f1121b;
    }

    /* renamed from: b */
    public void m1277b(String str) {
        this.f1121b = str;
    }

    /* renamed from: c */
    public IGexinMsgService m1278c() {
        return this.f1122c;
    }

    /* renamed from: c */
    public void m1279c(String str) {
        this.f1124e = str;
    }

    /* renamed from: d */
    public ServiceConnection m1280d() {
        return this.f1123d;
    }

    /* renamed from: e */
    public String m1281e() {
        return this.f1124e;
    }
}
