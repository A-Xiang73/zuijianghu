package com.alipay.sdk.auth;

/* loaded from: classes.dex */
public class APAuthInfo {

    /* renamed from: a */
    private String f262a;

    /* renamed from: b */
    private String f263b;

    /* renamed from: c */
    private String f264c;

    /* renamed from: d */
    private String f265d;

    public APAuthInfo(String str, String str2, String str3) {
        this(str, str2, str3, null);
    }

    public APAuthInfo(String str, String str2, String str3, String str4) {
        this.f262a = str;
        this.f263b = str2;
        this.f265d = str3;
        this.f264c = str4;
    }

    public String getAppId() {
        return this.f262a;
    }

    public String getProductId() {
        return this.f263b;
    }

    public String getPid() {
        return this.f264c;
    }

    public String getRedirectUri() {
        return this.f265d;
    }
}
