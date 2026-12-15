package com.p067ta.utdid2.device;

import android.content.Context;
import android.provider.Settings;
import com.alipay.security.mobile.module.commonutils.crypto.C0238c;
import com.p067ta.utdid2.android.utils.Base64;
import com.p067ta.utdid2.android.utils.IntUtils;
import com.p067ta.utdid2.android.utils.PhoneInfoUtils;
import com.p067ta.utdid2.android.utils.StringUtils;
import com.p067ta.utdid2.core.persistent.PersistentConfiguration;
import com.t4game.Defaults;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.Random;
import java.util.regex.Pattern;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/* loaded from: classes.dex */
public class UTUtdid {
    private static final String HMAC_KEY = "d6fc3a4a06adbde89223bvefedc24fecde188aaa9161";
    private static final String S_GLOBAL_PERSISTENT_CONFIG_KEY = "Alvin2";
    private static final String S_LOCAL_STORAGE_KEY = "ContextData";
    private static final String S_LOCAL_STORAGE_NAME = ".DataStorage";
    static final String UM_SETTINGS_STORAGE = "dxCRMxhQkdGePGnp";
    static final String UM_SETTINGS_STORAGE_NEW = "mqBRboGZkQPcAkyk";
    private String mCBDomain;
    private String mCBKey;
    private Context mContext;
    private PersistentConfiguration mPC;
    private PersistentConfiguration mTaoPC;
    private UTUtdidHelper mUtdidHelper;
    private static final Object CREATE_LOCK = new Object();
    private static UTUtdid s_umutdid = null;
    private static final String S_GLOBAL_PERSISTENT_CONFIG_DIR = ".UTSystemConfig" + File.separator + "Global";
    private String mUtdid = null;
    private Pattern mPattern = Pattern.compile("[^0-9a-zA-Z=/+]+");

    public UTUtdid(Context context) {
        this.mContext = null;
        this.mUtdidHelper = null;
        this.mCBKey = "xx_utdid_key";
        this.mCBDomain = "xx_utdid_domain";
        this.mPC = null;
        this.mTaoPC = null;
        this.mContext = context;
        this.mTaoPC = new PersistentConfiguration(context, S_GLOBAL_PERSISTENT_CONFIG_DIR, S_GLOBAL_PERSISTENT_CONFIG_KEY, false, true);
        this.mPC = new PersistentConfiguration(context, S_LOCAL_STORAGE_NAME, S_LOCAL_STORAGE_KEY, false, true);
        this.mUtdidHelper = new UTUtdidHelper();
        this.mCBKey = String.format("K_%d", Integer.valueOf(StringUtils.hashCode(this.mCBKey)));
        this.mCBDomain = String.format("D_%d", Integer.valueOf(StringUtils.hashCode(this.mCBDomain)));
    }

    private void _removeIllegalKeys() {
        if (this.mTaoPC != null) {
            if (StringUtils.isEmpty(this.mTaoPC.getString("UTDID2"))) {
                String string = this.mTaoPC.getString("UTDID");
                if (!StringUtils.isEmpty(string)) {
                    saveUtdidToTaoPPC(string);
                }
            }
            boolean z = false;
            if (!StringUtils.isEmpty(this.mTaoPC.getString("DID"))) {
                this.mTaoPC.remove("DID");
                z = true;
            }
            if (!StringUtils.isEmpty(this.mTaoPC.getString("EI"))) {
                this.mTaoPC.remove("EI");
                z = true;
            }
            if (!StringUtils.isEmpty(this.mTaoPC.getString("SI"))) {
                this.mTaoPC.remove("SI");
                z = true;
            }
            if (z) {
                this.mTaoPC.commit();
            }
        }
    }

    public static UTUtdid instance(Context context) {
        if (context != null && s_umutdid == null) {
            synchronized (CREATE_LOCK) {
                if (s_umutdid == null) {
                    UTUtdid uTUtdid = new UTUtdid(context);
                    s_umutdid = uTUtdid;
                    uTUtdid._removeIllegalKeys();
                }
            }
        }
        return s_umutdid;
    }

