package javax.microedition.lcdui.game;

import android.graphics.Bitmap;
import android.graphics.Paint;
import android.graphics.Rect;
import com.t4game.Defaults;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/* loaded from: classes.dex */
public abstract class GameCanvas extends Canvas {
    public static final int DOWN_PRESSED = 1048576;
    public static final int FIRE_PRESSED = 8388608;
    public static final int GAME_A_PRESSED = 262144;
    public static final int GAME_B_PRESSED = 131072;
    public static final int GAME_C_PRESSED = 256;
    public static final int GAME_D_PRESSED = 1024;
    public static final int LEFT_PRESSED = 2097152;
    public static final int RIGHT_PRESSED = 4194304;
    public static final int UP_PRESSED = 524288;
    private int actualKeyState;
    private int latchedKeyState;
    Image offscreenBuffer = Image.createImage(getWidth(), getHeight());
    private Paint outputPaint = new Paint(3);
    private Rect outputRect = new Rect();
    private boolean suppressKeyEvents;

    private class KeyAccess {
        private KeyAccess() {
        }

        public void initBuffer() {
            GameCanvas.this.offscreenBuffer = Image.createImage(GameCanvas.this.getWidth(), GameCanvas.this.getHeight());
        }

        public void recordKeyPressed(GameCanvas gameCanvas, int i) {
            int i2 = 1 << i;
            synchronized (gameCanvas) {
                GameCanvas.access$176(GameCanvas.this, i2);
                GameCanvas.access$276(GameCanvas.this, i2);
            }
        }

        public void recordKeyReleased(GameCanvas gameCanvas, int i) {
            int i2 = 1 << i;
            synchronized (gameCanvas) {
                GameCanvas.access$272(GameCanvas.this, i2 ^ (-1));
            }
        }

        public void setActualKeyState(GameCanvas gameCanvas, int i) {
            synchronized (gameCanvas) {
                GameCanvas.this.actualKeyState = i;
            }
        }

        public boolean suppressedKeyEvents(GameCanvas gameCanvas) {
            return gameCanvas.suppressKeyEvents;
        }
    }

    protected GameCanvas(boolean z) {
        this.suppressKeyEvents = z;
    }

    static /* synthetic */ int access$176(GameCanvas gameCanvas, int i) {
        int i2 = gameCanvas.latchedKeyState | i;
        gameCanvas.latchedKeyState = i2;
        return i2;
    }

    static /* synthetic */ int access$272(GameCanvas gameCanvas, int i) {
        int i2 = gameCanvas.actualKeyState & i;
        gameCanvas.actualKeyState = i2;
        return i2;
    }

    static /* synthetic */ int access$276(GameCanvas gameCanvas, int i) {
        int i2 = gameCanvas.actualKeyState | i;
        gameCanvas.actualKeyState = i2;
        return i2;
    }

    public void flushGraphics() {
        repaint();
    }

    public void flushGraphics(int i, int i2, int i3, int i4) {
        repaint(i, i2, i3, i4);
    }

    protected Graphics getGraphics() {
        return this.offscreenBuffer.getGraphics();
    }

    @Override // javax.microedition.lcdui.Displayable
    public int getHeight() {
        return Defaults.FLOATING_DIALOG_WIDTH;
    }

    public int getKeyStates() {
        int i;
        synchronized (this) {
            i = this.latchedKeyState;
            this.latchedKeyState = this.actualKeyState;
        }
        return i;
    }

    @Override // javax.microedition.lcdui.Displayable
    public int getWidth() {
        return MessageCommands.ROLE_BAG_MESSAGE;
    }

    @Override // javax.microedition.lcdui.Canvas
    public void paint(Graphics graphics) {
        android.graphics.Canvas canvas = graphics.canvas;
        Bitmap bitmap = this.offscreenBuffer.getBitmap();
        Rect rect = this.outputRect;
        rect.set(0, 0, canvas.getWidth(), canvas.getHeight());
        canvas.drawBitmap(bitmap, (Rect) null, rect, this.outputPaint);
    }
}
