package com.p067ta.utdid2.android.utils;

import android.annotation.TargetApi;
import android.util.Base64;

/* loaded from: classes.dex */
public class Base64Helper {
    @TargetApi(8)
    public static String encodeToString(byte[] bArr, int i) {
        return Base64.encodeToString(bArr, i);
    }
}
