package javax.wireless.messaging;

/* loaded from: classes.dex */
public interface BinaryMessage extends Message {
    byte[] getPayloadData();

    void setPayloadData(byte[] bArr);
}
