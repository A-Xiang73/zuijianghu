package com.t4game;

import android.os.SystemClock;
import com.t4game.ChiefBoardSnapshot;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.io.IOException;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/* loaded from: classes.dex */
public final class ChiefTournamentBoard {
    private static final int PAGE = 5;

    /* renamed from: W */
    private static final int f1509W = 155;

    /* renamed from: X */
    private static final int f1510X = 5;
    private static ChiefBoardSnapshot data;
    private static Image icon;
    private static String lastError = "";
    private static long lastRequest;
    private static GameWorld owner;
    private static TcpNetwork ownerConnection;
    private static GUser ownerRole;
    private static int page;
    private static int rejected;
    private static GameWorld requestOwner;
    private static int sect;
    private static boolean shown;
    private static long until;

    private ChiefTournamentBoard() {
    }

    public static void clear() {
        data = null;
        owner = null;
        ownerRole = null;
        ownerConnection = null;
        until = 0L;
        shown = false;
        page = 0;
        sect = 0;
    }

    public static byte[] requestPayload() {
        return new byte[]{67, 72, 81, 49, 1};
    }

    public static void tick(GameWorld gameWorld) {
        if (data != null && (gameWorld != owner || gameWorld.user != ownerRole || gameWorld.network != ownerConnection || gameWorld.sceneId != 1119 || gameWorld.user.intId != data.ownRole || gameWorld.user.job != data.ownSect)) {
            clear();
        }
        if (gameWorld != null && gameWorld.sceneId == 1119 && gameWorld.user != null && gameWorld.network != null) {
            long now = now();
            if (requestOwner != gameWorld || now - lastRequest >= 2000) {
                requestOwner = gameWorld;
                lastRequest = now;
                gameWorld.network.SendData(MessageCommands.GOD_OF_WAR_LIST_MSG, requestPayload());
                return;
            }
            return;
        }
        requestOwner = null;
        lastRequest = 0L;
    }

    public static boolean active(GameWorld gameWorld) {
        tick(gameWorld);
        return data != null && data.seconds > 0 && now() < until;
    }

    private static long now() {
        return SystemClock.elapsedRealtime();
    }

    public static boolean receive(GameWorld gameWorld) {
        IoBuffer ioBuffer = gameWorld.readBuffer;
        int messageEnd = ioBuffer.messageEnd() - ioBuffer.getIndex();
        if (messageEnd < 4) {
            return false;
        }
        int i = ioBuffer.getInt();
        ioBuffer.skipByte(-4);
        if (i != 1515012676) {
            return false;
        }
        if (messageEnd > 30000) {
            ioBuffer.skipByte(messageEnd);
            reject("榜单消息过长");
            return true;
        }
        try {
            apply(gameWorld, ChiefBoardSnapshot.parse(ioBuffer.getByteBuffer((short) messageEnd)), now());
        } catch (IOException e) {
            reject(e.getMessage());
        }
        return true;
    }

    private static void reject(String str) {
        rejected++;
        lastError = str;
        System.err.println("[chief-board] rejected: " + str);
    }

    static boolean apply(GameWorld gameWorld, ChiefBoardSnapshot chiefBoardSnapshot, long j) {
        tick(gameWorld);
        if (gameWorld.user == null || gameWorld.sceneId != chiefBoardSnapshot.scene || gameWorld.user.intId != chiefBoardSnapshot.ownRole || gameWorld.user.job != chiefBoardSnapshot.ownSect) {
            return false;
        }
        if (data != null && chiefBoardSnapshot.round == data.round && data.seconds == 0) {
            return false;
        }
        if (data != null && (chiefBoardSnapshot.round < data.round || (chiefBoardSnapshot.round == data.round && chiefBoardSnapshot.revision <= data.revision))) {
            return false;
        }
        boolean z = data == null || chiefBoardSnapshot.round != data.round;
        data = chiefBoardSnapshot;
        owner = gameWorld;
        ownerRole = gameWorld.user;
        ownerConnection = gameWorld.network;
        until = j + (chiefBoardSnapshot.seconds * 1000);
        if (z) {
            sect = chiefBoardSnapshot.ownSect;
            page = 0;
            shown = true;
        }
        page = Math.min(page, Math.max(0, (chiefBoardSnapshot.groups[sect].length - 1) / 5));
        if (chiefBoardSnapshot.seconds == 0) {
            shown = false;
        }
        return true;
    }

    private static int top() {
        return ((Defaults.headBoxImg.getHeight() * 2) - 10) + 28 + 5;
    }

    private static int rowHeight() {
        return Defaults.sfMicro.getHeight();
    }

    private static int listY() {
        return top() + Defaults.f1521sf.getHeight() + Defaults.sfMicro.getHeight() + 5;
    }

    private static int footY() {
        return listY() + (rowHeight() * 5) + 3;
    }

    private static int bottom() {
        return footY() + (Defaults.sfMicro.getHeight() * 3) + 9;
    }

