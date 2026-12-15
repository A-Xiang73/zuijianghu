package com.t4game;

/* loaded from: classes.dex */
final class ResourceReadTask {
    final GBaseData data;
    boolean finished;
    final Thread owner = Thread.currentThread();
    final boolean preparing;
    boolean queued;
    boolean recycle;

    ResourceReadTask(GBaseData gBaseData, boolean z) {
        this.data = gBaseData;
        this.preparing = z;
    }
}
