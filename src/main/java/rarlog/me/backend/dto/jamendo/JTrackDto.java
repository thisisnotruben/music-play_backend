package rarlog.me.backend.dto.jamendo;

import lombok.Data;

@Data
public class JTrackDto {

    private int id;
    private String name;
    private int duration;
    private int artist_id;
    private String artist_name;
    private String artist_idstr;
    private String album_name;
    private int album_id;
    private String license_ccurl;
    private int position;
    private String releasedate;
    private String album_image;
    private String audio;
    private String audiodownload;
    private String prourl;
    private String shorturl;
    private String shareurl;
    private boolean audiodownload_allowed;
    private boolean content_id_free;
    private String image;
}
