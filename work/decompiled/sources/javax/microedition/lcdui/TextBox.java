package javax.microedition.lcdui;

import android.content.Context;
import android.text.InputFilter;
import android.text.method.ArrowKeyMovementMethod;
import android.text.method.PasswordTransformationMethod;
import android.text.method.SingleLineTransformationMethod;
import android.text.method.TransformationMethod;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import com.t4game.jianghv.C0561R;
import javax.microedition.midlet.MIDlet;

/* loaded from: classes.dex */
public class TextBox extends Screen implements Runnable {
    private int constraints;
    private int maxSize;
    private MIDlet midlet;
    private String text;
    private TextView textView;
    private String title;

    public TextBox(String str, String str2, int i, int i2) {
        this.title = str;
        this.text = str2;
        this.maxSize = i;
        this.constraints = i2;
    }

    private TextView createTextView(int i, Context context) {
        boolean z = (i & 1024) == 0;
        Log.i("**************", z + "---add des");
        if (!z) {
            return new TextView(context);
        }
        ArrowKeyMovementMethod arrowKeyMovementMethod = new ArrowKeyMovementMethod();
        TransformationMethod passwordTransformationMethod = (i & 64) > 0 ? new PasswordTransformationMethod() : new SingleLineTransformationMethod();
        EditText editText = new EditText(context);
        editText.setBackgroundResource(C0561R.drawable.tinput);
        editText.setTextColor(context.getResources().getColor(C0561R.color.white));
        editText.setMovementMethod(arrowKeyMovementMethod);
        editText.setTransformationMethod(passwordTransformationMethod);
        if (this.maxSize > 0) {
            editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(this.maxSize)});
        }
        return editText;
    }

    @Override // javax.microedition.lcdui.Displayable
    public void disposeDisplayable() {
        this.textView = null;
        this.midlet = null;
    }

    public int getConstraints() {
        return this.constraints;
    }

    public int getMaxSize() {
        return this.maxSize;
    }

    public String getString() {
        return this.textView != null ? this.textView.getText().toString() : this.text;
    }

    @Override // javax.microedition.lcdui.Displayable
    public View getView() {
        return this.textView;
    }

    @Override // javax.microedition.lcdui.Displayable
    public void initDisplayable(MIDlet mIDlet) {
        this.midlet = mIDlet;
        TextView createTextView = createTextView(this.constraints, mIDlet.getActivity());
        createTextView.setText(this.text);
        this.textView = createTextView;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.textView != null) {
            this.textView.setText(this.text);
        }
    }

    public void setConstraints(int i) {
        this.constraints = i;
    }

    public void setMaxSize(int i) {
        this.maxSize = i;
    }

    public void setString(String str) {
        this.text = str;
        if (this.textView != null) {
            this.midlet.getHandler().post(this);
        }
    }
}
