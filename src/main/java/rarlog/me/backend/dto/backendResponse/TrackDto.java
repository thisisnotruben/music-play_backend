package rarlog.me.backend.dto.backendResponse;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import rarlog.me.backend.entity.Track;

@Data
@EqualsAndHashCode(callSuper=false)
@NoArgsConstructor
@AllArgsConstructor
public class TrackDto extends SearchResultDto {

    private int duration;
    private String audio;
    private int albumId;
    private String albumName;

    public TrackDto(Track track) {
        this.type = SearchDto.TYPE_TRACK;
        this.name = track.getName();
        this.image = track.getImage();
        this.id = track.getId();
        this.duration = track.getDuration();
        this.audio = track.getAudio();
        this.albumId = track.getAlbum().getId();
        this.albumName = track.getAlbum().getName();
    }
}