    private void saveUtdidToTaoPPC(String str) {
        if (isValidUTDID(str)) {
            String substring = str.endsWith(Defaults.CUTSTRING) ? str.substring(0, str.length() - 1) : str;
            if (substring.length() == 24 && this.mTaoPC != null) {
                this.mTaoPC.putString("UTDID2", substring);
                this.mTaoPC.commit();
            }
        }
    }

    private void saveUtdidToLocalStorage(String str) {
        if (str != null && this.mPC != null && !str.equals(this.mPC.getString(this.mCBKey))) {
            this.mPC.putString(this.mCBKey, str);
            this.mPC.commit();
        }
    }

    private void saveUtdidToNewSettings(String str) {
        if (this.mContext.checkCallingOrSelfPermission("android.permission.WRITE_SETTINGS") == 0 && isValidUTDID(str)) {
            String substring = str.endsWith(Defaults.CUTSTRING) ? str.substring(0, str.length() - 1) : str;
            if (24 == substring.length()) {
                String str2 = null;
                try {
                    str2 = Settings.System.getString(this.mContext.getContentResolver(), UM_SETTINGS_STORAGE_NEW);
                } catch (Exception e) {
                }
                if (!isValidUTDID(str2)) {
                    try {
                        Settings.System.putString(this.mContext.getContentResolver(), UM_SETTINGS_STORAGE_NEW, substring);
                    } catch (Exception e2) {
                    }
                }
            }
        }
    }

    private void syncUTDIDToSettings(String str) {
        String str2 = null;
        try {
            str2 = Settings.System.getString(this.mContext.getContentResolver(), UM_SETTINGS_STORAGE);
        } catch (Exception e) {
        }
        if (!str.equals(str2)) {
            try {
                Settings.System.putString(this.mContext.getContentResolver(), UM_SETTINGS_STORAGE, str);
            } catch (Exception e2) {
            }
        }
    }

    private void saveUtdidToSettings(String str) {
        if (this.mContext.checkCallingOrSelfPermission("android.permission.WRITE_SETTINGS") == 0 && str != null) {
            syncUTDIDToSettings(str);
        }
    }

    private String getUtdidFromTaoPPC() {
        if (this.mTaoPC != null) {
            String string = this.mTaoPC.getString("UTDID2");
            if (!StringUtils.isEmpty(string) && this.mUtdidHelper.packUtdidStr(string) != null) {
                return string;
            }
        }
        return null;
    }

    private boolean isValidUTDID(String str) {
        if (str != null) {
            String substring = str.endsWith(Defaults.CUTSTRING) ? str.substring(0, str.length() - 1) : str;
            if (24 == substring.length() && !this.mPattern.matcher(substring).find()) {
                return true;
            }
        }
        return false;
    }

