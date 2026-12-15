package javax.microedition.media;

/* loaded from: classes.dex */
public interface PlayerListener {
    public static final String CLOSED = "closed";
    public static final String DEVICE_AVAILABLE = "device available";
    public static final String DEVICE_UNAVAILABLE = "device unavailable";
    public static final String DURATION_UPDATED = "duration updated";
    public static final String END_OF_MEDIA = "end of media";
    public static final String ERROR = "error";
    public static final String STARTED = "started";
    public static final String STOPPED = "stopped";
    public static final String VOLUME_CHANGED = "volume changed";

    void playerUpdate(Player player, String str, Object obj);
}
