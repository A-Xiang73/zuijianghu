package com.igexin.sdk;

import android.content.Context;
import android.content.Intent;
import com.alipay.sdk.data.C0181a;
import com.igexin.p016a.p018b.C0270a;

/* loaded from: classes.dex */
public class PushManager {

    /* renamed from: a */
    private static PushManager f1459a;

    /* renamed from: b */
    private long f1460b = 0;

    /* renamed from: c */
    private long f1461c = 0;

    public static PushManager getInstance() {
        if (f1459a == null) {
            f1459a = new PushManager();
        }
        return f1459a;
    }

    public String getVersion(Context context) {
        return PushConfig.sdk_conf_version;
    }

    public void initialize(Context context) {
        try {
            String packageName = context.getApplicationContext().getPackageName();
            Intent intent = new Intent(context.getApplicationContext(), (Class<?>) PushService.class);
            intent.putExtra("action", C0270a.f621e);
            intent.putExtra("op_app", packageName);
            context.getApplicationContext().startService(intent);
        } catch (Exception e) {
        }
    }

    public boolean sendMessage(Context context, String str, byte[] bArr) {
        long currentTimeMillis = System.currentTimeMillis();
        if (str == null || bArr == null || bArr.length > 4096 || currentTimeMillis - this.f1461c < 1000) {
            return false;
        }
        Intent intent = new Intent("com.igexin.sdk.action.pushmanager");
        intent.putExtra("action", "sendMessage");
        intent.putExtra("taskid", str);
        intent.putExtra("extraData", bArr);
        context.sendBroadcast(intent);
        return true;
    }

    public boolean setHeartbeatInterval(Context context, int i) {
        if (i < 0) {
            return false;
        }
        Intent intent = new Intent("com.igexin.sdk.action.pushmanager");
        intent.putExtra("action", "setHeartbeatInterval");
        intent.putExtra("interval", i);
        context.sendBroadcast(intent);
        return true;
    }

    public boolean setSilentTime(Context context, int i, int i2) {
        if (i < 0 || i >= 24 || i2 < 0 || i2 > 23) {
            return false;
        }
        Intent intent = new Intent("com.igexin.sdk.action.pushmanager");
        intent.putExtra("action", "setSilentTime");
        intent.putExtra("beginHour", i);
        intent.putExtra("duration", i2);
        context.sendBroadcast(intent);
        return true;
    }

    public boolean setSocketTimeout(Context context, int i) {
        if (i < 0) {
            return false;
        }
        Intent intent = new Intent("com.igexin.sdk.action.pushmanager");
        intent.putExtra("action", "setSocketTimeout");
        intent.putExtra(C0181a.f364f, i);
        context.sendBroadcast(intent);
        return true;
    }

    public int setTag(Context context, Tag[] tagArr) {
        if (tagArr == null) {
            return PushConsts.SETTAG_ERROR_NULL;
        }
        if (tagArr.length > 200) {
            return PushConsts.SETTAG_ERROR_COUNT;
        }
        if (this.f1460b > System.currentTimeMillis() - 1000) {
            return PushConsts.SETTAG_ERROR_FREQUENCY;
        }
        Intent intent = new Intent("com.igexin.sdk.action.pushmanager");
        intent.putExtra("action", "setTag");
        StringBuffer stringBuffer = new StringBuffer();
        for (Tag tag : tagArr) {
            stringBuffer.append(tag.getName());
            stringBuffer.append(",");
        }
        stringBuffer.deleteCharAt(stringBuffer.length() - 1);
        intent.putExtra("tags", stringBuffer.toString());
        context.sendBroadcast(intent);
        this.f1460b = System.currentTimeMillis();
        return 0;
    }

    public void stopService(Context context) {
        Intent intent = new Intent("com.igexin.sdk.action.pushmanager");
        intent.putExtra("action", "stopService");
        context.sendBroadcast(intent);
    }
}
