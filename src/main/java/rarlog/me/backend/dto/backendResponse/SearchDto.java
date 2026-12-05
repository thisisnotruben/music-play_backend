package rarlog.me.backend.dto.backendResponse;

import lombok.Data;
import lombok.NoArgsConstructor;

import org.apache.solr.client.solrj.beans.Field;
import rarlog.me.backend.entity.Album;
import rarlog.me.backend.entity.Artist;
import rarlog.me.backend.entity.Track;

@Data
@NoArgsConstructor 
public class SearchDto {
    public final static String TYPE_ARTIST = "ARTIST";
    public final static String TYPE_ALBUM = "ALBUM";
    public final static String TYPE_TRACK = "TRACK";
    public final static String TYPE_PLAYLIST = "PLAYLIST";

    @Field
    private String name;

    @Field
    private String type;

    @Field
    private int dbId;

    public SearchDto(Artist artist) {
        this.name = artist.getName();
        this.type = TYPE_ARTIST;
        this.dbId = artist.getId();
    }

    public SearchDto(Album album) {
        this.name = album.getName();
        this.type = TYPE_ALBUM;
        this.dbId = album.getId();
    }

    public SearchDto(Track track) {
        this.name = track.getName();
        this.type = TYPE_TRACK;
        this.dbId = track.getId();
    }
}
