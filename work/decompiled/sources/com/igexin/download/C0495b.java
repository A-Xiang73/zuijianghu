package com.igexin.download;

import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/* renamed from: com.igexin.download.b */
/* loaded from: classes.dex */
final class C0495b extends SQLiteOpenHelper {

    /* renamed from: a */
    final /* synthetic */ DownloadProvider f1350a;

    /* JADX WARN: Illegal instructions before constructor call */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public C0495b(com.igexin.download.DownloadProvider r4, android.content.Context r5) {
        /*
            r3 = this;
            r3.f1350a = r4
            java.lang.String r0 = com.igexin.download.DownloadProvider.m1467a()
            r1 = 0
            r2 = 101(0x65, float:1.42E-43)
            r3.<init>(r5, r0, r1, r2)
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.igexin.download.C0495b.<init>(com.igexin.download.DownloadProvider, android.content.Context):void");
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase sQLiteDatabase) {
        this.f1350a.m1468a(sQLiteDatabase);
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) {
        if (i == 31 && i2 == 100) {
            return;
        }
        this.f1350a.m1471b(sQLiteDatabase);
        this.f1350a.m1468a(sQLiteDatabase);
    }
}
