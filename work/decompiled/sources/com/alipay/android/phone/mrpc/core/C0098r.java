package com.alipay.android.phone.mrpc.core;

import android.text.format.Time;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* renamed from: com.alipay.android.phone.mrpc.core.r */
/* loaded from: classes.dex */
public final class C0098r {

    /* renamed from: a */
    private static final Pattern f71a = Pattern.compile("([0-9]{1,2})[- ]([A-Za-z]{3,9})[- ]([0-9]{2,4})[ ]([0-9]{1,2}:[0-9][0-9]:[0-9][0-9])");

    /* renamed from: b */
    private static final Pattern f72b = Pattern.compile("[ ]([A-Za-z]{3,9})[ ]+([0-9]{1,2})[ ]([0-9]{1,2}:[0-9][0-9]:[0-9][0-9])[ ]([0-9]{2,4})");

    /* renamed from: com.alipay.android.phone.mrpc.core.r$a */
    private static class a {

        /* renamed from: a */
        int f73a;

        /* renamed from: b */
        int f74b;

        /* renamed from: c */
        int f75c;

        a(int i, int i2, int i3) {
            this.f73a = i;
            this.f74b = i2;
            this.f75c = i3;
        }
    }

    /* renamed from: a */
    public static long m62a(String str) {
        int m64c;
        int m63b;
        a m66e;
        int m65d;
        int i;
        int i2;
        int i3;
        Matcher matcher = f71a.matcher(str);
        if (matcher.find()) {
            int m63b2 = m63b(matcher.group(1));
            int m64c2 = m64c(matcher.group(2));
            int m65d2 = m65d(matcher.group(3));
            a m66e2 = m66e(matcher.group(4));
            m65d = m65d2;
            m66e = m66e2;
            m63b = m63b2;
            m64c = m64c2;
        } else {
            Matcher matcher2 = f72b.matcher(str);
            if (!matcher2.find()) {
                throw new IllegalArgumentException();
            }
            m64c = m64c(matcher2.group(1));
            m63b = m63b(matcher2.group(2));
            m66e = m66e(matcher2.group(3));
            m65d = m65d(matcher2.group(4));
        }
        if (m65d >= 2038) {
            i = 2038;
            i3 = 1;
            i2 = 0;
        } else {
            i = m65d;
            i2 = m64c;
            i3 = m63b;
        }
        Time time = new Time("UTC");
        time.set(m66e.f75c, m66e.f74b, m66e.f73a, i3, i2, i);
        return time.toMillis(false);
    }

    /* renamed from: b */
    private static int m63b(String str) {
        return str.length() == 2 ? ((str.charAt(0) - '0') * 10) + (str.charAt(1) - '0') : str.charAt(0) - '0';
    }

    /* renamed from: c */
    private static int m64c(String str) {
        switch (((Character.toLowerCase(str.charAt(0)) + Character.toLowerCase(str.charAt(1))) + Character.toLowerCase(str.charAt(2))) - MessageCommands.SKYMONEY_QUERY_BALANCE_MESSAGE) {
            case 9:
                return 11;
            case 10:
                return 1;
            case 22:
                return 0;
            case MessageCommands.UPGRADE_RSP_MESSAGE /* 26 */:
                return 7;
            case MessageCommands.ROLE_DRUGBAG_MESSAGE /* 29 */:
                return 2;
            case 32:
                return 3;
            case 35:
                return 9;
            case 36:
                return 4;
            case 37:
                return 8;
            case 40:
                return 6;
            case 42:
                return 5;
            case 48:
                return 10;
            default:
                throw new IllegalArgumentException();
        }
    }

    /* renamed from: d */
    private static int m65d(String str) {
        if (str.length() == 2) {
            int charAt = ((str.charAt(0) - '0') * 10) + (str.charAt(1) - '0');
            return charAt >= 70 ? charAt + 1900 : charAt + 2000;
        }
        if (str.length() == 3) {
            return ((str.charAt(0) - '0') * 100) + ((str.charAt(1) - '0') * 10) + (str.charAt(2) - '0') + 1900;
        }
        if (str.length() == 4) {
            return ((str.charAt(0) - '0') * 1000) + ((str.charAt(1) - '0') * 100) + ((str.charAt(2) - '0') * 10) + (str.charAt(3) - '0');
        }
        return 1970;
    }

    /* renamed from: e */
    private static a m66e(String str) {
        int i;
        int i2;
        int i3 = 0 + 1;
        int charAt = str.charAt(0) - '0';
        if (str.charAt(1) != ':') {
            int charAt2 = (charAt * 10) + (str.charAt(1) - '0');
            i = i3 + 1;
            i2 = charAt2;
        } else {
            i = i3;
            i2 = charAt;
        }
        int i4 = i + 1;
        int i5 = i4 + 1;
        int charAt3 = ((str.charAt(i4) - '0') * 10) + (str.charAt(i5) - '0');
        int i6 = i5 + 1 + 1;
        return new a(i2, charAt3, ((str.charAt(i6) - '0') * 10) + (str.charAt(i6 + 1) - '0'));
    }
}
