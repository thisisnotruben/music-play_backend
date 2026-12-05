package rarlog.me.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlaylistTrackKey {

    @Column(name = "track_id")
    private int trackId;

    @Column(name = "playlist_id")
    private int playlistId;

}
