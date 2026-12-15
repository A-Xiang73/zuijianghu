package javax.microedition.lcdui;

import android.app.Activity;
import android.content.Context;
import android.text.InputFilter;
import android.text.method.ArrowKeyMovementMethod;
import android.text.method.PasswordTransformationMethod;
import android.text.method.SingleLineTransformationMethod;
import android.text.method.TransformationMethod;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.t4game.jianghv.C0561R;
import javax.microedition.midlet.MIDlet;

/* loaded from: classes.dex */
public class TextField extends Item implements Runnable {
    public static final int ANY = 0;
    public static final int DECIMAL = 1;
    public static final int EMAILADDR = 2;
    public static final int INITIAL_CAPS_SENTENCE = 4;
    public static final int INITIAL_CAPS_WORD = 8;
    public static final int NON_PREDICTIVE = 16;
    public static final int NUMERIC = 32;
    public static final int PASSWORD = 64;
    public static final int PHONENUMBER = 128;
    public static final int SENSITIVE = 256;
    public static final int UNEDITABLE = 1024;
    public static final int URL = 512;
    private int constraints;
    private String label;
    private TextView labelView;
    private int maxSize;
    private MIDlet midlet;
    private String text;
    private TextView textView;
    private LinearLayout view;

    public TextField(String str, String str2, int i, int i2) {
        this.label = str;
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
        System.out.println("Text field max size " + this.maxSize);
        if (this.maxSize > 0) {
            editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(this.maxSize)});
        }
        return editText;
    }

    @Override // javax.microedition.lcdui.Item
    public void dispose() {
        this.text = this.textView.getText().toString();
        this.view = null;
        this.textView = null;
        this.labelView = null;
    }

    public int getConstraints() {
        return this.constraints;
    }

    @Override // javax.microedition.lcdui.Item
    public String getLabel() {
        return this.label;
    }

    public int getMaxSize() {
        return this.maxSize;
    }

    public String getString() {
        return this.textView != null ? this.textView.getText().toString() : this.text;
    }

    @Override // javax.microedition.lcdui.Item
    public View getView() {
        return this.view;
    }

    @Override // javax.microedition.lcdui.Item
    public void init(MIDlet mIDlet, ViewGroup viewGroup) {
        this.midlet = mIDlet;
        Activity activity = mIDlet.getActivity();
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        TextView textView = new TextView(activity);
        TextView createTextView = createTextView(this.constraints, activity);
        textView.setText(this.label);
        createTextView.setText(this.text);
        linearLayout.addView(textView);
        linearLayout.addView(createTextView);
        this.view = linearLayout;
        this.labelView = textView;
        this.textView = createTextView;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.labelView.setText(this.label);
    }

    public void setConstraints(int i) {
        this.constraints = i;
    }

    @Override // javax.microedition.lcdui.Item
    public void setLabel(String str) {
        this.label = str;
        if (this.labelView != null) {
            this.midlet.getHandler().post(this);
        }
    }

    public void setMaxSize(int i) {
        this.maxSize = i;
    }

    public void setString(String str) {
        this.text = str;
        if (this.textView != null) {
            this.textView.setText(str);
        }
    }

    public int size() {
        return getString().length();
    }
}
