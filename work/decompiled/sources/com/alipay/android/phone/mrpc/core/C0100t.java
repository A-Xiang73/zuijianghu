package com.alipay.android.phone.mrpc.core;

import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;

/* renamed from: com.alipay.android.phone.mrpc.core.t */
/* loaded from: classes.dex */
final class C0100t extends FutureTask<C0076ab> {

    /* renamed from: a */
    final /* synthetic */ CallableC0104x f85a;

    /* renamed from: b */
    final /* synthetic */ C0099s f86b;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    C0100t(C0099s c0099s, Callable callable, CallableC0104x callableC0104x) {
        super(callable);
        this.f86b = c0099s;
        this.f85a = callableC0104x;
    }

    @Override // java.util.concurrent.FutureTask
    protected final void done() {
        C0102v m102a = this.f85a.m102a();
        if (m102a.m22a() == null) {
            super.done();
            return;
        }
        try {
            get();
            if (isCancelled() || m102a.f24f) {
                m102a.f24f = true;
                if (isCancelled() && isDone()) {
                    return;
                }
                cancel(false);
            }
        } catch (InterruptedException e) {
            new StringBuilder().append(e);
        } catch (CancellationException e2) {
            m102a.f24f = true;
        } catch (ExecutionException e3) {
            if (e3.getCause() == null || !(e3.getCause() instanceof C0068a)) {
                new StringBuilder().append(e3);
                return;
            }
            C0068a c0068a = (C0068a) e3.getCause();
            c0068a.m15a();
            c0068a.m16b();
        } catch (Throwable th) {
            throw new RuntimeException("An error occured while executing http request", th);
        }
    }
}
