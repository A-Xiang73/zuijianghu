package com.igexin.p016a.p027d.p028a.p029a.p038i;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.util.DisplayMetrics;
import android.view.KeyEvent;
import android.view.Menu;
import android.widget.ImageView;
import com.igexin.p016a.p018b.p019a.C0282f;
import com.igexin.p016a.p018b.p021b.C0300e;
import com.igexin.p016a.p018b.p025f.AbstractC0341a;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0374b;
import com.igexin.p016a.p027d.p028a.p029a.p031b.C0377e;
import com.igexin.p016a.p027d.p028a.p029a.p032c.C0387f;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.io.FileInputStream;
import java.io.FileNotFoundException;

/* renamed from: com.igexin.a.d.a.a.i.a */
/* loaded from: classes.dex */
public class C0401a extends AbstractC0341a {

    /* renamed from: d */
    private Dialog f1010d;

    /* renamed from: e */
    private C0300e f1011e;

    /* renamed from: f */
    private C0377e f1012f;

    /* renamed from: g */
    private String f1013g;

    /* renamed from: h */
    private String f1014h;

    /* renamed from: i */
    private boolean f1015i = true;

    public C0401a(C0300e c0300e, C0377e c0377e) {
        this.f1011e = c0300e;
        this.f1012f = c0377e;
        m1004a((Long) 11111111L);
        m1005a(c0300e.m858d());
    }

    /* renamed from: j */
    private void m1207j() {
        String m1108d = this.f1012f.m1108d();
        String m1110e = this.f1012f.m1110e();
        String m1116h = this.f1012f.m1116h();
        this.f1013g = this.f1011e.m858d();
        this.f1014h = this.f1011e.m851b();
        AlertDialog.Builder message = new AlertDialog.Builder(this.f806b).setTitle(m1108d).setMessage(m1208b(m1110e));
        if (m1116h != null) {
            ImageView imageView = new ImageView(this.f806b);
            FileInputStream fileInputStream = null;
            try {
                fileInputStream = new FileInputStream(m1116h);
            } catch (FileNotFoundException e) {
            }
            Bitmap decodeStream = fileInputStream != null ? BitmapFactory.decodeStream(fileInputStream) : null;
            if (decodeStream != null) {
                double height = ((C0387f.f972b / 800.0d) * 350.0d) / decodeStream.getHeight();
                double width = ((C0387f.f973c / 480.0d) * 350.0d) / decodeStream.getWidth();
                float f = (height < 1.0d || width < 1.0d) ? (height < 1.0d || width >= 1.0d) ? (height >= 1.0d || width < 1.0d) ? (height >= 1.0d || width >= 1.0d) ? 0.0f : height > width ? (float) width : (float) height : (float) height : (float) width : 1.0f;
                Matrix matrix = new Matrix();
                matrix.postScale(f, f);
                imageView.setImageBitmap(Bitmap.createBitmap(decodeStream, 0, 0, decodeStream.getWidth(), decodeStream.getHeight(), matrix, true));
                imageView.setMaxHeight(0);
                imageView.setMinimumHeight(0);
                message.setView(imageView);
            }
        }
        if (this.f1012f.m1112f() != null) {
            if (this.f1012f.m1112f().size() >= 1) {
                message.setPositiveButton(m1209c(((C0374b) this.f1012f.m1112f().get(0)).m1094a()), new DialogInterfaceOnClickListenerC0402b(this));
            }
            if (this.f1012f.m1112f().size() >= 2) {
                message.setNeutralButton(m1209c(((C0374b) this.f1012f.m1112f().get(1)).m1094a()), new DialogInterfaceOnClickListenerC0403c(this));
            }
            if (this.f1012f.m1112f().size() >= 3) {
                message.setNegativeButton(m1209c(((C0374b) this.f1012f.m1112f().get(2)).m1094a()), new DialogInterfaceOnClickListenerC0404d(this));
            }
        }
        this.f1010d = message.create();
        this.f1010d.show();
        this.f1010d.setOnKeyListener(new DialogInterfaceOnKeyListenerC0405e(this));
    }

    @Override // com.igexin.p016a.p018b.p025f.AbstractC0341a
    /* renamed from: a */
    public void mo1003a(Configuration configuration) {
        DisplayMetrics displayMetrics = this.f806b.getResources().getDisplayMetrics();
        C0387f.f972b = displayMetrics.heightPixels;
        C0387f.f973c = displayMetrics.widthPixels;
    }

    @Override // com.igexin.p016a.p018b.p025f.AbstractC0341a
    /* renamed from: a */
    public boolean mo1006a(int i, KeyEvent keyEvent) {
        if (i != 4) {
            return false;
        }
        if (!this.f1012f.m814c().equals("")) {
            C0282f.m743a().m769a(this.f1013g, this.f1014h, this.f1012f.m814c());
        }
        return true;
    }

    @Override // com.igexin.p016a.p018b.p025f.AbstractC0341a
    /* renamed from: a */
    public boolean mo1007a(Menu menu) {
        return false;
    }

    /* renamed from: b */
    public String m1208b(String str) {
        return str.length() > 256 ? str.substring(0, MessageCommands.GANG_UPDATE_BULLETIN_MESSAGE) + "..." : str;
    }

    /* renamed from: c */
    public String m1209c(String str) {
        return str.length() > 20 ? str.substring(0, 18) + "..." : str;
    }

    @Override // com.igexin.p016a.p018b.p025f.AbstractC0341a
    /* renamed from: c */
    public void mo1009c() {
        DisplayMetrics displayMetrics = this.f806b.getResources().getDisplayMetrics();
        C0387f.f972b = displayMetrics.heightPixels;
        C0387f.f973c = displayMetrics.widthPixels;
        m1207j();
    }

    @Override // com.igexin.p016a.p018b.p025f.AbstractC0341a
    /* renamed from: d */
    public void mo1010d() {
    }

    @Override // com.igexin.p016a.p018b.p025f.AbstractC0341a
    /* renamed from: e */
    public void mo1011e() {
    }

    @Override // com.igexin.p016a.p018b.p025f.AbstractC0341a
    /* renamed from: f */
    public void mo1012f() {
        if (this.f1015i) {
            C0282f.m743a().m769a(this.f1013g, this.f1014h, this.f1012f.m814c());
        }
    }

    @Override // com.igexin.p016a.p018b.p025f.AbstractC0341a
    /* renamed from: g */
    public void mo1013g() {
    }

    @Override // com.igexin.p016a.p018b.p025f.AbstractC0341a
    /* renamed from: h */
    public void mo1014h() {
        if (this.f1010d != null) {
            this.f1010d.dismiss();
        }
    }

    @Override // com.igexin.p016a.p018b.p025f.AbstractC0341a
    /* renamed from: i */
    public void mo1015i() {
        this.f806b.finish();
    }
}
