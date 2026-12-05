package rarlog.me.backend.dto.jamendo;

import lombok.Data;

@Data
public class JArtistDto {

    private int id;
    private String name;
    private String releasedate;
    private int artist_id;
    private String artist_name;
    private String image;
    private String zip;
    private String shorturl;
    private String shareurl;
    private boolean zip_allowed;
}
