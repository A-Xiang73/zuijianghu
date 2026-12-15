package com.t4game;

/* loaded from: classes.dex */
public class readResouceThread implements Runnable {
    public volatile Thread readThread = new Thread(this);

    public readResouceThread() {
        this.readThread.start();
    }

    @Override // java.lang.Runnable
    public void run() {
        Thread currentThread = Thread.currentThread();
        while (this.readThread == currentThread) {
            ResourceReadTask claim = ResourceReadOwnership.claim();
            if (claim != null) {
                ResourceReadOwnership.decode(claim);
            } else {
                synchronized (this) {
                    if (this.readThread != currentThread) {
                        return;
                    }
                    try {
                        wait(100L);
                    } catch (InterruptedException e) {
                        if (this.readThread != currentThread) {
                            return;
                        }
                    }
                }
                Thread.yield();
            }
        }
    }
}
