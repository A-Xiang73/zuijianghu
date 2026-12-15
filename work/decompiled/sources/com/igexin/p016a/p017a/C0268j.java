package com.igexin.p016a.p017a;

import com.alipay.sdk.sys.C0203a;
import com.igexin.p016a.p018b.C0343g;
import com.igexin.p056b.p057a.p062c.ActivityC0476a;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;

/* renamed from: com.igexin.a.a.j */
/* loaded from: classes.dex */
public class C0268j {

    /* renamed from: a */
    private static String f612a = "FileConfig";

    /* renamed from: a */
    public static void m730a() {
        FileInputStream fileInputStream;
        FileInputStream fileInputStream2;
        InputStream inputStream;
        InputStream inputStream2;
        if (new File(C0343g.f828S).exists()) {
            try {
                fileInputStream2 = new FileInputStream(C0343g.f828S);
            } catch (Exception e) {
                fileInputStream2 = null;
            } catch (Throwable th) {
                th = th;
                fileInputStream = null;
            }
            try {
                m731a(fileInputStream2);
                if (fileInputStream2 != null) {
                    try {
                        fileInputStream2.close();
                        return;
                    } catch (Exception e2) {
                        return;
                    }
                }
                return;
            } catch (Exception e3) {
                if (fileInputStream2 != null) {
                    try {
                        fileInputStream2.close();
                        return;
                    } catch (Exception e4) {
                        return;
                    }
                }
                return;
            } catch (Throwable th2) {
                fileInputStream = fileInputStream2;
                th = th2;
                if (fileInputStream != null) {
                    try {
                        fileInputStream.close();
                    } catch (Exception e5) {
                    }
                }
                throw th;
            }
        }
        try {
            inputStream2 = C0343g.f849i.getResources().getAssets().open(C0343g.f847g + ".properties");
        } catch (Exception e6) {
            inputStream2 = null;
        } catch (Throwable th3) {
            th = th3;
            inputStream = null;
        }
        try {
            m731a(inputStream2);
            if (inputStream2 != null) {
                try {
                    inputStream2.close();
                } catch (Exception e7) {
                }
            }
        } catch (Exception e8) {
            if (inputStream2 != null) {
                try {
                    inputStream2.close();
                } catch (Exception e9) {
                }
            }
        } catch (Throwable th4) {
            inputStream = inputStream2;
            th = th4;
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Exception e10) {
                }
            }
            throw th;
        }
    }

    /* renamed from: a */
    public static void m731a(InputStream inputStream) {
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, C0203a.f443l));
            while (true) {
                String readLine = bufferedReader.readLine();
                if (readLine == null) {
                    bufferedReader.close();
                    return;
                }
                if (!readLine.startsWith("#")) {
                    String[] split = readLine.split("=");
                    if (split.length >= 2) {
                        String trim = split[0].trim();
                        String trim2 = split[1].trim();
                        if (trim.equals("sdk.cm_address")) {
                            C0267i.f590a = trim2.split(",");
                            C0343g.f836a = C0267i.f590a[0];
                        } else if (trim.equals("sdk.phone_address")) {
                            C0343g.f842b = trim2;
                        } else if (trim.equals("sdk.cm_address_backup")) {
                            C0267i.f592c = trim2.split(",");
                        } else if (trim.equals("sdk.phone_address_backup")) {
                            C0267i.f593d = trim2;
                        } else if (trim.equals("sdk.debug")) {
                            ActivityC0476a.f1232a = Boolean.valueOf(trim2).booleanValue();
                        } else if (trim.equals("sdk.domainbackup.enable")) {
                            C0267i.f599j = Boolean.valueOf(trim2).booleanValue();
                        } else if (trim.equals("sdk.readlocalcell.enable")) {
                            C0267i.f600k = Boolean.valueOf(trim2).booleanValue();
                        } else if (trim.equals("sdk.uploadapplist.enable")) {
                            C0267i.f601l = Boolean.valueOf(trim2).booleanValue();
                        } else if (trim.equals("sdk.feature.sendmessage.enable")) {
                            C0267i.f602m = Boolean.valueOf(trim2).booleanValue();
                        } else if (trim.equals("sdk.feature.settag.enable")) {
                            C0267i.f603n = Boolean.valueOf(trim2).booleanValue();
                        } else if (trim.equals("sdk.feature.setsilenttime.enable")) {
                            C0267i.f604o = Boolean.valueOf(trim2).booleanValue();
                        } else if (trim.equals("sdk.ca.enable")) {
                            C0267i.f607r = Boolean.valueOf(trim2).booleanValue();
                        } else if (trim.equals("sdk.snl.enable")) {
                            C0267i.f608s = Boolean.valueOf(trim2).booleanValue();
                        } else if (trim.equals("sdk.snl.maxactiveflow")) {
                            C0267i.f609t = Long.valueOf(trim2).longValue();
                        } else if (trim.equals("sdk.feature.setheartbeatinterval.enable")) {
                            C0267i.f605p = Boolean.valueOf(trim2).booleanValue();
                        } else if (trim.equals("sdk.feature.setsockettimeout.enable")) {
                            C0267i.f606q = Boolean.valueOf(trim2).booleanValue();
                        }
                    }
                }
            }
        } catch (Exception e) {
        }
    }
}
