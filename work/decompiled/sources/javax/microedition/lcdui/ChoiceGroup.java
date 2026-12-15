package javax.microedition.lcdui;

import android.view.View;
import android.view.ViewGroup;
import j2ab.android.lcdui.CheckBoxGroup;
import j2ab.android.lcdui.GroupItem;
import j2ab.android.lcdui.PopupBoxGroup;
import j2ab.android.lcdui.RadioBoxGroup;
import javax.microedition.midlet.MIDlet;

/* loaded from: classes.dex */
public class ChoiceGroup extends Item implements Choice {
    int choiceType;

    /* renamed from: gi */
    private GroupItem f1710gi;

    public ChoiceGroup(String str, int i) {
        this(str, i, true);
    }

    ChoiceGroup(String str, int i, boolean z) {
        super(str);
        init(i, z);
        switch (i) {
            case 1:
                this.f1710gi = new RadioBoxGroup(str);
                break;
            case 2:
                this.f1710gi = new CheckBoxGroup(str);
                break;
            case 4:
                this.f1710gi = new PopupBoxGroup(str);
                break;
        }
    }

    public ChoiceGroup(String str, int i, String[] strArr, Image[] imageArr) {
        this(str, i, strArr, imageArr, true);
    }

    ChoiceGroup(String str, int i, String[] strArr, Image[] imageArr, boolean z) {
        super(str);
        init(i, z);
        switch (i) {
            case 1:
                this.f1710gi = new RadioBoxGroup(str, strArr, imageArr);
                break;
            case 2:
                this.f1710gi = new CheckBoxGroup(str, strArr, imageArr);
                break;
            case 4:
                this.f1710gi = new PopupBoxGroup(str, strArr, imageArr);
                break;
        }
    }

    @Override // javax.microedition.lcdui.Choice
    public int append(String str, Image image) {
        return this.f1710gi.append(str, image);
    }

    @Override // javax.microedition.lcdui.Choice
    public void delete(int i) {
        this.f1710gi.delete(i);
    }

    @Override // javax.microedition.lcdui.Choice
    public void deleteAll() {
        this.f1710gi.deleteAll();
    }

    @Override // javax.microedition.lcdui.Item
    public void dispose() {
        this.f1710gi.dispose();
    }

    @Override // javax.microedition.lcdui.Choice
    public int getFitPolicy() {
        return this.f1710gi.getFitPolicy();
    }

    @Override // javax.microedition.lcdui.Choice
    public Font getFont(int i) {
        return this.f1710gi.getFont(i);
    }

    @Override // javax.microedition.lcdui.Choice
    public Image getImage(int i) {
        return this.f1710gi.getImage(i);
    }

    @Override // javax.microedition.lcdui.Choice
    public int getSelectedFlags(boolean[] zArr) {
        return this.f1710gi.getSelectedFlags(zArr);
    }

    @Override // javax.microedition.lcdui.Choice
    public int getSelectedIndex() {
        return this.f1710gi.getSelectedIndex();
    }

    @Override // javax.microedition.lcdui.Choice
    public String getString(int i) {
        return this.f1710gi.getString(i);
    }

    @Override // javax.microedition.lcdui.Item
    public View getView() {
        return this.f1710gi.getView();
    }

    void init(int i, boolean z) {
        if (z && i != 4 && i != 2 && i != 1) {
            throw new IllegalArgumentException("Illegal choice type");
        }
        this.choiceType = i;
    }

    @Override // javax.microedition.lcdui.Item
    public void init(MIDlet mIDlet, ViewGroup viewGroup) {
        this.f1710gi.init(mIDlet, viewGroup);
    }

    @Override // javax.microedition.lcdui.Choice
    public void insert(int i, String str, Image image) {
        this.f1710gi.insert(i, str, image);
    }

    @Override // javax.microedition.lcdui.Choice
    public boolean isSelected(int i) {
        return this.f1710gi.isSelected(i);
    }

    @Override // javax.microedition.lcdui.Choice
    public void set(int i, String str, Image image) {
        this.f1710gi.set(i, str, image);
    }

    @Override // javax.microedition.lcdui.Choice
    public void setFitPolicy(int i) {
        this.f1710gi.setFitPolicy(i);
    }

    @Override // javax.microedition.lcdui.Choice
    public void setFont(int i, Font font) {
        this.f1710gi.setFont(i, font);
    }

    @Override // javax.microedition.lcdui.Choice
    public void setSelectedFlags(boolean[] zArr) {
        this.f1710gi.setSelectedFlags(zArr);
    }

    @Override // javax.microedition.lcdui.Choice
    public void setSelectedIndex(int i, boolean z) {
        this.f1710gi.setSelectedIndex(i, z);
    }

    @Override // javax.microedition.lcdui.Choice
    public int size() {
        return this.f1710gi.size();
    }
}
