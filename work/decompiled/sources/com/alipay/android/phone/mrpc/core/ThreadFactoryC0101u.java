package com.alipay.android.phone.mrpc.core;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/* renamed from: com.alipay.android.phone.mrpc.core.u */
/* loaded from: classes.dex */
final class ThreadFactoryC0101u implements ThreadFactory {

    /* renamed from: a */
    private final AtomicInteger f87a = new AtomicInteger(1);

    ThreadFactoryC0101u() {
    }

    @Override // java.util.concurrent.ThreadFactory
    public final Thread newThread(Runnable runnable) {
        Thread thread = new Thread(runnable, "com.alipay.mobile.common.transport.http.HttpManager.HttpWorker #" + this.f87a.getAndIncrement());
        thread.setPriority(4);
        return thread;
    }
}
