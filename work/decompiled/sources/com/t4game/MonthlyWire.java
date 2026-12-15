package com.t4game;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.UUID;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLPeerUnverifiedException;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/* loaded from: classes.dex */
final class MonthlyWire implements Closeable {
    static final String HOST = "pay.zjh.open91.cc.cd";
    static final int PORT = 29001;
    private int account;
    private SSLSocket tls;
    private final Socket connection = new Socket();
    private String challenge = "";

    MonthlyWire() {
    }

    void connect(String str, int i, SSLSocketFactory sSLSocketFactory) throws IOException {
        this.connection.connect(new InetSocketAddress(str, i), 5000);
        this.connection.setSoTimeout(10000);
        SSLSocket sSLSocket = (SSLSocket) sSLSocketFactory.createSocket(this.connection, (String) null, i, true);
        SSLParameters sSLParameters = sSLSocket.getSSLParameters();
        sSLParameters.setServerNames(Collections.emptyList());
        sSLParameters.setEndpointIdentificationAlgorithm("HTTPS");
        sSLSocket.setSSLParameters(sSLParameters);
        sSLSocket.startHandshake();
        if (!str.equalsIgnoreCase(sSLSocket.getSession().getPeerHost())) {
            sSLSocket.close();
            throw new SSLPeerUnverifiedException("unexpected monthly TLS peer identity");
        }
        this.tls = sSLSocket;
    }

    static final class Result {
        final long expiry;
        final boolean mayRetryCard;
        final String message;
        final long pending;
        final int state;

        Result(int i, long j, long j2, String str, boolean z) {
            this.state = i;
            this.expiry = j;
            this.pending = j2;
            this.message = str;
            this.mayRetryCard = z;
        }
    }

    private static void field(DataOutputStream dataOutputStream, String str) throws IOException {
        byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
        if (bytes.length > 1024) {
            throw new IOException("field length");
        }
        dataOutputStream.writeShort(bytes.length);
        dataOutputStream.write(bytes);
    }

    private static String field(DataInputStream dataInputStream) throws IOException {
        int readUnsignedShort = dataInputStream.readUnsignedShort();
        if (readUnsignedShort > 1024 || readUnsignedShort > dataInputStream.available()) {
            throw new IOException("invalid field length");
        }
        byte[] bArr = new byte[readUnsignedShort];
        dataInputStream.readFully(bArr);
        return new String(bArr, StandardCharsets.UTF_8);
    }

    Result request(String str, String str2, String str3, boolean z, String str4) throws IOException {
        if (z && (this.challenge.isEmpty() || !str2.isEmpty())) {
            throw new IOException("authentication required");
        }
        String uuid = UUID.randomUUID().toString();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        DataOutputStream dataOutputStream = new DataOutputStream(byteArrayOutputStream);
        dataOutputStream.writeByte(2);
        field(dataOutputStream, uuid);
        dataOutputStream.writeByte(z ? 1 : 0);
        field(dataOutputStream, str);
        field(dataOutputStream, str2);
        field(dataOutputStream, this.challenge);
        field(dataOutputStream, str3);
        field(dataOutputStream, str4);
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        DataOutputStream dataOutputStream2 = new DataOutputStream(this.tls.getOutputStream());
        dataOutputStream2.writeShort(9253);
        dataOutputStream2.writeShort(byteArray.length + 3);
        dataOutputStream2.writeByte(3);
        dataOutputStream2.writeShort(40);
        dataOutputStream2.write(byteArray);
        dataOutputStream2.flush();
        DataInputStream dataInputStream = new DataInputStream(this.tls.getInputStream());
        if (dataInputStream.readUnsignedShort() == 9253) {
            int readUnsignedShort = dataInputStream.readUnsignedShort() - 2;
            if (readUnsignedShort < 3 || readUnsignedShort > 2048) {
                throw new IOException("invalid response length");
            }
            byte[] bArr = new byte[readUnsignedShort];
            dataInputStream.readFully(bArr);
            DataInputStream dataInputStream2 = new DataInputStream(new ByteArrayInputStream(bArr));
            if (dataInputStream2.readByte() != -40 || dataInputStream2.readUnsignedByte() != 2 || !uuid.equals(field(dataInputStream2))) {
                throw new IOException("response mismatch");
            }
            int readUnsignedByte = dataInputStream2.readUnsignedByte();
            String field = field(dataInputStream2);
            int readInt = dataInputStream2.readInt();
            long readLong = dataInputStream2.readLong();
            long readLong2 = dataInputStream2.readLong();
            String field2 = field(dataInputStream2);
            if (dataInputStream2.available() != 0 || readUnsignedByte > 3 || readLong < 0 || readLong2 < 0 || ((readUnsignedByte != 0 && (readInt <= 0 || field.length() != 36)) || (readUnsignedByte != 0 && this.account != 0 && (readInt != this.account || !this.challenge.equals(field))))) {
                throw new IOException("invalid account response");
            }
            if (readUnsignedByte != 0) {
                this.account = readInt;
                this.challenge = field;
            } else if (field.isEmpty()) {
                this.challenge = "";
            }
            return new Result(readUnsignedByte, readLong, readLong2, field2, z && readUnsignedByte == 0 && readInt == this.account && !field.isEmpty() && field.equals(this.challenge));
        }
        throw new IOException("invalid frame");
    }

    @Override // java.io.Closeable, java.lang.AutoCloseable
    public void close() throws IOException {
        this.connection.close();
    }
}