    public synchronized String getValue() {
        String str;
        String str2;
        if (this.mUtdid != null) {
            str = this.mUtdid;
        } else {
            str = "";
            try {
                str = Settings.System.getString(this.mContext.getContentResolver(), UM_SETTINGS_STORAGE_NEW);
            } catch (Exception e) {
            }
            if (!isValidUTDID(str)) {
                UTUtdidHelper2 uTUtdidHelper2 = new UTUtdidHelper2();
                boolean z = false;
                try {
                    str2 = Settings.System.getString(this.mContext.getContentResolver(), UM_SETTINGS_STORAGE);
                } catch (Exception e2) {
                    str2 = null;
                }
                if (!StringUtils.isEmpty(str2)) {
                    String dePackWithBase64 = uTUtdidHelper2.dePackWithBase64(str2);
                    if (isValidUTDID(dePackWithBase64)) {
                        saveUtdidToNewSettings(dePackWithBase64);
                        str = dePackWithBase64;
                    } else {
                        String dePack = uTUtdidHelper2.dePack(str2);
                        if (isValidUTDID(dePack)) {
                            String packUtdidStr = this.mUtdidHelper.packUtdidStr(dePack);
                            if (!StringUtils.isEmpty(packUtdidStr)) {
                                saveUtdidToSettings(packUtdidStr);
                                try {
                                    str2 = Settings.System.getString(this.mContext.getContentResolver(), UM_SETTINGS_STORAGE);
                                } catch (Exception e3) {
                                }
                            }
                        }
                        String dePack2 = this.mUtdidHelper.dePack(str2);
                        if (isValidUTDID(dePack2)) {
                            this.mUtdid = dePack2;
                            saveUtdidToTaoPPC(dePack2);
                            saveUtdidToLocalStorage(str2);
                            saveUtdidToNewSettings(this.mUtdid);
                            str = this.mUtdid;
                        }
                    }
                } else {
                    z = true;
                }
                String utdidFromTaoPPC = getUtdidFromTaoPPC();
                if (isValidUTDID(utdidFromTaoPPC)) {
                    String packUtdidStr2 = this.mUtdidHelper.packUtdidStr(utdidFromTaoPPC);
                    if (z) {
                        saveUtdidToSettings(packUtdidStr2);
                    }
                    saveUtdidToNewSettings(utdidFromTaoPPC);
                    saveUtdidToLocalStorage(packUtdidStr2);
                    this.mUtdid = utdidFromTaoPPC;
                    str = utdidFromTaoPPC;
                } else {
                    String string = this.mPC.getString(this.mCBKey);
                    if (!StringUtils.isEmpty(string)) {
                        String dePack3 = uTUtdidHelper2.dePack(string);
                        if (!isValidUTDID(dePack3)) {
                            dePack3 = this.mUtdidHelper.dePack(string);
                        }
                        if (isValidUTDID(dePack3)) {
                            String packUtdidStr3 = this.mUtdidHelper.packUtdidStr(dePack3);
                            if (!StringUtils.isEmpty(dePack3)) {
                                this.mUtdid = dePack3;
                                if (z) {
                                    saveUtdidToSettings(packUtdidStr3);
                                }
                                saveUtdidToTaoPPC(this.mUtdid);
                                str = this.mUtdid;
                            }
                        }
                    }
                    try {
                        byte[] _generateUtdid = _generateUtdid();
                        if (_generateUtdid != null) {
                            this.mUtdid = Base64.encodeToString(_generateUtdid, 2);
                            saveUtdidToTaoPPC(this.mUtdid);
                            String pack = this.mUtdidHelper.pack(_generateUtdid);
                            if (pack != null) {
                                if (z) {
                                    saveUtdidToSettings(pack);
                                }
                                saveUtdidToLocalStorage(pack);
                            }
                            str = this.mUtdid;
                        }
                    } catch (Exception e4) {
                        e4.printStackTrace();
                    }
                    str = null;
                }
            }
        }
        return str;
    }

    private final byte[] _generateUtdid() throws Exception {
        String sb;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        int currentTimeMillis = (int) (System.currentTimeMillis() / 1000);
        int nextInt = new Random().nextInt();
        byte[] bytes = IntUtils.getBytes(currentTimeMillis);
        byte[] bytes2 = IntUtils.getBytes(nextInt);
        byteArrayOutputStream.write(bytes, 0, 4);
        byteArrayOutputStream.write(bytes2, 0, 4);
        byteArrayOutputStream.write(3);
        byteArrayOutputStream.write(0);
        try {
            sb = PhoneInfoUtils.getImei(this.mContext);
        } catch (Exception e) {
            sb = new StringBuilder().append(new Random().nextInt()).toString();
        }
        byteArrayOutputStream.write(IntUtils.getBytes(StringUtils.hashCode(sb)), 0, 4);
        byteArrayOutputStream.write(IntUtils.getBytes(StringUtils.hashCode(_calcHmac(byteArrayOutputStream.toByteArray()))));
        return byteArrayOutputStream.toByteArray();
    }

    private static String _calcHmac(byte[] bArr) throws Exception {
        Mac mac = Mac.getInstance(C0238c.f543a);
        mac.init(new SecretKeySpec(HMAC_KEY.getBytes(), mac.getAlgorithm()));
        return Base64.encodeToString(mac.doFinal(bArr), 2);
    }
}
