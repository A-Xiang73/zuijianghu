package com.igexin.sdk;

import java.io.Serializable;

/* loaded from: classes.dex */
public class Tag implements Serializable {

    /* renamed from: a */
    private String f1466a;

    /* renamed from: a */
    private boolean m1655a(String str) {
        boolean z = false;
        for (int length = str.length() - 1; length >= 0; length--) {
            char charAt = str.charAt(length);
            z = (charAt >= 19968 && charAt <= 40869) || (charAt >= 'A' && charAt <= 'Z') || ((charAt >= 'a' && charAt <= 'z') || ((charAt >= '0' && charAt <= '9') || charAt == '+' || charAt == '-' || charAt == '*' || charAt == '_' || charAt == ' ' || charAt == ':'));
            if (!z) {
                return z;
            }
        }
        return z;
    }

    /* renamed from: b */
    private boolean m1656b(String str) {
        return m1655a(str);
    }

    public String getName() {
        return this.f1466a;
    }

    public void setName(String str) {
        if (m1656b(str)) {
            this.f1466a = str;
        }
    }
}
