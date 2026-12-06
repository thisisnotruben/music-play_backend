package rarlog.me.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import rarlog.me.backend.dto.backendResponse.AlbumDto;
import rarlog.me.backend.dto.backendResponse.ArtistDto;
import rarlog.me.backend.dto.backendResponse.TrackDto;
import rarlog.me.backend.exception.AlbumNotFoundException;
import rarlog.me.backend.exception.ArtistNotFoundException;
import rarlog.me.backend.repository.AlbumRepository;
import rarlog.me.backend.repository.ArtistRepository;
import rarlog.me.backend.repository.TrackRepository;

@Service
@RequiredArgsConstructor
public class ExploreService {

    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final TrackRepository trackRepository;

    public List<ArtistDto> getArtists() {
        return artistRepository.findAll().stream().map(ArtistDto::new).toList();
    }

    public ArtistDto getArtist(int artistId) {
        return new ArtistDto(artistRepository.findById(artistId)
                .orElseThrow(() -> new ArtistNotFoundException()));
    }

    public List<AlbumDto> getAlbums(int artistId) {
        return albumRepository.findAllByArtistId(artistId).stream().map(AlbumDto::new).toList();
    }

    public AlbumDto getAlbum(int albumId) {
        return new AlbumDto(albumRepository.findById(albumId)
                .orElseThrow(() -> new AlbumNotFoundException()));
    }

    public List<TrackDto> getTracks(int albumId) {
        return trackRepository.findAllByAlbumId(albumId).stream().map(TrackDto::new).toList();
    }
}
