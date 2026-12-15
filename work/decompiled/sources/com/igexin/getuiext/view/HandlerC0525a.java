package com.igexin.getuiext.view;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Message;

/* renamed from: com.igexin.getuiext.view.a */
/* loaded from: classes.dex */
final class HandlerC0525a extends Handler {
    HandlerC0525a() {
    }

    @Override // android.os.Handler
    public void handleMessage(Message message) {
        super.handleMessage(message);
        Bitmap bitmap = (Bitmap) message.obj;
        if (bitmap == null) {
        }
        switch (message.what) {
            case 0:
                GetuiExtDialogView.logoImageView.setImageBitmap(bitmap);
                break;
            case 1:
                GetuiExtDialogView.recommendImageView1.setImageBitmap(bitmap);
                break;
            case 2:
                GetuiExtDialogView.recommendImageView2.setImageBitmap(bitmap);
                break;
            case 3:
                GetuiExtDialogView.recommendImageView3.setImageBitmap(bitmap);
                break;
            case 4:
                GetuiExtDialogView.recommendImageView4.setImageBitmap(bitmap);
                break;
        }
    }
}
