package j2ab.android.lcdui;

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import com.t4game.jianghv.C0561R;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Image;
import javax.microedition.midlet.MIDlet;

/* loaded from: classes.dex */
public class RadioBoxGroup extends GroupItem {
    private RadioGroup RadioBoxList;
    private int fitPolicy;
    private MIDlet midlet;
    private TextView titleView;
    private LinearLayout view;

    public RadioBoxGroup(String str) {
        super(str);
        this.RadioBoxList = new RadioGroup(MIDlet.DEFAULT_ACTIVITY);
        this.titleView = new TextView(MIDlet.DEFAULT_ACTIVITY);
        this.titleView.setText(str);
        MIDlet.DEFAULT_TOOLKIT.setDefualTypeface(this.titleView);
        this.view = (LinearLayout) MIDlet.DEFAULT_TOOLKIT.inflate(C0561R.layout.linearlayout);
        this.view.addView(this.titleView);
        this.view.addView(this.RadioBoxList);
    }

    public RadioBoxGroup(String str, int i) {
        this(str);
    }

    public RadioBoxGroup(String str, String[] strArr, Image[] imageArr) {
        this(str);
        for (int i = 0; i < strArr.length; i++) {
            if (imageArr == null) {
                append(strArr[i], null);
            } else {
                append(strArr[i], imageArr[i]);
            }
        }
    }

    private RadioButton getRadioBox(int i) {
        return (RadioButton) this.RadioBoxList.getChildAt(i);
    }

    @Override // javax.microedition.lcdui.Choice
    public int append(String str, Image image) {
        insert(this.RadioBoxList.getChildCount(), str, image);
        return this.RadioBoxList.getChildCount() - 1;
    }

    @Override // javax.microedition.lcdui.Choice
    public void delete(int i) {
        this.RadioBoxList.removeViewAt(i);
    }

    @Override // javax.microedition.lcdui.Choice
    public void deleteAll() {
        this.RadioBoxList.removeAllViews();
    }

    @Override // javax.microedition.lcdui.Item
    public void dispose() {
    }

    @Override // javax.microedition.lcdui.Choice
    public int getFitPolicy() {
        return this.fitPolicy;
    }

    @Override // javax.microedition.lcdui.Choice
    public Font getFont(int i) {
        return null;
    }

    @Override // javax.microedition.lcdui.Choice
    public Image getImage(int i) {
        return null;
    }

    @Override // javax.microedition.lcdui.Choice
    public int getSelectedFlags(boolean[] zArr) {
        zArr[this.RadioBoxList.getCheckedRadioButtonId()] = true;
        return this.RadioBoxList.getCheckedRadioButtonId();
    }

    @Override // javax.microedition.lcdui.Choice
    public int getSelectedIndex() {
        return this.RadioBoxList.getCheckedRadioButtonId();
    }

    @Override // javax.microedition.lcdui.Choice
    public String getString(int i) {
        return getRadioBox(i).getText().toString();
    }

    @Override // javax.microedition.lcdui.Item
    public View getView() {
        return this.view;
    }

    @Override // javax.microedition.lcdui.Item
    public void init(MIDlet mIDlet, ViewGroup viewGroup) {
        this.midlet = mIDlet;
        mIDlet.getActivity();
    }

    @Override // javax.microedition.lcdui.Choice
    public void insert(int i, String str, Image image) {
        if (i < 0 || i > this.RadioBoxList.getChildCount()) {
            throw new IndexOutOfBoundsException();
        }
        if (str == null) {
            throw new NullPointerException();
        }
        RadioButton radioButton = new RadioButton(MIDlet.DEFAULT_ACTIVITY);
        radioButton.setId(this.RadioBoxList.getChildCount());
        radioButton.setTextColor(-16777216);
        radioButton.setText("          " + str);
        this.RadioBoxList.addView(radioButton, i, new LinearLayout.LayoutParams(-1, -1));
        MIDlet.DEFAULT_TOOLKIT.setDefualTypeface(radioButton);
        if (this.RadioBoxList.getChildCount() == 1) {
            setSelectedIndex(0, true);
        }
    }

    @Override // javax.microedition.lcdui.Choice
    public boolean isSelected(int i) {
        return getRadioBox(i).isSelected();
    }

    @Override // javax.microedition.lcdui.Choice
    public void set(int i, String str, Image image) {
        getRadioBox(i).setText(str);
    }

    @Override // javax.microedition.lcdui.Choice
    public void setFitPolicy(int i) {
        this.fitPolicy = i;
    }

    @Override // javax.microedition.lcdui.Choice
    public void setFont(int i, Font font) {
    }

    @Override // javax.microedition.lcdui.Choice
    public void setSelectedFlags(boolean[] zArr) {
        int i = 0;
        while (true) {
            if (i >= zArr.length) {
                i = 0;
                break;
            } else if (zArr[i]) {
                break;
            } else {
                i++;
            }
        }
        this.RadioBoxList.check(i);
    }

    @Override // javax.microedition.lcdui.Choice
    public void setSelectedIndex(int i, boolean z) {
        if (z) {
            this.RadioBoxList.check(getRadioBox(i).getId());
        }
    }

    @Override // javax.microedition.lcdui.Choice
    public int size() {
        return this.RadioBoxList.getChildCount();
    }
}
