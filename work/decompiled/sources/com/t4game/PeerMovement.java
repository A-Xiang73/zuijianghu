package com.t4game;

import android.os.SystemClock;
import java.util.Enumeration;

/* loaded from: classes.dex */
public final class PeerMovement {
    public static final int INTERPOLATION_MS = 200;
    public static final int MAX_SAMPLES = 8;
    public static final int REPORT_INTERVAL_MS = 200;
    private static final int WALK_GAP_GRACE_MS = 100;
    private static long batch;
    public static long blockedResets;
    public static long gapResets;
    public static long mergedSamples;
    private static long order;
    public static long overflowResets;
    public static long teleportResets;

    private PeerMovement() {
    }

    public static final class Track {
        int count;
        int dirX;
        int dirY;
        long lastBatch;
        long lastOrder;
        boolean moving;
        GScene scene;
        boolean stopConfirmed;

        /* renamed from: x */
        int f1603x;

        /* renamed from: y */
        int f1605y;
        final long[] times = new long[8];

        /* renamed from: xs */
        final int[] f1604xs = new int[8];

        /* renamed from: ys */
        final int[] f1606ys = new int[8];
        int depthX = Integer.MIN_VALUE;
        int depthY = Integer.MIN_VALUE;
        long sampledAt = Long.MIN_VALUE;

        Track(GScene gScene) {
            this.scene = gScene;
        }

        void append(long j, int i, int i2) {
            this.times[this.count] = j;
            this.f1604xs[this.count] = i;
            this.f1606ys[this.count] = i2;
            this.count++;
            this.sampledAt = Long.MIN_VALUE;
        }

        void reset(long j, int i, int i2) {
            this.count = 0;
            append(j, i, i2);
            this.f1603x = i;
            this.f1605y = i2;
            this.moving = false;
            this.stopConfirmed = true;
        }

        void sample(long j) {
            boolean z;
            if (this.sampledAt == j) {
                return;
            }
            this.sampledAt = j;
            long j2 = j - 200;
            while (true) {
                z = true;
                if (this.count <= 2 || this.times[1] > j2) {
                    break;
                }
                for (int i = 1; i < this.count; i++) {
                    int i2 = i - 1;
                    this.times[i2] = this.times[i];
                    this.f1604xs[i2] = this.f1604xs[i];
                    this.f1606ys[i2] = this.f1606ys[i];
                }
                this.count--;
            }
            boolean z2 = false;
            this.f1603x = this.f1604xs[0];
            this.f1605y = this.f1606ys[0];
            this.moving = false;
            this.dirX = 0;
            this.dirY = 0;
            if (j2 < this.times[0]) {
                if (this.count > 1 && (this.f1604xs[1] != this.f1603x || this.f1606ys[1] != this.f1605y)) {
                    z2 = true;
                }
                this.moving = z2;
                if (this.count > 1) {
                    this.dirX = this.f1604xs[1] - this.f1603x;
                    this.dirY = this.f1606ys[1] - this.f1605y;
                    return;
                }
                return;
            }
            for (int i3 = 1; i3 < this.count; i3++) {
                if (j2 < this.times[i3]) {
                    int i4 = i3 - 1;
                    long j3 = this.times[i3] - this.times[i4];
                    long j4 = j2 - this.times[i4];
                    this.f1603x = this.f1604xs[i4] + ((int) (((this.f1604xs[i3] - this.f1604xs[i4]) * j4) / j3));
                    this.f1605y = this.f1606ys[i4] + ((int) (((this.f1606ys[i3] - this.f1606ys[i4]) * j4) / j3));
                    if (this.f1604xs[i3] == this.f1604xs[i4] && this.f1606ys[i3] == this.f1606ys[i4]) {
                        z = false;
                    }
                    this.moving = z;
                    this.dirX = this.f1604xs[i3] - this.f1604xs[i4];
                    this.dirY = this.f1606ys[i3] - this.f1606ys[i4];
                    return;
                }
                this.f1603x = this.f1604xs[i3];
                this.f1605y = this.f1606ys[i3];
            }
        }
    }

    public static void beginBatch() {
        batch++;
    }

    public static void onMessage(int i) {
        if (i != 133) {
            order++;
        }
    }

    public static void reset(GBaseSprite gBaseSprite) {
        gBaseSprite.peerMovement = null;
        order++;
    }

    private static boolean remote(GBaseSprite gBaseSprite) {
        return (gBaseSprite instanceof GUser) && !((GUser) gBaseSprite).isMainHero;
    }

