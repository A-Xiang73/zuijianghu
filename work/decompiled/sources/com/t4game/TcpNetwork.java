package com.t4game;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import javax.microedition.p070io.Connector;
import javax.microedition.p070io.SocketConnection;

/* loaded from: classes.dex */
public class TcpNetwork {
    private static final int LOOP_TIMES = 6;
    public static String connection;
    public static InputStream dis;
    public static OutputStream dos;
    public static byte firNet;

    /* renamed from: is */
    public static DataInputStream f1647is;

    /* renamed from: os */
    public static DataOutputStream f1648os;
    private GameCanvasController gameConrol;
    final short getBuffMaxLength;
    final byte getBuffMaxOneTick;
    private int index;
    int length;
    _MessageReciever messageReciever;
    public DataInputStream ownedInput;
    public DataOutputStream ownedOutput;
    public PageIo pageIo;
    private byte[] recTemp;
    public byte[] recivedBuffer;

    /* renamed from: sc */
    private SocketConnection f1649sc;
    public byte tcpState;
    public static boolean sendBlock = true;
    public static boolean tcpOpen = true;
    public static short secneId = 100;
    public static byte TCP_NORMAL_STATE = 0;
    public static byte TCP_OUTPUT_ERR_STATE = 1;
    public static byte TCP_INPUT_ERR_STATE = 2;
    public static byte TCP_NOTCONNECTION_ERR_STATE = 3;
    public static byte TCP_OPEN = 4;

    private class _MessageReciever implements Runnable {
        private Thread recieveThread = new Thread(this);

        public _MessageReciever() {
            this.recieveThread.start();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void release() {
            this.recieveThread = null;
        }

        @Override // java.lang.Runnable
        public final void run() {
            PageIo pageIo = TcpNetwork.this.pageIo;
            if (pageIo != null) {
                pageIo.receiveLoop();
            }
        }
    }

    public TcpNetwork(GameCanvasController gameCanvasController) {
        this.getBuffMaxOneTick = (byte) 10;
        this.getBuffMaxLength = (short) 1024;
        this.tcpState = (byte) 0;
        this.recivedBuffer = new byte[10240];
        this.index = 0;
        tcpOpen = opened();
        if (!tcpOpen) {
            System.out.println("TcpNetwork:认证轮询连接失败");
            return;
        }
        GameCanvasController.firstTcpDetect = false;
        GameCanvasController.isStartToConnectTcp = false;
        start(gameCanvasController);
    }

    public TcpNetwork(GameCanvasController gameCanvasController, String str) {
        this.getBuffMaxOneTick = (byte) 10;
        this.getBuffMaxLength = (short) 1024;
        this.tcpState = (byte) 0;
        this.recivedBuffer = new byte[10240];
        this.index = 0;
        connection = "socket://" + str;
        tcpOpen = open(connection);
        if (tcpOpen) {
            start(gameCanvasController);
        } else {
            System.out.println("TcpNetwork:服务器直接连接失败");
        }
    }

    private void close() {
        BackgroundSession.closed(this);
        PageIo.closeNetwork(this, this.f1649sc);
        this.messageReciever = null;
        this.f1649sc = null;
        this.ownedInput = null;
        this.ownedOutput = null;
    }

    private String getAuthUrl(boolean z) {
        return z ? ConnectionConstants.DNS_4_NET : ConnectionConstants.DNS_4_WAP;
    }

    private IoBuffer getCurBuffer() {
        GameWorld gameWorld;
        GameCanvasController gameCanvasController = this.gameConrol;
        if (gameCanvasController == null) {
            return null;
        }
        if (GameCanvasController.isAuthenticate) {
            return gameCanvasController.readBuffer;
        }
        GameScreen gameScreen = gameCanvasController.gameScreen;
        if (gameScreen == null || (gameWorld = gameScreen.gameWorld) == null) {
            return null;
        }
        return gameWorld.readBuffer;
    }

    private boolean open(String str) {
        try {
            this.f1649sc = (SocketConnection) Connector.open(str, 3, false);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean opened() {
        for (byte b = 0; b < 6; b = (byte) (b + 1)) {
            boolean z = b % 2 == 0;
            connection = "socket://" + getAuthUrl(z);
            if (open(connection)) {
                Defaults.netType = z ? (byte) 2 : (byte) 0;
                return true;
            }
        }
        connection = null;
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void recieveData() {
        this.pageIo.readFrame();
    }

    private void setBuffData() {
    }

    private void start(GameCanvasController gameCanvasController) {
        try {
            this.tcpState = TCP_NORMAL_STATE;
            this.gameConrol = gameCanvasController;
            this.f1649sc.setSocketOption((byte) 2, 1);
            this.f1649sc.setSocketOption((byte) 0, 1);
            this.f1649sc.setSocketOption((byte) 1, 5);
            DataInputStream dataInputStream = new DataInputStream(new BufferedInputStream(this.f1649sc.openInputStream()));
            f1647is = dataInputStream;
            this.ownedInput = dataInputStream;
            DataOutputStream dataOutputStream = new DataOutputStream(new BufferedOutputStream(this.f1649sc.openOutputStream()));
            f1648os = dataOutputStream;
            this.ownedOutput = dataOutputStream;
            this.pageIo = new PageIo(this, gameCanvasController, this.f1649sc, this.ownedInput, this.ownedOutput);
            this.messageReciever = new _MessageReciever();
            this.tcpState = TCP_OPEN;
            Defaults.lastRecvedTime = System.currentTimeMillis();
            sendBlock = true;
            this.gameConrol.sendChannelInfo(this);
        } catch (Exception e) {
            stop();
            this.tcpState = TCP_NOTCONNECTION_ERR_STATE;
            GameCanvasController.isStartToConnectTcp = false;
            e.printStackTrace();
        }
    }

    public final boolean SendData(int i, byte[] bArr) {
        DataOutputStream dataOutputStream = this.ownedOutput;
        if (sendBlock && dataOutputStream != null) {
            if (i == 1 || i == 11 || i != 133) {
            }
            try {
                if (GameCanvasController.isAuthenticate) {
                    Authenticate.clearHttpProcessResult();
                }
                if (Defaults.isNeedChangePreHeadServerid) {
                    Defaults.isNeedChangePreHeadServerid = false;
                    Defaults.setPre_HEAD_SERVERID();
                }
                dataOutputStream.writeShort(9253);
                short length = (short) (bArr.length + 3);
                if (GameCanvasController.isAuthenticate) {
                    int i2 = Defaults.netType == 0 ? 3 : 0;
                    dataOutputStream.writeShort(length);
                    dataOutputStream.writeByte(i2);
                } else {
                    dataOutputStream.writeShort((short) (length + 1));
                    dataOutputStream.writeByte(-3);
                    dataOutputStream.writeByte(Defaults.HEAD_SERVERID);
                }
                dataOutputStream.writeShort((short) i);
                dataOutputStream.write(bArr);
                dataOutputStream.flush();
                PageIo pageIo = this.pageIo;
                if (pageIo != null) {
                    pageIo.noteRequest(i);
                }
                return true;
            } catch (IOException e) {
                this.tcpState = TCP_OUTPUT_ERR_STATE;
                e.printStackTrace();
                return false;
            }
        }
        return false;
    }

    public void getBuffData(byte b) {
        IoBuffer curBuffer;
        PageIo pageIo = this.pageIo;
        if (pageIo == null || (curBuffer = getCurBuffer()) == null) {
            return;
        }
        pageIo.drainTo(curBuffer);
    }

    public boolean isUrlGS(String str) {
        return !UtilString.empty(str);
    }

    public void stop() {
        close();
    }
}
