package rarlog.me.backend.exception;

public class PlaylistNotImageException extends RuntimeException {

    public PlaylistNotImageException() {
        super("Uploaded playlist cover not image.");
    }
}
