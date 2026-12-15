package com.t4game;

import android.support.v4.app.FragmentTransaction;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.io.IOException;

/* loaded from: classes.dex */
public class GZIP {
    private static final int BTYPE_DYNAMIC = 2;
    private static final int BTYPE_NONE = 0;
    private static final int EOB_CODE = 256;
    private static final int FCOMMENT_MASK = 16;
    private static final int FEXTRA_MASK = 4;
    private static final int FHCRC_MASK = 2;
    private static final int FNAME_MASK = 8;
    private static final int MAX_BITS = 16;
    private static final int MAX_CODE_DISTANCES = 31;
    private static final int MAX_CODE_LENGTHS = 18;
    private static final int MAX_CODE_LITERALS = 287;
    private static int gzipBit;
    private static int gzipByte;
    private static int gzipIndex;
    private static final int[] LENGTH_EXTRA_BITS = {0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 2, 2, 3, 3, 3, 3, 4, 4, 4, 4, 5, 5, 5, 5, 0, 99, 99};
    private static final int[] LENGTH_VALUES = {3, 4, 5, 6, 7, 8, 9, 10, 11, 13, 15, 17, 19, 23, 27, 31, 35, 43, 51, 59, 67, 83, 99, MessageCommands.DUEL_PREPARE_MESSAGE, MessageCommands.DRUG_USE_MESSAGE, MessageCommands.FABAO_PACK_MESSAGE, MessageCommands.TEACHER_ACCEPT_MESSAGE, MessageCommands.NPC_FUNCTION_GANG_SKILL_LEVEL_UP, MessageCommands.ESPOUSAL_UNCHAIN_MESSAGE, 0, 0};
    private static final int[] DISTANCE_EXTRA_BITS = {0, 0, 0, 0, 1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10, 11, 11, 12, 12, 13, 13};
    private static final int[] DISTANCE_VALUES = {1, 2, 3, 4, 5, 7, 9, 13, 17, 25, 33, 49, 65, 97, MessageCommands.ROLE_SKILL_DETAILS_MESSAGE, 193, MessageCommands.ESPOUSAL_ACCEPT_MESSAGE, MessageCommands.NPC_FUNCTION_CLAN_BUILD_MESSAGE, MessageCommands.ROLE_PET_SHOW_SKILL_LIST, MessageCommands.SWORDANDLUTE_LUTE_DEVOUR, 1025, 1537, 2049, 3073, FragmentTransaction.TRANSIT_FRAGMENT_OPEN, 6145, 8193, 12289, 16385, 24577};
    private static final int[] DYNAMIC_LENGTH_ORDER = {16, 17, 18, 0, 8, 7, 9, 6, 10, 5, 11, 4, 12, 3, 13, 2, 14, 1, 15};

    private static int[] createHuffmanTree(byte[] bArr, int i) {
        int[] iArr = new int[17];
        for (byte b : bArr) {
            iArr[b] = iArr[b] + 1;
        }
        iArr[0] = 0;
        int[] iArr2 = new int[17];
        int i2 = 0;
        for (int i3 = 1; i3 <= 16; i3++) {
            i2 = (i2 + iArr[i3 - 1]) << 1;
            iArr2[i3] = i2;
        }
        int[] iArr3 = new int[(i << 1) + 16];
        int i4 = 1;
        for (int i5 = 0; i5 <= i; i5++) {
            byte b2 = bArr[i5];
            if (b2 != 0) {
                int i6 = iArr2[b2];
                iArr2[b2] = i6 + 1;
                int i7 = i4;
                int i8 = 0;
                for (int i9 = b2 - 1; i9 >= 0; i9--) {
                    if (((1 << i9) & i6) == 0) {
                        int i10 = iArr3[i8] >> 16;
                        if (i10 == 0) {
                            iArr3[i8] = iArr3[i8] | (i7 << 16);
                            int i11 = i7;
                            i7++;
                            i8 = i11;
                        } else {
                            i8 = i10;
                        }
                    } else {
                        int i12 = iArr3[i8] & 65535;
                        if (i12 == 0) {
                            iArr3[i8] = iArr3[i8] | i7;
                            int i13 = i7;
                            i7++;
                            i8 = i13;
                        } else {
                            i8 = i12;
                        }
                    }
                }
                iArr3[i8] = Integer.MIN_VALUE | i5;
                i4 = i7;
            }
        }
        return iArr3;
    }

