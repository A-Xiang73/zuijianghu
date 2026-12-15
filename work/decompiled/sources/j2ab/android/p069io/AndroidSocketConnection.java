package j2ab.android.p069io;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import javax.microedition.p070io.SocketConnection;

/* loaded from: classes.dex */
public class AndroidSocketConnection implements SocketConnection {
    protected Socket socket;

    public AndroidSocketConnection() {
    }

    public AndroidSocketConnection(String str, int i) throws IOException {
        this.socket = new Socket(InetAddress.getByName(str), i);
    }

    public AndroidSocketConnection(Socket socket) {
        this.socket = socket;
    }

    @Override // javax.microedition.p070io.Connection
    public void close() throws IOException {
        this.socket.close();
    }

    @Override // javax.microedition.p070io.SocketConnection
    public String getAddress() throws IOException {
        if (this.socket == null || this.socket.isClosed()) {
            throw new IOException();
        }
        return this.socket.getInetAddress().toString();
    }

    @Override // javax.microedition.p070io.SocketConnection
    public String getLocalAddress() throws IOException {
        if (this.socket == null || this.socket.isClosed()) {
            throw new IOException();
        }
        return this.socket.getLocalAddress().toString();
    }

    public int getLocalPort() throws IOException {
        if (this.socket == null || this.socket.isClosed()) {
            throw new IOException();
        }
        return this.socket.getLocalPort();
    }

    @Override // javax.microedition.p070io.SocketConnection
    public int getPort() throws IOException {
        if (this.socket == null || this.socket.isClosed()) {
            throw new IOException();
        }
        return this.socket.getPort();
    }

    @Override // javax.microedition.p070io.SocketConnection
    public int getSocketOption(byte b) throws IllegalArgumentException, IOException {
        if (this.socket != null && this.socket.isClosed()) {
            throw new IOException();
        }
        switch (b) {
            case 0:
                return this.socket.getTcpNoDelay() ? 1 : 0;
            case 1:
                int soLinger = this.socket.getSoLinger();
                if (soLinger == -1) {
                    return 0;
                }
                return soLinger;
            case 2:
                return this.socket.getKeepAlive() ? 1 : 0;
            case 3:
                return this.socket.getReceiveBufferSize();
            case 4:
                return this.socket.getSendBufferSize();
            default:
                throw new IllegalArgumentException();
        }
    }

    @Override // javax.microedition.p070io.InputConnection
    public DataInputStream openDataInputStream() throws IOException {
        return new DataInputStream(openInputStream());
    }

    @Override // javax.microedition.p070io.OutputConnection
    public DataOutputStream openDataOutputStream() throws IOException {
        return new DataOutputStream(openOutputStream());
    }

    @Override // javax.microedition.p070io.InputConnection
    public InputStream openInputStream() throws IOException {
        return this.socket.getInputStream();
    }

    @Override // javax.microedition.p070io.OutputConnection
    public OutputStream openOutputStream() throws IOException {
        return this.socket.getOutputStream();
    }

    @Override // javax.microedition.p070io.SocketConnection
    public void setSocketOption(byte b, int i) throws IllegalArgumentException, IOException {
        if (this.socket.isClosed()) {
            throw new IOException();
        }
        switch (b) {
            case 0:
                this.socket.setTcpNoDelay(i != 0);
                return;
            case 1:
                if (i < 0) {
                    throw new IllegalArgumentException();
                }
                this.socket.setSoLinger(i != 0, i);
                return;
            case 2:
                this.socket.setKeepAlive(i != 0);
                return;
            case 3:
                if (i <= 0) {
                    throw new IllegalArgumentException();
                }
                this.socket.setReceiveBufferSize(i);
                return;
            case 4:
                if (i <= 0) {
                    throw new IllegalArgumentException();
                }
                this.socket.setSendBufferSize(i);
                return;
            default:
                throw new IllegalArgumentException();
        }
    }
}
