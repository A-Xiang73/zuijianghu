package com.alipay.security.mobile.module.deviceinfo;

import java.io.File;
import java.io.FileFilter;
import java.util.regex.Pattern;

/* renamed from: com.alipay.security.mobile.module.deviceinfo.c */
/* loaded from: classes.dex */
final class C0248c implements FileFilter {

    /* renamed from: a */
    final /* synthetic */ C0247b f562a;

    C0248c(C0247b c0247b) {
        this.f562a = c0247b;
    }

    @Override // java.io.FileFilter
    public final boolean accept(File file) {
        return Pattern.matches("cpu[0-9]+", file.getName());
    }
}
