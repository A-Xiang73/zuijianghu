package com.t4game;

import android.os.SystemClock;
import java.util.Vector;

/* loaded from: classes.dex */
public final class DamageFloatQueue {
    static final int MAX_PENDING = 16;
    static final long MAX_TOTAL_MS = 1500;
    static final long MAX_WAIT_MS = 500;
    private static final int TIMED_LENGTH = 9;

    private DamageFloatQueue() {
    }

    public static void enqueue(Vector vector, Object obj) {
        if (!(obj instanceof int[]) || ((int[]) obj).length != 7) {
            throw new IllegalArgumentException("expected seven-field float record");
        }
        synchronized (vector) {
            long elapsedRealtime = SystemClock.elapsedRealtime();
            prune(vector, elapsedRealtime, MAX_WAIT_MS);
            while (vector.size() >= 16) {
                vector.removeElementAt(0);
            }
            int[] iArr = new int[9];
            System.arraycopy(obj, 0, iArr, 0, 7);
            iArr[7] = (int) elapsedRealtime;
            iArr[8] = (int) (elapsedRealtime >>> 32);
            vector.addElement(iArr);
        }
    }

    public static void advance(Vector vector, Vector vector2, int i) {
        Object obj;
        synchronized (vector) {
            prune(vector, SystemClock.elapsedRealtime(), MAX_WAIT_MS);
            if (i % 4 < 2 && !vector.isEmpty()) {
                obj = vector.elementAt(0);
                vector.removeElementAt(0);
            } else {
                obj = null;
            }
        }
        synchronized (vector2) {
            long elapsedRealtime = SystemClock.elapsedRealtime();
            prune(vector2, elapsedRealtime, MAX_TOTAL_MS);
            if (obj != null && !expired((int[]) obj, elapsedRealtime, MAX_TOTAL_MS)) {
                vector2.addElement(obj);
            }
        }
    }

    private static void prune(Vector vector, long j, long j2) {
        for (int size = vector.size() - 1; size >= 0; size--) {
            if (expired((int[]) vector.elementAt(size), j, j2)) {
                vector.removeElementAt(size);
            }
        }
    }

    private static boolean expired(int[] iArr, long j, long j2) {
        if (iArr.length != 9) {
            return false;
        }
        long j3 = j - ((iArr[8] << 32) | (iArr[7] & 4294967295L));
        return j3 < 0 || j3 >= j2;
    }
}
