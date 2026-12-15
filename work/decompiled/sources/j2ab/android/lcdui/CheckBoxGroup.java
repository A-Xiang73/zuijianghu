package j2ab.android.lcdui;

import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.t4game.jianghv.C0561R;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Image;
import javax.microedition.midlet.MIDlet;

/* loaded from: classes.dex */
public class CheckBoxGroup extends GroupItem {
    private ArrayAdapter<CheckBox> checkBoxAdpt;
    private int fitPolicy;
    private int highlightedItemIndex;
    private ListView listView;
    private MIDlet midlet;
    private int numOfItems;
    private TextView titleView;
    private LinearLayout view;

    public CheckBoxGroup(String str) {
        super(str);
        this.numOfItems = 0;
        this.highlightedItemIndex = -1;
        this.listView = new ListView(MIDlet.DEFAULT_ACTIVITY);
        this.checkBoxAdpt = new ArrayAdapter<CheckBox>(MIDlet.DEFAULT_ACTIVITY, C0561R.layout.textviewcontent) { // from class: j2ab.android.lcdui.CheckBoxGroup.1
            @Override // android.widget.ArrayAdapter, android.widget.Adapter
            public final View getView(int i, View view, ViewGroup viewGroup) {
                return getItem(i);
            }
        };
        this.listView.setAdapter((ListAdapter) this.checkBoxAdpt);
        this.titleView = new TextView(MIDlet.DEFAULT_ACTIVITY);
        MIDlet.DEFAULT_TOOLKIT.setDefualTypeface(this.titleView);
        this.view = (LinearLayout) MIDlet.DEFAULT_TOOLKIT.inflate(C0561R.layout.linearlayout);
        this.titleView.setText(str);
        this.view.addView(this.titleView);
        this.view.addView(this.listView);
    }

    public CheckBoxGroup(String str, String[] strArr, Image[] imageArr) {
        this(str);
        for (int i = 0; i < strArr.length; i++) {
            if (imageArr == null) {
                append(strArr[i], null);
            } else {
                append(strArr[i], imageArr[i]);
            }
        }
    }

    @Override // javax.microedition.lcdui.Choice
    public int append(String str, Image image) {
        insert(this.numOfItems, str, image);
        return this.numOfItems - 1;
    }

    @Override // javax.microedition.lcdui.Choice
    public void delete(int i) {
        this.checkBoxAdpt.remove(this.checkBoxAdpt.getItem(i));
        this.numOfItems--;
        this.checkBoxAdpt.notifyDataSetChanged();
    }

    @Override // javax.microedition.lcdui.Choice
    public void deleteAll() {
        this.numOfItems = 0;
        this.highlightedItemIndex = -1;
        this.checkBoxAdpt.clear();
        this.checkBoxAdpt.notifyDataSetChanged();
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
        if (zArr == null) {
            throw new NullPointerException();
        }
        if (zArr.length < this.numOfItems) {
            throw new IllegalArgumentException();
        }
        int i = 0;
        int i2 = 0;
        while (i < zArr.length) {
            zArr[i] = i < this.numOfItems ? this.checkBoxAdpt.getItem(i).isSelected() : false;
            int i3 = zArr[i] ? i2 + 1 : i2;
            i++;
            i2 = i3;
        }
        return i2;
    }

    @Override // javax.microedition.lcdui.Choice
    public int getSelectedIndex() {
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 >= this.numOfItems) {
                return -1;
            }
            if (this.checkBoxAdpt.getItem(i2).isSelected()) {
                return i2;
            }
            i = i2 + 1;
        }
    }

    @Override // javax.microedition.lcdui.Choice
    public String getString(int i) {
        return this.checkBoxAdpt.getItem(i).getText().toString();
    }

    @Override // javax.microedition.lcdui.Item
    public View getView() {
        return this.view;
    }

    @Override // javax.microedition.lcdui.Item
    public void init(MIDlet mIDlet, ViewGroup viewGroup) {
        this.midlet = mIDlet;
    }

    @Override // javax.microedition.lcdui.Choice
    public void insert(int i, String str, Image image) {
        if (i < 0 || i > this.numOfItems) {
            throw new IndexOutOfBoundsException();
        }
        if (str == null) {
            throw new NullPointerException();
        }
        CheckBox checkBox = new CheckBox(MIDlet.DEFAULT_ACTIVITY);
        checkBox.setText(str);
        this.checkBoxAdpt.insert(checkBox, i);
        this.numOfItems++;
        this.checkBoxAdpt.notifyDataSetChanged();
    }

    @Override // javax.microedition.lcdui.Choice
    public boolean isSelected(int i) {
        return this.checkBoxAdpt.getItem(i).isChecked();
    }

    @Override // javax.microedition.lcdui.Choice
    public void set(int i, String str, Image image) {
        this.checkBoxAdpt.getItem(i).setText(str);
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
        if (zArr == null) {
            throw new NullPointerException();
        }
        if (zArr.length < this.numOfItems) {
            throw new NullPointerException();
        }
        if (this.numOfItems == 0) {
            return;
        }
        int i = 0;
        while (true) {
            if (i >= this.numOfItems) {
                i = -1;
                break;
            } else {
                if (zArr[i]) {
                    setSelectedIndex(i, true);
                    break;
                }
                i++;
            }
        }
        if (i == -1) {
            setSelectedIndex(0, true);
        }
    }

    @Override // javax.microedition.lcdui.Choice
    public void setSelectedIndex(int i, boolean z) {
        this.checkBoxAdpt.getItem(i).setChecked(z);
    }

    @Override // javax.microedition.lcdui.Choice
    public int size() {
        return this.checkBoxAdpt.getCount();
    }
}
