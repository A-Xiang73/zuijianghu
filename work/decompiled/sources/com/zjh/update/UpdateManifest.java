package com.zjh.update;

import android.util.Base64;
import com.alipay.sdk.sys.C0203a;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.X509EncodedKeySpec;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.json.JSONObject;

/* loaded from: classes.dex */
public final class UpdateManifest {
    public static final String BASE = "online-v1-849025bf";
    public static final int BOOTSTRAP = 2;
    public static final long BUILTIN = 1;
    public static final long MAX_EXPANDED = 134217728;
    public static final int MAX_MANIFEST = 65536;
    public static final long MAX_ZIP = 67108864;
    public static final String ORIGIN = "https://39.109.109.38";
    public final int bootstrap;
    public final long bytes;
    public final String envelope;
    public final String label;
    public final String path;
    public final long release;
    public final String sha;

    private UpdateManifest(String str, JSONObject jSONObject) throws Exception {
        if (jSONObject.getInt("schema") != 1 || !BASE.equals(jSONObject.getString("base")) || !"com.t4game.jianghv".equals(jSONObject.getString("packageName"))) {
            throw new IOException("incompatible update identity");
        }
        this.envelope = str;
        this.release = jSONObject.getLong("release");
        this.bootstrap = jSONObject.getInt("bootstrap");
        this.label = jSONObject.getString("label");
        this.sha = jSONObject.getString("sha256");
        this.path = jSONObject.getString("path");
        this.bytes = jSONObject.getLong("bytes");
        if (this.release < 1 || this.release > 1000000000 || this.bootstrap < 1 || this.bootstrap > 1000000 || this.label.length() > 80 || this.bytes < 0 || this.bytes > MAX_ZIP) {
            throw new IOException("manifest bounds");
        }
        if (this.release == 1) {
            if (this.bytes != 0 || !this.path.isEmpty() || !this.sha.isEmpty()) {
                throw new IOException("invalid builtin");
            }
            return;
        }
        if (!this.sha.matches("[0-9a-f]{64}") || this.bytes == 0 || !this.path.equals("/client-updates/releases/" + this.release + "/game.zip")) {
            throw new IOException("invalid payload identity");
        }
    }

    public static UpdateManifest verify(String str, PublicKey publicKey) throws Exception {
        if (str.length() > 65536) {
            throw new IOException("manifest too large");
        }
        JSONObject jSONObject = new JSONObject(str);
        byte[] decode = Base64.decode(jSONObject.getString("payload"), 0);
        if (decode.length > 32768) {
            throw new IOException("manifest payload too large");
        }
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(publicKey);
        signature.update(decode);
        if (!signature.verify(Base64.decode(jSONObject.getString("signature"), 0))) {
            throw new SignatureException("update signature mismatch");
        }
        return new UpdateManifest(str, new JSONObject(new String(decode, C0203a.f443l)));
    }

    public static PublicKey publicKey(String str) throws Exception {
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(Base64.decode(str, 0)));
    }

    public File file(File file) {
        return new File(file, "game-" + this.release + "-" + this.sha + ".zip");
    }

    public void checkFile(File file) throws Exception {
        if (this.bootstrap != 2 || this.release <= 1 || !file.isFile() || file.length() != this.bytes || !this.sha.equals(hash(file))) {
            throw new IOException("payload mismatch");
        }
        validateArchive(file);
    }

    public static void validateArchive(File file) throws Exception {
        ZipFile zipFile = new ZipFile(file);
        try {
            HashSet hashSet = new HashSet();
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            long j = 0;
            boolean z = false;
            while (entries.hasMoreElements()) {
                ZipEntry nextElement = entries.nextElement();
                String name = nextElement.getName();
                if (!nextElement.isDirectory() && safeEntry(name) && hashSet.add(name) && hashSet.size() <= 20000 && nextElement.getSize() >= 0 && nextElement.getSize() <= 33554432) {
                    j += nextElement.getSize();
                    if (j <= MAX_EXPANDED) {
                        if (name.equals("classes.dex")) {
                            InputStream inputStream = zipFile.getInputStream(nextElement);
                            try {
                                byte[] bArr = new byte[4];
                                new DataInputStream(inputStream).readFully(bArr);
                                if (bArr[0] != 100 || bArr[1] != 101 || bArr[2] != 120 || bArr[3] != 10) {
                                    throw new IOException("invalid dex");
                                }
                                z = true;
                            } finally {
                                inputStream.close();
                            }
                        }
                    }
                }
                throw new IOException("invalid archive entry");
            }
            if (!z) {
                throw new IOException("game code missing");
            }
        } finally {
            zipFile.close();
        }
    }

    public static boolean safeEntry(String str) {
        if (str.isEmpty() || str.length() > 180 || str.startsWith("/") || str.indexOf(92) >= 0 || str.indexOf(58) >= 0 || str.indexOf(0) >= 0) {
            return false;
        }
        for (String str2 : str.split("/", -1)) {
            if (str2.isEmpty() || str2.equals(".") || str2.equals("..")) {
                return false;
            }
        }
        return str.equals("classes.dex") || !(str.endsWith(".dex") || str.endsWith(".class") || str.endsWith(".so") || str.startsWith("META-INF/") || str.startsWith("res/") || str.startsWith("lib/") || str.startsWith("assets/") || str.equals("AndroidManifest.xml") || str.equals("resources.arsc") || str.equals("jad.properties"));
    }

    public static String hash(File file) throws Exception {
        MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
        FileInputStream fileInputStream = new FileInputStream(file);
        try {
            byte[] bArr = new byte[32768];
            while (true) {
                int read = fileInputStream.read(bArr);
                if (read == -1) {
                    break;
                }
                messageDigest.update(bArr, 0, read);
            }
            fileInputStream.close();
            StringBuilder sb = new StringBuilder();
            for (byte b : messageDigest.digest()) {
                sb.append(String.format(Locale.US, "%02x", Integer.valueOf(b & 255)));
            }
            return sb.toString();
        } catch (Throwable th) {
            fileInputStream.close();
            throw th;
        }
    }
}
