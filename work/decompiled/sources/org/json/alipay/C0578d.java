package org.json.alipay;

import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

/* renamed from: org.json.alipay.d */
/* loaded from: classes.dex */
public final class C0578d {

    /* renamed from: a */
    private int f1721a;

    /* renamed from: b */
    private Reader f1722b;

    /* renamed from: c */
    private char f1723c;

    /* renamed from: d */
    private boolean f1724d;

    private C0578d(Reader reader) {
        this.f1722b = reader.markSupported() ? reader : new BufferedReader(reader);
        this.f1724d = false;
        this.f1721a = 0;
    }

    public C0578d(String str) {
        this(new StringReader(str));
    }

    /* renamed from: a */
    private String m1669a(int i) {
        int i2;
        if (i == 0) {
            return "";
        }
        char[] cArr = new char[i];
        if (this.f1724d) {
            this.f1724d = false;
            cArr[0] = this.f1723c;
            i2 = 1;
        } else {
            i2 = 0;
        }
        while (i2 < i) {
            try {
                int read = this.f1722b.read(cArr, i2, i - i2);
                if (read == -1) {
                    break;
                }
                i2 += read;
            } catch (IOException e) {
                throw new C0575a(e);
            }
        }
        this.f1721a += i2;
        if (i2 < i) {
            throw m1670a("Substring bounds error");
        }
        this.f1723c = cArr[i - 1];
        return new String(cArr);
    }

    /* renamed from: a */
    public final C0575a m1670a(String str) {
        return new C0575a(str + toString());
    }

    /* renamed from: a */
    public final void m1671a() {
        if (this.f1724d || this.f1721a <= 0) {
            throw new C0575a("Stepping back two steps is not supported");
        }
        this.f1721a--;
        this.f1724d = true;
    }

    /* renamed from: b */
    public final char m1672b() {
        if (this.f1724d) {
            this.f1724d = false;
            if (this.f1723c != 0) {
                this.f1721a++;
            }
            return this.f1723c;
        }
        try {
            int read = this.f1722b.read();
            if (read <= 0) {
                this.f1723c = (char) 0;
                return (char) 0;
            }
            this.f1721a++;
            this.f1723c = (char) read;
            return this.f1723c;
        } catch (IOException e) {
            throw new C0575a(e);
        }
    }

    /* renamed from: c */
    public final char m1673c() {
        char m1672b;
        char m1672b2;
        while (true) {
            char m1672b3 = m1672b();
            if (m1672b3 == '/') {
                switch (m1672b()) {
                    case '*':
                        while (true) {
                            char m1672b4 = m1672b();
                            if (m1672b4 == 0) {
                                throw m1670a("Unclosed comment");
                            }
                            if (m1672b4 == '*') {
                                if (m1672b() != '/') {
                                    m1671a();
                                }
                            }
                        }
                        break;
                    case MessageCommands.FRIENDS_ONLINE_INFORM_MESSAGE /* 47 */:
                        do {
                            m1672b = m1672b();
                            if (m1672b != '\n' && m1672b != '\r') {
                            }
                        } while (m1672b != 0);
                        break;
                    default:
                        m1671a();
                        return '/';
                }
            } else if (m1672b3 == '#') {
                do {
                    m1672b2 = m1672b();
                    if (m1672b2 != '\n' && m1672b2 != '\r') {
                    }
                } while (m1672b2 != 0);
            } else if (m1672b3 == 0 || m1672b3 > ' ') {
                return m1672b3;
            }
        }
    }

    /* renamed from: d */
    public final Object m1674d() {
        char m1673c = m1673c();
        switch (m1673c) {
            case '\"':
            case MessageCommands.ROLE_PROPERTY_MESSAGE /* 39 */:
                StringBuffer stringBuffer = new StringBuffer();
                while (true) {
                    char m1672b = m1672b();
                    switch (m1672b) {
                        case 0:
                        case '\n':
                        case '\r':
                            throw m1670a("Unterminated string");
                        case MessageCommands.NPC_FUNCTION_GET_BONUS_MESSAGE /* 92 */:
                            char m1672b2 = m1672b();
                            switch (m1672b2) {
                                case 'b':
                                    stringBuffer.append('\b');
                                    break;
                                case MessageCommands.NPC_FUNCTION_GANG_KICKOUT_MESSAGE /* 102 */:
                                    stringBuffer.append('\f');
                                    break;
                                case MessageCommands.NPC_DROP_LIST_MESSAGE /* 110 */:
                                    stringBuffer.append('\n');
                                    break;
                                case MessageCommands.DUEL_MESSAGE /* 114 */:
                                    stringBuffer.append('\r');
                                    break;
                                case 't':
                                    stringBuffer.append('\t');
                                    break;
                                case MessageCommands.DUEL_RESULT_MESSAGE /* 117 */:
                                    stringBuffer.append((char) Integer.parseInt(m1669a(4), 16));
                                    break;
                                case 'x':
                                    stringBuffer.append((char) Integer.parseInt(m1669a(2), 16));
                                    break;
                                default:
                                    stringBuffer.append(m1672b2);
                                    break;
                            }
                        default:
                            if (m1672b != m1673c) {
                                stringBuffer.append(m1672b);
                                break;
                            } else {
                                return stringBuffer.toString();
                            }
                    }
                }
            case '(':
            case '[':
                m1671a();
                return new C0576b(this);
            case MessageCommands.DELIVER_QUEST_MESSAGE /* 123 */:
                m1671a();
                return new C0577c(this);
            default:
                StringBuffer stringBuffer2 = new StringBuffer();
                char c = m1673c;
                while (c >= ' ' && ",:]}/\\\"[{;=#".indexOf(c) < 0) {
                    stringBuffer2.append(c);
                    c = m1672b();
                }
                m1671a();
                String trim = stringBuffer2.toString().trim();
                if (trim.equals("")) {
                    throw m1670a("Missing value");
                }
                if (trim.equalsIgnoreCase("true")) {
                    return Boolean.TRUE;
                }
                if (trim.equalsIgnoreCase("false")) {
                    return Boolean.FALSE;
                }
                if (trim.equalsIgnoreCase("null")) {
                    return C0577c.f1719a;
                }
                if ((m1673c < '0' || m1673c > '9') && m1673c != '.' && m1673c != '-' && m1673c != '+') {
                    return trim;
                }
                if (m1673c == '0') {
                    if (trim.length() <= 2 || !(trim.charAt(1) == 'x' || trim.charAt(1) == 'X')) {
                        try {
                            return new Integer(Integer.parseInt(trim, 8));
                        } catch (Exception e) {
                        }
                    } else {
                        try {
                            return new Integer(Integer.parseInt(trim.substring(2), 16));
                        } catch (Exception e2) {
                        }
                    }
                }
                try {
                    return new Integer(trim);
                } catch (Exception e3) {
                    try {
                        return new Long(trim);
                    } catch (Exception e4) {
                        try {
                            return new Double(trim);
                        } catch (Exception e5) {
                            return trim;
                        }
                    }
                }
        }
    }

    public final String toString() {
        return " at character " + this.f1721a;
    }
}
