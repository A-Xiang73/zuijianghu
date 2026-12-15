package javax.microedition.lcdui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Rect;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import com.t4game.Device;
import com.t4game.jianghv.C0561R;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import j2ab.android.app.J2ABMIDletActivity;
import j2ab.android.lcdui.ControllerLayer;
import javax.microedition.midlet.MIDlet;

/* loaded from: classes.dex */
public abstract class Canvas extends Displayable implements View.OnKeyListener {
    public static final int DOWN = 20;
    public static final int FIRE = 23;
    public static final int GAME_A = 18;
    public static final int GAME_B = 17;
    public static final int GAME_C = 8;
    public static final int GAME_D = 10;
    public static final int KEY_NUM0 = 7;
    public static final int KEY_NUM1 = 8;
    public static final int KEY_NUM2 = 9;
    public static final int KEY_NUM3 = 10;
    public static final int KEY_NUM4 = 11;
    public static final int KEY_NUM5 = 12;
    public static final int KEY_NUM6 = 13;
    public static final int KEY_NUM7 = 14;
    public static final int KEY_NUM8 = 15;
    public static final int KEY_NUM9 = 16;
    public static final int KEY_POUND = 18;
    public static final int KEY_STAR = 17;
    public static final int LEFT = 21;
    public static final int RIGHT = 22;

    /* renamed from: UP */
    public static final int f1709UP = 19;
    private CanvasView canvasView;
    private ControllerLayer controller;
    private Graphics graphics;
    private SurfaceHolder holder;
    private Rect rect;
    private boolean useController = false;

    private class CanvasView extends SurfaceView {
        private Graphics graphics;

        public CanvasView(Context context) {
            super(context);
            setFocusable(true);
            Canvas.this.rect = new Rect(0, 0, J2ABMIDletActivity.displayWidth, J2ABMIDletActivity.displayHeight);
        }

        private int getMeKeyCode(int i) {
            switch (i) {
                case 19:
                    return -1;
                case 20:
                    return -2;
                case 21:
                    return -3;
                case 22:
                    return -4;
                case 23:
                    return -5;
                case 44:
                    return -7;
                case MessageCommands.ROLE_ENTERSCENE_REQUEST_MESSAGE /* 45 */:
                    return -6;
                default:
                    return Device.KEY_NULL;
            }
        }

        @Override // android.view.View, android.view.KeyEvent.Callback
        public boolean onKeyDown(int i, KeyEvent keyEvent) {
            if (keyEvent.getRepeatCount() == 0) {
                Canvas.this.keyPressed(getMeKeyCode(i));
            } else {
                Canvas.this.keyRepeated(getMeKeyCode(i));
            }
            return super.onKeyDown(i, keyEvent);
        }

        @Override // android.view.View, android.view.KeyEvent.Callback
        public boolean onKeyUp(int i, KeyEvent keyEvent) {
            Canvas.this.keyReleased(getMeKeyCode(i));
            return super.onKeyUp(i, keyEvent);
        }

        @Override // android.view.View
        protected void onSizeChanged(int i, int i2, int i3, int i4) {
        }

        @Override // android.view.View
        public boolean onTouchEvent(MotionEvent motionEvent) {
            int round = Math.round((motionEvent.getX() * 640.0f) / getWidth());
            int round2 = Math.round((motionEvent.getY() * 360.0f) / getHeight());
            int action = motionEvent.getAction();
            switch (action) {
                case 0:
                    Canvas.this.pointerPressed(round, round2);
                    break;
                case 1:
                    Canvas.this.pointerReleased(round, round2);
                    break;
                case 2:
                    Canvas.this.pointerDragged(round, round2);
                    break;
            }
            if (!Canvas.this.useController) {
                return true;
            }
            Canvas.this.controller.injectTouchEvent(round, round2, action);
            return true;
        }

        @Override // android.view.View
        public void onWindowFocusChanged(boolean z) {
            if (z) {
                Canvas.this.showNotify();
            } else {
                Canvas.this.hideNotify();
            }
            super.onWindowFocusChanged(z);
        }
    }

    protected Canvas() {
    }

