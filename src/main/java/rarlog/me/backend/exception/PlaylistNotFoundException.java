package rarlog.me.backend.exception;

public class PlaylistNotFoundException extends RuntimeException {

    public PlaylistNotFoundException() {
        super("Playlist not found.");
    }
}
