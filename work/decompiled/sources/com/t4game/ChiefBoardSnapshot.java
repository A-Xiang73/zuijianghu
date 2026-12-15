package com.t4game;

import com.alipay.sdk.sys.C0203a;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.util.HashSet;

/* loaded from: classes.dex */
public final class ChiefBoardSnapshot {
    public static final int MAGIC = 1515012676;
    public static final int MAX_FRAME = 30000;
    public static final int SCENE = 1119;
    public static final String[] SECTS = {"飘渺宫", "无花岛", "铁血门", "天魔教", "逍遥派", "轩辕社"};
    public final Row[][] groups;
    public final int ownRole;
    public final int ownSect;
    public final long revision;
    public final long round;
    public final int scene;
    public final int seconds;

    public static final class Row {
        public final String name;
        public final int rank;
        public final int role;
        public final int score;

        Row(int i, int i2, int i3, String str) {
            this.role = i;
            this.rank = i2;
            this.score = i3;
            this.name = str;
        }
    }

    private ChiefBoardSnapshot(long j, long j2, int i, int i2, int i3, int i4, Row[][] rowArr) {
        this.round = j;
        this.revision = j2;
        this.scene = i;
        this.seconds = i2;
        this.ownRole = i3;
        this.ownSect = i4;
        this.groups = rowArr;
    }

    public static ChiefBoardSnapshot parse(byte[] bArr) throws IOException {
        if (bArr.length > 30000) {
            throw new IOException("榜单消息过长");
        }
        DataInputStream dataInputStream = new DataInputStream(new ByteArrayInputStream(bArr));
        if (dataInputStream.readInt() != 1515012676 || dataInputStream.readUnsignedByte() != 1) {
            throw new IOException("榜单协议版本不匹配");
        }
        long readLong = dataInputStream.readLong();
        long readLong2 = dataInputStream.readLong();
        int readInt = dataInputStream.readInt();
        int readInt2 = dataInputStream.readInt();
        int readInt3 = dataInputStream.readInt();
        int readUnsignedByte = dataInputStream.readUnsignedByte();
        if (readLong > 0 && readLong2 >= 1 && readInt == 1119 && readInt2 >= 0 && readInt2 <= 86400 && readInt3 > 0) {
            if (readUnsignedByte < 6) {
                Row[][] rowArr = new Row[6][];
                HashSet hashSet = new HashSet();
                int i = 0;
                for (int i2 = 6; i < i2; i2 = 6) {
                    int readUnsignedShort = dataInputStream.readUnsignedShort();
                    if (readUnsignedShort > 256 || hashSet.size() + readUnsignedShort > 512) {
                        throw new IOException("榜单人数超过约定上限");
                    }
                    Row[] rowArr2 = new Row[readUnsignedShort];
                    rowArr[i] = rowArr2;
                    int i3 = 0;
                    while (i3 < readUnsignedShort) {
                        int readInt4 = dataInputStream.readInt();
                        Row[] rowArr3 = rowArr2;
                        int readInt5 = dataInputStream.readInt();
                        long j = readLong;
                        int readInt6 = dataInputStream.readInt();
                        int readUnsignedShort2 = dataInputStream.readUnsignedShort();
                        if (readInt4 > 0) {
                            long j2 = readLong2;
                            if (readInt5 >= 1 && readInt6 >= 0 && readUnsignedShort2 >= 1 && readUnsignedShort2 <= 96 && hashSet.add(Integer.valueOf(readInt4))) {
                                if (readInt4 == readInt3 && i != readUnsignedByte) {
                                    throw new IOException("本人门派归属冲突");
                                }
                                byte[] bArr2 = new byte[readUnsignedShort2];
                                dataInputStream.readFully(bArr2);
                                String charBuffer = Charset.forName(C0203a.f443l).newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bArr2)).toString();
                                for (int i4 = 0; i4 < charBuffer.length(); i4++) {
                                    if (Character.isISOControl(charBuffer.charAt(i4))) {
                                        throw new IOException("角色名包含控制字符");
                                    }
                                }
                                if (i3 > 0) {
                                    int i5 = i3 - 1;
                                    if (readInt5 < rowArr3[i5].rank || readInt6 > rowArr3[i5].score || (readInt5 == rowArr3[i5].rank && readInt6 != rowArr3[i5].score)) {
                                        throw new IOException("服务端排名顺序不一致");
                                    }
                                }
                                rowArr3[i3] = new Row(readInt4, readInt5, readInt6, charBuffer);
                                i3++;
                                rowArr2 = rowArr3;
                                readLong = j;
                                readLong2 = j2;
                            }
                        }
                        throw new IOException("榜单行或角色重复");
                    }
                    i++;
                }
                long j3 = readLong;
                long j4 = readLong2;
                if (dataInputStream.available() != 0) {
                    throw new IOException("榜单消息包含多余数据");
                }
                return new ChiefBoardSnapshot(j3, j4, readInt, readInt2, readInt3, readUnsignedByte, rowArr);
            }
        }
        throw new IOException("榜单场次或身份不合法");
    }

    public Row own() {
        for (Row row : this.groups[this.ownSect]) {
            if (row.role == this.ownRole) {
                return row;
            }
        }
        return null;
    }
}
