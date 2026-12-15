package com.t4game;

import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;
import com.alipay.sdk.sys.C0203a;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.UUID;

/* loaded from: classes.dex */
public final class DeviceIdentity {
    private static String cached;

    private DeviceIdentity() {
    }

    public static String append(String str) {
        if (str == null) {
            str = "";
        }
        try {
            return str + "#zjh-device-v1:" + identity(GameMIDlet.getInstance().getActivity());
        } catch (Exception e) {
            return str + "#zjh-device-v1:u:unavailable";
        }
    }

    static synchronized String identity(Context context) throws Exception {
        String str;
        synchronized (DeviceIdentity.class) {
            if (cached != null) {
                return cached;
            }
            if (context == null) {
                return "u:unavailable";
            }
            try {
                str = Settings.Secure.getString(context.getContentResolver(), "android_id");
            } catch (RuntimeException e) {
                str = null;
            }
            if (str != null) {
                String lowerCase = str.toLowerCase(Locale.US);
                if (lowerCase.matches("[0-9a-f]{16}") && !lowerCase.equals("0000000000000000") && !lowerCase.equals("9774d56d682e549c")) {
                    cached = "a:" + digest("zjh-device-v1:android:" + lowerCase);
                    return cached;
                }
            }
            SharedPreferences sharedPreferences = context.getSharedPreferences("zjh-device-identity-v1", 0);
            String string = sharedPreferences.getString("installation", "");
            if (!string.matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")) {
                string = UUID.randomUUID().toString();
                if (!sharedPreferences.edit().putString("installation", string).commit()) {
                    return "u:unavailable";
                }
            }
            cached = "i:" + digest("zjh-device-v1:installation:" + string);
            return cached;
        }
    }

    private static String digest(String str) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(str.getBytes(C0203a.f443l));
        char[] cArr = new char[digest.length * 2];
        for (int i = 0; i < digest.length; i++) {
            int i2 = i * 2;
            cArr[i2] = "0123456789abcdef".charAt((digest[i] & 255) >>> 4);
            cArr[i2 + 1] = "0123456789abcdef".charAt(digest[i] & 15);
        }
        return new String(cArr);
    }
}