    private static Track active(GBaseSprite gBaseSprite) {
        Track track = gBaseSprite.peerMovement;
        if (track != null && (!remote(gBaseSprite) || gBaseSprite.controlType != 0 || gBaseSprite.actionType == 2 || track.scene != gBaseSprite.scene)) {
            reset(gBaseSprite);
            return null;
        }
        return track;
    }

    private static boolean blocked(GUser gUser, int i, int i2, int i3, int i4) {
        int i5 = i3 - i;
        int i6 = i4 - i2;
        int max = Math.max(Math.abs(i5), Math.abs(i6));
        if (max > 256) {
            return true;
        }
        for (int i7 = 1; i7 <= max; i7++) {
            long j = i7;
            long j2 = max;
            if (gUser.hitTest(((int) ((i5 * j) / j2)) + i, ((int) ((i6 * j) / j2)) + i2) != 0) {
                return true;
            }
        }
        return false;
    }

    /* JADX WARN: Removed duplicated region for block: B:31:0x0074  */
    /* JADX WARN: Removed duplicated region for block: B:33:0x007e  */
    /* JADX WARN: Removed duplicated region for block: B:36:0x00cf  */
    /* JADX WARN: Removed duplicated region for block: B:44:0x00fa A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:49:0x0107 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:54:0x0113 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:59:0x017c A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:63:0x018e  */
    /* JADX WARN: Removed duplicated region for block: B:72:0x0163  */
    /* JADX WARN: Removed duplicated region for block: B:74:0x016b  */
    /* JADX WARN: Removed duplicated region for block: B:76:0x0172  */
    /* JADX WARN: Removed duplicated region for block: B:82:0x00d1  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static boolean accept(com.t4game.GUser r26, int r27, int r28) {
        /*
            Method dump skipped, instructions count: 443
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.t4game.PeerMovement.accept(com.t4game.GUser, int, int):boolean");
    }

    public static void logic(GBaseSprite gBaseSprite) {
        Track active = active(gBaseSprite);
        if (active == null) {
            return;
        }
        if ((gBaseSprite.actionType == 0 || gBaseSprite.actionType == 1) && gBaseSprite.actionId < 4) {
            long elapsedRealtime = SystemClock.elapsedRealtime();
            active.sample(elapsedRealtime);
            if (active.moving) {
                byte faceDirection = Util.getFaceDirection(active.dirX, active.dirY);
                gBaseSprite.setActType((byte) 1);
                gBaseSprite.setAction((byte) 3, faceDirection);
            } else if (gBaseSprite.actionType == 1) {
                if (gBaseSprite.actionId == 3 && !active.stopConfirmed && elapsedRealtime - active.times[active.count - 1] < 300) {
                    return;
                }
                gBaseSprite.setActType((byte) 0);
                gBaseSprite.setAction((byte) 0, gBaseSprite.dir);
            }
        }
    }

    public static boolean move(GBaseSprite gBaseSprite) {
        Track active = active(gBaseSprite);
        if (active == null) {
            return false;
        }
        active.sample(SystemClock.elapsedRealtime());
        gBaseSprite.moved = active.moving;
        return true;
    }

    public static int visualX(GMapObject gMapObject) {
        Track active;
        if (!(gMapObject instanceof GBaseSprite) || (active = active((GBaseSprite) gMapObject)) == null) {
            return gMapObject.mapX + LocalMotion.offsetX(gMapObject);
        }
        active.sample(FrameClock.now());
        return active.f1603x;
    }

    public static int visualY(GMapObject gMapObject) {
        Track active;
        if (!(gMapObject instanceof GBaseSprite) || (active = active((GBaseSprite) gMapObject)) == null) {
            return gMapObject.mapY + LocalMotion.offsetY(gMapObject);
        }
        active.sample(FrameClock.now());
        return active.f1605y;
    }

    public static int boundX1(GMapObject gMapObject) {
        return (gMapObject.boundX1 + visualX(gMapObject)) - gMapObject.mapX;
    }

    public static int boundX2(GMapObject gMapObject) {
        return (gMapObject.boundX2 + visualX(gMapObject)) - gMapObject.mapX;
    }

    public static int boundY1(GMapObject gMapObject) {
        return (gMapObject.boundY1 + visualY(gMapObject)) - gMapObject.mapY;
    }

    public static int boundY2(GMapObject gMapObject) {
        return (gMapObject.boundY2 + visualY(gMapObject)) - gMapObject.mapY;
    }

    public static boolean drawHitMove(GSprite gSprite) {
        if (FrameClock.isLogicFrame()) {
            gSprite.peerDrawHitMove = gSprite.hitMove;
        }
        return gSprite.peerDrawHitMove;
    }

    public static void prepareDepth(GScene gScene) {
        boolean z;
        GUser gUser;
        Track active;
        if (!FrameClock.isLogicFrame() || gScene.objheads == null || gScene.users == null) {
            return;
        }
        long elapsedRealtime = SystemClock.elapsedRealtime();
        Enumeration elements = gScene.users.elements();
        int i = 0;
        while (elements.hasMoreElements()) {
            Object nextElement = elements.nextElement();
            if ((nextElement instanceof GUser) && (active = active((gUser = (GUser) nextElement))) != null && gUser.visible) {
                active.sample(elapsedRealtime);
                if (active.depthX != active.f1603x || active.depthY != active.f1605y) {
                    active.depthX = active.f1603x;
                    active.depthY = active.f1605y;
                    if (gUser.layer >= 0 && gUser.layer < gScene.objheads.length) {
                        i |= 1 << gUser.layer;
                    }
                }
            }
        }
        for (int i2 = 0; i2 < gScene.objheads.length; i2++) {
            if (((1 << i2) & i) != 0) {
                for (GMapObject gMapObject = gScene.objheads[i2]; gMapObject != null && gMapObject.next != null; gMapObject = gMapObject.next) {
                    if (compareDepth(gMapObject, gMapObject.next) > 0) {
                        z = false;
                        break;
                    }
                }
                z = true;
                if (!z) {
                    sortDepth(gScene, i2);
                }
            }
        }
    }

    private static int depthX(GMapObject gMapObject) {
        Track active = gMapObject instanceof GBaseSprite ? active((GBaseSprite) gMapObject) : null;
        return active == null ? gMapObject.mapX : active.f1603x;
    }

    private static int depthY(GMapObject gMapObject) {
        Track active = gMapObject instanceof GBaseSprite ? active((GBaseSprite) gMapObject) : null;
        return active == null ? gMapObject.mapY : active.f1605y;
    }

    private static int compareDepth(GMapObject gMapObject, GMapObject gMapObject2) {
        int depthY = depthY(gMapObject) - depthY(gMapObject2);
        return depthY != 0 ? depthY : depthX(gMapObject) - depthX(gMapObject2);
    }

    private static void sortDepth(GScene gScene, int i) {
        GMapObject gMapObject;
        int i2;
        int i3;
        GMapObject gMapObject2 = gScene.objheads[i];
        int i4 = 1;
        while (true) {
            GMapObject gMapObject3 = null;
            GMapObject gMapObject4 = null;
            int i5 = 0;
            while (gMapObject2 != null) {
                int i6 = i5 + 1;
                GMapObject gMapObject5 = gMapObject2;
                int i7 = 0;
                for (int i8 = 0; i8 < i4 && gMapObject5 != null; i8++) {
                    i7++;
                    gMapObject5 = gMapObject5.next;
                }
                GMapObject gMapObject6 = gMapObject4;
                GMapObject gMapObject7 = gMapObject3;
                GMapObject gMapObject8 = gMapObject2;
                gMapObject2 = gMapObject5;
                int i9 = i4;
                while (true) {
                    if (i7 > 0 || (i9 > 0 && gMapObject2 != null)) {
                        if (i7 == 0) {
                            int i10 = i9 - 1;
                            gMapObject = gMapObject2;
                            gMapObject2 = gMapObject2.next;
                            i2 = i7;
                            i3 = i10;
                        } else if (i9 == 0 || gMapObject2 == null || compareDepth(gMapObject8, gMapObject2) <= 0) {
                            int i11 = i9;
                            gMapObject = gMapObject8;
                            gMapObject8 = gMapObject8.next;
                            i2 = i7 - 1;
                            i3 = i11;
                        } else {
                            int i12 = i9 - 1;
                            gMapObject = gMapObject2;
                            gMapObject2 = gMapObject2.next;
                            i2 = i7;
                            i3 = i12;
                        }
                        gMapObject.pre = gMapObject6;
                        if (gMapObject6 != null) {
                            gMapObject6.next = gMapObject;
                        } else {
                            gMapObject7 = gMapObject;
                        }
                        gMapObject6 = gMapObject;
                        i9 = i3;
                        i7 = i2;
                    }
                }
                gMapObject3 = gMapObject7;
                gMapObject4 = gMapObject6;
                i5 = i6;
            }
            gMapObject4.next = null;
            if (i5 <= 1) {
                gScene.objheads[i] = gMapObject3;
                gScene.objends[i] = gMapObject4;
                return;
            } else {
                i4 *= 2;
                gMapObject2 = gMapObject3;
            }
        }
    }
}
