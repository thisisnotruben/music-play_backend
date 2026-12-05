package rarlog.me.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import rarlog.me.backend.dto.jamendo.JTrackDto;

import java.util.List;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "track")
public class Track {

    @Id
    private int id;
    private String name;
    private int duration;
    private String audio;
    private String image;

    @ManyToOne
    @JoinColumn(name = "album_id", referencedColumnName = "id")
    private Album album;

    @OneToMany(mappedBy = "track")
    private List<PlaylistTrack> playlistTracks;

    public Track(JTrackDto jTrackDto, Album album) {
        this.id = jTrackDto.getId();
        this.name = jTrackDto.getName();
        this.duration = jTrackDto.getDuration();
        this.audio = jTrackDto.getAudio();
        this.image = album.getImage();
        this.album = album;
    }
}