    private static byte[] decodeCodeLengths(byte[] bArr, int[] iArr, int i) {
        int readBits;
        int i2;
        int i3;
        byte[] bArr2 = new byte[i];
        int i4 = 0;
        int i5 = 0;
        while (i5 < i) {
            int readCode = readCode(bArr, iArr);
            if (readCode >= 16) {
                if (readCode == 16) {
                    i2 = i5;
                    i3 = i4;
                    readBits = readBits(bArr, 2) + 3;
                } else {
                    readBits = readCode == 17 ? readBits(bArr, 3) + 3 : readBits(bArr, 7) + 11;
                    i2 = i5;
                    i3 = 0;
                }
                while (true) {
                    int i6 = readBits - 1;
                    if (readBits <= 0) {
                        break;
                    }
                    bArr2[i2] = (byte) i3;
                    i2++;
                    readBits = i6;
                }
                i4 = i3;
                i5 = i2;
            } else {
                bArr2[i5] = (byte) readCode;
                i5++;
                i4 = readCode;
            }
        }
        return bArr2;
    }

    public static byte[] inflate(byte[] bArr) throws IOException {
        int readBits;
        int[] iArr;
        int[] iArr2;
        int i;
        int i2;
        gzipBit = 0;
        gzipByte = 0;
        gzipIndex = 0;
        if (readBits(bArr, 16) != 35615 || readBits(bArr, 8) != 8) {
            throw new IOException("Invalid GZIP format");
        }
        int readBits2 = readBits(bArr, 8);
        gzipIndex += 6;
        if ((readBits2 & 4) != 0) {
            gzipIndex += readBits(bArr, 16);
        }
        if ((readBits2 & 8) != 0) {
            do {
                i2 = gzipIndex;
                gzipIndex = i2 + 1;
            } while (bArr[i2] != 0);
        }
        if ((readBits2 & 16) != 0) {
            do {
                i = gzipIndex;
                gzipIndex = i + 1;
            } while (bArr[i] != 0);
        }
        if ((readBits2 & 2) != 0) {
            gzipIndex += 2;
        }
        int i3 = gzipIndex;
        gzipIndex = bArr.length - 4;
        byte[] bArr2 = new byte[readBits(bArr, 16) | (readBits(bArr, 16) << 16)];
        gzipIndex = i3;
        int i4 = 0;
        do {
            readBits = readBits(bArr, 1);
            int readBits3 = readBits(bArr, 2);
            if (readBits3 != 0) {
                if (readBits3 == 2) {
                    int readBits4 = readBits(bArr, 5) + MessageCommands.ESPOUSAL_ACCEPT_MESSAGE;
                    int readBits5 = readBits(bArr, 5) + 1;
                    int readBits6 = readBits(bArr, 4) + 4;
                    byte[] bArr3 = new byte[19];
                    for (int i5 = 0; i5 < readBits6; i5++) {
                        bArr3[DYNAMIC_LENGTH_ORDER[i5]] = (byte) readBits(bArr, 3);
                    }
                    int[] createHuffmanTree = createHuffmanTree(bArr3, 18);
                    int[] createHuffmanTree2 = createHuffmanTree(decodeCodeLengths(bArr, createHuffmanTree, readBits4), readBits4 - 1);
                    int[] createHuffmanTree3 = createHuffmanTree(decodeCodeLengths(bArr, createHuffmanTree, readBits5), readBits5 - 1);
                    iArr = createHuffmanTree2;
                    iArr2 = createHuffmanTree3;
                } else {
                    byte[] bArr4 = new byte[MessageCommands.CHINA_MOBILE_SYNC_MESSAGE];
                    for (int i6 = 0; i6 < 144; i6++) {
                        bArr4[i6] = 8;
                    }
                    for (int i7 = MessageCommands.SPRITE_ATTACK_FLAG_MESSAGE; i7 < 256; i7++) {
                        bArr4[i7] = 9;
                    }
                    for (int i8 = 256; i8 < 280; i8++) {
                        bArr4[i8] = 7;
                    }
                    for (int i9 = MessageCommands.UPDATE_RESOURCE_LIST_MESSAGE; i9 < 288; i9++) {
                        bArr4[i9] = 8;
                    }
                    int[] createHuffmanTree4 = createHuffmanTree(bArr4, 287);
                    byte[] bArr5 = new byte[32];
                    for (int i10 = 0; i10 < bArr5.length; i10++) {
                        bArr5[i10] = 5;
                    }
                    int[] createHuffmanTree5 = createHuffmanTree(bArr5, 31);
                    iArr = createHuffmanTree4;
                    iArr2 = createHuffmanTree5;
                }
                while (true) {
                    int readCode = readCode(bArr, iArr);
                    if (readCode == 256) {
                        break;
                    }
                    if (readCode > 256) {
                        int i11 = readCode - 257;
                        int i12 = LENGTH_VALUES[i11];
                        int i13 = LENGTH_EXTRA_BITS[i11];
                        int readBits7 = i13 > 0 ? readBits(bArr, i13) + i12 : i12;
                        int readCode2 = readCode(bArr, iArr2);
                        int i14 = DISTANCE_VALUES[readCode2];
                        int i15 = DISTANCE_EXTRA_BITS[readCode2];
                        int readBits8 = i15 > 0 ? readBits(bArr, i15) + i14 : i14;
                        int i16 = i4 - readBits8;
                        int i17 = readBits8;
                        int i18 = i4;
                        for (int i19 = i17; i19 < readBits7; i19 <<= 1) {
                            System.arraycopy(bArr2, i16, bArr2, i18, i19);
                            i18 += i19;
                            readBits7 -= i19;
                        }
                        System.arraycopy(bArr2, i16, bArr2, i18, readBits7);
                        i4 = i18 + readBits7;
                    } else {
                        bArr2[i4] = (byte) readCode;
                        i4++;
                    }
                }
            } else {
                gzipBit = 0;
                int readBits9 = readBits(bArr, 16);
                readBits(bArr, 16);
                System.arraycopy(bArr, gzipIndex, bArr2, i4, readBits9);
                gzipIndex += readBits9;
                i4 += readBits9;
            }
        } while (readBits == 0);
        return bArr2;
    }

    private static int readBits(byte[] bArr, int i) {
        int i2;
        if (gzipBit == 0) {
            int i3 = gzipIndex;
            gzipIndex = i3 + 1;
            i2 = bArr[i3] & 255;
            gzipByte = i2;
        } else {
            i2 = gzipByte >> gzipBit;
        }
        int i4 = i2;
        for (int i5 = 8 - gzipBit; i5 < i; i5 += 8) {
            int i6 = gzipIndex;
            gzipIndex = i6 + 1;
            gzipByte = bArr[i6] & 255;
            i4 |= gzipByte << i5;
        }
        gzipBit = (gzipBit + i) & 7;
        return ((1 << i) - 1) & i4;
    }

    private static int readCode(byte[] bArr, int[] iArr) {
        int i = iArr[0];
        while (i >= 0) {
            if (gzipBit == 0) {
                int i2 = gzipIndex;
                gzipIndex = i2 + 1;
                gzipByte = bArr[i2] & 255;
            }
            i = (gzipByte & (1 << gzipBit)) == 0 ? iArr[i >> 16] : iArr[i & 65535];
            gzipBit = (gzipBit + 1) & 7;
        }
        return i & 65535;
    }
}
