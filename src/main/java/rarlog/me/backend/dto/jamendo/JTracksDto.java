package rarlog.me.backend.dto.jamendo;

import lombok.Data;

import java.util.List;

@Data
public class JTracksDto {

    private JHeaderDto headers;
    private List<JTrackDto> results;
}
