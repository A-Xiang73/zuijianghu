package com.t4game;

import javax.microedition.lcdui.Graphics;

/* loaded from: classes.dex */
public abstract class GMap extends GBaseData {
    public static final byte LAYER_NUM = 3;
    public static final byte LAYER_OBJECT = 1;
    public static final byte LAYER_SKY = 2;
    public static final byte LAYER_TERRAIN = 0;
    public static final byte SCENEMAP_GH = 20;
    public static final byte SCENEMAP_GW = 20;
    public static final boolean SCENE_USE_MAP_BLOCK = false;
    public static final byte STORE_COMMON = 0;
    public static final byte STORE_NUM = 2;
    public static final byte STORE_SPRITE = 1;
    public static final byte WORLDMAP_GH = 10;
    public static final byte WORLDMAP_GW = 10;
    public int WGH;
    public int WGW;
    public byte countryId;
    public byte mapType;
    public int map_gh;
    public byte[] map_gs;
    public int map_gw;
    public int map_h;
    public int map_w;
    public String name;
    public GImageData tileImageData;
    public int win_gx2;
    public int win_gy2;
    public int win_x2;
    public int win_y2;
    public short lowLevel = 1;
    public short highLevel = 1;
    public short worldMapDataId = -1;
    public int backColor = -1;

    /* renamed from: GW */
    public byte f1547GW = 8;
    public byte GW2 = 4;

    /* renamed from: GH */
    public byte f1546GH = 8;
    public byte GH2 = 4;

    /* renamed from: WX */
    public int f1550WX = 0;

    /* renamed from: WY */
    public int f1551WY = 0;
    public int WX2 = 0;
    public int WY2 = 0;
    public int screen_mapx = 0;
    public int screen_mapy = 0;
    public int win_x = -1;
    public int win_y = -1;
    public int win_gx = -1;
    public int win_gy = -1;
    public boolean ready = false;
    public boolean win_g_upd = false;
    public short renderFrame = 0;

    /* renamed from: WW */
    public int f1549WW = Defaults.CANVAS_W;
    public int WW2 = Defaults.CANVAS_WW;

    /* renamed from: WH */
    public int f1548WH = Defaults.CANVAS_H;
    public int WH2 = Defaults.CANVAS_HH;

    public static final int sceneX2WorldX(int i) {
        return Device.sceneX2WorldX(i);
    }

    public static final int sceneY2WorldY(int i) {
        return Device.sceneY2WorldY(i);
    }

    public static final int worldX2SceneX(int i) {
        return Device.worldX2SceneX(i);
    }

    public static final int worldY2SceneY(int i) {
        return Device.worldY2SceneY(i);
    }

    public void draw(Graphics graphics) {
        if (this.backColor != -1) {
            graphics.setColor(this.backColor);
            graphics.fillRect(this.f1550WX, this.f1551WY, this.f1549WW, this.f1548WH);
        }
    }

    public final int getGridRemainderX(int i) {
        return i % this.f1547GW;
    }

    public final int getGridRemainderY(int i) {
        return i % this.f1546GH;
    }

    public final int gridX2SceneX(int i) {
        return this.f1547GW * i;
    }

    public final int gridY2SceneY(int i) {
        return this.f1546GH * i;
    }

    @Override // com.t4game.GBaseData, com.t4game.AbstractPoolObject
    public void release() {
        super.release();
        this.map_gs = null;
        if (this.tileImageData != null) {
            GDataManager.releaseObjectData(this.tileImageData);
        }
        this.tileImageData = null;
        this.name = null;
        this.ready = false;
    }

    public final int sceneX2GridX(int i) {
        return i / this.f1547GW;
    }

    public final int sceneY2GridY(int i) {
        return i / this.f1546GH;
    }

    public void setWinDimension(int i, int i2, int i3, int i4) {
        this.f1550WX = i;
        this.f1551WY = i2;
        this.f1549WW = i3;
        this.f1548WH = i4;
        this.WW2 = i3 / 2;
        this.WH2 = i4 / 2;
        this.WX2 = this.f1550WX + this.f1549WW;
        this.WY2 = this.f1551WY + this.f1548WH;
        if (this.f1549WW % this.f1547GW == 0) {
            this.WGW = (this.f1549WW / this.f1547GW) + 1;
        } else {
            this.WGW = (this.f1549WW / this.f1547GW) + 2;
        }
        if (this.f1548WH % this.f1546GH == 0) {
            this.WGH = (this.f1548WH / this.f1546GH) + 1;
        } else {
            this.WGH = (this.f1548WH / this.f1546GH) + 2;
        }
    }

    public void setWinGridSize(int i, int i2) {
        this.f1547GW = (byte) i;
        this.f1546GH = (byte) i2;
        this.GW2 = (byte) (this.f1547GW >> 1);
        this.GH2 = (byte) (this.f1546GH >> 1);
    }

    public abstract void setWinPos(int i, int i2);

    public abstract void update();
}
