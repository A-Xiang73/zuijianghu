package javax.wireless.messaging;

import java.util.Date;

/* loaded from: classes.dex */
public class MessageImpl implements Message {
    protected String address;
    protected Date timestamp;

    public MessageImpl(String str, Date date) {
        this.timestamp = date;
        if (str != null) {
            setAddress(str);
        }
    }

    @Override // javax.wireless.messaging.Message
    public String getAddress() {
        return this.address;
    }

    @Override // javax.wireless.messaging.Message
    public Date getTimestamp() {
        return this.timestamp;
    }

    @Override // javax.wireless.messaging.Message
    public void setAddress(String str) {
        this.address = str.startsWith("sms://") ? str.substring("sms://".length()) : str;
    }
}
