package com.igexin.download;

import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import com.alipay.sdk.packet.AbstractC0194d;
import java.util.Locale;

/* renamed from: com.igexin.download.g */
/* loaded from: classes.dex */
public class C0500g extends Thread {

    /* renamed from: a */
    private Context f1356a;

    /* renamed from: b */
    private DownloadInfo f1357b;

    public C0500g(Context context, DownloadInfo downloadInfo) {
        this.f1356a = context;
        this.f1357b = downloadInfo;
    }

    /* renamed from: a */
    private String m1516a() {
        String str = this.f1357b.mUserAgent;
        if (str != null) {
        }
        return str == null ? "AndroidDownloadManager" : str;
    }

    /* renamed from: a */
    private String m1517a(String str) {
        try {
            String lowerCase = str.trim().toLowerCase(Locale.ENGLISH);
            int indexOf = lowerCase.indexOf(59);
            return indexOf != -1 ? lowerCase.substring(0, indexOf) : lowerCase;
        } catch (NullPointerException e) {
            return null;
        }
    }

    /* renamed from: a */
    private void m1518a(int i, boolean z, int i2, int i3, boolean z2, String str, String str2, String str3) {
        m1519b(i, z, i2, i3, z2, str, str2, str3);
    }

    /* renamed from: b */
    private void m1519b(int i, boolean z, int i2, int i3, boolean z2, String str, String str2, String str3) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("status", Integer.valueOf(i));
        contentValues.put(Downloads._DATA, str);
        if (str2 != null) {
            contentValues.put(Downloads.COLUMN_URI, str2);
        }
        contentValues.put(Downloads.COLUMN_MIME_TYPE, str3);
        contentValues.put(Downloads.COLUMN_LAST_MODIFICATION, Long.valueOf(System.currentTimeMillis()));
        contentValues.put(AbstractC0194d.f417q, Integer.valueOf((i3 << 28) + i2));
        if (!z) {
            contentValues.put("numfailed", (Integer) 0);
        } else if (z2) {
            contentValues.put("numfailed", (Integer) 1);
        } else {
            contentValues.put("numfailed", Integer.valueOf(this.f1357b.mNumFailed + 1));
        }
        this.f1356a.getContentResolver().update(ContentUris.withAppendedId(Downloads.f1337a, this.f1357b.mId), contentValues, null, null);
    }

    /*  JADX ERROR: Type inference failed
        jadx.core.utils.exceptions.JadxOverflowException: Type inference error: updates count limit reached
        	at jadx.core.utils.ErrorsCounter.addError(ErrorsCounter.java:59)
        	at jadx.core.utils.ErrorsCounter.error(ErrorsCounter.java:31)
        	at jadx.core.dex.attributes.nodes.NotificationAttrNode.addError(NotificationAttrNode.java:19)
        	at jadx.core.dex.visitors.typeinference.TypeInferenceVisitor.visit(TypeInferenceVisitor.java:77)
        */
    @Override // java.lang.Thread, java.lang.Runnable
    public void run() {
        /*
            Method dump skipped, instructions count: 7135
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.igexin.download.C0500g.run():void");
    }
}
