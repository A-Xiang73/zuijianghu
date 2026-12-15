package javax.microedition.lcdui;

import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import java.util.Iterator;
import java.util.Vector;
import javax.microedition.midlet.MIDlet;

/* loaded from: classes.dex */
public abstract class Displayable {
    protected CommandListener commandListener;
    protected Vector<Command> commands = new Vector<>();
    private Display currentDisplay;
    private int menuItemIds;

    private class CallbackOnMenuItemClickListener implements MenuItem.OnMenuItemClickListener {
        private Command source;

        public CallbackOnMenuItemClickListener(Command command) {
            this.source = command;
        }

        @Override // android.view.MenuItem.OnMenuItemClickListener
        public boolean onMenuItemClick(MenuItem menuItem) {
            if (Displayable.this.commandListener == null) {
                return false;
            }
            Displayable.this.commandListener.commandAction(this.source, Displayable.this);
            return true;
        }
    }

    static /* synthetic */ int access$008(Displayable displayable) {
        int i = displayable.menuItemIds;
        displayable.menuItemIds = i + 1;
        return i;
    }

    private void addCommandToDisplay(final Command command, Display display) {
        final Menu menu = display.getMIDlet().getMenu();
        if (menu != null) {
            display.getMIDlet().getHandler().post(new Runnable() { // from class: javax.microedition.lcdui.Displayable.1
                @Override // java.lang.Runnable
                public void run() {
                    MenuItem add = menu.add(0, Displayable.access$008(Displayable.this), command.getPriority(), command.getLabel());
                    add.setOnMenuItemClickListener(Displayable.this.new CallbackOnMenuItemClickListener(command));
                    command.setItem(add);
                    if (command.getCommandType() == 1) {
                    }
                }
            });
        }
    }

    private void removeCommandFromDisplay(Command command, Display display) {
        Menu menu = display.getMIDlet().getMenu();
        if (menu != null) {
            menu.removeItem(command.getItem().getItemId());
        }
    }

    private void removeCommandsFromDisplay(Display display) {
        Iterator<Command> it = this.commands.iterator();
        while (it.hasNext()) {
            removeCommandFromDisplay(it.next(), display);
        }
    }

    public void addCommand(Command command) {
        boolean z;
        int i = 0;
        while (true) {
            if (i >= this.commands.size()) {
                z = false;
                break;
            } else {
                if (this.commands.elementAt(i).getPriority() > command.getPriority()) {
                    this.commands.insertElementAt(command, i);
                    z = true;
                    break;
                }
                i++;
            }
        }
        if (!z) {
            this.commands.addElement(command);
        }
        if (this.currentDisplay != null) {
            addCommandToDisplay(command, this.currentDisplay);
        }
    }

    public void addCommandsToDisplay(Display display) {
        Iterator<Command> it = this.commands.iterator();
        while (it.hasNext()) {
            addCommandToDisplay(it.next(), display);
        }
    }

    public abstract void disposeDisplayable();

    Command getCancelCommond() {
        if (this.commands.size() <= 0) {
            return null;
        }
        Iterator<Command> it = this.commands.iterator();
        while (it.hasNext()) {
            Command next = it.next();
            if (next.getCommandType() == 2) {
                System.out.println("has commond back");
                return next;
            }
        }
        return null;
    }

    public CommandListener getCommandListener() {
        return this.commandListener;
    }

    public Vector<Command> getCommands() {
        return this.commands;
    }

    public Display getCurrentDisplay() {
        return this.currentDisplay;
    }

    public int getHeight() {
        getView();
        View view = null;
        return 0 == 0 ? MIDlet.DEFAULT_MIDLET.getToolkit().getScreenHeight() : view.getHeight();
    }

    public abstract View getView();

    public int getWidth() {
        getView();
        View view = null;
        return 0 == 0 ? MIDlet.DEFAULT_MIDLET.getToolkit().getScreenWidth() : view.getWidth();
    }

    protected void hideNotify() {
    }

    public abstract void initDisplayable(MIDlet mIDlet);

    public abstract boolean onCancel();

    public void removeCommand(Command command) {
        this.commands.removeElement(command);
        if (this.currentDisplay != null) {
            removeCommandFromDisplay(command, this.currentDisplay);
        }
    }

    public void setCommandListener(CommandListener commandListener) {
        this.commandListener = commandListener;
    }

    public void setCurrentDisplay(Display display) {
        if (this.currentDisplay != null) {
            removeCommandsFromDisplay(this.currentDisplay);
        }
        this.currentDisplay = display;
        if (display != null) {
            addCommandsToDisplay(display);
        }
    }

    protected void showNotify() {
    }
}
