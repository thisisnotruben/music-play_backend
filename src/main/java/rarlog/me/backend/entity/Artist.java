package rarlog.me.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import rarlog.me.backend.dto.jamendo.JArtistDto;

import java.util.List;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "artist")
public class Artist {

    @Id
    private int id;
    private String name;
    private String image;

    @OneToMany(mappedBy = "artist")
    private List<Album> albums;

    public Artist(JArtistDto jArtistDto) {
        this.id = jArtistDto.getId();
        this.name = jArtistDto.getName();
        this.image = jArtistDto.getImage();
    }
}
