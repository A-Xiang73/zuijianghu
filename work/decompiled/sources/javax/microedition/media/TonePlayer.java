package javax.microedition.media;

import javax.microedition.media.control.ToneControl;

/* loaded from: classes.dex */
public class TonePlayer implements Player, ToneControl, Controllable {
    @Override // javax.microedition.media.Player
    public void addPlayerListener(PlayerListener playerListener) {
    }

    @Override // javax.microedition.media.Player
    public void close() {
    }

    @Override // javax.microedition.media.Player
    public void deallocate() {
    }

    @Override // javax.microedition.media.Player
    public String getContentType() {
        return null;
    }

    @Override // javax.microedition.media.Controllable
    public Control getControl(String str) {
        if (str.equals("ToneControl")) {
            return this;
        }
        return null;
    }

    @Override // javax.microedition.media.Controllable
    public Control[] getControls() {
        return new Control[]{this};
    }

    @Override // javax.microedition.media.Player
    public long getDuration() {
        return 0L;
    }

    @Override // javax.microedition.media.Control
    public int getLevel() {
        return 0;
    }

    @Override // javax.microedition.media.Player
    public long getMediaTime() {
        return 0L;
    }

    @Override // javax.microedition.media.Player
    public int getState() {
        return 0;
    }

    @Override // javax.microedition.media.Control
    public boolean isMuted() {
        return false;
    }

    @Override // javax.microedition.media.Player
    public void prefetch() {
    }

    @Override // javax.microedition.media.Player
    public void realize() {
    }

    @Override // javax.microedition.media.Player
    public void removePlayerListener(PlayerListener playerListener) {
    }

    @Override // javax.microedition.media.Control
    public void setLevel(int i) {
    }

    @Override // javax.microedition.media.Player
    public void setLoopCount(int i) {
    }

    @Override // javax.microedition.media.Player
    public long setMediaTime(long j) {
        return 0L;
    }

    @Override // javax.microedition.media.Control
    public void setMute(boolean z) {
    }

    @Override // javax.microedition.media.control.ToneControl
    public void setSequence(byte[] bArr) {
    }

    @Override // javax.microedition.media.Player
    public void start() {
    }

    @Override // javax.microedition.media.Player
    public void stop() {
    }
}
