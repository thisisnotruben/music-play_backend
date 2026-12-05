package rarlog.me.backend.dto.jamendo;

import lombok.Data;

import java.util.List;

@Data
public class JArtistsDto {

    private JHeaderDto headers;
    private List<JArtistDto> results;
}
