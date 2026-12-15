package com.t4game;

import android.os.SystemClock;
import java.util.Vector;
import java.util.WeakHashMap;

/* loaded from: classes.dex */
public final class ChiefPopupDeadline {
    private static final WeakHashMap<CommAlert, Long> deadlines = new WeakHashMap<>();

    private static boolean chief(CommAlert commAlert) {
        byte[] bArr = commAlert.cmdlist;
        if (commAlert.cmd == 429 && bArr != null && bArr.length == 16 && bArr[0] == 67 && bArr[1] == 72) {
            return (bArr[2] == 84 || bArr[2] == 87) && bArr[3] == 49;
        }
        return false;
    }

    public static void enqueue(Vector vector, Object obj) {
        CommAlert commAlert = (CommAlert) obj;
        if (chief(commAlert)) {
            long j = commAlert.timeOn;
            if (j <= 0) {
                return;
            }
            synchronized (deadlines) {
                deadlines.put(commAlert, Long.valueOf(SystemClock.elapsedRealtime() + j));
            }
        }
        vector.addElement(obj);
    }

    public static int available(Vector vector) {
        int size;
        synchronized (vector) {
            while (!vector.isEmpty() && !visible((CommAlert) vector.elementAt(0))) {
                vector.removeElementAt(0);
            }
            size = vector.size();
        }
        return size;
    }

    public static boolean visible(CommAlert commAlert) {
        Long l;
        if (!chief(commAlert)) {
            return true;
        }
        synchronized (deadlines) {
            l = deadlines.get(commAlert);
        }
        if (l != null && SystemClock.elapsedRealtime() < l.longValue()) {
            return true;
        }
        if (commAlert.gameworld.commAlert == commAlert) {
            commAlert.gameworld.commAlertOn = false;
        }
        return false;
    }

    private ChiefPopupDeadline() {
    }
}
