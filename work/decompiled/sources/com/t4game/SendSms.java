package com.t4game;

/* loaded from: classes.dex */
public class SendSms {
    public byte SEND_SUCCESS = 0;
    public byte SEND_USERCANCLE = 1;
    public byte SEND_FAIL = 2;
    public byte SEND_NOREC = -1;

    /* JADX WARN: Removed duplicated region for block: B:65:0x0087 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Type inference failed for: r0v0, types: [byte] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public byte sendMessage(java.lang.String r6, java.lang.String r7, int r8) {
        /*
            r5 = this;
            byte r0 = r5.SEND_FAIL
            r1 = 0
            java.lang.StringBuilder r0 = new java.lang.StringBuilder     // Catch: java.lang.SecurityException -> L44 java.io.InterruptedIOException -> L54 java.io.IOException -> L64 java.lang.Exception -> L74 java.lang.Throwable -> L84
            r0.<init>()     // Catch: java.lang.SecurityException -> L44 java.io.InterruptedIOException -> L54 java.io.IOException -> L64 java.lang.Exception -> L74 java.lang.Throwable -> L84
            java.lang.String r2 = "sms://"
            java.lang.StringBuilder r0 = r0.append(r2)     // Catch: java.lang.SecurityException -> L44 java.io.InterruptedIOException -> L54 java.io.IOException -> L64 java.lang.Exception -> L74 java.lang.Throwable -> L84
            java.lang.StringBuilder r0 = r0.append(r6)     // Catch: java.lang.SecurityException -> L44 java.io.InterruptedIOException -> L54 java.io.IOException -> L64 java.lang.Exception -> L74 java.lang.Throwable -> L84
            java.lang.String r2 = r0.toString()     // Catch: java.lang.SecurityException -> L44 java.io.InterruptedIOException -> L54 java.io.IOException -> L64 java.lang.Exception -> L74 java.lang.Throwable -> L84
            javax.microedition.io.Connection r0 = javax.microedition.p070io.Connector.open(r2)     // Catch: java.lang.SecurityException -> L44 java.io.InterruptedIOException -> L54 java.io.IOException -> L64 java.lang.Exception -> L74 java.lang.Throwable -> L84
            javax.wireless.messaging.MessageConnection r0 = (javax.wireless.messaging.MessageConnection) r0     // Catch: java.lang.SecurityException -> L44 java.io.InterruptedIOException -> L54 java.io.IOException -> L64 java.lang.Exception -> L74 java.lang.Throwable -> L84
            r1 = 0
            r3 = r1
        L1e:
            if (r3 >= r8) goto L36
            java.lang.String r1 = "text"
            javax.wireless.messaging.Message r1 = r0.newMessage(r1)     // Catch: java.lang.Throwable -> L90 java.lang.Exception -> L95 java.io.IOException -> L97 java.io.InterruptedIOException -> L99 java.lang.SecurityException -> L9b
            javax.wireless.messaging.TextMessage r1 = (javax.wireless.messaging.TextMessage) r1     // Catch: java.lang.Throwable -> L90 java.lang.Exception -> L95 java.io.IOException -> L97 java.io.InterruptedIOException -> L99 java.lang.SecurityException -> L9b
            r1.setAddress(r2)     // Catch: java.lang.Throwable -> L90 java.lang.Exception -> L95 java.io.IOException -> L97 java.io.InterruptedIOException -> L99 java.lang.SecurityException -> L9b
            r1.setPayloadText(r7)     // Catch: java.lang.Throwable -> L90 java.lang.Exception -> L95 java.io.IOException -> L97 java.io.InterruptedIOException -> L99 java.lang.SecurityException -> L9b
            r0.send(r1)     // Catch: java.lang.Throwable -> L90 java.lang.Exception -> L95 java.io.IOException -> L97 java.io.InterruptedIOException -> L99 java.lang.SecurityException -> L9b
            int r1 = r3 + 1
            byte r1 = (byte) r1     // Catch: java.lang.Throwable -> L90 java.lang.Exception -> L95 java.io.IOException -> L97 java.io.InterruptedIOException -> L99 java.lang.SecurityException -> L9b
            r3 = r1
            goto L1e
        L36:
            byte r1 = r5.SEND_SUCCESS     // Catch: java.lang.Throwable -> L90 java.lang.Exception -> L95 java.io.IOException -> L97 java.io.InterruptedIOException -> L99 java.lang.SecurityException -> L9b
            if (r0 == 0) goto L3d
            r0.close()     // Catch: java.io.IOException -> L3f
        L3d:
            r0 = r1
        L3e:
            return r0
        L3f:
            r0 = move-exception
            r0.printStackTrace()
            goto L3d
        L44:
            r0 = move-exception
            r0 = r1
        L46:
            byte r1 = r5.SEND_USERCANCLE     // Catch: java.lang.Throwable -> L90
            if (r0 == 0) goto L4d
            r0.close()     // Catch: java.io.IOException -> L4f
        L4d:
            r0 = r1
            goto L3e
        L4f:
            r0 = move-exception
            r0.printStackTrace()
            goto L4d
        L54:
            r0 = move-exception
            r0 = r1
        L56:
            byte r1 = r5.SEND_FAIL     // Catch: java.lang.Throwable -> L90
            if (r0 == 0) goto L5d
            r0.close()     // Catch: java.io.IOException -> L5f
        L5d:
            r0 = r1
            goto L3e
        L5f:
            r0 = move-exception
            r0.printStackTrace()
            goto L5d
        L64:
            r0 = move-exception
            r0 = r1
        L66:
            byte r1 = r5.SEND_FAIL     // Catch: java.lang.Throwable -> L90
            if (r0 == 0) goto L6d
            r0.close()     // Catch: java.io.IOException -> L6f
        L6d:
            r0 = r1
            goto L3e
        L6f:
            r0 = move-exception
            r0.printStackTrace()
            goto L6d
        L74:
            r0 = move-exception
            r0 = r1
        L76:
            byte r1 = r5.SEND_NOREC     // Catch: java.lang.Throwable -> L90
            if (r0 == 0) goto L7d
            r0.close()     // Catch: java.io.IOException -> L7f
        L7d:
            r0 = r1
            goto L3e
        L7f:
            r0 = move-exception
            r0.printStackTrace()
            goto L7d
        L84:
            r0 = move-exception
        L85:
            if (r1 == 0) goto L8a
            r1.close()     // Catch: java.io.IOException -> L8b
        L8a:
            throw r0
        L8b:
            r1 = move-exception
            r1.printStackTrace()
            goto L8a
        L90:
            r1 = move-exception
            r4 = r1
            r1 = r0
            r0 = r4
            goto L85
        L95:
            r1 = move-exception
            goto L76
        L97:
            r1 = move-exception
            goto L66
        L99:
            r1 = move-exception
            goto L56
        L9b:
            r1 = move-exception
            goto L46
        */
        throw new UnsupportedOperationException("Method not decompiled: com.t4game.SendSms.sendMessage(java.lang.String, java.lang.String, int):byte");
    }
}
