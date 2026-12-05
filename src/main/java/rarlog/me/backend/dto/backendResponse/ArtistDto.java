package rarlog.me.backend.dto.backendResponse;

import lombok.Data;
import lombok.EqualsAndHashCode;
import rarlog.me.backend.entity.Artist;

@Data
@EqualsAndHashCode(callSuper = false)
public class ArtistDto extends SearchResultDto {

    public ArtistDto(Artist artist) {
        this.id = artist.getId();
        this.type = SearchDto.TYPE_ARTIST;
        this.name = artist.getName();
        this.image = artist.getImage();
    }
}
