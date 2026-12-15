package com.igexin.download;

import java.util.Set;

/* renamed from: com.igexin.download.i */
/* loaded from: classes.dex */
class C0502i {

    /* renamed from: a */
    private final String f1360a;

    /* renamed from: b */
    private final Set f1361b;

    /* renamed from: c */
    private int f1362c = 0;

    /* renamed from: d */
    private int f1363d = 0;

    /* renamed from: e */
    private final char[] f1364e;

    public C0502i(String str, Set set) {
        this.f1360a = str;
        this.f1361b = set;
        this.f1364e = new char[this.f1360a.length()];
        this.f1360a.getChars(0, this.f1364e.length, this.f1364e, 0);
        m1537b();
    }

    /* renamed from: a */
    private static final boolean m1534a(char c) {
        return c == '_' || (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
    }

    /* renamed from: b */
    private static final boolean m1535b(char c) {
        return c == '_' || (c >= 'A' && c <= 'Z') || ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9'));
    }

    /* renamed from: a */
    public int m1536a() {
        return this.f1363d;
    }

    /* renamed from: b */
    public void m1537b() {
        char[] cArr = this.f1364e;
        while (this.f1362c < cArr.length && cArr[this.f1362c] == ' ') {
            this.f1362c++;
        }
        if (this.f1362c == cArr.length) {
            this.f1363d = 9;
            return;
        }
        if (cArr[this.f1362c] == '(') {
            this.f1362c++;
            this.f1363d = 1;
            return;
        }
        if (cArr[this.f1362c] == ')') {
            this.f1362c++;
            this.f1363d = 2;
            return;
        }
        if (cArr[this.f1362c] == '?') {
            this.f1362c++;
            this.f1363d = 6;
            return;
        }
        if (cArr[this.f1362c] == '=') {
            this.f1362c++;
            this.f1363d = 5;
            if (this.f1362c >= cArr.length || cArr[this.f1362c] != '=') {
                return;
            }
            this.f1362c++;
            return;
        }
        if (cArr[this.f1362c] == '>') {
            this.f1362c++;
            this.f1363d = 5;
            if (this.f1362c >= cArr.length || cArr[this.f1362c] != '=') {
                return;
            }
            this.f1362c++;
            return;
        }
        if (cArr[this.f1362c] == '<') {
            this.f1362c++;
            this.f1363d = 5;
            if (this.f1362c < cArr.length) {
                if (cArr[this.f1362c] == '=' || cArr[this.f1362c] == '>') {
                    this.f1362c++;
                    return;
                }
                return;
            }
            return;
        }
        if (cArr[this.f1362c] == '!') {
            this.f1362c++;
            this.f1363d = 5;
            if (this.f1362c >= cArr.length || cArr[this.f1362c] != '=') {
                throw new IllegalArgumentException("Unexpected character after !");
            }
            this.f1362c++;
            return;
        }
        if (!m1534a(cArr[this.f1362c])) {
            if (cArr[this.f1362c] != '\'') {
                throw new IllegalArgumentException("illegal character");
            }
            this.f1362c++;
            while (this.f1362c < cArr.length) {
                if (cArr[this.f1362c] == '\'') {
                    if (this.f1362c + 1 >= cArr.length || cArr[this.f1362c + 1] != '\'') {
                        break;
                    } else {
                        this.f1362c++;
                    }
                }
                this.f1362c++;
            }
            if (this.f1362c == cArr.length) {
                throw new IllegalArgumentException("unterminated string");
            }
            this.f1362c++;
            this.f1363d = 6;
            return;
        }
        int i = this.f1362c;
        this.f1362c++;
        while (this.f1362c < cArr.length && m1535b(cArr[this.f1362c])) {
            this.f1362c++;
        }
        String substring = this.f1360a.substring(i, this.f1362c);
        if (this.f1362c - i <= 4) {
            if (substring.equals("IS")) {
                this.f1363d = 7;
                return;
            } else if (substring.equals("OR") || substring.equals("AND")) {
                this.f1363d = 3;
                return;
            } else if (substring.equals("NULL")) {
                this.f1363d = 8;
                return;
            }
        }
        if (!this.f1361b.contains(substring)) {
            throw new IllegalArgumentException("unrecognized column or keyword");
        }
        this.f1363d = 4;
    }
}