    @Override // javax.microedition.lcdui.Displayable
    public void disposeDisplayable() {
        this.canvasView.setOnKeyListener(null);
        this.canvasView = null;
        this.holder = null;
    }

    public int getGameAction(int i) {
        return i;
    }

    public int getKeyCode(int i) {
        return i;
    }

    @Override // javax.microedition.lcdui.Displayable
    public View getView() {
        return this.canvasView;
    }

    public boolean hasPointerEvents() {
        return true;
    }

    @Override // javax.microedition.lcdui.Displayable
    public void initDisplayable(MIDlet mIDlet) {
        if (this.canvasView == null) {
            this.canvasView = new CanvasView(mIDlet.getActivity());
            this.holder = this.canvasView.getHolder();
            try {
                this.holder.setType(1);
            } catch (Exception e) {
                try {
                    this.holder.setType(2);
                } catch (Exception e2) {
                    this.holder.setType(0);
                }
            }
            this.holder.setFormat(4);
            this.canvasView.setId(10000);
        }
        this.canvasView.setClickable(false);
        this.canvasView.setHapticFeedbackEnabled(false);
        this.canvasView.setKeepScreenOn(true);
        this.canvasView.setLongClickable(false);
        this.canvasView.setDrawingCacheEnabled(false);
        this.canvasView.setWillNotCacheDrawing(true);
        this.canvasView.setWillNotDraw(true);
        this.canvasView.setFocusable(true);
        this.canvasView.setFocusableInTouchMode(true);
        this.canvasView.requestFocus();
        this.canvasView.setOnKeyListener(this);
        if (this.useController) {
            this.controller = new ControllerLayer(this, getWidth(), getHeight());
        }
    }

    protected void keyPressed(int i) {
    }

    protected void keyReleased(int i) {
    }

    protected void keyRepeated(int i) {
    }

    @Override // javax.microedition.lcdui.Displayable
    public boolean onCancel() {
        if (this.commands.size() <= 0) {
            new AlertDialog.Builder(getView().getContext()).setTitle("提示").setMessage(C0561R.string.quit_alert_string).setPositiveButton(C0561R.string.confirm, new DialogInterface.OnClickListener() { // from class: javax.microedition.lcdui.Canvas.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    ((Activity) Canvas.this.canvasView.getContext()).finish();
                }
            }).setNegativeButton(C0561R.string.cancel, (DialogInterface.OnClickListener) null).show();
            return false;
        }
        Command cancelCommond = getCancelCommond();
        if (cancelCommond == null) {
            return true;
        }
        getCommandListener().commandAction(cancelCommond, this);
        return false;
    }

    @Override // android.view.View.OnKeyListener
    public boolean onKey(View view, int i, KeyEvent keyEvent) {
        if (view != this.canvasView) {
            return false;
        }
        if (keyEvent.getAction() != 0) {
            if (keyEvent.getAction() != 1) {
                return false;
            }
            keyReleased(i);
            return false;
        }
        if (keyEvent.getRepeatCount() == 0) {
            keyPressed(i);
            return false;
        }
        keyRepeated(i);
        return false;
    }

    protected abstract void paint(Graphics graphics);

    protected void pointerDragged(int i, int i2) {
    }

    protected void pointerPressed(int i, int i2) {
    }

    protected void pointerReleased(int i, int i2) {
    }

    public void repaint() {
        android.graphics.Canvas lockCanvas;
        if (this.holder == null || (lockCanvas = this.holder.lockCanvas(this.rect)) == null) {
            return;
        }
        try {
            if (this.graphics == null) {
                this.graphics = new Graphics(lockCanvas, null);
            } else {
                this.graphics.canvas = lockCanvas;
            }
            paint(this.graphics);
            if (this.useController) {
                this.controller.paint(this.graphics);
            }
        } finally {
            if (lockCanvas != null) {
                this.holder.unlockCanvasAndPost(lockCanvas);
            }
        }
    }

    public void repaint(int i, int i2, int i3, int i4) {
        if (this.canvasView != null) {
            this.canvasView.postInvalidate(i, i2, i + i3, i2 + i4);
        }
    }

    public void serviceRepaints() {
    }

    public void setFullScreenMode(boolean z) {
    }
}
