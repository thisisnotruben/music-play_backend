package rarlog.me.backend.dto.backendResponse;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import rarlog.me.backend.entity.Album;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
public class AlbumDto extends SearchResultDto {

    private int artistId;

    public AlbumDto(Album album) {
        this.type = SearchDto.TYPE_ALBUM;
        this.name = album.getName();
        this.image = album.getImage();
        this.id = album.getId();
        this.artistId = album.getArtist().getId();
    }
}
