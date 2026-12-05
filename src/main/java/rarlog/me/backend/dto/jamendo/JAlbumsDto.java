package rarlog.me.backend.dto.jamendo;

import lombok.Data;

import java.util.List;

@Data
public class JAlbumsDto {

    private JHeaderDto headers;
    private List<JAlbumDto> results;
}
