package com.alipay.security.mobile.module.deviceinfo;

import android.telephony.PhoneStateListener;
import android.telephony.SignalStrength;
import android.telephony.TelephonyManager;

/* renamed from: com.alipay.security.mobile.module.deviceinfo.f */
/* loaded from: classes.dex */
final class C0252f extends PhoneStateListener {

    /* renamed from: a */
    final /* synthetic */ C0251e f578a;

    /* renamed from: b */
    final /* synthetic */ TelephonyManager f579b;

    C0252f(C0251e c0251e, TelephonyManager telephonyManager) {
        this.f578a = c0251e;
        this.f579b = telephonyManager;
    }

    @Override // android.telephony.PhoneStateListener
    public final void onSignalStrengthsChanged(SignalStrength signalStrength) {
        super.onSignalStrengthsChanged(signalStrength);
        if (signalStrength != null) {
            this.f578a.f566a = signalStrength.getGsmSignalStrength();
        }
        this.f579b.listen(this, 0);
    }
}
