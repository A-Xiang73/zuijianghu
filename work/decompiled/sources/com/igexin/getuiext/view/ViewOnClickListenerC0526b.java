package com.igexin.getuiext.view;

import android.graphics.BitmapFactory;
import android.view.View;
import com.igexin.getuiext.data.C0506b;
import com.igexin.getuiext.service.GetuiExtService;
import java.io.IOException;

/* renamed from: com.igexin.getuiext.view.b */
/* loaded from: classes.dex */
final class ViewOnClickListenerC0526b implements View.OnClickListener {

    /* renamed from: a */
    final /* synthetic */ boolean f1441a;

    /* renamed from: b */
    final /* synthetic */ C0506b f1442b;

    ViewOnClickListenerC0526b(boolean z, C0506b c0506b) {
        this.f1441a = z;
        this.f1442b = c0506b;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        int i6;
        int i7;
        if (this.f1441a) {
            try {
                i5 = GetuiExtDialogView.f1440g;
                if (i5 == 1) {
                    GetuiExtDialogView.uploadImageView.setImageBitmap(BitmapFactory.decodeStream(GetuiExtDialogView.context.getAssets().open("inc_start.png")));
                    GetuiExtDialogView.uploadStatusTextView.setText("继续");
                    int unused = GetuiExtDialogView.f1440g = 2;
                    GetuiExtDialogView.pauseDownloadService(GetuiExtDialogView.downloadId, this.f1442b, true);
                } else {
                    i6 = GetuiExtDialogView.f1440g;
                    if (i6 == 2) {
                        GetuiExtDialogView.uploadImageView.setImageBitmap(BitmapFactory.decodeStream(GetuiExtDialogView.context.getAssets().open("inc_pause.png")));
                        GetuiExtDialogView.uploadStatusTextView.setText("暂停");
                        int unused2 = GetuiExtDialogView.f1440g = 1;
                        GetuiExtDialogView.continueDownloadService(GetuiExtDialogView.downloadId, this.f1442b, true);
                    } else {
                        i7 = GetuiExtDialogView.f1440g;
                        if (i7 == 3) {
                            GetuiExtDialogView.m1653b(GetuiExtDialogView.context, GetuiExtDialogView.downloadId, GetuiExtDialogView.filePath, this.f1442b, true);
                        } else {
                            GetuiExtDialogView.startOpenApp(GetuiExtDialogView.f1435b);
                        }
                    }
                }
                return;
            } catch (IOException e) {
                return;
            }
        }
        try {
            i = GetuiExtDialogView.f1440g;
            if (i == 0) {
                GetuiExtDialogView.uploadStatusTextView.setText("暂停");
                GetuiExtDialogView.uploadImageView.setImageBitmap(BitmapFactory.decodeStream(GetuiExtDialogView.context.getAssets().open("inc_pause.png")));
                int unused3 = GetuiExtDialogView.f1440g = 1;
                GetuiExtDialogView.downloadId = GetuiExtDialogView.startDownloadService(this.f1442b, false);
                if (this.f1442b != null) {
                    GetuiExtService.uploadBIData(this.f1442b, 3, true);
                }
            } else {
                i2 = GetuiExtDialogView.f1440g;
                if (i2 == 1) {
                    GetuiExtDialogView.uploadImageView.setImageBitmap(BitmapFactory.decodeStream(GetuiExtDialogView.context.getAssets().open("inc_start.png")));
                    GetuiExtDialogView.uploadStatusTextView.setText("继续");
                    int unused4 = GetuiExtDialogView.f1440g = 2;
                    GetuiExtDialogView.pauseDownloadService(GetuiExtDialogView.downloadId, this.f1442b, true);
                } else {
                    i3 = GetuiExtDialogView.f1440g;
                    if (i3 == 2) {
                        GetuiExtDialogView.uploadStatusTextView.setText("暂停");
                        GetuiExtDialogView.uploadImageView.setImageBitmap(BitmapFactory.decodeStream(GetuiExtDialogView.context.getAssets().open("inc_pause.png")));
                        int unused5 = GetuiExtDialogView.f1440g = 1;
                        GetuiExtDialogView.continueDownloadService(GetuiExtDialogView.downloadId, this.f1442b, true);
                    } else {
                        i4 = GetuiExtDialogView.f1440g;
                        if (i4 == 3) {
                            GetuiExtDialogView.m1653b(GetuiExtDialogView.context, GetuiExtDialogView.downloadId, GetuiExtDialogView.filePath, this.f1442b, true);
                        } else {
                            GetuiExtDialogView.startOpenApp(GetuiExtDialogView.f1435b);
                        }
                    }
                }
            }
        } catch (IOException e2) {
        }
    }
}
