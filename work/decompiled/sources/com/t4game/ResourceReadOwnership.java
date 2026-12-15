package com.t4game;

import com.t4game.mmorpg.dreamgame.Constants;
import java.util.Hashtable;

/* loaded from: classes.dex */
public final class ResourceReadOwnership {
    private ResourceReadOwnership() {
    }

    public static void enqueue(GBaseData gBaseData) {
        synchronized (GDataManager.readResV) {
            ResourceReadTask resourceReadTask = gBaseData.resourceReadTask;
            if (resourceReadTask != null && resourceReadTask.preparing && !resourceReadTask.recycle) {
                resourceReadTask.queued = true;
            } else if (resourceReadTask == null && !GDataManager.readResV.contains(gBaseData)) {
                GDataManager.readResV.addElement(gBaseData);
            }
        }
    }

    static ResourceReadTask claim() {
        synchronized (GDataManager.readResV) {
            while (!GDataManager.readResV.isEmpty()) {
                GBaseData gBaseData = (GBaseData) GDataManager.readResV.elementAt(0);
                GDataManager.readResV.removeElementAt(0);
                if (gBaseData.resourceReadTask == null) {
                    ResourceReadTask resourceReadTask = new ResourceReadTask(gBaseData, false);
                    gBaseData.resourceReadTask = resourceReadTask;
                    return resourceReadTask;
                }
            }
            return null;
        }
    }

    public static boolean cancelPending(GBaseData gBaseData) {
        boolean z;
        synchronized (GDataManager.readResV) {
            z = GDataManager.readResV.removeElement(gBaseData) || gBaseData.resourceReadTask != null;
        }
        return z;
    }

    static void finish(ResourceReadTask resourceReadTask) {
        synchronized (GDataManager.readResV) {
            if (!resourceReadTask.finished && resourceReadTask.data.resourceReadTask == resourceReadTask) {
                resourceReadTask.finished = true;
                resourceReadTask.data.resourceReadTask = null;
                if (resourceReadTask.recycle) {
                    GDataManager.putToPool(resourceReadTask.data);
                } else if (resourceReadTask.queued) {
                    enqueue(resourceReadTask.data);
                }
            }
        }
    }

    public static AbstractPoolObject getFromPool(byte b) {
        AbstractPoolObject ownedGetFromPool;
        synchronized (GDataManager.readResV) {
            ownedGetFromPool = GDataManager.ownedGetFromPool(b);
        }
        return ownedGetFromPool;
    }

    public static void putToPool(AbstractPoolObject abstractPoolObject) {
        synchronized (GDataManager.readResV) {
            if (abstractPoolObject instanceof GBaseData) {
                GBaseData gBaseData = (GBaseData) abstractPoolObject;
                GDataManager.readResV.removeElement(gBaseData);
                ResourceReadTask resourceReadTask = gBaseData.resourceReadTask;
                if (resourceReadTask != null) {
                    resourceReadTask.recycle = true;
                    return;
                }
            }
            GDataManager.ownedPutToPool(abstractPoolObject);
        }
    }

    public static GBaseData releaseObjectData(byte b, String str) {
        GBaseData ownedReleaseObjectData;
        synchronized (GDataManager.readResV) {
            ownedReleaseObjectData = GDataManager.ownedReleaseObjectData(b, str);
        }
        return ownedReleaseObjectData;
    }

    public static void releaseDelayLink() {
        synchronized (GDataManager.readResV) {
            GDataManager.ownedReleaseDelayLink();
        }
    }

    public static void releasePools() {
        synchronized (GDataManager.readResV) {
            GDataManager.ownedReleasePools();
        }
    }

