package rarlog.me.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@Table(name = "playlist_track")
public class PlaylistTrack {

    @EmbeddedId
    private PlaylistTrackKey id;

    @ManyToOne
    @MapsId("trackId")
    @JoinColumn(name = "track_id")
    private Track track;

    @ManyToOne
    @MapsId("playlistId")
    @JoinColumn(name = "playlist_id")
    private Playlist playlist;

    public PlaylistTrack(Track track, Playlist playlist) {
        this.id = new PlaylistTrackKey(track.getId(), playlist.getId());
        this.track = track;
        this.playlist = playlist;
    }
}
