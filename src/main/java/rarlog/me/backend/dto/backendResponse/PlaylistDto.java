package rarlog.me.backend.dto.backendResponse;

import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.io.FilenameUtils;

import lombok.Data;
import lombok.EqualsAndHashCode;
import rarlog.me.backend.entity.Playlist;

@Data
@EqualsAndHashCode(callSuper = false)
public class PlaylistDto extends SearchResultDto {

    private List<TrackDto> tracks;

    public PlaylistDto(Playlist playlist) {
        this.id = playlist.getId();
        this.name = playlist.getName();
        this.type = SearchDto.TYPE_PLAYLIST;
        // returns path to bucket, but unusable, so we transform it to data by other
        // constructor
        this.image = playlist.getImage();
        this.tracks = playlist.getPlaylistTracks()
                .stream()
                .map(t -> new TrackDto(t.getTrack()))
                .collect(Collectors.toList());
    }

    public PlaylistDto(Playlist playlist, byte[] imageData) {
        this(playlist);
        setImage(imageData);
    }

    public void setImage(byte[] imageData) {
        this.image = String.format("data:image/%s;base64,%s", FilenameUtils.getExtension(image),
                Base64.getEncoder().encodeToString(imageData));
    }
}
