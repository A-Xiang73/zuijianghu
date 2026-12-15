package com.p067ta.utdid2.android.utils;

import android.util.Log;
import com.igexin.getuiext.data.Consts;

/* loaded from: classes.dex */
public class TimeUtils {
    public static final String TAG = TimeUtils.class.getName();
    public static final int TOTAL_M_S_ONE_DAY = 86400000;

    public static boolean isUpToDate(long j, int i) {
        boolean z = (System.currentTimeMillis() - j) / Consts.TIME_24HOUR < ((long) i);
        if (DebugUtils.DBG) {
            Log.d(TAG, "isUpToDate: " + z + "; oldTimestamp: " + j + "; currentTimestamp" + System.currentTimeMillis());
        }
        return z;
    }
}
