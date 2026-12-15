package javax.microedition.lcdui;

import android.view.View;
import com.t4game.ClientPalette;
import java.util.Hashtable;
import javax.microedition.midlet.MIDlet;

/* loaded from: classes.dex */
public class Display {
    public static final int ALERT = 1;
    public static final int CHOICE_GROUP_ELEMENT = 2;
    public static final int COLOR_BACKGROUND = 0;
    public static final int COLOR_BORDER = 2;
    public static final int COLOR_FOREGROUND = 1;
    public static final int COLOR_HIGHLIGHTED_BACKGROUND = 3;
    public static final int COLOR_HIGHLIGHTED_BORDER = 5;
    public static final int COLOR_HIGHLIGHTED_FOREGROUND = 4;
    private static final Hashtable<MIDlet, Display> DISPLAYS = new Hashtable<>(1);
    public static final int LIST_ELEMENT = 0;
    private Displayable current;
    private MIDlet midlet;

    private Display(MIDlet mIDlet) {
        this.midlet = mIDlet;
    }

    public static Display getDisplay(MIDlet mIDlet) {
        Display display = DISPLAYS.get(mIDlet);
        if (display != null) {
            return display;
        }
        Display display2 = new Display(mIDlet);
        DISPLAYS.put(mIDlet, display2);
        return display2;
    }

    public int getBestImageHeight(int i) {
        return 48;
    }

    public int getBestImageWidth(int i) {
        return 48;
    }

    public int getColor(int i) {
        switch (i) {
            case 0:
            case 4:
                return 0;
            case 1:
                return 16777215;
            case 2:
                return ClientPalette.uichoiebox_single_fill;
            case 3:
                return 16745984;
            case 5:
                return 11184810;
            default:
                return 16711680;
        }
    }

    public Displayable getCurrent() {
        return this.current;
    }

    public MIDlet getMIDlet() {
        return this.midlet;
    }

    public void setCurrent(Alert alert, Displayable displayable) {
        if (displayable != null) {
            setCurrent(displayable);
        }
        if (alert != null) {
            alert.getDialog().show();
        }
    }

    public void setCurrent(final Displayable displayable) {
        if (displayable instanceof Alert) {
            displayable.initDisplayable(this.midlet);
        } else if (displayable != this.current) {
            final Displayable displayable2 = this.current;
            this.current = displayable;
            this.midlet.invokeAndWait(new Runnable() { // from class: javax.microedition.lcdui.Display.1
                @Override // java.lang.Runnable
                public void run() {
                    View view;
                    if (displayable2 != null) {
                        displayable2.setCurrentDisplay(null);
                        displayable2.disposeDisplayable();
                    }
                    if (displayable != null) {
                        displayable.setCurrentDisplay(Display.this);
                        displayable.initDisplayable(Display.this.midlet);
                        view = displayable.getView();
                    } else {
                        view = null;
                    }
                    if (view != null) {
                        Display.this.midlet.getActivity().setContentView(view);
                    }
                    if (view != null) {
                        view.requestFocus();
                    }
                }
            });
        }
    }
}
