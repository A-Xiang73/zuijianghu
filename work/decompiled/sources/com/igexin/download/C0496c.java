package com.igexin.download;

import android.database.CrossProcessCursor;
import android.database.Cursor;
import android.database.CursorWindow;
import android.database.CursorWrapper;

/* renamed from: com.igexin.download.c */
/* loaded from: classes.dex */
class C0496c extends CursorWrapper implements CrossProcessCursor {

    /* renamed from: a */
    final /* synthetic */ DownloadProvider f1351a;

    /* renamed from: b */
    private CrossProcessCursor f1352b;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public C0496c(DownloadProvider downloadProvider, Cursor cursor) {
        super(cursor);
        this.f1351a = downloadProvider;
        this.f1352b = (CrossProcessCursor) cursor;
    }

    @Override // android.database.CrossProcessCursor
    public void fillWindow(int i, CursorWindow cursorWindow) {
        this.f1352b.fillWindow(i, cursorWindow);
    }

    @Override // android.database.CrossProcessCursor
    public CursorWindow getWindow() {
        return this.f1352b.getWindow();
    }

    @Override // android.database.CrossProcessCursor
    public boolean onMove(int i, int i2) {
        return this.f1352b.onMove(i, i2);
    }
}
