package com.t4game;

import com.alipay.sdk.sys.C0203a;
import com.alipay.security.mobile.module.commonutils.crypto.C0236a;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.microedition.lcdui.TextField;
import javax.microedition.rms.RecordStore;

/* loaded from: classes.dex */
public final class PasswordCenter {
    private static final String STORE = "zjh-password-ops-v1";
    private static Pending active;
    private static boolean sending;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Charset UTF8 = Charset.forName(C0203a.f443l);

    private PasswordCenter() {
    }

    public static synchronized void send(T4game t4game, String str, String str2, String str3, int i) {
        int i2;
        byte[] request;
        synchronized (PasswordCenter.class) {
            try {
                try {
                    request = request(str, str2, str3, i);
                    t4game.changeHttpProcessState((byte) 0);
                    i2 = i;
                } catch (Exception e) {
                    i2 = i;
                }
                try {
                    active = new Pending(t4game, str, str2, str3, i2, Arrays.copyOfRange(request, request.length - 16, request.length));
                    sending = true;
                } catch (Exception e2) {
                    active = null;
                    t4game.errAlert = "密码请求未确认发送，请检查网络和本机存储后用原输入重试；账号和密码须为6至16位英文字母或数字";
                    t4game.changeHttpProcessState((byte) (i2 == 2 ? 1 : 2));
                    AuthenticateCommon.getInstance().errActive = true;
                }
                if (!Authenticate.getNetWorkInstance().SendData(i2 == 2 ? 20 : 14, request)) {
                    throw new IllegalStateException("password send not confirmed");
                }
            } finally {
                sending = false;
            }
        }
    }

    public static synchronized void reset(T4game t4game, int i) {
        synchronized (PasswordCenter.class) {
            if (i == 0) {
                if (!sending && active != null && active.owner == t4game) {
                    active = null;
                }
            }
        }
    }

    public static byte[] request(String str, String str2, String str3, int i) throws Exception {
        if (i < 0 || i > 2) {
            throw new IllegalArgumentException("password kind");
        }
        credential(str);
        credential(str2);
        credential(str3);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(75);
        DataOutputStream dataOutputStream = new DataOutputStream(byteArrayOutputStream);
        if (i == 2) {
            dataOutputStream.write(new byte[]{1, 9, 0, 61});
        } else {
            dataOutputStream.writeByte(i);
        }
        String[] strArr = {str, str2, str3};
        for (int i2 = 0; i2 < 3; i2++) {
            byte[] bytes = strArr[i2].getBytes(C0236a.f540b);
            dataOutputStream.writeShort(bytes.length);
            dataOutputStream.write(bytes);
        }
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(byteArrayOutputStream.toByteArray());
        dataOutputStream.writeByte(1);
        dataOutputStream.write(operation(digest));
        return byteArrayOutputStream.toByteArray();
    }

    private static void credential(String str) {
        if (str == null || str.length() < 6 || str.length() > 16) {
            throw new IllegalArgumentException("credential length");
        }
        for (int i = 0; i < str.length(); i++) {
            char charAt = str.charAt(i);
            if ((charAt < 'A' || charAt > 'Z') && ((charAt < 'a' || charAt > 'z') && (charAt < '0' || charAt > '9'))) {
                throw new IllegalArgumentException("credential character");
            }
        }
    }

    private static synchronized byte[] operation(byte[] bArr) throws Exception {
        int i;
        synchronized (PasswordCenter.class) {
            RecordStore openRecordStore = RecordStore.openRecordStore(STORE, true);
            try {
                byte[][] bArr2 = new byte[8][];
                byte[][] bArr3 = new byte[8][];
                if (openRecordStore.getNumRecords() == 0) {
                    i = 0;
                } else {
                    byte[] record = openRecordStore.getRecord(1);
                    if (record.length < 2 || record.length > 386) {
                        throw new IllegalStateException("password request journal length");
                    }
                    DataInputStream dataInputStream = new DataInputStream(new ByteArrayInputStream(record));
                    if (dataInputStream.readUnsignedByte() != 1) {
                        throw new IllegalStateException("password request journal version");
                    }
                    i = dataInputStream.readUnsignedByte();
                    if (i > 8 || record.length != (i * 48) + 2) {
                        throw new IllegalStateException("password request journal count");
                    }
                    for (int i2 = 0; i2 < i; i2++) {
                        bArr2[i2] = new byte[32];
                        bArr3[i2] = new byte[16];
                        dataInputStream.readFully(bArr2[i2]);
                        dataInputStream.readFully(bArr3[i2]);
                        if (allZero(bArr3[i2])) {
                            throw new IllegalStateException("password request journal operation");
                        }
                        if (Arrays.equals(bArr, bArr2[i2])) {
                            return bArr3[i2];
                        }
                    }
                }
                byte[] bArr4 = new byte[16];
                do {
                    RANDOM.nextBytes(bArr4);
                } while (allZero(bArr4));
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(MessageCommands.NPC_FUNCTION_CLAN_SKILL_LIST);
                DataOutputStream dataOutputStream = new DataOutputStream(byteArrayOutputStream);
                dataOutputStream.writeByte(1);
                dataOutputStream.writeByte(Math.min(8, i + 1));
                dataOutputStream.write(bArr);
                dataOutputStream.write(bArr4);
                for (int i3 = 0; i3 < Math.min(7, i); i3++) {
                    dataOutputStream.write(bArr2[i3]);
                    dataOutputStream.write(bArr3[i3]);
                }
                byte[] byteArray = byteArrayOutputStream.toByteArray();
                if (openRecordStore.getNumRecords() == 0) {
                    openRecordStore.addRecord(byteArray, 0, byteArray.length);
                } else {
                    openRecordStore.setRecord(1, byteArray, 0, byteArray.length);
                }
                return bArr4;
            } finally {
                openRecordStore.closeRecordStore();
            }
        }
    }

