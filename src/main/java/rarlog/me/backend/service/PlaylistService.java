package rarlog.me.backend.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import rarlog.me.backend.dto.backendResponse.PlaylistDto;
import rarlog.me.backend.dto.backendResponse.TrackDto;
import rarlog.me.backend.entity.AppUser;
import rarlog.me.backend.entity.Playlist;
import rarlog.me.backend.entity.PlaylistTrack;
import rarlog.me.backend.entity.PlaylistTrackKey;
import rarlog.me.backend.entity.Track;
import rarlog.me.backend.exception.PlaylistNotFoundException;
import rarlog.me.backend.exception.PlaylistNotImageException;
import rarlog.me.backend.exception.TrackNotFoundException;
import rarlog.me.backend.exception.UserNotFoundException;
import rarlog.me.backend.repository.AppUserRepository;
import rarlog.me.backend.repository.PlaylistRepository;
import rarlog.me.backend.repository.PlaylistTrackRepository;
import rarlog.me.backend.repository.TrackRepository;

@Service
@RequiredArgsConstructor
public class PlaylistService {

    private final AppUserRepository appUserRepository;
    private final PlaylistRepository playlistRepository;
    private final PlaylistTrackRepository playlistTrackRepository;
    private final TrackRepository trackRepository;
    private final StorageService storageService;

    public List<PlaylistDto> getPlaylists(String userId) {
        AppUser user = appUserRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        return user.getPlaylists().stream().map(p -> {
            return p.getImage().isEmpty() || p.isDefaultImage()
                    ? new PlaylistDto(p)
                    : new PlaylistDto(p, storageService.getPlaylistCover(p.getImage()));
        }).collect(Collectors.toList());
    }

    public PlaylistDto createPlaylist(String userId, String playlistName, Optional<MultipartFile> file,
            boolean isLocalImage) {
        AppUser user = appUserRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        Playlist playlist = playlistRepository.save(Playlist.builder()
                .image("")
                .name(playlistName)
                .playlistTracks(List.of())
                .appUser(user)
                .defaultImage(isLocalImage)
                .build());

        byte[] imageData = new byte[] {};
        String[] contentType = new String[2];
        if (file.isPresent()) {

            try {
                contentType = new Tika().detect(file.get().getBytes()).split("/");
            } catch (IOException _) {
                throw new PlaylistNotImageException();
            }
            if (!contentType[0].equals("image")) {
                throw new PlaylistNotImageException();
            }
            String path = isLocalImage
                    ? file.get().getOriginalFilename()
                    : String.format("%d/%d/cover.%s", user.getId(), playlist.getId(), contentType[1]);

            if (!isLocalImage) {
                imageData = storageService.uploadPlaylistCover(path, file.get());
            }

            playlist.setImage(path);
            playlistRepository.save(playlist);
        }

        return file.isPresent() && !isLocalImage
                ? new PlaylistDto(playlist, imageData)
                : new PlaylistDto(playlist);
    }

    public PlaylistDto editPlaylist(String userId, int playlistId, Optional<String> newName,
            Optional<MultipartFile> file, boolean isLocalImage) {
        AppUser user = appUserRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(PlaylistNotFoundException::new);

        newName.ifPresent(playlist::setName);

        byte[] imageData = new byte[] {};
        String[] contentType = new String[2];
        if (file.isPresent()) {
            if (!playlist.getImage().isEmpty()) {
                storageService.deletePlaylistCover(playlist.getImage());
            }

            try {
                contentType = new Tika().detect(file.get().getBytes()).split("/");
            } catch (IOException _) {
                throw new PlaylistNotImageException();
            }
            if (!contentType[0].equals("image")) {
                throw new PlaylistNotImageException();
            }
            String path = isLocalImage
                    ? file.get().getOriginalFilename()
                    : String.format("%d/%d/cover.%s", user.getId(), playlist.getId(), contentType[1]);

            if (!isLocalImage) {
                imageData = storageService.uploadPlaylistCover(path, file.get());
            }

            playlist.setImage(path);
            playlist.setDefaultImage(isLocalImage);
        }

        playlistRepository.save(playlist);
        return file.isPresent() && !isLocalImage
                ? new PlaylistDto(playlist, imageData)
                : new PlaylistDto(playlist);
    }

    public void deletePlaylist(String userId, int playlistId) {
        AppUser user = appUserRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(PlaylistNotFoundException::new);

        playlistTrackRepository.deleteAll(playlist.getPlaylistTracks());

        user.getPlaylists().remove(playlist);
        appUserRepository.save(user);

        if (!playlist.getImage().isEmpty()) {
            storageService.deletePlaylistCover(playlist.getImage());
        }
        playlistRepository.delete(playlist);
    }

    public TrackDto addTrackToPlaylist(int trackId, int playlistId) {
        Track track = trackRepository.findById(trackId)
                .orElseThrow(TrackNotFoundException::new);
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(PlaylistNotFoundException::new);

        playlistTrackRepository.save(new PlaylistTrack(track, playlist));
        return new TrackDto(track);
    }

    public void deleteTrackFromPlaylist(int trackId, int playlistId) {
        playlistTrackRepository.deleteById(new PlaylistTrackKey(trackId, playlistId));
    }
}
