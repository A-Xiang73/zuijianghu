package com.t4game;

import android.content.SharedPreferences;
import javax.microedition.midlet.MIDlet;

/* loaded from: classes.dex */
public final class SpecialMedicineSequence {
    private static long ceiling;
    private static long last;
    private static SharedPreferences preferences;

    private SpecialMedicineSequence() {
    }

    public static synchronized long next() {
        synchronized (SpecialMedicineSequence.class) {
            try {
                if (preferences == null) {
                    if (MIDlet.DEFAULT_ACTIVITY == null) {
                        return 0L;
                    }
                    preferences = MIDlet.DEFAULT_ACTIVITY.getSharedPreferences("special-medicine-sequence-v1", 0);
                    ceiling = preferences.getLong("ceiling", 0L);
                    last = ceiling;
                }
                if (last >= 0 && last < 9223372036854767615L) {
                    long max = Math.max(System.currentTimeMillis(), last + 1);
                    if (max > 0 && max < 9223372036854767615L) {
                        if (max > ceiling) {
                            long j = 8191 + max;
                            if (!preferences.edit().putLong("ceiling", j).commit()) {
                                return 0L;
                            }
                            ceiling = j;
                        }
                        last = max;
                        return max;
                    }
                    return 0L;
                }
                return 0L;
            } catch (RuntimeException e) {
                return 0L;
            }
        }
    }
}
