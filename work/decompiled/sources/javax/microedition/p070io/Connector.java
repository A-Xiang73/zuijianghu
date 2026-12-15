package javax.microedition.p070io;

import android.util.Log;
import j2ab.android.p069io.AndroidSocketConnection;
import j2ab.android.p069io.AndroidURLConnection;
import j2ab.android.p069io.file.AndroidFileConnection;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/* loaded from: classes.dex */
public class Connector {
    private static final String PROTOCOL_FILE = "file:";
    private static final String PROTOCOL_HTTP = "http:";
    private static final String PROTOCOL_SOCKET = "socket:";
    public static final int READ = 1;
    public static final int READ_WRITE = 3;
    public static final int WRITE = 2;

    public static final Connection open(String str) throws IOException {
        return open(str, 3);
    }

    public static final Connection open(String str, int i) throws IOException {
        Log.i("", "Connection.open:" + str);
        if (str.startsWith(PROTOCOL_FILE)) {
            return new AndroidFileConnection(str);
        }
        if (str.startsWith(PROTOCOL_SOCKET)) {
            int lastIndexOf = str.lastIndexOf(58);
            return new AndroidSocketConnection(str.substring("socket://".length(), lastIndexOf), Integer.parseInt(str.substring(lastIndexOf + 1)));
        }
        if (str.startsWith(PROTOCOL_HTTP)) {
            return new AndroidURLConnection(str);
        }
        return null;
    }

    public static final Connection open(String str, int i, boolean z) throws IOException {
        return open(str, 3);
    }

    public static final DataInputStream openDataInputStream(String str) throws IOException {
        return new DataInputStream(openInputStream(str));
    }

    public static final DataOutputStream openDataOutputStream(String str) throws IOException {
        return new DataOutputStream(openOutputStream(str));
    }

    public static final InputStream openInputStream(String str) throws IOException {
        return ((InputConnection) open(str, 1)).openInputStream();
    }

    public static final OutputStream openOutputStream(String str) throws IOException {
        return ((OutputConnection) open(str, 2)).openOutputStream();
    }
}