    private static void completed(byte[] bArr) throws Exception {
        RecordStore openRecordStore = RecordStore.openRecordStore(STORE, true);
        try {
            if (openRecordStore.getNumRecords() == 0) {
                return;
            }
            byte[] record = openRecordStore.getRecord(1);
            int i = 2;
            if (record.length < 2 || record.length > 386 || record[0] != 1 || (record[1] & 255) > 8 || record.length != ((record[1] & 255) * 48) + 2) {
                throw new IllegalStateException("password request journal format");
            }
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(MessageCommands.NPC_FUNCTION_CLAN_SKILL_STUDY_MESSAGE);
            int i2 = 0;
            while (i < record.length) {
                int i3 = i + 48;
                if (!Arrays.equals(bArr, Arrays.copyOfRange(record, i + 32, i3))) {
                    byteArrayOutputStream.write(record, i, 48);
                    i2++;
                }
                i = i3;
            }
            ByteArrayOutputStream byteArrayOutputStream2 = new ByteArrayOutputStream(MessageCommands.NPC_FUNCTION_CLAN_SKILL_LIST);
            byteArrayOutputStream2.write(1);
            byteArrayOutputStream2.write(i2);
            byteArrayOutputStream2.write(byteArrayOutputStream.toByteArray());
            byte[] byteArray = byteArrayOutputStream2.toByteArray();
            openRecordStore.setRecord(1, byteArray, 0, byteArray.length);
        } finally {
            openRecordStore.closeRecordStore();
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:71:0x0062, code lost:
    
        if (r13.fromScreenId == (r6.kind == 0 ? 1 : 19)) goto L38;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static synchronized boolean receive(com.t4game.T4game r12, com.t4game.AuthenticateCommon r13, com.t4game.IoBuffer r14, int r15) {
        /*
            Method dump skipped, instructions count: 276
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.t4game.PasswordCenter.receive(com.t4game.T4game, com.t4game.AuthenticateCommon, com.t4game.IoBuffer, int):boolean");
    }

    public static Response decode(int i, byte[] bArr) throws Exception {
        if ((i != -14 && i != -20) || bArr.length < 20 || bArr.length > 532) {
            throw new IllegalArgumentException("password response envelope");
        }
        DataInputStream dataInputStream = new DataInputStream(new ByteArrayInputStream(bArr));
        int readUnsignedByte = i == -14 ? dataInputStream.readUnsignedByte() : -1;
        int readUnsignedShort = dataInputStream.readUnsignedShort();
        if (readUnsignedShort > 512 || readUnsignedShort + 20 != bArr.length) {
            throw new IllegalArgumentException("password text length");
        }
        byte[] bArr2 = new byte[readUnsignedShort];
        dataInputStream.readFully(bArr2);
        String charBuffer = UTF8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bArr2)).toString();
        if (i == -20) {
            readUnsignedByte = dataInputStream.readUnsignedByte();
        }
        if (readUnsignedByte > 3 || dataInputStream.readUnsignedByte() != 1) {
            throw new IllegalArgumentException("password response version/status");
        }
        byte[] bArr3 = new byte[16];
        dataInputStream.readFully(bArr3);
        if (allZero(bArr3) || dataInputStream.available() != 0) {
            throw new IllegalArgumentException("password response operation");
        }
        return new Response(readUnsignedByte, charBuffer, bArr3);
    }

    private static boolean allZero(byte[] bArr) {
        int i = 0;
        for (byte b : bArr) {
            i |= b;
        }
        return i == 0;
    }

    public static void mask(int i, TextField textField, TextField textField2, TextField textField3) {
        if (i == 5 || i == 28 || i == 29) {
            textField.setConstraints(64);
            textField2.setConstraints(64);
            textField3.setConstraints(64);
        }
    }

    public static final class Response {

        /* renamed from: id */
        public final byte[] f1602id;
        public final String message;
        public final int status;

        Response(int i, String str, byte[] bArr) {
            this.status = i;
            this.message = str;
            this.f1602id = bArr;
        }
    }

    private static final class Pending {
        final String account;

        /* renamed from: id */
        final byte[] f1601id;
        final int kind;
        final T4game owner;
        final String proof;
        final String replacement;

        Pending(T4game t4game, String str, String str2, String str3, int i, byte[] bArr) {
            this.owner = t4game;
            this.account = str;
            this.proof = str2;
            this.replacement = str3;
            this.kind = i;
            this.f1601id = bArr;
        }
    }
}
