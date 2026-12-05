package rarlog.me.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import rarlog.me.backend.dto.jamendo.JAlbumDto;

import java.util.List;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "album")
public class Album {

    @Id
    private int id;
    private String name;
    private String image;

    @ManyToOne
    @JoinColumn(name = "artist_id", referencedColumnName = "id")
    private Artist artist;

    @OneToMany(mappedBy = "album")
    private List<Track> tracks;

    public Album(JAlbumDto jAlbumDto, Artist artist) {
        this.id = jAlbumDto.getId();
        this.name = jAlbumDto.getName();
        this.image = jAlbumDto.getImage();
        this.artist = artist;
    }
}
