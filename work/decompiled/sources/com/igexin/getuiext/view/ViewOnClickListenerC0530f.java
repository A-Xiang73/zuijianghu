package com.igexin.getuiext.view;

import android.graphics.BitmapFactory;
import android.view.View;
import java.io.IOException;

/* renamed from: com.igexin.getuiext.view.f */
/* loaded from: classes.dex */
final class ViewOnClickListenerC0530f implements View.OnClickListener {
    ViewOnClickListenerC0530f() {
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        try {
            if (GetuiExtDialogView.f1434a) {
                GetuiExtDialogView.clickListLinearLayout.setVisibility(8);
                GetuiExtDialogView.clickDownImageView.setImageBitmap(BitmapFactory.decodeStream(GetuiExtDialogView.context.getAssets().open("inc_click_down.png")));
                GetuiExtDialogView.f1434a = false;
            } else {
                GetuiExtDialogView.clickListLinearLayout.setVisibility(0);
                GetuiExtDialogView.clickDownImageView.setImageBitmap(BitmapFactory.decodeStream(GetuiExtDialogView.context.getAssets().open("inc_click_up.png")));
                GetuiExtDialogView.f1434a = true;
            }
        } catch (IOException e) {
        }
    }
}
