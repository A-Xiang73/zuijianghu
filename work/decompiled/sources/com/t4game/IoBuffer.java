package com.t4game;

import com.alipay.sdk.sys.C0203a;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;

/* loaded from: classes.dex */
public class IoBuffer {
    private byte[] StringTemp;
    private int[] frameEnds;
    private int index;
    public int length;
    private byte returnByte;
    private int returnInt;
    private long returnLong;
    private short returnShort;
    private String returnString;
    private byte[] longTemp = new byte[8];
    private byte[] intTemp = new byte[4];
    private byte[] shortTemp = new byte[2];
    private byte[] tempByte = new byte[270];
    private byte[] buffer = new byte[1024];

    public IoBuffer() {
        this.index = 0;
        this.index = 0;
    }

    public void clearRecived() {
        this.frameEnds = null;
        this.index = 0;
        this.length = 0;
        byte[] bArr = this.buffer;
        if (bArr == null || bArr.length <= 65536) {
            return;
        }
        this.buffer = new byte[1024];
    }

    public void clearSend() {
        this.index = 0;
    }

    public boolean getBoolean() {
        return getByte() != 0;
    }

    public byte getByte() {
        byte b = this.buffer[this.index];
        this.index++;
        return b;
    }

    public byte[] getByteBuffer(short s) {
        byte[] bArr = new byte[s];
        System.arraycopy(this.buffer, this.index, bArr, 0, s);
        this.index += s;
        return bArr;
    }

    public byte[] getByteBuffer(byte[] bArr, int i, short s) {
        System.arraycopy(this.buffer, this.index, bArr, i, s);
        this.index += s;
        return bArr;
    }

    public DataInputStream getDataInputStream() {
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(this.buffer, this.index, this.length - this.index);
        this.index = this.length;
        return new DataInputStream(byteArrayInputStream);
    }

    public int getIndex() {
        return this.index;
    }

    public final int getInt() {
        int i = ((this.buffer[this.index] & 255) << 24) | ((this.buffer[this.index + 1] & 255) << 16) | ((this.buffer[this.index + 2] & 255) << 8) | (this.buffer[this.index + 3] & 255);
        this.index += 4;
        return i;
    }

    public long getLong() {
        long j = ((this.buffer[this.index] & 255) << 56) | ((this.buffer[this.index + 1] & 255) << 48) | ((this.buffer[this.index + 2] & 255) << 40) | ((this.buffer[this.index + 3] & 255) << 32) | ((this.buffer[this.index + 4] & 255) << 24) | ((this.buffer[this.index + 5] & 255) << 16) | ((this.buffer[this.index + 6] & 255) << 8) | (this.buffer[this.index + 7] & 255);
        this.index += 8;
        return j;
    }

    public short getShort() {
        short s = (short) (((this.buffer[this.index] & 255) << 8) | (this.buffer[this.index + 1] & 255));
        this.index += 2;
        return s;
    }

    public String getString() {
        short s = getShort();
        if (s <= 0) {
            return "";
        }
        try {
            this.returnString = new String(this.buffer, this.index, s, C0203a.f443l);
        } catch (Exception e) {
        }
        this.index = s + this.index;
        return this.returnString;
    }

    public String getString(int i) {
        int i2 = 0;
        for (int i3 = 0; i3 < i; i3++) {
            if (this.buffer[this.index + i3] != 0) {
                this.tempByte[i2] = this.buffer[this.index + i3];
                i2++;
            }
        }
        try {
            this.returnString = new String(this.tempByte, 0, i2, C0203a.f443l);
        } catch (Exception e) {
        }
        this.index += i;
        return this.returnString;
    }

    public int getUnsignedByte() {
        int i = this.buffer[this.index] & 255;
        this.index++;
        return i;
    }

    public int getUnsignedShort() {
        int i = ((this.buffer[this.index] & 255) << 8) | (this.buffer[this.index + 1] & 255);
        this.index += 2;
        return i;
    }

    public int messageEnd() {
        int[] iArr = this.frameEnds;
        if (iArr != null) {
            int i = this.index;
            for (int i2 : iArr) {
                if (i2 >= i) {
                    return i2;
                }
            }
        }
        return this.length;
    }

    public void putBoolean(boolean z) {
        if (z) {
            putByte((byte) 1);
        } else {
            putByte((byte) 0);
        }
    }

    public void putByte(byte b) {
        this.buffer[this.index] = b;
        this.index++;
    }

    public void putInt(int i) {
        byte[] bArr = this.intTemp;
        bArr[3] = (byte) i;
        bArr[2] = (byte) (i >> 8);
        bArr[1] = (byte) (i >> 16);
        bArr[0] = (byte) (i >> 24);
        System.arraycopy(bArr, 0, this.buffer, this.index, 4);
        this.index += 4;
    }

    public void putLong(long j) {
        byte[] bArr = this.longTemp;
        int i = (int) (j >> 32);
        bArr[3] = (byte) i;
        bArr[2] = (byte) (i >> 8);
        bArr[1] = (byte) (i >> 16);
        bArr[0] = (byte) (i >> 24);
        int i2 = (int) j;
        bArr[7] = (byte) i2;
        bArr[6] = (byte) (i2 >> 8);
        bArr[5] = (byte) (i2 >> 16);
        bArr[4] = (byte) (i2 >> 24);
        System.arraycopy(bArr, 0, this.buffer, this.index, 8);
        this.index += 8;
    }

    public void putShort(short s) {
        byte[] bArr = this.shortTemp;
        bArr[1] = (byte) s;
        bArr[0] = (byte) (s >> 8);
        System.arraycopy(bArr, 0, this.buffer, this.index, 2);
        this.index += 2;
    }

    public void putString(String str) {
        if (str == null) {
            try {
                throw new IOException("Send Data is Null!");
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            if (UtilString.empty(str)) {
                putShort((short) 0);
                return;
            }
            try {
                this.StringTemp = str.getBytes(C0203a.f443l);
            } catch (UnsupportedEncodingException e2) {
                e2.printStackTrace();
            }
            short length = (short) this.StringTemp.length;
            putShort(length);
            System.arraycopy(this.StringTemp, 0, this.buffer, this.index, length);
            this.index = length + this.index;
        }
    }

    public void setBuffer(byte[] bArr) {
        setBuffer(bArr, bArr.length);
    }

    public void setBuffer(byte[] bArr, int i) {
        this.frameEnds = null;
        this.length = i;
        this.index = 0;
        byte[] bArr2 = this.buffer;
        if (bArr2 == null || bArr2.length < i) {
            this.buffer = new byte[i];
        }
        System.arraycopy(bArr, 0, this.buffer, 0, i);
    }

    public void setFrameEnds(int[] iArr) {
        this.frameEnds = iArr;
    }

    public void skipByte(int i) {
        this.index += i;
    }

    public byte[] toBuffer() {
        byte[] bArr = new byte[this.index];
        System.arraycopy(this.buffer, 0, bArr, 0, this.index);
        return bArr;
    }
}
