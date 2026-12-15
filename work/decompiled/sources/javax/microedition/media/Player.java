package javax.microedition.media;

/* loaded from: classes.dex */
public interface Player extends Controllable {
    public static final int CLOSED = 1;
    public static final int PREFETCHED = 2;
    public static final int REALIZED = 3;
    public static final int STARTED = 4;
    public static final long TIME_UNKNOWN = 5;
    public static final int UNREALIZED = 6;

    void addPlayerListener(PlayerListener playerListener);

    void close();

    void deallocate();

    String getContentType();

    long getDuration();

    long getMediaTime();

    int getState();

    void prefetch() throws MediaException;

    void realize() throws MediaException;

    void removePlayerListener(PlayerListener playerListener);

    void setLoopCount(int i);

    long setMediaTime(long j) throws MediaException;

    void start() throws MediaException;

    void stop() throws MediaException;
}