    public static void draw(GameScreen gameScreen, Graphics graphics) {
        GameWorld gameWorld = gameScreen.gameWorld;
        if (gameScreen.State != 10 || !active(gameWorld)) {
            return;
        }
        if (icon == null) {
            icon = Util.createImage("/godlist.png");
        }
        if (icon != null) {
            graphics.drawImage(icon, 10, (Defaults.headBoxImg.getHeight() * 2) - 10, Defaults.TOP_LEFT);
        }
        if (shown) {
            Font font = graphics.getFont();
            int pVar = top();
            int height = Defaults.sfMicro.getHeight();
            UIPainter.getInstance().setGraphics(graphics);
            UIPainter.getInstance().drawPanel((byte) 39, 5, pVar - 3, 155, (bottom() - pVar) + 6);
            graphics.setFont(Defaults.f1521sf);
            graphics.setColor(ClientPalette.FBTopFontColor);
            graphics.drawString("掌门人大比", 82, pVar, Defaults.TOP_HCENTER);
            graphics.setFont(Defaults.sfMicro);
            int height2 = pVar + Defaults.f1521sf.getHeight() + 2;
            graphics.drawString("‹", 14, height2, Defaults.TOP_LEFT);
            graphics.drawString(ChiefBoardSnapshot.SECTS[sect], 82, height2, Defaults.TOP_HCENTER);
            graphics.drawString("›", MessageCommands.SUIT_CREATE_MESSAGE, height2, Defaults.RIGHT_TOP);
            long max = Math.max(0L, ((until - now()) + 999) / 1000);
            StringBuilder append = new StringBuilder().append("剩余 ").append(max / 60).append(":");
            long j = max % 60;
            String sb = append.append(j < 10 ? "0" : "").append(j).toString();
            ChiefBoardSnapshot.Row[] rowArr = data.groups[sect];
            int i = page * 5;
            if (rowArr.length == 0) {
                graphics.setColor(16771776);
                graphics.drawString("暂无参赛积分", 82, listY() + rowHeight(), Defaults.TOP_HCENTER);
            }
            for (int i2 = i; i2 < Math.min(i + 5, rowArr.length); i2++) {
                ChiefBoardSnapshot.Row row = rowArr[i2];
                int listY = listY() + ((i2 - i) * rowHeight());
                graphics.setColor(row.role == data.ownRole ? 16747632 : 16772470);
                String str = String.valueOf(row.score) + "分";
                graphics.drawString(fit(row.rank + "." + row.name, (137 - Defaults.sfMicro.stringWidth(str)) - 6), 11, listY, Defaults.TOP_LEFT);
                graphics.drawString(str, MessageCommands.OUTFIT_UPGRADE_MESSAGE, listY, Defaults.RIGHT_TOP);
            }
            int footY = footY();
            graphics.setColor(11971197);
            int i3 = footY - 3;
            graphics.drawLine(11, i3, MessageCommands.OUTFIT_UPGRADE_MESSAGE, i3);
            int max2 = Math.max(1, ((rowArr.length + 5) - 1) / 5);
            graphics.setColor(16768901);
            graphics.drawString("‹ " + (page + 1) + "/" + max2 + " " + sb.substring(3) + " ›", 82, footY, Defaults.TOP_HCENTER);
            ChiefBoardSnapshot.Row own = data.own();
            graphics.setColor(16757653);
            graphics.drawString("本人·" + ChiefBoardSnapshot.SECTS[data.ownSect], 11, footY + height + 2, Defaults.TOP_LEFT);
            if (own == null) {
                graphics.drawString("暂未上榜", 11, footY + (height * 2) + 2, Defaults.TOP_LEFT);
            } else {
                String str2 = own.score + "分";
                int i4 = footY + (height * 2) + 2;
                graphics.drawString(fit("第" + own.rank + "名", 137 - Defaults.sfMicro.stringWidth(str2)), 11, i4, Defaults.TOP_LEFT);
                graphics.drawString(str2, MessageCommands.OUTFIT_UPGRADE_MESSAGE, i4, Defaults.RIGHT_TOP);
            }
            graphics.setFont(font);
        }
    }

    private static String fit(String str, int i) {
        Font font = Defaults.sfMicro;
        if (font.stringWidth(str) <= i) {
            return str;
        }
        int length = str.length();
        while (length > 0 && font.stringWidth(str.substring(0, length) + "…") > i) {
            length--;
            if (length > 0 && Character.isHighSurrogate(str.charAt(length - 1))) {
                length--;
            }
        }
        return length == 0 ? "" : str.substring(0, length) + "…";
    }

    public static boolean pointer(GameScreen gameScreen) {
        boolean z = false;
        if (gameScreen.State != 10 || !active(gameScreen.gameWorld)) {
            return false;
        }
        int i = PointerUtil.releaseX;
        int i2 = PointerUtil.releaseY;
        if (i < 0 || i2 < 0) {
            return false;
        }
        int height = (Defaults.headBoxImg.getHeight() * 2) - 10;
        if (i >= 10 && i < 35 && i2 >= height && i2 < height + 28) {
            shown = !shown;
            z = true;
        } else if (shown) {
            if (i >= 5 && i < 160 && i2 >= top() - 3 && i2 < bottom() + 3) {
                int pVar = top() + Defaults.f1521sf.getHeight() + 2;
                if (i2 >= pVar && i2 < pVar + Defaults.sfMicro.getHeight()) {
                    sect = (sect + (i >= 82 ? 1 : 5)) % 6;
                    page = 0;
                } else if (i2 >= footY() && i2 < footY() + Defaults.sfMicro.getHeight()) {
                    page = Math.max(0, Math.min(Math.max(1, ((data.groups[sect].length + 5) - 1) / 5) - 1, page + (i < 82 ? -1 : 1)));
                }
                z = true;
            }
        }
        if (z) {
            PointerUtil.releaseX = -1;
            PointerUtil.releaseY = -1;
        }
        return z;
    }

    public static String status() {
        return data == null ? "inactive" : "round=" + data.round + ",revision=" + data.revision + ",sect=" + sect + ",page=" + page + ",shown=" + shown;
    }

    public static int rejected() {
        return rejected;
    }

    public static String lastError() {
        return lastError;
    }
}
