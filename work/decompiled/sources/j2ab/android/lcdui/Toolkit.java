package j2ab.android.lcdui;

import android.os.Handler;
import android.view.View;
import android.widget.TextView;

/* loaded from: classes.dex */
public interface Toolkit {
    Handler getHandler();

    int getScreenHeight();

    int getScreenWidth();

    View inflate(int i);

    void invokeAndWait(Runnable runnable);

    void sendBackKeyDown();

    void setDefualTypeface(TextView textView);
}
