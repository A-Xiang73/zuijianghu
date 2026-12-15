package com.igexin.sdk;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.Menu;
import com.igexin.p016a.p018b.p025f.AbstractC0341a;
import com.igexin.p016a.p018b.p025f.C0342b;

/* loaded from: classes.dex */
public class PushActivity extends Activity {

    /* renamed from: a */
    private Long f1457a;

    /* renamed from: b */
    private AbstractC0341a f1458b;

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        if (this.f1458b != null) {
            this.f1458b.mo1003a(configuration);
        }
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        if (this.f1458b == null) {
            return true;
        }
        this.f1458b.mo1007a(menu);
        return true;
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        if (this.f1458b != null) {
            this.f1458b.mo1014h();
        }
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (this.f1458b == null || !this.f1458b.mo1006a(i, keyEvent)) {
            return super.onKeyDown(i, keyEvent);
        }
        return true;
    }

    @Override // android.app.Activity
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        if (this.f1458b != null) {
            this.f1458b.mo1012f();
        }
    }

    @Override // android.app.Activity
    protected void onRestart() {
        super.onRestart();
        if (this.f1458b != null) {
            this.f1458b.mo1010d();
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        if (this.f1458b != null) {
            this.f1458b.mo1011e();
        }
    }

    @Override // android.app.Activity
    protected void onStart() {
        super.onStart();
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("activityid")) {
            this.f1457a = Long.valueOf(intent.getLongExtra("activityid", 0L));
            this.f1458b = C0342b.m1016a().m1018a(this.f1457a);
            if (this.f1458b != null) {
                this.f1458b.m1002a(this);
            } else {
                finish();
            }
        }
        if (this.f1458b != null) {
            this.f1458b.mo1009c();
        }
    }

    @Override // android.app.Activity
    protected void onStop() {
        super.onStop();
        if (this.f1458b != null) {
            this.f1458b.mo1013g();
        }
    }
}
