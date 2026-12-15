package com.t4game;

import android.os.SystemClock;

/* loaded from: classes.dex */
public final class FrameClock {
    private static boolean cadence;
    private static boolean hasRenderEpoch;
    private static boolean inFrame;
    private static int logicEpoch;
    private static long renderEpoch;
    private static long renderNow;
    private static long renderSlot;
    private static volatile int resetEpoch;
    private static long token;
    private static volatile boolean foreground = true;
    private static int consumedEpoch = -1;
    private static boolean logicFrame = true;

    private FrameClock() {
    }

    public static long elapsed() {
        return SystemClock.elapsedRealtime();
    }

    public static long now() {
        return inFrame ? renderNow : elapsed();
    }

    public static long frameToken() {
        return token;
    }

    public static boolean isLogicFrame() {
        return logicFrame;
    }

    public static boolean isForeground() {
        return foreground;
    }

    private static long renderDeadline(long j) {
        return renderEpoch + (((j * 100) + 5) / 6);
    }

    public static void leaveCadence() {
        cadence = false;
        hasRenderEpoch = false;
    }

    public static void alignLogicDraw(Object obj, long j, boolean z) throws InterruptedException {
        if (!z || !foreground || logicEpoch != resetEpoch) {
            leaveCadence();
            return;
        }
        cadence = true;
        if (hasRenderEpoch) {
            long j2 = j + 100;
            while (foreground && logicEpoch == resetEpoch) {
                long renderDeadline = renderDeadline(renderSlot);
                long elapsed = elapsed();
                if (renderDeadline >= j2 || renderDeadline <= elapsed || elapsed >= j2) {
                    return;
                }
                synchronized (obj) {
                    obj.wait(renderDeadline - elapsed);
                }
            }
            leaveCadence();
        }
    }

    public static void beginFrame(boolean z) {
        renderNow = elapsed();
        token++;
        logicFrame = z;
        inFrame = true;
        if (cadence) {
            if (!hasRenderEpoch) {
                renderEpoch = renderNow;
                renderSlot = 1L;
                hasRenderEpoch = true;
            } else {
                long j = ((renderNow - renderEpoch) * 6) / 100;
                if (j < renderSlot) {
                    j = renderSlot;
                }
                renderSlot = j + 1;
            }
            while (renderDeadline(renderSlot) - renderNow < 8) {
                renderSlot++;
            }
        }
    }

    public static void endFrame() {
        inFrame = false;
        logicFrame = true;
    }

    public static void onBackground() {
        foreground = false;
        resetEpoch++;
    }

    public static void onForeground() {
        resetEpoch++;
        foreground = true;
    }

    public static boolean startLogic(long j) {
        logicEpoch = resetEpoch;
        if (consumedEpoch == logicEpoch) {
            return false;
        }
        consumedEpoch = logicEpoch;
        leaveCadence();
        return true;
    }

    public static int finishLogic(long j) {
        if (logicEpoch != resetEpoch) {
            return 100;
        }
        long elapsed = elapsed() - j;
        if (elapsed < 1) {
            return 1;
        }
        return elapsed > 2147483647L ? MathFP.MAX_VALUE : (int) elapsed;
    }

    public static long nextWakeAt(long j) {
        long j2 = j + 100;
        if (!cadence || !hasRenderEpoch || !foreground || logicEpoch != resetEpoch) {
            return j2;
        }
        long renderDeadline = renderDeadline(renderSlot);
        return renderDeadline < j2 ? renderDeadline : j2;
    }

    public static boolean canRenderExtra(long j, long j2) {
        if (cadence && hasRenderEpoch && foreground && logicEpoch == resetEpoch && j2 < j + 100) {
            return j2 >= renderDeadline(renderSlot);
        }
        if (!foreground || logicEpoch != resetEpoch) {
            leaveCadence();
        }
        return false;
    }

    public static long nextFrameAt(long j, int i) {
        return j + (((i * 100) + 5) / 6);
    }

    public static boolean shouldRender(long j, int i, long j2) {
        if (!foreground || logicEpoch != resetEpoch || i < 1 || i > 5) {
            return false;
        }
        long nextFrameAt = nextFrameAt(j, i);
        return j2 >= nextFrameAt && j2 - nextFrameAt < 8 && j2 < nextFrameAt(j, 6);
    }
}
