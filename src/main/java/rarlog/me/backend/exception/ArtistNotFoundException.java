package rarlog.me.backend.exception;

public class ArtistNotFoundException extends RuntimeException {

    public ArtistNotFoundException() {
        super("Artist not found.");
    }
}
