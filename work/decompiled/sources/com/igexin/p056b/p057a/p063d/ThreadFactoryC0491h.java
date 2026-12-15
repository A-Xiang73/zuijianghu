package com.igexin.p056b.p057a.p063d;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/* renamed from: com.igexin.b.a.d.h */
/* loaded from: classes.dex */
final class ThreadFactoryC0491h implements ThreadFactory {

    /* renamed from: a */
    final AtomicInteger f1315a = new AtomicInteger(0);

    /* renamed from: b */
    final /* synthetic */ C0489f f1316b;

    public ThreadFactoryC0491h(C0489f c0489f) {
        this.f1316b = c0489f;
    }

    @Override // java.util.concurrent.ThreadFactory
    public Thread newThread(Runnable runnable) {
        return new Thread(runnable, "TaskService-pool-" + this.f1315a.incrementAndGet());
    }
}
