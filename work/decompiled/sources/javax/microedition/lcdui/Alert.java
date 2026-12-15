package javax.microedition.lcdui;

import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import javax.microedition.midlet.MIDlet;

/* loaded from: classes.dex */
public class Alert extends Screen {
    public static final long DEFAULT_TIMEOUT = 3000;
    public static final long FOREVER = -1;
    private Toast alert;
    private Image image;
    private String message;
    private long timeout = DEFAULT_TIMEOUT;
    private String title;

    public Alert(String str) {
        this.title = str;
    }

    @Override // javax.microedition.lcdui.Displayable
    public void disposeDisplayable() {
        this.alert = null;
    }

    public Toast getDialog() {
        return this.alert;
    }

    @Override // javax.microedition.lcdui.Displayable
    public View getView() {
        return null;
    }

    @Override // javax.microedition.lcdui.Displayable
    public void initDisplayable(final MIDlet mIDlet) {
        new Thread() { // from class: javax.microedition.lcdui.Alert.1
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                Looper.prepare();
                Alert.this.alert = new Toast(mIDlet.getActivity());
                TextView textView = new TextView(mIDlet.getActivity());
                textView.setBackgroundColor(-65536);
                textView.setTextSize(20.0f);
                textView.setText(Alert.this.message);
                Alert.this.alert.setView(textView);
                Alert.this.alert.setGravity(17, 0, 0);
                Alert.this.alert.setDuration(1);
                Alert.this.alert.show();
                Looper.loop();
            }
        }.start();
    }

    public void setString(String str) {
        this.message = str;
    }

    public void setTimeout(long j) {
        this.timeout = j;
    }
}
