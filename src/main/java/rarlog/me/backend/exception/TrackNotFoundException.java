package rarlog.me.backend.exception;

public class TrackNotFoundException extends RuntimeException {

    public TrackNotFoundException() {
        super("Track not found.");
    }
}

