package com.igexin.p016a.p027d.p028a.p029a.p032c;

import java.io.File;
import java.io.FileFilter;

/* renamed from: com.igexin.a.d.a.a.c.d */
/* loaded from: classes.dex */
class C0385d implements FileFilter {

    /* renamed from: a */
    long f967a = System.currentTimeMillis();

    /* renamed from: b */
    long f968b = 604800000;

    /* renamed from: c */
    final /* synthetic */ C0384c f969c;

    C0385d(C0384c c0384c) {
        this.f969c = c0384c;
    }

    @Override // java.io.FileFilter
    public boolean accept(File file) {
        return this.f967a - file.lastModified() >= this.f968b;
    }
}