    public static GBaseData getObjectData(byte b, String str, boolean z) {
        GBaseData gBaseData;
        ResourceReadTask resourceReadTask;
        boolean z2;
        if (b != GDataManager.DATATYPE_IMAGE && b != GDataManager.DATATYPE_OBJECT) {
            return GDataManager.ownedGetObjectData(b, str, z);
        }
        synchronized (GDataManager.readResV) {
            Hashtable hashtable = GDataManager.objectDatas[b];
            if (hashtable == null) {
                Hashtable[] hashtableArr = GDataManager.objectDatas;
                Hashtable hashtable2 = new Hashtable();
                hashtableArr[b] = hashtable2;
                hashtable = hashtable2;
            }
            gBaseData = (GBaseData) hashtable.get(str);
            if (gBaseData == null) {
                gBaseData = (GBaseData) GDataManager.getFromPool(b == GDataManager.DATATYPE_OBJECT ? (byte) 8 : (byte) 7);
                gBaseData.setId(str);
                if (b == GDataManager.DATATYPE_IMAGE) {
                    gBaseData.isDelayRelease = true;
                }
                gBaseData.refCount = (short) 1;
                resourceReadTask = new ResourceReadTask(gBaseData, true);
                gBaseData.resourceReadTask = resourceReadTask;
                hashtable.put(str, gBaseData);
            } else {
                if (gBaseData.refCount <= 0) {
                    GDataManager.ownedRemoveFromLink(gBaseData);
                }
                gBaseData.refCount = (short) (gBaseData.refCount + 1);
                resourceReadTask = null;
            }
        }
        if (resourceReadTask != null) {
            try {
                boolean initObjectData = GDataManager.initObjectData(gBaseData, z);
                synchronized (GDataManager.readResV) {
                    if (!initObjectData) {
                        if (!resourceReadTask.recycle) {
                            gBaseData.state = (byte) 2;
                            gBaseData.isDelayRelease = false;
                            GDataManager.releaseObjectData(b, str);
                        }
                    }
                    z2 = resourceReadTask.recycle;
                    finish(resourceReadTask);
                }
                if (!initObjectData || z2) {
                    return null;
                }
            } catch (Throwable th) {
                synchronized (GDataManager.readResV) {
                    if (!resourceReadTask.recycle) {
                        gBaseData.state = (byte) 2;
                        gBaseData.isDelayRelease = false;
                        GDataManager.releaseObjectData(b, str);
                    }
                    boolean z3 = resourceReadTask.recycle;
                    finish(resourceReadTask);
                    throw th;
                }
            }
        }
        return gBaseData;
    }

    public static boolean loadJar(GBaseData gBaseData) {
        if (ownsPreparation(gBaseData)) {
            return gBaseData.initFromJar();
        }
        ResourceReadTask claimDirect = claimDirect(gBaseData);
        if (claimDirect == null) {
            return true;
        }
        try {
            return gBaseData.initFromJar();
        } finally {
            finish(claimDirect);
        }
    }

    public static boolean loadBytes(GBaseData gBaseData, byte[] bArr) {
        if (ownsPreparation(gBaseData)) {
            return gBaseData.initFromBytes(bArr);
        }
        ResourceReadTask claimDirect = claimDirect(gBaseData);
        if (claimDirect == null) {
            return true;
        }
        try {
            return gBaseData.initFromBytes(bArr);
        } finally {
            finish(claimDirect);
        }
    }

    private static ResourceReadTask claimDirect(GBaseData gBaseData) {
        synchronized (GDataManager.readResV) {
            if (gBaseData.resourceReadTask != null) {
                return null;
            }
            GDataManager.readResV.removeElement(gBaseData);
            ResourceReadTask resourceReadTask = new ResourceReadTask(gBaseData, false);
            gBaseData.resourceReadTask = resourceReadTask;
            return resourceReadTask;
        }
    }

    private static boolean ownsPreparation(GBaseData gBaseData) {
        boolean z;
        synchronized (GDataManager.readResV) {
            ResourceReadTask resourceReadTask = gBaseData.resourceReadTask;
            z = resourceReadTask != null && resourceReadTask.preparing && resourceReadTask.owner == Thread.currentThread();
        }
        return z;
    }

    public static boolean isCancelled(GBaseData gBaseData) {
        boolean z;
        synchronized (GDataManager.readResV) {
            z = gBaseData.resourceReadTask != null && gBaseData.resourceReadTask.recycle;
        }
        return z;
    }

    static void decode(ResourceReadTask resourceReadTask) {
        try {
            try {
                GBaseData gBaseData = resourceReadTask.data;
                DataIndexInfo dataIndexInfo = GDataManager.getDataIndexInfo(gBaseData.type, gBaseData.f1543id);
                if ((dataIndexInfo.flag & Constants.REWARD_TYPE_GOODCOIN) != 0) {
                    gBaseData.initFromJar();
                } else {
                    byte[] bArr = dataIndexInfo.bufferedData;
                    if (bArr == null) {
                        bArr = GDataManager.getDataFromRS(gBaseData.type, gBaseData.f1543id);
                    }
                    if (bArr != null) {
                        gBaseData.initFromBytes(bArr);
                    } else {
                        gBaseData.state = (byte) 2;
                    }
                }
            } catch (Exception e) {
                resourceReadTask.data.state = (byte) 2;
                e.printStackTrace();
            }
        } finally {
            finish(resourceReadTask);
        }
    }
}
